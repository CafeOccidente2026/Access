import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import content from '../../../../public/assets/data/accounting.json';
import { AccountingBatch, AgencyAccountingCode } from '../../core/models/accounting.model';
import { AccountingService } from '../../core/services/accounting.service';
import { ContentService } from '../../core/services/content.service';
import { AccountingComponent } from './accounting';

const BATCH: AccountingBatch = { id: 7, createdAt: '2026-12-07T15:00:00Z', createdBy: 'admin', purchases: 248,
  planoLines: 822, dsLines: 496 };
const CODE: AgencyAccountingCode = { agencyId: 22, agencyName: 'Buesaco 2', fileAgencyName: 'BUESACO2 OCCIDENTE',
  costCenter: null, subCostCenter: null, sellerCode: null, cityCode: null, warehouseCode: null, voucherType: null,
  voucherCode: 28, supportVoucherCode: 118, sequenceSixAccount: '1630950700', sequenceSixDescription: 'COMPRA CAFE',
  complete: false };

describe('AccountingComponent (RF-29, solo Administrador)', () => {
  let service: Record<string, ReturnType<typeof vi.fn>>;
  let saveFile: ReturnType<typeof vi.fn<(fileName: string, blob: Blob) => void>>;

  beforeEach(() => {
    service = {
      summary: vi.fn(() => of([
        { agencyId: 18, agencyName: 'Yacuanquer', fundCode: 'LF', accountedCount: 1819, accountedValue: 1000, pendingCount: 0, pendingValue: 0 },
        { agencyId: 18, agencyName: 'Yacuanquer', fundCode: 'RP', accountedCount: 621, accountedValue: 2000, pendingCount: 41, pendingValue: 300 },
      ])),
      generate: vi.fn(() => of(BATCH)),
      batches: vi.fn(() => of([BATCH])),
      file: vi.fn(() => of(new Blob(['zip']))),
      accounts: vi.fn(() => of([])),
      updateAccount: vi.fn(),
      agencyCodes: vi.fn(() => of([CODE])),
      updateAgencyCode: vi.fn(() => of({ ...CODE, costCenter: 28, complete: true })),
    };
    saveFile = vi.fn<(fileName: string, blob: Blob) => void>();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
        { provide: AccountingService, useValue: service },
      ],
    });
  });

  const create = () => {
    const fixture = TestBed.createComponent(AccountingComponent);
    fixture.componentInstance.saveFile = saveFile;
    fixture.detectChanges();
    return fixture;
  };

  it('shows each point by fund, accounted and pending, with the totals', () => {
    const fixture = create();
    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(text).toContain('Yacuanquer');
    expect(fixture.componentInstance.totals()).toEqual({ accountedCount: 2440, accountedValue: 3000, pendingCount: 41,
      pendingValue: 300 });
  });

  it('Generar makes the zip, downloads it, says what it did and reloads the report', () => {
    const fixture = create();
    fixture.componentInstance.generate();

    expect(service['generate']).toHaveBeenCalledTimes(1);
    expect(service['file']).toHaveBeenCalledWith(7);
    expect(saveFile).toHaveBeenCalledWith('Contabilizado-7.zip', expect.any(Blob));
    expect(fixture.componentInstance.message()).toBe(
      'Contabilizado N° 7: 248 compras, 822 líneas en ArchPlano y 496 en ArchPlanoDS. Se descargó el .zip.');
    expect(service['summary']).toHaveBeenCalledTimes(2);
  });

  it('two clicks on Generar send a single request, and the button is disabled meanwhile', () => {
    const pending = new Subject<AccountingBatch>();
    service['generate'].mockReturnValue(pending);
    const fixture = create();

    fixture.componentInstance.generate();
    fixture.componentInstance.generate();
    fixture.detectChanges();

    expect(service['generate']).toHaveBeenCalledTimes(1);
    const button = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('app-button button'))
      .find((b) => b.textContent?.trim() === content.generateButton) as HTMLButtonElement;
    expect(button.disabled).toBe(true);
    pending.next(BATCH);
    pending.complete();
    fixture.detectChanges();
    expect(button.disabled).toBe(false);
  });

  it('shows the server message when there is nothing new or a point has no codes', () => {
    service['generate'].mockReturnValue(throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'No hay compras nuevas por contabilizar' } })));
    const fixture = create();

    fixture.componentInstance.generate();

    expect(fixture.componentInstance.message()).toBe('No hay compras nuevas por contabilizar');
    expect(saveFile).not.toHaveBeenCalled();
  });

  it('a generated batch can be downloaded again', () => {
    const fixture = create();
    fixture.componentInstance.download(BATCH);

    expect(saveFile).toHaveBeenCalledWith('Contabilizado-7.zip', expect.any(Blob));
  });

  it('the Administrator completes the codes of an agency and the row shows it complete', () => {
    const fixture = create();
    const row = fixture.componentInstance.codes()[0];
    row.costCenter = 28;

    fixture.componentInstance.saveCode(row);

    expect(service['updateAgencyCode']).toHaveBeenCalledWith(22, expect.objectContaining({ costCenter: 28,
      fileAgencyName: 'BUESACO2 OCCIDENTE' }));
    expect(fixture.componentInstance.codes()[0].complete).toBe(true);
  });
});
