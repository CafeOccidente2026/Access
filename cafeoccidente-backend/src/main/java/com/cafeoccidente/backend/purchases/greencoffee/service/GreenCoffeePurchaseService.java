package com.cafeoccidente.backend.purchases.greencoffee.service;

import com.cafeoccidente.backend.purchases.shared.dto.PurchaseSeller;
import com.cafeoccidente.backend.purchases.greencoffee.dto.AnnouncementInfoResponse;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseResponse;
import com.cafeoccidente.backend.purchases.shared.dto.NextInvoiceNumberResponse;

public interface GreenCoffeePurchaseService {
    GreenCoffeePurchaseResponse create(GreenCoffeePurchaseRequest request);

    /** HU-05: corrige la compra de la agencia de trabajo sin anularla y con el mismo numero de factura. */
    GreenCoffeePurchaseResponse correct(Long id, GreenCoffeePurchaseRequest request);

    /** Vista previa de la correccion: el calculo con el anuncio original, sin guardar. */
    GreenCoffeePurchaseCalculation previewCorrection(Long id, GreenCoffeePurchaseRequest request);

    GreenCoffeePurchaseResponse findById(Long id);

    /** Recalcula la cascada completa sin persistir. */
    GreenCoffeePurchaseCalculation preview(GreenCoffeePurchaseRequest request);

    /**
     * Simulador de compra (3-dic): el mismo calculo de la vista previa, con el anuncio vigente y el vendedor ya resuelto
     * (solo lectura). No guarda nada; solo compra normal.
     */
    GreenCoffeePurchaseCalculation simulate(GreenCoffeePurchaseRequest request, PurchaseSeller seller);

    /** Factura: siguiente consecutivo propio de VERDES. */
    NextInvoiceNumberResponse nextInvoiceNumber();

    /** Cod Prod + anuncio vigente para la agencia del usuario (Fondo "RP" / Especial "CV" fijos). */
    AnnouncementInfoResponse announcementInfo();
}
