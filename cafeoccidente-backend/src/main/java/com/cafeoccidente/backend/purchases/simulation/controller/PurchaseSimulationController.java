package com.cafeoccidente.backend.purchases.simulation.controller;

import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationResponse;
import com.cafeoccidente.backend.purchases.simulation.service.PurchaseSimulationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Simulador de compra (pedido del area, 3-dic): el fiel y el Administrador. No guarda nada. */
@RestController
@RequestMapping("/api/purchases/simulation")
@PreAuthorize(Roles.ADMIN_USER)
public class PurchaseSimulationController {

    private final PurchaseSimulationService simulationService;

    public PurchaseSimulationController(PurchaseSimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping
    public PurchaseSimulationResponse simulate(@Valid @RequestBody PurchaseSimulationRequest request) {
        return simulationService.simulate(request);
    }
}
