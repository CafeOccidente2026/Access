import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../config/api.config';
import {
  AccountingAccount,
  AccountingAccountRequest,
  AccountingBatch,
  AccountingGenerateResult,
  AccountingSummaryRow,
  AgencyAccountingCode,
  AgencyAccountingCodeRequest,
} from '../models/accounting.model';

/** Unica responsabilidad: llamadas HTTP del Contabilizado (RF-29, solo Administrador). */
@Injectable({ providedIn: 'root' })
export class AccountingService {
  private readonly http = inject(HttpClient);
  private readonly base = `${API_BASE_URL}/accounting`;

  summary(): Observable<AccountingSummaryRow[]> {
    return this.http.get<AccountingSummaryRow[]>(`${this.base}/summary`);
  }

  /** Toma todo lo que esta en 0, guarda el .zip y lo marca en 1; avisa las agencias sin codigos que quedaron en 0. */
  generate(): Observable<AccountingGenerateResult> {
    return this.http.post<AccountingGenerateResult>(`${this.base}/batches`, {});
  }

  batches(): Observable<AccountingBatch[]> {
    return this.http.get<AccountingBatch[]>(`${this.base}/batches`);
  }

  file(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/batches/${id}/file`, { responseType: 'blob' });
  }

  accounts(): Observable<AccountingAccount[]> {
    return this.http.get<AccountingAccount[]>(`${this.base}/accounts`);
  }

  updateAccount(id: number, request: AccountingAccountRequest): Observable<AccountingAccount> {
    return this.http.put<AccountingAccount>(`${this.base}/accounts/${id}`, request);
  }

  agencyCodes(): Observable<AgencyAccountingCode[]> {
    return this.http.get<AgencyAccountingCode[]>(`${this.base}/agency-codes`);
  }

  updateAgencyCode(agencyId: number, request: AgencyAccountingCodeRequest): Observable<AgencyAccountingCode> {
    return this.http.put<AgencyAccountingCode>(`${this.base}/agency-codes/${agencyId}`, request);
  }
}
