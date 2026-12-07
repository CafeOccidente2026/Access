import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { BehaviorSubject, catchError, map, of, switchMap } from 'rxjs';

import {
  AccountingAccount,
  AccountingBatch,
  AccountingSummaryRow,
  AgencyAccountingCode,
} from '../../core/models/accounting.model';
import { AccountingService } from '../../core/services/accounting.service';
import { ContentService } from '../../core/services/content.service';
import { AccessWindowComponent, AppButtonComponent } from '../../shared/ui';
import { formatDate, formatMoney } from '../../shared/utils/number-format';
import { saveOnce } from '../../shared/utils/save-once';
import { serverError } from '../../shared/utils/server-error';
import { saveBlob } from '../remittance/remittance-files';

export interface AccountingContent {
  readonly windowTitle: string;
  readonly heading: string;
  readonly summaryTitle: string;
  readonly columns: string[];
  readonly totalLabel: string;
  readonly emptySummary: string;
  readonly generateButton: string;
  readonly generateHint: string;
  readonly generatedMessage: string;
  readonly errorMessage: string;
  readonly batchesTitle: string;
  readonly batchColumns: string[];
  readonly downloadButton: string;
  readonly fileName: string;
  readonly accountsTitle: string;
  readonly accountColumns: string[];
  readonly codesTitle: string;
  readonly codeColumns: string[];
  readonly saveButton: string;
  readonly savedMessage: string;
  readonly saveErrorMessage: string;
  readonly yes: string;
  readonly no: string;
}

type Editable<T> = { -readonly [K in keyof T]: T[K] };

/** "{id}" del texto -> el valor del contabilizado. */
function fill(text: string, values: Record<string, string | number>): string {
  return Object.entries(values).reduce((t, [k, v]) => t.replaceAll(`{${k}}`, String(v)), text);
}

/**
 * RF-29 Contabilizado (solo Administrador, 7-dic): reporte por punto y fondo, Generar (todo lo que esta en 0 -> .zip con
 * ArchPlano y ArchPlanoDS, y lo marca), los contabilizados para volver a bajarlos, y las cuentas y codigos por agencia.
 */
@Component({
  selector: 'app-accounting',
  standalone: true,
  imports: [CommonModule, FormsModule, AccessWindowComponent, AppButtonComponent],
  templateUrl: './accounting.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AccountingComponent {
  private readonly service = inject(AccountingService);
  private readonly refresh = new BehaviorSubject<void>(undefined);

  readonly content = toSignal(inject(ContentService).loadJson<AccountingContent>('accounting'));
  readonly summary = toSignal(this.refresh.pipe(switchMap(() => this.service.summary().pipe(
    catchError(() => of([] as AccountingSummaryRow[]))))), { initialValue: [] as AccountingSummaryRow[] });
  readonly batches = toSignal(this.refresh.pipe(switchMap(() => this.service.batches().pipe(
    catchError(() => of([] as AccountingBatch[]))))), { initialValue: [] as AccountingBatch[] });
  private readonly loadedAccounts = toSignal(this.service.accounts().pipe(catchError(() => of([] as AccountingAccount[]))),
    { initialValue: [] as AccountingAccount[] });
  private readonly loadedCodes = toSignal(this.service.agencyCodes().pipe(
    catchError(() => of([] as AgencyAccountingCode[]))), { initialValue: [] as AgencyAccountingCode[] });
  /** Copias editables de las filas (se reemplaza la fila al guardar). */
  readonly accounts = linkedSignal<Editable<AccountingAccount>[]>(() => this.loadedAccounts().map((a) => ({ ...a })));
  readonly codes = linkedSignal<Editable<AgencyAccountingCode>[]>(() => this.loadedCodes().map((c) => ({ ...c })));

  readonly totals = computed(() => this.summary().reduce((t, r) => ({
    accountedCount: t.accountedCount + r.accountedCount, accountedValue: t.accountedValue + r.accountedValue,
    pendingCount: t.pendingCount + r.pendingCount, pendingValue: t.pendingValue + r.pendingValue,
  }), { accountedCount: 0, accountedValue: 0, pendingCount: 0, pendingValue: 0 }));

  /** Generar o guardar en curso: los botones quedan deshabilitados y no se envia dos veces. */
  readonly saving = signal(false);
  readonly message = signal<string | null>(null);
  saveFile: (fileName: string, blob: Blob) => void = saveBlob;

  readonly money = formatMoney;
  readonly date = formatDate;

  generate(): void {
    const p = this.content();
    this.message.set(null);
    saveOnce(this.saving, () => this.service.generate().pipe(
      switchMap(({ batch, warning }) => this.service.file(batch.id).pipe(map((blob) => ({ batch, warning, blob }))))), {
      next: ({ batch, warning, blob }) => {
        this.saveFile(this.fileName(batch.id), blob);
        // Las agencias sin codigos contables quedan en 0 y se dicen despues de lo contabilizado (7-dic).
        this.message.set([fill(p?.generatedMessage ?? '', { ...batch }), warning].filter(Boolean).join(' '));
        this.refresh.next();
      },
      error: (err) => this.message.set(serverError(err, p?.errorMessage)),
    });
  }

  download(batch: AccountingBatch): void {
    saveOnce(this.saving, () => this.service.file(batch.id), {
      next: (blob) => this.saveFile(this.fileName(batch.id), blob),
      error: (err) => this.message.set(serverError(err, this.content()?.errorMessage)),
    });
  }

  saveAccount(row: Editable<AccountingAccount>): void {
    const { concept, description, account, debitCredit, paymentForm } = row;
    saveOnce(this.saving, () => this.service.updateAccount(row.id, { concept, description, account, debitCredit,
      paymentForm: paymentForm ?? '' }), {
      next: (saved) => {
        this.accounts.update((list) => list.map((a) => (a.id === saved.id ? { ...saved } : a)));
        this.message.set(this.content()?.savedMessage ?? null);
      },
      error: (err) => this.message.set(serverError(err, this.content()?.saveErrorMessage)),
    });
  }

  saveCode(row: Editable<AgencyAccountingCode>): void {
    const { agencyId, agencyName, complete, ...request } = row;
    saveOnce(this.saving, () => this.service.updateAgencyCode(agencyId, request), {
      next: (saved) => {
        this.codes.update((list) => list.map((c) => (c.agencyId === saved.agencyId ? { ...saved } : c)));
        this.message.set(this.content()?.savedMessage ?? null);
      },
      error: (err) => this.message.set(serverError(err, this.content()?.saveErrorMessage)),
    });
  }

  private fileName(id: number): string {
    return fill(this.content()?.fileName ?? 'Contabilizado-{id}.zip', { id });
  }
}
