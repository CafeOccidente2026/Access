package com.cafeoccidente.backend.purchases.future.service.impl;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.CurrentAgencyProvider;
import com.cafeoccidente.backend.controlrecord.entity.ControlRecord;
import com.cafeoccidente.backend.controlrecord.repository.ControlRecordRepository;
import com.cafeoccidente.backend.controlrecord.service.ControlRecordService;
import com.cafeoccidente.backend.history.service.ChangeHistoryService;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Action;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Entity;
import com.cafeoccidente.backend.history.service.Snapshots;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementResponse;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypeRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypesRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypeResponse;
import com.cafeoccidente.backend.purchases.future.dto.HuskAnnouncementRequest;
import com.cafeoccidente.backend.purchases.future.entity.AgencyAnnouncementNumber;
import com.cafeoccidente.backend.purchases.future.entity.Announcement;
import com.cafeoccidente.backend.purchases.future.repository.AgencyAnnouncementNumberRepository;
import com.cafeoccidente.backend.purchases.future.repository.AnnouncementRepository;
import com.cafeoccidente.backend.purchases.future.service.AnnouncementService;
import com.cafeoccidente.backend.purchases.shared.entity.Fund;
import com.cafeoccidente.backend.purchases.shared.entity.ProductCode;
import com.cafeoccidente.backend.purchases.shared.repository.FundRepository;
import com.cafeoccidente.backend.purchases.shared.repository.ProductCodeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Anuncios compartidos entre agencias (ver docs/diseno-anuncios-compartidos.md, opcion A). El admin
 * publica UN anuncio maestro (precio crudo: Pr_Base_CPS/Pr_AlmDefec/SobrePr_CPS); create() hace
 * fan-out y le asigna a cada agencia con ControlRecord activo su propio numero (AgencyAnnouncementNumber).
 * findLatest() calcula Costos/Pr Sustentacion/Bonificacion en el momento de la compra con el
 * ControlRecord VIVO de la agencia que pregunta - nunca quedan congelados en el anuncio.
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    /** Fondo/Especial fijos de "Actualizar Anuncio Pasilla" (Cuadro_combinado37/61, PASILLA.txt). */
    private static final String HUSK_FUND_CODE = "RP";

    private static final String HUSK_SPECIAL_TYPE = "PASILLA";

    private final AnnouncementRepository announcementRepository;
    private final AgencyAnnouncementNumberRepository agencyAnnouncementNumberRepository;
    private final FundRepository fundRepository;
    private final ProductCodeRepository productCodeRepository;
    private final ControlRecordRepository controlRecordRepository;
    private final ControlRecordService controlRecordService;
    private final CurrentAgencyProvider currentAgencyProvider;
    private final ChangeHistoryService history;
    private final Clock clock;

    public AnnouncementServiceImpl(
            AnnouncementRepository announcementRepository,
            AgencyAnnouncementNumberRepository agencyAnnouncementNumberRepository,
            FundRepository fundRepository,
            ProductCodeRepository productCodeRepository,
            ControlRecordRepository controlRecordRepository,
            ControlRecordService controlRecordService,
            CurrentAgencyProvider currentAgencyProvider,
            ChangeHistoryService history,
            Clock clock) {
        this.clock = clock;
        this.announcementRepository = announcementRepository;
        this.agencyAnnouncementNumberRepository = agencyAnnouncementNumberRepository;
        this.fundRepository = fundRepository;
        this.productCodeRepository = productCodeRepository;
        this.controlRecordRepository = controlRecordRepository;
        this.controlRecordService = controlRecordService;
        this.currentAgencyProvider = currentAgencyProvider;
        this.history = history;
    }

    @Override
    public AnnouncementResponse findStarted(Long agencyId, Long fundId, String specialType, Integer startedNumber) {
        if (startedNumber == null) {
            return null;
        }
        AnnouncementResponse latest = findLatest(agencyId, fundId, specialType);
        String number = latest.announcementNumber();
        if (number.substring(number.lastIndexOf('-') + 1).equals(startedNumber.toString())) {
            return latest;
        }
        AnnouncementResponse started = findForPurchase(agencyId, fundId, specialType, startedNumber);
        if (!LocalDate.now(clock).equals(started.announcementDate())) {
            throw new BusinessRuleException("El anuncio " + startedNumber + " ya no está vigente: empiece la compra otra vez");
        }
        return started;
    }

    @Override
    public AnnouncementResponse findLatest(Long agencyId, Long fundId, String specialType) {
        AgencyAnnouncementNumber numbering = agencyAnnouncementNumberRepository
                .findLatest(agencyId, fundId, specialType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No hay un anuncio de precio vigente para esa agencia/fondo/especial"));
        ControlRecord controlRecord = controlRecordService.getActive(agencyId);
        return toResponse(numbering, controlRecord);
    }

    /**
     * RN-08.3 y RN-08.4: un anuncio por cada tipo de cafe del fondo (Productos, menos PASILLA, que tiene su
     * propia pantalla), con el precio del dia y la bonificacion, el precio de pasilla y el Pr Inc Calidad
     * que cada tipo ya tenia (0 si nunca tuvo anuncio). Cada uno sube 1 el consecutivo de cada agencia
     * (RN-08.10, Q6). Todo o nada: una sola transaccion.
     */
    @Override
    @Transactional
    public List<AnnouncementResponse> publishAll(AnnouncementRequest request) {
        Fund fund = lockedFund(request.fundId());
        return specialTypes(fund).stream().flatMap(specialType -> {
            Optional<Announcement> current = current(fund, specialType);
            return publishIfChanged(fund, specialType, current, request.basePriceLoad(),
                    current.map(Announcement::getSpecialSurcharge).orElse(BigDecimal.ZERO),
                    current.map(Announcement::getDefectiveUnitPrice).orElse(BigDecimal.ZERO)).stream();
        }).toList();
    }

    /** HU-11 CA-1: cada tipo de cafe del fondo con su anuncio vigente (comun a todas las agencias). */
    @Override
    public List<AnnouncementTypeResponse> types(Long fundId) {
        Fund fund = fund(fundId);
        return specialTypes(fund).stream().map(specialType -> announcementRepository
                .findFirstByFundIdAndSpecialTypeOrderByIdDesc(fund.getId(), specialType)
                .map(a -> new AnnouncementTypeResponse(specialType, a.getBasePriceLoad(), a.getSpecialSurcharge(),
                        a.getDefectiveUnitPrice(), a.getAnnouncementDate()))
                .orElseGet(() -> new AnnouncementTypeResponse(specialType, null, null, null, null)))
                .toList();
    }

    /**
     * HU-11 CA-2 y RN-08.6: un anuncio nuevo solo para ese tipo (los demas no cambian), con el precio
     * digitado o, si no viene, el vigente del tipo. Sube 1 el consecutivo de cada agencia, como toda publicacion.
     */
    @Override
    @Transactional
    public List<AnnouncementResponse> publishType(AnnouncementTypeRequest request) {
        return publishType(lockedFund(request.fundId()), request).stream().toList();
    }

    /** 3-dic: Guardar todos; cada fondo se bloquea una vez y solo se publican los tipos que cambiaron. */
    @Override
    @Transactional
    public List<AnnouncementResponse> publishTypes(AnnouncementTypesRequest request) {
        Map<Long, Fund> funds = new HashMap<>();
        return request.types().stream()
                .flatMap(type -> publishType(funds.computeIfAbsent(type.fundId(), this::lockedFund), type).stream())
                .toList();
    }

    private Optional<AnnouncementResponse> publishType(Fund fund, AnnouncementTypeRequest request) {
        if (!specialTypes(fund).contains(request.specialType())) {
            throw new BusinessRuleException("El tipo de cafe " + request.specialType() + " no se publica en el fondo "
                    + fund.getCode() + " desde este formulario");
        }
        Optional<Announcement> current = current(fund, request.specialType());
        BigDecimal basePriceLoad = request.basePriceLoad() != null
                ? request.basePriceLoad()
                : current.map(Announcement::getBasePriceLoad).orElseThrow(() -> new BusinessRuleException(
                        "El tipo de cafe " + request.specialType() + " no tiene anuncio: digite el Pr Base Carg Perg Seco"));
        return publishIfChanged(fund, request.specialType(), current, basePriceLoad, request.specialSurcharge(),
                request.defectiveUnitPrice());
    }

    private Optional<Announcement> current(Fund fund, String specialType) {
        return announcementRepository.findFirstByFundIdAndSpecialTypeOrderByIdDesc(fund.getId(), specialType);
    }

    /**
     * 3-dic: un anuncio nuevo solo si algo cambio frente al vigente; asi Guardar sin cambios, un doble clic o un
     * envio repetido no publican de nuevo ni gastan consecutivos de anuncio.
     */
    private Optional<AnnouncementResponse> publishIfChanged(Fund fund, String specialType, Optional<Announcement> current,
            BigDecimal basePriceLoad, BigDecimal specialSurcharge, BigDecimal defectiveUnitPrice) {
        if (current.filter(a -> same(a.getBasePriceLoad(), basePriceLoad) && same(a.getSpecialSurcharge(), specialSurcharge)
                && same(a.getDefectiveUnitPrice(), defectiveUnitPrice)).isPresent()) {
            return Optional.empty();
        }
        Announcement master = master(fund, specialType, basePriceLoad, specialSurcharge, defectiveUnitPrice);
        master.setQualityIncrement(current.map(Announcement::getQualityIncrement).orElse(null));
        return Optional.of(publish(master, fund));
    }

    private static boolean same(BigDecimal current, BigDecimal requested) {
        return current == null ? requested == null : requested != null && current.compareTo(requested) == 0;
    }

    /** El fondo bloqueado hasta el fin de la transaccion: dos publicaciones del mismo fondo no se cruzan. */
    private Fund lockedFund(Long fundId) {
        return fundRepository.findForUpdate(fundId).orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado"));
    }

    private Fund fund(Long fundId) {
        return fundRepository.findById(fundId).orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado"));
    }

    /** Los tipos de cafe (Especial) del fondo en Productos, menos PASILLA (RF-09). */
    private List<String> specialTypes(Fund fund) {
        return productCodeRepository.findByFundIdOrderByCodeAsc(fund.getId()).stream()
                .map(ProductCode::getSpecialType)
                .filter(specialType -> !HUSK_SPECIAL_TYPE.equals(specialType))
                .distinct()
                .toList();
    }

    private Announcement master(Fund fund, String specialType, BigDecimal basePriceLoad,
            BigDecimal specialSurcharge, BigDecimal defectiveUnitPrice) {
        Announcement master = new Announcement();
        master.setAnnouncementDate(LocalDate.now(clock));
        master.setBasePriceLoad(basePriceLoad);
        master.setSpecialSurcharge(specialSurcharge);
        master.setDefectiveUnitPrice(defectiveUnitPrice);
        master.setFund(fund);
        master.setSpecialType(specialType);
        master.setActive(true);
        return master;
    }

    /**
     * "Actualizar Anuncio Pasilla": Form_ANUNCIOS PASILLA.bas solo tiene Pr_Base_CPS y Pr_AlmSana
     * ("Pr Punto") como campos reales - a diferencia de CORRF, nunca tuvo SobrePr_CPS ni un
     * Pr_AlmDefec funcional (el control con ese nombre en PASILLA.txt esta apuntando a
     * NumRegistro). defectiveUnitPrice queda en cero porque ninguna compra de pasilla lo lee
     * (ver HuskPurchaseServiceImpl/HuskPurchaseCalculator).
     */
    @Override
    @Transactional
    public List<AnnouncementResponse> createHusk(HuskAnnouncementRequest request) {
        Fund fund = lockedFund(fundRepository.findByCode(HUSK_FUND_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("Fondo RP no encontrado")).getId());
        // 3-dic: con el mismo precio y Pr Punto del vigente no se publica otro.
        if (current(fund, HUSK_SPECIAL_TYPE).filter(a -> same(a.getBasePriceLoad(), request.basePriceLoad())
                && same(a.getPointPrice(), request.pointPrice())).isPresent()) {
            return List.of();
        }

        Announcement master = new Announcement();
        master.setAnnouncementDate(LocalDate.now(clock));
        master.setBasePriceLoad(request.basePriceLoad());
        master.setPointPrice(request.pointPrice());
        master.setDefectiveUnitPrice(BigDecimal.ZERO);
        master.setFund(fund);
        master.setSpecialType(HUSK_SPECIAL_TYPE);
        master.setActive(true);
        return List.of(publish(master, fund));
    }

    private static Map<String, String> published(Announcement master, Fund fund) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("fund", fund.getCode());
        values.put("specialType", master.getSpecialType());
        values.put("announcementDate", Snapshots.text(master.getAnnouncementDate()));
        values.put("basePriceLoad", Snapshots.text(master.getBasePriceLoad()));
        values.put("defectiveUnitPrice", Snapshots.text(master.getDefectiveUnitPrice()));
        values.put("specialSurcharge", Snapshots.text(master.getSpecialSurcharge()));
        values.put("pointPrice", Snapshots.text(master.getPointPrice()));
        values.put("qualityIncrement", Snapshots.text(master.getQualityIncrement()));
        return values;
    }

    private AnnouncementResponse publish(Announcement master, Fund fund) {
        announcementRepository.save(master);
        // Historial: el anuncio es comun a todas las agencias, asi que no lleva agencia.
        history.record(Entity.ANUNCIO, master.getId(), Action.PUBLICAR, null, null, published(master, fund));

        Long callerAgencyId = currentAgencyProvider.currentAgencyId();
        AgencyAnnouncementNumber callerNumbering = null;
        ControlRecord callerControlRecord = null;

        // Fan-out: cada agencia con ControlRecord activo recibe su propia fila de numeracion para
        // este mismo anuncio maestro, con su propio consecutivo (igual que ya pasa con factura).
        for (ControlRecord controlRecord : controlRecordRepository.findByActiveTrue()) {
            Integer maxNumber = agencyAnnouncementNumberRepository.findMaxNumber(controlRecord.getAgency().getId());
            int nextNumber = maxNumber == null ? 1 : maxNumber + 1;

            AgencyAnnouncementNumber numbering = new AgencyAnnouncementNumber();
            numbering.setAgency(controlRecord.getAgency());
            numbering.setMasterAnnouncement(master);
            numbering.setAnnouncementNumber(nextNumber);
            numbering.setAssignedAt(master.getAnnouncementDate());
            agencyAnnouncementNumberRepository.save(numbering);

            if (controlRecord.getAgency().getId().equals(callerAgencyId)) {
                callerNumbering = numbering;
                callerControlRecord = controlRecord;
            }
        }

        if (callerNumbering == null) {
            // El admin publico igual (el fan-out de arriba ya corrio para las agencias que si tienen
            // ControlRecord) pero su propia agencia no tiene uno activo, asi que no hay numero propio
            // que mostrarle en la confirmacion todavia.
            return new AnnouncementResponse(
                    master.getId(), null, master.getAnnouncementDate(), master.getBasePriceLoad(),
                    master.getDefectiveUnitPrice(), null, null, null, null, fund.getId(), master.getSpecialType(),
                    master.getQualityIncrement());
        }
        return toResponse(callerNumbering, callerControlRecord);
    }

    @Override
    public AnnouncementResponse findForPurchase(
            Long agencyId, Long fundId, String specialType, Integer announcementNumber) {
        if (announcementNumber == null) {
            return findLatest(agencyId, fundId, specialType);
        }
        AgencyAnnouncementNumber numbering = agencyAnnouncementNumberRepository
                .findByAgencyIdAndAnnouncementNumber(agencyId, announcementNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ese anuncio para esta agencia"));
        Announcement master = numbering.getMasterAnnouncement();
        if (!master.getFund().getId().equals(fundId) || !master.getSpecialType().equals(specialType)) {
            throw new BusinessRuleException("El anuncio " + announcementNumber + " no es de ese fondo y especial");
        }
        return toResponse(numbering, controlRecordService.getActive(agencyId));
    }

    @Override
    public List<AnnouncementResponse> history() {
        Long agencyId = currentAgencyProvider.currentAgencyId();
        ControlRecord controlRecord = controlRecordService.getActive(agencyId);
        return agencyAnnouncementNumberRepository.findByAgencyIdOrderByAssignedAtDescIdDesc(agencyId).stream()
                .map(numbering -> toResponse(numbering, controlRecord))
                .toList();
    }

    /**
     * Costos = ControlRecord.costs vivo de la agencia (nunca congelado). Pr Sustentacion/Bonificacion
     * se derivan del precio crudo del maestro con el BaseCarga vivo de esa misma agencia (formulas
     * reales, Form_ANUNCIOS CORRF.bas: Pr_Sustentacion = Pr_Base_CPS / BaseCarga - Costos;
     * Bonificacion = SobrePr_CPS / BaseCarga) - antes se calculaban una sola vez al crear el anuncio
     * con el ControlRecord de quien lo publicaba; ahora se recalculan en cada consulta con el
     * ControlRecord de quien pregunta. Para PASILLA no hay formula que derivar (Form_ANUNCIOS
     * PASILLA.bas nunca tuvo Texto17_AfterUpdate): master.pointPrice ya trae el "Pr Punto" que
     * digito el admin, se usa tal cual.
     */
    private AnnouncementResponse toResponse(AgencyAnnouncementNumber numbering, ControlRecord controlRecord) {
        Announcement master = numbering.getMasterAnnouncement();
        BigDecimal baseLoad = BigDecimal.valueOf(controlRecord.getBaseLoad());
        BigDecimal healthyUnitPrice = master.getPointPrice() != null
                ? master.getPointPrice()
                : master.getBasePriceLoad().divide(baseLoad, 2, RoundingMode.HALF_UP).subtract(controlRecord.getCosts());
        BigDecimal bonus = master.getSpecialSurcharge() == null
                ? BigDecimal.ZERO
                : master.getSpecialSurcharge().divide(baseLoad, 2, RoundingMode.HALF_UP);
        String displayNumber = controlRecord.getPrefix() + "-" + numbering.getAnnouncementNumber();

        return new AnnouncementResponse(
                master.getId(),
                displayNumber,
                numbering.getAssignedAt(),
                master.getBasePriceLoad(),
                master.getDefectiveUnitPrice(),
                healthyUnitPrice,
                bonus,
                controlRecord.getCosts(),
                numbering.getAgency().getId(),
                master.getFund().getId(),
                master.getSpecialType(),
                master.getQualityIncrement());
    }
}
