import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';

import { AnnouncementType, AnnouncementTypeRequest, Fund } from '../../core/models/dry-coffee-purchase.model';
import { AnnouncementService } from '../../core/services/announcement.service';
import { NavigationService } from '../../core/services/navigation.service';
import { ContentService } from '../../core/services/content.service';
import { AccessWindowComponent, AppButtonComponent, SUCCESS_MESSAGE_DURATION_MS } from '../../shared/ui';
import { formatThousands, validateWholeNumberField } from '../../shared/utils/number-format';
import { formatTypedMoney, skipThousandsSeparator } from '../../shared/utils/live-thousands';
import { changedByKeyboard } from '../../shared/utils/select-keys';
import { AnnouncementUpdateContent, TypeRow } from './announcement-update.model';
import { serverError } from '../../shared/utils/server-error';
import { saveOnce } from '../../shared/utils/save-once';
import { ConfirmDialogComponent } from '../../shared/ui/confirm-dialog/confirm-dialog';

type Field = 'fundId' | 'basePriceLoad';
type RowField = 'basePriceLoad' | 'specialSurcharge' | 'defectiveUnitPrice';

/** RN-08.1: Fondo primero; Enter pasa al siguiente solo si el actual esta diligenciado. */
const FOCUS_ORDER: readonly Field[] = ['fundId', 'basePriceLoad'];

/** "123.456" -> 123456; vacio -> null. */
function amount(text: string): number | null {
  const digits = text.replace(/\D/g, '');
  return digits === '' ? null : Number(digits);
}

function shown(value: number | null): string {
  return value == null ? '' : formatThousands(String(Math.trunc(value)));
}

/**
 * "Actualizar Anuncio con Factor" (RF-08, HU-10 y HU-11): un solo precio del dia para todos los tipos de
 * cafe del fondo (RN-08.3), y el listado "Actualizar" para cambiar el precio, la bonificacion o el precio de
 * pasilla de un solo tipo (RN-08.5, RN-08.6). Cada guardado muestra "Anuncio actualizado" 3 s (RN-08.7).
 */
/** Ruta a la que vuelve la pantalla tras publicar todos los tipos (la misma del closeRoute de la ventana). */
const CLOSE_ROUTE = '/menu-principal';

