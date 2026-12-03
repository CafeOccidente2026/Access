package com.cafeoccidente.backend.purchases.simulation.dto;

import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.husk.dto.HuskPurchaseRequest;
import jakarta.validation.constraints.NotNull;

/**
 * Simulador de compra (pedido del area, 3-dic). {@code kind} dice cual de los tres formularios va lleno. La cedula es
 * opcional: con cedula se lee el tercero (solo lectura); sin cedula se elige {@code sellerKind}. Los formularios se
 * validan en el servicio sin exigir la cedula ni los datos del vendedor.
 */
public record PurchaseSimulationRequest(
        @NotNull PurchaseKind kind,
        String idNumber,
        SellerKind sellerKind,
        DryCoffeePurchaseRequest dryCoffee,
        HuskPurchaseRequest husk,
        GreenCoffeePurchaseRequest greenCoffee) {

    public enum PurchaseKind { DRY, HUSK, GREEN }

    /** Tipo de vendedor cuando no se escribe cedula: lo que en TERCEROS deciden el tipo (S/C) y la asociacion. */
    public enum SellerKind { ASOCIADO, NO_ASOCIADO, ASOCIACION }
}
