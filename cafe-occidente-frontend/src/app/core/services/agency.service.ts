import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../config/api.config';
import { Agency } from '../models/agency.model';

/** Unica responsabilidad: llamadas HTTP al backend para el recurso Agency. */
@Injectable({ providedIn: 'root' })
export class AgencyService {
  private readonly http = inject(HttpClient);

  list(): Observable<Agency[]> {
    return this.http.get<Agency[]>(`${API_BASE_URL}/agencies`);
  }

  /** HU-09: crear agencia desde Usuarios (RN-07.4). */
  create(name: string): Observable<Agency> {
    return this.http.post<Agency>(`${API_BASE_URL}/agencies`, { name });
  }

  /** 7-dic: prefijo del punto de la remision y del anuncio. */
  updatePointPrefix(id: number, pointPrefix: string): Observable<Agency> {
    return this.http.put<Agency>(`${API_BASE_URL}/agencies/${id}/point-prefix`, { pointPrefix });
  }
}
