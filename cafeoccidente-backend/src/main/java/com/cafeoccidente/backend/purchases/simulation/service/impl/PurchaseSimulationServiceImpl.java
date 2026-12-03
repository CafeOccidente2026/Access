package com.cafeoccidente.backend.purchases.simulation.service.impl;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.husk.dto.HuskPurchaseRequest;
import com.cafeoccidente.backend.purchases.husk.service.HuskPurchaseService;
import com.cafeoccidente.backend.purchases.shared.dto.PurchaseSeller;
import com.cafeoccidente.backend.purchases.shared.service.PurchaseSellerService;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest.SellerKind;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationResponse;
import com.cafeoccidente.backend.purchases.simulation.service.PurchaseSimulationService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * readOnly: la conexion queda de solo lectura en PostgreSQL; si algo del calculo intentara escribir, falla en vez de
 * guardar. Solo compra normal (sin cupo de anuncio ni compra anunciada): el area puede pedir lo demas despues.
 */
@Service
public class PurchaseSimulationServiceImpl implements PurchaseSimulationService {

    static final String SELLER_KIND_REQUIRED = "Sin cédula, elija el Tipo de vendedor";
    static final String NORMAL_ONLY = "El simulador solo calcula la compra normal (sin cupo de anuncio ni compra anunciada)";
    static final String FORM_REQUIRED = "Llene el formulario del tipo de compra elegido";
    /** Lo del vendedor no se exige para simular. */
    private static final Set<String> NOT_REQUIRED = Set.of("idNumber", "address", "cellphone", "payment");

    private final DryCoffeePurchaseService dryCoffee;
    private final HuskPurchaseService husk;
    private final GreenCoffeePurchaseService greenCoffee;
    private final PurchaseSellerService sellers;
    private final Validator validator;

    public PurchaseSimulationServiceImpl(DryCoffeePurchaseService dryCoffee, HuskPurchaseService husk,
            GreenCoffeePurchaseService greenCoffee, PurchaseSellerService sellers, Validator validator) {
        this.dryCoffee = dryCoffee;
        this.husk = husk;
        this.greenCoffee = greenCoffee;
        this.sellers = sellers;
        this.validator = validator;
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseSimulationResponse simulate(PurchaseSimulationRequest request) {
        PurchaseSeller seller = seller(request);
        String name = (seller.firstName() + " " + seller.lastName()).trim();
        return switch (request.kind()) {
            case DRY -> {
                DryCoffeePurchaseRequest form = valid(request.dryCoffee());
                if (form.quotaAnnouncementNumber() != null || form.futurePurchaseId() != null || form.deliveryKg() != null) {
                    throw new BusinessRuleException(NORMAL_ONLY);
                }
                yield new PurchaseSimulationResponse(request.kind(), name, dryCoffee.simulate(form, seller), null, null);
            }
            case HUSK -> new PurchaseSimulationResponse(request.kind(), name, null,
                    husk.simulate(valid(request.husk()), seller), null);
            case GREEN -> new PurchaseSimulationResponse(request.kind(), name, null, null,
                    greenCoffee.simulate(valid(request.greenCoffee()), seller));
        };
    }

    /** Con cedula, el tercero (solo lectura); sin cedula, el tipo elegido y ningun acumulado del dia. */
    private PurchaseSeller seller(PurchaseSimulationRequest request) {
        if (request.idNumber() != null && !request.idNumber().isBlank()) {
            return sellers.forSimulation(request.idNumber().trim());
        }
        SellerKind kind = request.sellerKind();
        if (kind == null) {
            throw new BusinessRuleException(SELLER_KIND_REQUIRED);
        }
        return switch (kind) {
            case ASOCIADO -> new PurchaseSeller("", "", "", "S", "", "", false);
            case NO_ASOCIADO -> new PurchaseSeller("", "", "", "C", "", "", false);
            case ASOCIACION -> new PurchaseSeller("", "", "", "C", "", "", true);
        };
    }

    /** Las mismas validaciones del formulario de compra, salvo las del vendedor y el pago. */
    private <T> T valid(T form) {
        if (form == null) {
            throw new BusinessRuleException(FORM_REQUIRED);
        }
        Set<ConstraintViolation<T>> violations = validator.validate(form);
        String errors = violations.stream()
                .filter(v -> !NOT_REQUIRED.contains(v.getPropertyPath().toString().split("\\.")[0]))
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        if (!errors.isEmpty()) {
            throw new BusinessRuleException("Datos de la simulación: " + errors);
        }
        return form;
    }
}