@Component({
  selector: 'app-announcement-update',
  standalone: true,
  imports: [ConfirmDialogComponent, CommonModule, FormsModule, AccessWindowComponent, AppButtonComponent],
  templateUrl: './announcement-update.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AnnouncementUpdateComponent {
  private readonly announcementService = inject(AnnouncementService);
  private readonly elementRef = inject(ElementRef);
  private readonly navigation = inject(NavigationService);

  readonly page = toSignal(inject(ContentService).loadJson<AnnouncementUpdateContent>('announcement-update'));
  readonly funds = toSignal(this.announcementService.funds(), { initialValue: [] as Fund[] });
  readonly rows = signal<TypeRow[] | null>(null);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  /** Hay un guardado en curso: los botones quedan deshabilitados y Enter no vuelve a enviar. */
  readonly saving = signal(false);

  /** Las columnas de "Aplicar a todos", con el mismo ancho de sus casillas en cada fila. */
  readonly applyAllColumns: readonly { readonly field: RowField; readonly width: string }[] = [
    { field: 'basePriceLoad', width: 'w-32' },
    { field: 'specialSurcharge', width: 'w-28' },
    { field: 'defectiveUnitPrice', width: 'w-28' },
  ];

  fundId: number | null = null;
  basePriceLoad = '';
  priceError: string | null = null;
  private messageTimeout?: ReturnType<typeof setTimeout>;

  constructor() {
    effect(() => {
      if (this.page()) {
        this.focusField(FOCUS_ORDER[0]);
      }
    });
  }

  /** Prueba del 9-nov (segunda): al elegir el Fondo con el mouse el foco pasa al precio; con la flecha se queda. */
  onFundChange(): void {
    this.rows.set(null);
    if (this.fundId != null && !changedByKeyboard(this.elementRef.nativeElement.querySelector('[data-field-key="fundId"]'))) {
      this.focusField('basePriceLoad');
    }
  }

  /** Backspace o Supr junto a un punto de miles borran el digito. */
  readonly skipThousandsSeparator = skipThousandsSeparator;

  onPriceInput(value: string, input?: HTMLInputElement): void {
    this.priceError = validateWholeNumberField(value);
    this.basePriceLoad = this.priceError ? value : formatTypedMoney(value, input);
  }

  /** RN-08.1: con Enter pasa al siguiente campo si el actual esta diligenciado; en el ultimo, guarda. */
  onEnter(field: Field): void {
    if (!this.isFilled(field)) {
      this.focusField(field);
      return;
    }
    const idx = FOCUS_ORDER.indexOf(field);
    if (idx === FOCUS_ORDER.length - 1) {
      this.save();
      return;
    }
    this.focusField(FOCUS_ORDER[idx + 1]);
  }

  /** RN-08.1: no se salta con el mouse a un campo si uno anterior esta vacio. */
  onFocus(field: Field): void {
    const firstEmpty = FOCUS_ORDER.slice(0, FOCUS_ORDER.indexOf(field)).find((f) => !this.isFilled(f));
    if (firstEmpty) {
      this.focusField(firstEmpty);
    }
  }

  /** RN-08.3: el precio del dia para todos los tipos de cafe del fondo. */
  save(): void {
    if (this.saving()) {
      return;
    }
    const price = this.priceError ? null : amount(this.basePriceLoad);
    if (this.fundId == null || price == null) {
      this.focusField(this.fundId == null ? 'fundId' : 'basePriceLoad');
      return;
    }
    this.error.set(null);
    const request = { fundId: this.fundId, basePriceLoad: price };
    saveOnce(this.saving, () => this.announcementService.publishAll(request), {
      // C6 (prueba del 11-nov, punto 1): con todos los tipos publicados, la pantalla se cierra tras el aviso.
      // 3-dic: si ningun tipo cambio, se dice y la pantalla sigue abierta.
      next: (published) => (published.length ? this.done(() => this.navigation.goTo(CLOSE_ROUTE)) : this.unchanged()),
      error: (err) => this.fail(err),
    });
  }

  /** RN-08.5: el listado de los tipos de cafe del fondo con su anuncio vigente. */
  openList(): void {
    if (this.fundId == null) {
      this.focusField('fundId');
      return;
    }
    this.announcementService.types(this.fundId).subscribe({
      next: (types) => this.rows.set(types.map((type) => this.toRow(type))),
      error: (err) => this.fail(err),
    });
  }

  onRowInput(row: TypeRow, field: RowField, value: string, input?: HTMLInputElement): void {
    row[field] = validateWholeNumberField(value) ? value : formatTypedMoney(value, input);
  }

  /**
   * 3-dic, "Aplicar todos": lo digitado una vez llena esa columna en los tipos que ya tienen precio (Pr Base mayor que
   * 0); los vacíos o en 0 (CORR, TE...) se llenan a mano. Cada fila sigue editable.
   */
  applyAll(field: RowField, value: string, input?: HTMLInputElement): void {
    const typed = validateWholeNumberField(value) ? value : formatTypedMoney(value, input);
    this.rows.update((list) => list?.map((row) => ((amount(row.basePriceLoad) ?? 0) > 0 ? { ...row, [field]: typed } : row)) ?? null);
  }

  /** 3-dic, Guardar todos: una sola peticion con los tipos que cambiaron; sin cambios no se manda nada. */
  saveAll(): void {
    const changed = (this.rows() ?? []).filter((row) => row.basePriceLoad !== row.originalBasePriceLoad
      || row.specialSurcharge !== row.originalSpecialSurcharge || row.defectiveUnitPrice !== row.originalDefectiveUnitPrice);
    if (this.saving()) {
      return;
    }
    if (!changed.length) {
      this.unchanged();
      return;
    }
    const requests = changed.map((row) => this.request(row));
    const incomplete = changed.find((_, i) => !requests[i]);
    if (incomplete) {
      this.error.set(this.page()?.incompleteRowMessage.replace('{type}', incomplete.specialType) ?? null);
      return;
    }
    this.publishRows(() => this.announcementService.publishTypes(requests as AnnouncementTypeRequest[]));
  }

  /**
   * RN-08.6: guarda solo ese tipo, con el precio modificado o, si no lo cambio, con el precio del dia
   * digitado arriba (o el vigente del tipo, que resuelve el servidor, si arriba no hay precio).
   */
  saveRow(row: TypeRow): void {
    const request = this.request(row);
    if (request) {
      this.publishRows(() => this.announcementService.publishType(request));
    }
  }

  /** El anuncio de una fila; null si falta el Fondo, el SobrePr o el Precio Pasilla. */
  private request(row: TypeRow): AnnouncementTypeRequest | null {
    const surcharge = amount(row.specialSurcharge);
    const pasilla = amount(row.defectiveUnitPrice);
    if (this.fundId == null || surcharge == null || pasilla == null) {
      return null;
    }
    const price = row.basePriceLoad === row.originalBasePriceLoad ? amount(this.basePriceLoad) : amount(row.basePriceLoad);
    return { fundId: this.fundId, specialType: row.specialType, basePriceLoad: price, specialSurcharge: surcharge, defectiveUnitPrice: pasilla };
  }

  /** Guarda filas del listado (una o varias) y lo recarga con los anuncios vigentes. */
  private publishRows(send: () => ReturnType<AnnouncementService['publishTypes']>): void {
    this.error.set(null);
    saveOnce(this.saving, send, {
      next: (published) => {
        if (published.length) {
          this.done();
        } else {
          this.unchanged();
        }
        this.openList();
      },
      error: (err) => this.fail(err),
    });
  }

  private isFilled(field: Field): boolean {
    return field === 'fundId' ? this.fundId != null : !this.priceError && amount(this.basePriceLoad) != null;
  }

  private toRow(type: AnnouncementType): TypeRow {
    const price = shown(type.basePriceLoad);
    const surcharge = shown(type.specialSurcharge ?? 0);
    const pasilla = shown(type.defectiveUnitPrice ?? 0);
    return {
      specialType: type.specialType,
      basePriceLoad: price,
      specialSurcharge: surcharge,
      defectiveUnitPrice: pasilla,
      originalBasePriceLoad: price,
      originalSpecialSurcharge: surcharge,
      originalDefectiveUnitPrice: pasilla,
    };
  }

  /** RN-08.7: "Anuncio actualizado" durante 3 segundos; luego, si se pide, sigue con "then". */
  private done(then?: () => void, text = this.page()?.successMessage): void {
    clearTimeout(this.messageTimeout);
    this.message.set(text ?? null);
    this.messageTimeout = setTimeout(() => {
      this.message.set(null);
      then?.();
    }, SUCCESS_MESSAGE_DURATION_MS);
  }

  /** 3-dic: nada cambio frente al anuncio vigente, asi que no se publico ninguno. */
  private unchanged(): void {
    this.done(undefined, this.page()?.noChangesMessage);
  }

  private fail(err: unknown): void {
    this.error.set(serverError(err, this.page()?.errorMessage));
  }

  private focusField(key: Field): void {
    setTimeout(() => {
      const el = this.elementRef.nativeElement.querySelector(`[data-field-key="${key}"]`) as HTMLElement | null;
      el?.focus();
    });
  }
}
