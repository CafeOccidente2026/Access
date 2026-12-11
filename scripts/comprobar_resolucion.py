"""
Comprueba la resolucion DIAN de un punto recien cargado (2-dic): que este vigente el dia en que se abre el sistema y que
le quede numeracion para la proxima factura. Solo lee. Lo llama carga_definitiva.py despues de cargar cada punto.
Decision del 9-dic: si no sirve, AVISA y sale con 0, tambien en la carga definitiva (antes la detenia). Nada se inventa:
la web no deja facturar en ese punto hasta que el area registre la resolucion vigente en el Registro de Control.

  python scripts/comprobar_resolucion.py --base cafeoccidente --carpeta <CSV del punto> --vigente-al 2026-12-09
"""
import argparse
from datetime import date
from pathlib import Path

import bd
import migrar_punto
from carga_definitiva import resolution_expiry, resolution_problems


def main():
    parser = argparse.ArgumentParser(description="Resolucion DIAN vigente del punto recien cargado (solo lee).")
    parser.add_argument("--base", required=True)
    parser.add_argument("--carpeta", required=True, help="carpeta con los CSV del punto (su regcontrol_migrar.csv)")
    parser.add_argument("--vigente-al", required=True, type=date.fromisoformat)
    args = parser.parse_args()
    migrar_punto.DATA_DIR = Path(args.carpeta)

    conn = bd.connect(args.base, migrar_punto.dotenv_values(migrar_punto.BACKEND_DIR / ".env"))
    conn.set_session(readonly=True)
    try:
        with conn.cursor() as cur:
            agency_id, agency = migrar_punto.load_agency(cur)
            cur.execute("SELECT resolucion_dian, fecha_resolucion, vigencia, hasta_resolucion, desde_resolucion"
                        " FROM registros_control WHERE agencia_id = %s AND activo", (agency_id,))
            found = cur.fetchone()
            cur.execute("SELECT ultimo_numero FROM consecutivos_factura WHERE agencia_id = %s", (agency_id,))
            last_invoice = cur.fetchone()
    finally:
        conn.close()
    detail = ""
    if found is None:
        problems, number = ["no tiene Registro de Control activo"], "-"
    else:
        number, issued, months, last_number, first_number = found
        next_invoice = (last_invoice[0] if last_invoice else 0) + 1
        problems = resolution_problems(issued, months, last_number, next_invoice, args.vigente_al)
        expires = resolution_expiry(issued, months) if issued and months is not None else "-"
        detail = (f"expedida {issued or '-'}, vence {expires}, del {first_number if first_number is not None else '-'}"
                  f" al {last_number if last_number is not None else '-'}, proxima {next_invoice}")
    code, lines = resolution_message(agency, number, args.vigente_al, problems, detail)
    print("\n".join(lines))
    return code


def resolution_message(agency, number, day, problems, detail=""):
    """(codigo de salida, lineas): vigente, o el AVISO con cada problema. Nunca detiene la carga (9-dic). La linea
    RESOLUCION va siempre: carga_definitiva.py la pone en el informe de cada punto (11-dic, caso 52)."""
    head = f"resolucion DIAN {number}" + (f" ({detail})" if detail else "")
    state = f"vigente el {day}" if not problems else f"NO sirve el {day}: " + "; ".join(problems)
    summary = f"  RESOLUCION: {head}: {state}"
    if not problems:
        return 0, [f"  {agency}: resolucion DIAN {number} vigente el {day}.", summary]
    return 0, ([f"  AVISO: la resolucion DIAN {number} de {agency} no sirve el {day}:"]
               + [f"    - {problem}" for problem in problems]
               + ["  La web no deja facturar en este punto hasta que el area registre la resolucion vigente en su"
                  " Registro de Control.", summary])


if __name__ == "__main__":
    raise SystemExit(main())
