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
  /** Agencias en que puede trabajar (3-dic), con la asignada, y sus nombres. */
  readonly allowedAgencyIds?: readonly number[];
  readonly allowedAgencies?: string;
  /** Nombres del tercero de su cedula (RN-07.5); null si no tiene. */
  readonly firstName?: string | null;
  readonly secondName?: string | null;
  readonly lastName?: string | null;
  readonly secondLastName?: string | null;
}

export interface LoginRequest {
  readonly username: string;
  readonly password: string;
  /** La agencia escogida, si el usuario tiene varias (3-dic). */
  readonly agencyId?: number;
}

/** Una agencia para escoger al iniciar sesion. */
export interface AgencyOption {
  readonly id: number;
  readonly name: string;
}

/** Sesion del servidor (GET /api/me): rol, agencia de trabajo (RF-05.1) y pantallas concedidas (RF-02). */
export interface SessionResponse {
  readonly username: string;
  readonly roleName: string;
  readonly agencyId: number;
  readonly agencyName: string;
  readonly screens?: readonly Screen[];
}

/** Sin token y con agencies: el usuario tiene varias agencias y debe escoger una (3-dic). */
export interface LoginResponse extends SessionResponse {
  readonly token: string | null;
  readonly agencies?: readonly AgencyOption[] | null;
}

export interface CreateUserRequest {
  readonly username: string;
  readonly idNumber: string;
  readonly password: string;
  readonly roleId: number;
  readonly agencyId: number;
  /** Otras agencias en que puede trabajar (3-dic). */
  readonly allowedAgencyIds: readonly number[];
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
  /** Otras agencias en que puede trabajar (3-dic); la asignada siempre queda. */
  readonly allowedAgencyIds: readonly number[];
}
