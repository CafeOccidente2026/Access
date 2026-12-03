import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../../core/config/api.config';
import { PurchaseSimulationRequest, PurchaseSimulationResponse } from './purchase-simulator.model';

/** Unica responsabilidad: llamadas HTTP del simulador de compra. Solo calcula: no hay ruta para guardar. */
@Injectable({ providedIn: 'root' })
export class PurchaseSimulatorService {
  private readonly http = inject(HttpClient);

  simulate(request: PurchaseSimulationRequest): Observable<PurchaseSimulationResponse> {
    return this.http.post<PurchaseSimulationResponse>(`${API_BASE_URL}/purchases/simulation`, request);
  }
}
