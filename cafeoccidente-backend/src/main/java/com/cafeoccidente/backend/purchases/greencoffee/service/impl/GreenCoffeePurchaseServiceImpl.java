package com.cafeoccidente.backend.purchases.greencoffee.service.impl;

import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.CurrentAgencyProvider;
import com.cafeoccidente.backend.common.security.SecurityUtils;
import com.cafeoccidente.backend.controlrecord.entity.ControlRecord;
import com.cafeoccidente.backend.controlrecord.service.ControlRecordService;
import com.cafeoccidente.backend.inventory.entity.InventoryMovement;
import com.cafeoccidente.backend.inventory.service.InventoryMovementService;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementResponse;
import com.cafeoccidente.backend.purchases.future.service.AnnouncementService;
import com.cafeoccidente.backend.purchases.greencoffee.dto.AnnouncementInfoResponse;
import com.cafeoccidente.backend.purchases.annulment.repository.AnnulmentModule;
import com.cafeoccidente.backend.purchases.correction.dto.PurchaseCorrection;
import com.cafeoccidente.backend.purchases.correction.service.PurchaseCorrectionService;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseCalculator;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseResponse;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeeSample;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeeSampleRule;
import com.cafeoccidente.backend.purchases.shared.dto.NextInvoiceNumberResponse;
import com.cafeoccidente.backend.purchases.greencoffee.entity.GreenCoffeePurchase;
import com.cafeoccidente.backend.purchases.greencoffee.mapper.GreenCoffeePurchaseMapper;
import com.cafeoccidente.backend.purchases.greencoffee.repository.GreenCoffeePurchaseRepository;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseCalculation;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseCalculator;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseService;
import java.math.BigDecimal;
import com.cafeoccidente.backend.purchases.shared.entity.Fund;
import com.cafeoccidente.backend.purchases.shared.entity.ProductCode;
import com.cafeoccidente.backend.purchases.shared.repository.FundRepository;
import com.cafeoccidente.backend.purchases.shared.service.GrowerService;
import com.cafeoccidente.backend.purchases.shared.service.ProductCodeResolver;
import com.cafeoccidente.backend.purchases.shared.service.PurchasePaymentService;
import com.cafeoccidente.backend.purchases.shared.dto.DailyGrowerTotals;
import com.cafeoccidente.backend.purchases.shared.dto.PurchaseContext;
import com.cafeoccidente.backend.purchases.shared.dto.PurchaseSeller;
import com.cafeoccidente.backend.purchases.shared.service.InvoiceConsecutiveService;
import com.cafeoccidente.backend.purchases.shared.service.PenaltyRule;
import com.cafeoccidente.backend.purchases.shared.service.PurchaseContextService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GreenCoffeePurchaseServiceImpl implements GreenCoffeePurchaseService {

    /** Especial fijo (Cuadro combinado61, RowSource="CV" en VERDES.txt - sin AfterUpdate). */
    private static final String SPECIAL_TYPE = "CV";
    /** Fondo fijo (DefaultValue="RP" en VERDES.txt - sin combo real). */
    private static final String FUND_CODE = "RP";

    private final GreenCoffeePurchaseRepository greenCoffeePurchaseRepository;
    private final FundRepository fundRepository;
    private final ProductCodeResolver productCodeResolver;
    private final AnnouncementService announcementService;
    private final ControlRecordService controlRecordService;
    private final GreenCoffeePurchaseCalculator calculator;
    /** Formulas de la muestra de cafe seco, que verde reusa para su muestra fija (HU-23 CA-2). */
    private final DryCoffeePurchaseCalculator sampleFormulas;
    private final GreenCoffeePurchaseMapper mapper;
    private final SecurityUtils securityUtils;
    private final CurrentAgencyProvider currentAgencyProvider;
    private final GrowerService growerService;
    private final PurchaseContextService purchaseContextService;
    private final InvoiceConsecutiveService invoiceConsecutiveService;
    private final InventoryMovementService inventoryMovementService;
    private final PurchasePaymentService purchasePaymentService;
    private final PurchaseCorrectionService purchaseCorrectionService;
    private final Clock clock;

    public GreenCoffeePurchaseServiceImpl(
            GreenCoffeePurchaseRepository greenCoffeePurchaseRepository,
            FundRepository fundRepository,
            ProductCodeResolver productCodeResolver,
            AnnouncementService announcementService,
            ControlRecordService controlRecordService,
            GreenCoffeePurchaseCalculator calculator,
            DryCoffeePurchaseCalculator sampleFormulas,
            GreenCoffeePurchaseMapper mapper,
            SecurityUtils securityUtils, CurrentAgencyProvider currentAgencyProvider,
            GrowerService growerService,
            PurchaseContextService purchaseContextService,
            InvoiceConsecutiveService invoiceConsecutiveService,
            InventoryMovementService inventoryMovementService,
            PurchasePaymentService purchasePaymentService,
            PurchaseCorrectionService purchaseCorrectionService,
            Clock clock) {
        this.clock = clock;
        this.purchaseCorrectionService = purchaseCorrectionService;
        this.greenCoffeePurchaseRepository = greenCoffeePurchaseRepository;
        this.fundRepository = fundRepository;
        this.productCodeResolver = productCodeResolver;
        this.announcementService = announcementService;
        this.controlRecordService = controlRecordService;
        this.calculator = calculator;
        this.sampleFormulas = sampleFormulas;
        this.mapper = mapper;
        this.securityUtils = securityUtils;
        this.currentAgencyProvider = currentAgencyProvider;
        this.growerService = growerService;
        this.purchaseContextService = purchaseContextService;
        this.invoiceConsecutiveService = invoiceConsecutiveService;
        this.inventoryMovementService = inventoryMovementService;
        this.purchasePaymentService = purchasePaymentService;
    }

    @Override
    @Transactional
    public GreenCoffeePurchaseResponse create(GreenCoffeePurchaseRequest request) {
        // Agencia del token, fondo, producto, anuncio, Registro de Control y vendedor (Q8).
        PurchaseContext context = purchaseContextService.forSave(
                request.fundId(), SPECIAL_TYPE, started(request.fundId(), request.startedAnnouncementNumber()),
                request.idNumber(), request.address(), request.cellphone());
        // HU-23 CA-2 / Q23: sin los 3 pesos de verde del Registro de Control no se registra (ni se toma factura).
        GreenCoffeeSampleRule.require(context.controlRecord(), sampleFormulas);
        GreenCoffeePurchaseCalculation calculation = runCalculation(request, context);

        Long currentUserId = securityUtils.getCurrentUserId();

        GreenCoffeePurchase purchase = new GreenCoffeePurchase();
        purchase.setPurchaseDate(LocalDate.now(clock));
        // HU-15: el numero lo toma el servidor dentro de esta transaccion (Q7: compartido seco/verde/pasilla).
        purchase.setInvoiceNumber(invoiceConsecutiveService.take(context.agency().getId(), context.controlRecord()));
        fill(purchase, request, context, calculation);
        purchase.setCreatedByUserId(currentUserId);
        purchase.setCreatedAt(Instant.now());

        GreenCoffeePurchase savedPurchase = greenCoffeePurchaseRepository.save(purchase);
        purchasePaymentService.record(
                "GREEN", savedPurchase.getId(), savedPurchase.getInvoiceNumber(), request.payment(), context);

        recordInventory(savedPurchase, context);

        return mapper.toResponse(savedPurchase, context.controlRecord());
    }

    /**
     * HU-05 (11-nov): corrige pesos, castigo, descuentos, direccion, celular y pago con los precios del anuncio
     * original. Fondo, cedula, fecha, anuncio y numero de factura no cambian.
     */
    @Override
    @Transactional
    public GreenCoffeePurchaseResponse correct(Long id, GreenCoffeePurchaseRequest request) {
        PurchaseCorrection correction =
                purchaseCorrectionService.start(AnnulmentModule.GREEN, id, request.address(), request.cellphone());
        GreenCoffeePurchase purchase = greenCoffeePurchaseRepository.findById(id).orElseThrow();
        GreenCoffeePurchaseRequest fixed = fixedRequest(purchase, request);
        GreenCoffeePurchaseCalculation calculation = runCalculation(fixed, correction.context());
        purchaseCorrectionService.settle(correction, calculation.netKg(), request.payment());
        fill(purchase, fixed, correction.context(), calculation);
        GreenCoffeePurchase saved = greenCoffeePurchaseRepository.saveAndFlush(purchase);
        recordInventory(saved, correction.context());
        purchaseCorrectionService.close(correction);
        return mapper.toResponse(saved, correction.context().controlRecord());
    }

    /** Neto, retencion y demas de la correccion, sin guardar: con el anuncio original y la compra bloqueada. */
    @Override
    @Transactional
    public GreenCoffeePurchaseCalculation previewCorrection(Long id, GreenCoffeePurchaseRequest request) {
        PurchaseCorrection correction =
                purchaseCorrectionService.start(AnnulmentModule.GREEN, id, request.address(), request.cellphone());
        GreenCoffeePurchase purchase = greenCoffeePurchaseRepository.findById(id).orElseThrow();
        return runCalculation(fixedRequest(purchase, request), correction.context());
    }

    /** Lo digitado, con lo que la correccion deja fijo (fondo, cedula y, segun el modulo, especial o Vr Kilo Comp). */
    private static GreenCoffeePurchaseRequest fixedRequest(GreenCoffeePurchase purchase, GreenCoffeePurchaseRequest request) {
        return new GreenCoffeePurchaseRequest(purchase.getFund().getId(), purchase.getIdNumber(),
                request.address(), request.cellphone(), request.bagsCount(), request.grossKg(), request.tareKg(),
                request.penalty(), purchase.getCompKgPrice(), request.shrinkageDiscount(), request.otherDiscounts(),
                request.payment());
    }

    /** Lo que sale del contexto y del calculo, igual al crear y al corregir; el pago se valida contra el neto. */
    private void fill(GreenCoffeePurchase purchase, GreenCoffeePurchaseRequest request, PurchaseContext context,
            GreenCoffeePurchaseCalculation calculation) {
        AnnouncementResponse announcement = context.announcement();
        PurchaseSeller seller = context.seller();
        // HU-23 CA-2 / Q23: sin los 3 pesos de verde del Registro de Control no se registra.
        GreenCoffeeSample sample = GreenCoffeeSampleRule.require(context.controlRecord(), sampleFormulas);
        purchase.setAgency(context.agency());
        purchase.setFund(context.fund());
        purchase.setSpecialType(SPECIAL_TYPE);
        purchase.setProductCode(context.productCode());
        purchase.setAnnouncementNumber(announcement.announcementNumber());
        purchase.setAnnouncementDate(announcement.announcementDate());
        purchase.setBasePriceLoad(calculation.basePriceLoad());
        purchase.setIdNumber(request.idNumber());
        purchase.setFirstName(seller.firstName());
        purchase.setLastName(seller.lastName());
        purchase.setGrowerType(seller.growerType());
        purchase.setAddress(seller.address());
        purchase.setCellphone(seller.cellphone());
        purchase.setBagsCount(request.bagsCount());
        purchase.setGrossKg(request.grossKg());
        purchase.setTareKg(request.tareKg());
        purchase.setGreenKg(calculation.greenKg());
        purchase.setTotalStoredWeight(sample.totalStoredWeight());
        purchase.setWastePercentage(sample.wastePercentage());
        purchase.setHuskWeight(sample.huskWeight());
        purchase.setHuskPercentage(sample.huskPercentage());
        purchase.setHealthyStoredWeight(sample.healthyStoredWeight());
        purchase.setFactor(sample.factor());
        purchase.setNetKg(calculation.netKg());
        // Como Access (macro "Asignar numero anuncio verdes"), no como RN-19.4/19.5 (Q36): del anuncio CV.
        purchase.setHealthyUnitPrice(announcement.healthyUnitPrice());
        purchase.setDefectiveUnitPrice(announcement.defectiveUnitPrice());
        purchase.setBonus(announcement.bonus());
        purchase.setCosts(announcement.costs());
        purchase.setPenalty(PenaltyRule.normalize(request.penalty()));
        purchase.setCompKgPrice(request.compKgPrice());
        purchase.setUnitPrice(calculation.unitPrice());
        purchase.setGrossValue(calculation.grossValue());
        purchase.setInventoryValue(calculation.inventoryValue());
        purchase.setAssociateContribution(calculation.associateContribution());
        purchase.setCooperativeDiscount(calculation.cooperativeDiscount());
        purchase.setWithholdingExempt(seller.association());
        purchase.setWithholding(calculation.withholding());
        purchase.setShrinkageDiscount(request.shrinkageDiscount());
        purchase.setOtherDiscounts(request.otherDiscounts());
        purchase.setNetToPay(calculation.netToPay());
        PurchasePaymentService.ResolvedPayment payment =
                purchasePaymentService.validate(request.payment(), calculation.netToPay());
        purchase.setPaymentMethod(payment.paymentMethod());
        purchase.setCheckNumber(payment.checkNumber());
    }

    private void recordInventory(GreenCoffeePurchase purchase, PurchaseContext context) {
        inventoryMovementService.recordFromPurchase(
                InventoryMovement.PurchaseModule.GREEN_COFFEE, purchase.getId(),
                context.agency().getId(), context.productCode().getId(), purchase.getSpecialType(),
                purchase.getInvoiceNumber(),
                purchase.getPurchaseDate(), purchase.getBagsCount(), purchase.getGrossKg(), purchase.getNetKg(),
                null, purchase.getInventoryValue());
    }

    @Override
    public GreenCoffeePurchaseResponse findById(Long id) {
        // Solo de la agencia de trabajo (RF-05.1): la de otra agencia es "no encontrada", como Consultar Compras.
        return greenCoffeePurchaseRepository.findById(id)
                .filter(p -> p.getAgency().getId().equals(currentAgencyProvider.currentAgencyId()))
                .map(p -> mapper.toResponse(p, controlRecordService.getActive(p.getAgency().getId())))
                .orElseThrow(() -> new ResourceNotFoundException("Compra de cafe verde no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public GreenCoffeePurchaseCalculation simulate(GreenCoffeePurchaseRequest request, PurchaseSeller seller) {
        PurchaseContext context = purchaseContextService.forSimulation(request.fundId(), SPECIAL_TYPE, seller);
        GreenCoffeeSampleRule.require(context.controlRecord(), sampleFormulas);
        return runCalculation(request, context);
    }

    @Override
    public GreenCoffeePurchaseCalculation preview(GreenCoffeePurchaseRequest request) {
        PurchaseContext context = purchaseContextService.forPreview(
                request.fundId(), SPECIAL_TYPE, started(request.fundId(), request.startedAnnouncementNumber()),
                request.idNumber(), request.address(), request.cellphone());
        GreenCoffeeSampleRule.require(context.controlRecord(), sampleFormulas);
        return runCalculation(request, context);
    }

    private GreenCoffeePurchaseCalculation runCalculation(GreenCoffeePurchaseRequest request, PurchaseContext context) {
        // Q10: lo que el fiel ya vendio hoy en seco + verde + pasilla, en todas las agencias.
        DailyGrowerTotals dailyTotals = context.dailyTotals();

        GreenCoffeePurchaseCalculation calculation = calculator.calculate(
                request,
                context.controlRecord(),
                context.announcement(),
                context.seller(),
                dailyTotals.grossValue(),
                dailyTotals.withholding());
        // Item C (cupo) - ver GrowerService.checkQuota. SPECIAL_TYPE fijo ("CV") nunca matchea
        // SPECIAL_TO_PROGRAMA hoy, pero queda enganchado para cuando se migren mas programas.
        growerService.checkQuota(request.idNumber(), SPECIAL_TYPE, calculation.netKg());
        return calculation;
    }

    @Override
    public NextInvoiceNumberResponse nextInvoiceNumber() {
        Long agencyId = currentAgencyProvider.currentAgencyId();
        return invoiceConsecutiveService.next(agencyId, controlRecordService.getActive(agencyId));
    }

    @Override
    public AnnouncementInfoResponse announcementInfo() {
        Long agencyId = currentAgencyProvider.currentAgencyId();
        Fund fund = fundRepository.findByCode(FUND_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("Fondo RP no encontrado"));
        ProductCode productCode = productCodeResolver.resolve(SPECIAL_TYPE, fund.getId());
        AnnouncementResponse announcement = announcementService.findLatest(agencyId, fund.getId(), SPECIAL_TYPE);
        ControlRecord controlRecord = controlRecordService.getActive(agencyId);
        // HU-23 CA-2: no falla sin los pesos de verde, para que la pantalla avise apenas abre.
        GreenCoffeeSample sample = GreenCoffeeSampleRule.sampleOrNull(controlRecord, sampleFormulas);
        // Precio Base Carga PC = Pr_Base_CPS crudo del anuncio maestro - (Costos * BaseCarga)
        // (Form_VERDES.bas: Pr_Base_PC = Texto91 - (Costos * Texto176)). Desde el anuncio compartido
        // entre agencias (ver docs/diseno-anuncios-compartidos.md), "Costos" ya NO viene congelado:
        // announcement.costs() lo calcula AnnouncementServiceImpl.findLatest() con el ControlRecord
        // VIVO de esta agencia (decision de negocio para el sistema nuevo, distinta del VBA legado).
        BigDecimal basePriceLoad = announcement.basePriceLoad()
                .subtract(announcement.costs().multiply(BigDecimal.valueOf(controlRecord.getBaseLoad())))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        return new AnnouncementInfoResponse(
                fund.getId(),
                productCode.getCode(),
                announcement.announcementNumber(),
                announcement.announcementDate(),
                basePriceLoad,
                announcement.defectiveUnitPrice(),
                announcement.healthyUnitPrice(),
                announcement.bonus(),
                announcement.costs(),
                sample,
                sample != null);
    }

    /** Hallazgo #6: el anuncio con que empezo la compra, si sigue vigente o es de hoy; null = el vigente. */
    private AnnouncementResponse started(Long fundId, Integer startedNumber) {
        return announcementService.findStarted(currentAgencyProvider.currentAgencyId(), fundId, SPECIAL_TYPE, startedNumber);
    }
}
