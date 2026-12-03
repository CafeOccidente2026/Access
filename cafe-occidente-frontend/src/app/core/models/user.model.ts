import { Screen } from './auth.model';

export interface User {
  readonly id: number;
  readonly username: string;
  /** Cedula del fiel de compra; null en los usuarios creados antes de V7. */
  readonly idNumber: string | null;
  readonly active: boolean;
  readonly roleId: number;
  readonly roleName: string;
  readonly agencyId: number;
  readonly agencyName: string;
  /** Nombres del tercero de su cedula (RN-07.5); null si no tiene. */
  readonly firstName?: string | null;
  readonly secondName?: string | null;
  readonly lastName?: string | null;
  readonly secondLastName?: string | null;
}

export interface LoginRequest {
  readonly username: string;
  readonly password: string;
}

/** Sesion del servidor (GET /api/me): rol, agencia de trabajo (RF-05.1) y pantallas concedidas (RF-02). */
export interface SessionResponse {
  readonly username: string;
  readonly roleName: string;
  readonly agencyId: number;
  readonly agencyName: string;
  readonly screens?: readonly Screen[];
}

export interface LoginResponse extends SessionResponse {
  readonly token: string;
}

export interface CreateUserRequest {
  readonly username: string;
  readonly idNumber: string;
  readonly password: string;
  readonly roleId: number;
  readonly agencyId: number;
}

/**
 * Edicion por el Administrador (pedido del 3-dic): todos los datos. password vacio no cambia la clave; idNumber vacio
 * deja la cedula que tiene; firstName null no toca los nombres del tercero.
 */
export interface UpdateUserRequest {
  readonly username: string;
  readonly idNumber: string | null;
  readonly firstName: string | null;
  readonly secondName: string | null;
  readonly lastName: string | null;
  readonly secondLastName: string | null;
  readonly roleId: number;
  readonly agencyId: number;
  readonly active: boolean;
  readonly password: string | null;
}
