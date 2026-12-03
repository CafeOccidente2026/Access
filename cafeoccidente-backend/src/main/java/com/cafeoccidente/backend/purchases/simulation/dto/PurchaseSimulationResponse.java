package com.cafeoccidente.backend.purchases.simulation.dto;

import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseCalculation;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseCalculation;
import com.cafeoccidente.backend.purchases.husk.service.HuskPurchaseCalculation;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest.PurchaseKind;

/** El mismo resultado de la vista previa del tipo simulado; los otros dos van en null. Nada de esto se guarda. */
public record PurchaseSimulationResponse(
        PurchaseKind kind,
        String sellerName,
        DryCoffeePurchaseCalculation dryCoffee,
        HuskPurchaseCalculation husk,
        GreenCoffeePurchaseCalculation greenCoffee) {
}
