import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

/**
 * El ojito para mostrar u ocultar una contrasena: va a la derecha dentro del campo (el contenedor lleva `relative` y el
 * input `pr-10`). La pantalla decide el tipo del input con su propia señal.
 */
@Component({
  selector: 'app-password-toggle',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './password-toggle.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PasswordToggleComponent {
  @Input() shown = false;
  @Input() showLabel = '';
  @Input() hideLabel = '';
  @Output() readonly toggled = new EventEmitter<void>();
}
