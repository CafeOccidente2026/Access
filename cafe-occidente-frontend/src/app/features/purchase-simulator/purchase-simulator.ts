import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { ContentService } from '../../core/services/content.service';
import { AccessWindowComponent, AppButtonComponent } from '../../shared/ui';
import { formatDisplayNumber } from '../../shared/utils/number-format';
import {
  PurchaseSimulationRequest,
  PurchaseSimulationResponse,
  PurchaseSimulatorContent,
  SellerKind,
  SimulationKind,
} from './purchase-simulator.model';
import { PurchaseSimulatorService } from './purchase-simulator.service';

/**
 * Simulador de compra (pedido del area, 3-dic): los datos de la compra de cafe seco, pasilla o verde y el mismo
 * resultado de la vista previa. No hay boton de guardar ni de imprimir: el servidor no guarda nada.
 */
@Component({
  selector: 'app-purchase-simulator',
  standalone: true,
  imports: [CommonModule, AccessWindowComponent, AppButtonComponent],
  templateUrl: './purchase-simulator.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PurchaseSimulatorComponent {
  private readonly content = inject(ContentService);
  private readonly service = inject(PurchaseSimulatorService);

  readonly data = toSignal(this.content.loadJson<PurchaseSimulatorContent>('purchase-simulator'));
  readonly funds = toSignal(this.service.funds(), { initialValue: [] });

  readonly kind = signal<SimulationKind>('DRY');
  readonly fundId = signal<number | null>(null);
  readonly special = signal('RN');
  readonly idNumber = signal('');
  readonly sellerKind = signal<SellerKind | null>(null);
  readonly values = signal<Record<string, string>>({});
  readonly result = signal<PurchaseSimulationResponse | null>(null);
  readonly error = signal<string | null>(null);

  readonly fields = computed(() => this.data()?.fields[this.kind()] ?? []);
  readonly chosenFund = computed(() => this.fundId() ?? this.funds()[0]?.id ?? null);
  readonly hasIdNumber = computed(() => this.idNumber().trim() !== '');
  /** Solo las cifras que trae el tipo simulado. */
  readonly resultRows = computed(() => {
    const response = this.result();
    const figures = response ? (response.dryCoffee ?? response.husk ?? response.greenCoffee) : null;
    return (this.data()?.results ?? [])
      .filter((r) => figures?.[r.key] !== undefined && figures?.[r.key] !== null)
      .map((r) => ({ ...r, value: formatDisplayNumber(figures![r.key], r.decimals) }));
  });

  setKind(value: string): void {
    this.kind.set(value as SimulationKind);
    this.values.set({});
    this.result.set(null);
    this.error.set(null);
  }

  setValue(key: string, value: string): void {
    this.values.update((current) => ({ ...current, [key]: value }));
    this.result.set(null);
  }

  simulate(): void {
    this.error.set(null);
    const form: Record<string, unknown> = { fundId: this.chosenFund(), idNumber: this.idNumber().trim() || null };
    for (const field of this.fields()) {
      const typed = (this.values()[field.key] ?? '').replace(',', '.').trim();
      form[field.key] = typed === '' ? (field.key === 'bagsCount' ? null : 0) : Number(typed);
    }
    if (this.kind() === 'DRY') {
      form['specialType'] = this.special();
    }
    const request: PurchaseSimulationRequest = {
      kind: this.kind(),
      idNumber: this.idNumber().trim() || null,
      sellerKind: this.hasIdNumber() ? null : this.sellerKind(),
      dryCoffee: this.kind() === 'DRY' ? form : null,
      husk: this.kind() === 'HUSK' ? form : null,
      greenCoffee: this.kind() === 'GREEN' ? form : null,
    };
    this.service.simulate(request).subscribe({
      next: (response) => this.result.set(response),
      error: (e: unknown) => {
        this.result.set(null);
        this.error.set((e instanceof HttpErrorResponse && e.error?.message) || (this.data()?.errorMessage ?? ''));
      },
    });
  }
}
