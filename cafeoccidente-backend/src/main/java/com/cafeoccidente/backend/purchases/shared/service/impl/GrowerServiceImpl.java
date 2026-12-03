package com.cafeoccidente.backend.purchases.shared.service.impl;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.CurrentAgencyProvider;
import com.cafeoccidente.backend.purchases.shared.dto.ConductorResponse;
import com.cafeoccidente.backend.purchases.shared.dto.ConductorUpdateRequest;
import com.cafeoccidente.backend.purchases.shared.dto.GrowerCreateRequest;
import com.cafeoccidente.backend.purchases.shared.dto.GrowerProgramResponse;
import com.cafeoccidente.backend.purchases.shared.dto.GrowerResponse;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import com.cafeoccidente.backend.purchases.shared.entity.Grower;
import com.cafeoccidente.backend.purchases.shared.entity.LegacyNessProgram;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.purchases.shared.repository.GrowerRepository;
import com.cafeoccidente.backend.purchases.shared.repository.LegacyNessProgramRepository;
import com.cafeoccidente.backend.purchases.shared.service.GrowerService;
import com.cafeoccidente.backend.purchases.shared.service.NessPrograms;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GrowerServiceImpl implements GrowerService {

    /**
     * Especial (formulario Compras) -> Programa (staging_legacy_ness). Evidencia: Form_COMPRAS.bas,
     * Cuadro_combinado61_AfterUpdate - estos Especiales (NESPRESSO y NESPRESSO LATE HARVEST con y
     * sin taza, REGIONAL NARIÑO 4C) llaman una macro "Abrir NESS/NESSLH/RN4C pcompras" que cruza
     * contra la tabla de programa; el resto de Especiales no tiene tabla de programa migrada.
     *
     * Form_COMPRAS.bas tiene DOS bloqueos distintos sobre estos mismos Especiales, evidencia
     * separada en el VBA:
     * <ul>
     *   <li><b>Cupo excedido</b> ({@code Kilos_Netos > Texto118}, lineas 412/465/518/571/624):
     *       implementado en {@link #checkQuota} desde 2026-09-23 (Item C).</li>
     *   <li><b>No pertenece (EnProg = 0)</b>, lineas 761-779: activado para Cafe Seco en la fase 6c
     *       (Q8) en {@link #requireProgramToInvoice}, solo para los Especiales de este mapa.
     *       RAINFOREST/EXPON tambien lo tenian en Access, pero sus tablas de programa no estan
     *       migradas: no se bloquean.</li>
     * </ul>
     */
    private static final Map<String, String> SPECIAL_TO_PROGRAMA = Map.of(
            "NESPRESSO - FTUSA", NessPrograms.NESPRESSO,
            // Q8 (area de compras, 2026-10-27): las variantes CON TAZA exigen el mismo programa, como
            // en Access (W_AlmSana_AfterUpdate las bloquea con EnProg = 0).
            "NESPRESSO CON TAZA - FTUSA", NessPrograms.NESPRESSO,
            "NESPRESSO LATE HARVEST - FTUSA", NessPrograms.LATE_HARVEST,
            "NESPRESSO LATE HARVEST CON TAZA - FTUSA", NessPrograms.LATE_HARVEST,
            "REGIONAL NARIÑO 4C", NessPrograms.REGIONAL_NARINO_4C);

    private final GrowerRepository growerRepository;
    private final LegacyNessProgramRepository legacyNessProgramRepository;
    private final AgencyRepository agencyRepository;
    private final CurrentAgencyProvider currentAgencyProvider;
    private final Clock clock;

    public GrowerServiceImpl(
            GrowerRepository growerRepository,
            LegacyNessProgramRepository legacyNessProgramRepository,
            AgencyRepository agencyRepository,
            CurrentAgencyProvider currentAgencyProvider,
            Clock clock) {
        this.clock = clock;
        this.growerRepository = growerRepository;
        this.legacyNessProgramRepository = legacyNessProgramRepository;
        this.agencyRepository = agencyRepository;
        this.currentAgencyProvider = currentAgencyProvider;
    }

    @Override
    public GrowerResponse findByIdNumber(String idNumber) {
        Grower grower = growerRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un caficultor con esa cedula"));
        return new GrowerResponse(
                grower.getId(),
                grower.getIdNumber(),
                grower.getFirstName(),
                grower.getSecondName(),
                grower.getLastName(),
                grower.getSecondLastName(),
                grower.getAddress(),
                grower.getPhone(),
                grower.getGrowerType(),
                grower.isActive(),
                grower.isDeceased(),
                grower.isWithdrawn(),
                grower.getTransportCompany(),
                grower.getVehiclePlate());
    }

    @Override
    public boolean isAssociation(String idNumber) {
        return idNumber != null && growerRepository.findByIdNumber(idNumber.trim())
                .map(g -> Boolean.TRUE.equals(g.getIsAssociation()))
                .orElse(false);
    }

    @Override
    public GrowerResponse createConductor(GrowerCreateRequest request) {
        if (growerRepository.findByIdNumber(request.idNumber()).isPresent()) {
            throw new BusinessRuleException("Ya existe un caficultor/conductor con esa cedula");
        }
        Agency agency = agencyRepository.findById(currentAgencyProvider.currentAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agencia no encontrada"));

        Grower grower = new Grower();
        grower.setIdNumber(request.idNumber());
        grower.setFirstName(request.firstName());
        grower.setSecondName(request.secondName());
        grower.setLastName(request.lastName());
        grower.setSecondLastName(request.secondLastName());
        grower.setAgency(agency);
        grower.setAddress(request.address() == null ? "" : request.address().trim());
        grower.setPhone("");
        grower.setGrowerType("C");
        // FechaAfiliacion: DefaultValue "Date()" en Form_Conductores.txt.
        grower.setAffiliationDate(LocalDate.now(clock));
        grower.setTransportCompany(request.transportCompany());
        grower.setVehiclePlate(request.vehiclePlate());
        Grower saved = growerRepository.save(grower);

        return new GrowerResponse(
                saved.getId(),
                saved.getIdNumber(),
                saved.getFirstName(),
                saved.getSecondName(),
                saved.getLastName(),
                saved.getSecondLastName(),
                saved.getAddress(),
                saved.getPhone(),
                saved.getGrowerType(),
                saved.isActive(),
                saved.isDeceased(),
                saved.isWithdrawn(),
                saved.getTransportCompany(),
                saved.getVehiclePlate());
    }

    /** Minimo de digitos antes de buscar y tope de resultados: la tabla tiene ~27.000 caficultores. */
    private static final int CONDUCTOR_SEARCH_MIN_DIGITS = 3;
    private static final int CONDUCTOR_SEARCH_LIMIT = 10;

    @Override
    public List<ConductorResponse> searchConductors(String idNumberPrefix) {
        String prefix = idNumberPrefix == null ? "" : idNumberPrefix.trim();
        // S7: solo digitos; % o _ en el LIKE se saltarian el minimo y listarian a todos.
        if (prefix.length() < CONDUCTOR_SEARCH_MIN_DIGITS || !prefix.chars().allMatch(Character::isDigit)) {
            return List.of();
        }
        return growerRepository.findConductorsByIdNumberPrefix(prefix, PageRequest.of(0, CONDUCTOR_SEARCH_LIMIT))
                .stream()
                .map(GrowerServiceImpl::toConductorResponse)
                .toList();
    }

    @Override
    public ConductorResponse findConductor(String idNumber) {
        return toConductorResponse(requireGrower(idNumber));
    }

    @Override
    public ConductorResponse updateConductor(String idNumber, ConductorUpdateRequest request) {
        Grower grower = requireGrower(idNumber);
        grower.setTransportCompany(blankToNull(request.transportCompany()));
        grower.setVehiclePlate(blankToNull(request.vehiclePlate()));
        grower.setUpdatedAt(Instant.now());
        return toConductorResponse(growerRepository.save(grower));
    }

    private Grower requireGrower(String idNumber) {
        return growerRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un conductor con esa cedula"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static ConductorResponse toConductorResponse(Grower grower) {
        return new ConductorResponse(
                grower.getIdNumber(),
                grower.getFirstName(),
                grower.getLastName(),
                grower.getAgency() == null ? null : grower.getAgency().getName(),
                grower.getAddress(),
                grower.getAffiliationDate(),
                grower.getUpdatedAt(),
                grower.getTransportCompany(),
                grower.getVehiclePlate());
    }

    @Override
    public Optional<GrowerProgramResponse> findProgram(String idNumber, String specialType) {
        LegacyNessProgram match = findMatch(idNumber, specialType);
        if (match == null) {
            return Optional.empty();
        }
        return Optional.of(new GrowerProgramResponse(match.getPrograma(), withoutCsvDecimal(match.getCupo()),
                withoutCsvDecimal(match.getCedula()), match.getNombres()));
    }

    @Override
    public void checkQuota(String idNumber, String specialType, BigDecimal netKg) {
        LegacyNessProgram match = findMatch(idNumber, specialType);
        if (match == null) {
            // Sin dato migrado para este caficultor/Especial: no hay evidencia de que exista un
            // cupo, asi que no se bloquea (mismo criterio de cobertura parcial que findProgram).
            return;
        }
        BigDecimal quota = new BigDecimal(match.getCupo());
        if (netKg.compareTo(quota) > 0) {
            throw new BusinessRuleException(
                    "CAFICULTOR EXCEDE CUPO ASIGNADO, NO LE PUEDE FACTURAR (cupo: " + withoutCsvDecimal(match.getCupo())
                            + " kg, esta compra: " + netKg + " kg)");
        }
    }

    @Override
    public void requireProgramMembership(String idNumber, String specialType) {
        if (isOutsideProgram(idNumber, specialType)) {
            throw new BusinessRuleException(
                    "CAFICULTOR NO PERTENECE A NINGUN PROGRAMA, NO PUEDE ANUNCIAR ESTE TIPO DE CAFE");
        }
    }

    @Override
    public void requireProgramToInvoice(String idNumber, String specialType) {
        if (isOutsideProgram(idNumber, specialType)) {
            throw new BusinessRuleException(
                    "CAFICULTOR NO PERTENECE A NINGUN PROGRAMA, NO LE PUEDE FACTURAR ESTE TIPO DE CAFE.");
        }
    }

    /** Solo para los Especiales de programa (SPECIAL_TO_PROGRAMA); los demas nunca se bloquean. */
    private boolean isOutsideProgram(String idNumber, String specialType) {
        return SPECIAL_TO_PROGRAMA.containsKey(specialType) && findMatch(idNumber, specialType) == null;
    }

    /** Mismo cruce cedula+Especial->Programa que usan findProgram/checkQuota (Form_COMPRAS.bas
     *  Cuadro_combinado61_AfterUpdate). Null si no hay match o es ambiguo sin Especial elegido. */
    private LegacyNessProgram findMatch(String idNumber, String specialType) {
        // Simulador sin cedula (3-dic): no hay a quien buscarle programa ni cupo.
        if (idNumber == null || idNumber.isBlank()) {
            return null;
        }
        List<LegacyNessProgram> matches = legacyNessProgramRepository.findByNormalizedCedula(idNumber.trim());
        if (matches.isEmpty()) {
            return null;
        }
        String programa = specialType == null ? null : SPECIAL_TO_PROGRAMA.get(specialType);
        if (programa != null) {
            return matches.stream().filter(m -> programa.equals(m.getPrograma())).findFirst().orElse(null);
        } else if (matches.size() == 1) {
            // Especial aun no elegido: solo autocompleta/valida si no hay ambiguedad entre programas.
            return matches.get(0);
        }
        return null;
    }

    /** Quita el sufijo ".0" (artefacto del CSV origen) para mostrar el cupo y la cedula como enteros. */
    private static String withoutCsvDecimal(String value) {
        return value != null && value.endsWith(".0") ? value.substring(0, value.length() - 2) : value;
    }
}
