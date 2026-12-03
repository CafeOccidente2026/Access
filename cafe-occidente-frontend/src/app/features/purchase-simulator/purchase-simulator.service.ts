import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../../core/config/api.config';
import { Fund } from '../../core/models/dry-coffee-purchase.model';
import { PurchaseSimulationRequest, PurchaseSimulationResponse } from './purchase-simulator.model';

/** Unica responsabilidad: llamadas HTTP del simulador de compra. Solo calcula: no hay ruta para guardar. */
@Injectable({ providedIn: 'root' })
export class PurchaseSimulatorService {
  private readonly http = inject(HttpClient);

  funds(): Observable<Fund[]> {
    return this.http.get<Fund[]>(`${API_BASE_URL}/funds`);
  }

  simulate(request: PurchaseSimulationRequest): Observable<PurchaseSimulationResponse> {
    return this.http.post<PurchaseSimulationResponse>(`${API_BASE_URL}/purchases/simulation`, request);
  }
}
