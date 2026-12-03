package com.cafeoccidente.backend.purchases.simulation.service;

import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationResponse;

/** Simulador de compra: calcula como la vista previa y no guarda nada (ni factura, ni tercero, ni consecutivo). */
public interface PurchaseSimulationService {

    PurchaseSimulationResponse simulate(PurchaseSimulationRequest request);
}
