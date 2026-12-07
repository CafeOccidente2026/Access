import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { beforeEach, describe, expect, it } from 'vitest';

import { API_BASE_URL } from '../config/api.config';
import { AccountingService } from './accounting.service';

/** RF-29: las llamadas del Contabilizado. */
describe('AccountingService', () => {
  let http: HttpTestingController;
  let service: AccountingService;
  const base = `${API_BASE_URL}/accounting`;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    service = TestBed.inject(AccountingService);
  });

  it('reads the report, the batches, the accounts and the agency codes', () => {
    service.summary().subscribe();
    service.batches().subscribe();
    service.accounts().subscribe();
    service.agencyCodes().subscribe();
    for (const path of ['summary', 'batches', 'accounts', 'agency-codes']) {
      const req = http.expectOne(`${base}/${path}`);
      expect(req.request.method).toBe('GET');
      req.flush([]);
    }
  });

  it('generates with POST /batches and downloads the zip as a blob', () => {
    service.generate().subscribe();
    const post = http.expectOne(`${base}/batches`);
    expect(post.request.method).toBe('POST');
    post.flush({ id: 3 });

    service.file(3).subscribe();
    const get = http.expectOne(`${base}/batches/3/file`);
    expect(get.request.responseType).toBe('blob');
    get.flush(new Blob(['zip']));
  });

  it('saves an account and the codes of an agency with PUT', () => {
    const account = { concept: 'NETO_A_PAGAR', description: 'COMPRA CAFE RP', account: '1630151500', debitCredit: 'C',
      paymentForm: 'VALIDA' };
    service.updateAccount(6, account).subscribe();
    const put = http.expectOne(`${base}/accounts/6`);
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual(account);
    put.flush({});

    const code = { fileAgencyName: 'YACUANQUER', costCenter: 26, subCostCenter: 202, sellerCode: 1, cityCode: 26,
      warehouseCode: 2602, voucherType: 'P', voucherCode: 36, supportVoucherCode: 126, sequenceSixAccount: null,
      sequenceSixDescription: null };
    service.updateAgencyCode(18, code).subscribe();
    const putCode = http.expectOne(`${base}/agency-codes/18`);
    expect(putCode.request.method).toBe('PUT');
    putCode.flush({});
    http.verify();
  });
});
