package com.cafeoccidente.backend.purchases.drycoffee.service;

import com.cafeoccidente.backend.purchases.shared.dto.PurchaseSeller;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseResponse;
import com.cafeoccidente.backend.purchases.shared.dto.NextInvoiceNumberResponse;
import com.cafeoccidente.backend.purchases.drycoffee.dto.QualityPercentagesResponse;
import com.cafeoccidente.backend.purchases.drycoffee.dto.SpecialInfoResponse;
import java.math.BigDecimal;

public interface DryCoffeePurchaseService {
    DryCoffeePurchaseResponse create(DryCoffeePurchaseRequest request);

    /** HU-05: corrige la compra de la agencia de trabajo sin anularla y con el mismo numero de factura. */
    DryCoffeePurchaseResponse correct(Long id, DryCoffeePurchaseRequest request);

    /** Vista previa de la correccion: el calculo con el anuncio original, sin guardar. */
    DryCoffeePurchaseCalculation previewCorrection(Long id, DryCoffeePurchaseRequest request);

    DryCoffeePurchaseResponse findById(Long id);


    /** Recalcula la cascada completa sin persistir (pasos Castigo/Descuento Fro/Otros Desctos). */
    DryCoffeePurchaseCalculation preview(DryCoffeePurchaseRequest request);

    /**
     * Simulador de compra (3-dic): el mismo calculo de la vista previa, con el anuncio vigente y el vendedor ya resuelto
     * (solo lectura). No guarda nada; solo compra normal.
     */
    DryCoffeePurchaseCalculation simulate(DryCoffeePurchaseRequest request, PurchaseSeller seller);

    /** Factura: siguiente consecutivo dentro del rango autorizado (paso "Fondo"). */
    NextInvoiceNumberResponse nextInvoiceNumber();

    /** Cod Prod + datos del anuncio vigente (paso "Especial"). */
    /**
     * {@code announcementNumber} y {@code futurePurchaseId} null = anuncio vigente; con numero, el anuncio con cupo
     * elegido (RF-21.2); con compra anunciada, sus precios (RF-21.5).
     */
    SpecialInfoResponse specialInfo(
            Long agencyId, Long fundId, String specialType, Integer announcementNumber, Long futurePurchaseId);

    /** Porcentajes independientes (pasos "Peso Tot Alm"/"Peso Tot Pasilla"/"Peso Alm Sana"). */
    /** Con fondo y especial, ademas aplica el umbral de especiales al Factor (Q15), igual que el guardado. */
    QualityPercentagesResponse qualityPercentages(
            BigDecimal totalStoredWeight, BigDecimal defectiveStoredWeight, Long fundId, String specialType);
}
