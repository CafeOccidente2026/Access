import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { ContentService } from '../../core/services/content.service';
import { DryCoffeeFormComponent } from '../purchase-forms/dry-coffee/dry-coffee-form';
import { GreenCoffeeFormComponent } from '../purchase-forms/green-coffee/green-coffee-form';
import { HuskFormComponent } from '../purchase-forms/husk/husk-form';
import { PURCHASE_SIMULATION } from '../../shared/utils/purchase-simulation';
import { PurchaseSimulatorContent, SellerKind, SimulationKind } from './purchase-simulator.model';

/**
 * Simulador de compra (pedido del área, 3-dic): arriba el aviso, el tipo de compra y el tipo de vendedor; abajo la
 * misma pantalla real de compra de ese tipo, en modo simulación (sin consecutivo, sin guardar ni imprimir).
 */
@Component({
  selector: 'app-purchase-simulator',
  standalone: true,
  imports: [DryCoffeeFormComponent, HuskFormComponent, GreenCoffeeFormComponent],
  templateUrl: './purchase-simulator.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [{ provide: PURCHASE_SIMULATION, useFactory: () => ({ sellerKind: inject(PurchaseSimulatorComponent).sellerKind }) }],
})
export class PurchaseSimulatorComponent {
  private readonly content = inject(ContentService);

  readonly data = toSignal(this.content.loadJson<PurchaseSimulatorContent>('purchase-simulator'));
  readonly kind = signal<SimulationKind>('DRY');
  readonly sellerKind = signal<SellerKind | null>('ASOCIADO');
}
