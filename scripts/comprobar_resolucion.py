"""
Comprueba la resolucion DIAN de un punto recien cargado (2-dic): que este vigente el dia en que se abre el sistema y que
le quede numeracion para la proxima factura. Solo lee. Lo llama carga_definitiva.py despues de cargar cada punto.
Si no sirve, sale con codigo 1 y lo dice: la carga definitiva se detiene y nada se inventa (la resolucion se corrige en
Access o se reingresa en la web con los datos que de el area). Con --solo-avisar (el ensayo) avisa y sale con 0.

  python scripts/comprobar_resolucion.py --base cafeoccidente --carpeta <CSV del punto> --vigente-al 2026-12-09
"""
import argparse
from datetime import date
from pathlib import Path

import bd
import migrar_punto
from carga_definitiva import resolution_problems


def main():
    parser = argparse.ArgumentParser(description="Resolucion DIAN vigente del punto recien cargado (solo lee).")
    parser.add_argument("--base", required=True)
    parser.add_argument("--carpeta", required=True, help="carpeta con los CSV del punto (su regcontrol_migrar.csv)")
    parser.add_argument("--vigente-al", required=True, type=date.fromisoformat)
    parser.add_argument("--solo-avisar", action="store_true", help="ensayo: avisa pero no detiene")
    args = parser.parse_args()
    migrar_punto.DATA_DIR = Path(args.carpeta)

    conn = bd.connect(args.base, migrar_punto.dotenv_values(migrar_punto.BACKEND_DIR / ".env"))
    conn.set_session(readonly=True)
    try:
        with conn.cursor() as cur:
            agency_id, agency = migrar_punto.load_agency(cur)
            cur.execute("SELECT resolucion_dian, fecha_resolucion, vigencia, hasta_resolucion FROM registros_control"
                        " WHERE agencia_id = %s AND activo", (agency_id,))
            found = cur.fetchone()
            cur.execute("SELECT ultimo_numero FROM consecutivos_factura WHERE agencia_id = %s", (agency_id,))
            last_invoice = cur.fetchone()
    finally:
        conn.close()
    if found is None:
        problems, number = ["no tiene Registro de Control activo"], "-"
    else:
        number, issued, months, last_number = found
        problems = resolution_problems(issued, months, last_number, (last_invoice[0] if last_invoice else 0) + 1,
                                       args.vigente_al)
    if not problems:
        print(f"  {agency}: resolucion DIAN {number} vigente el {args.vigente_al}.")
        return 0
    word = "AVISO (ensayo)" if args.solo_avisar else "SE DETIENE"
    print(f"  {word}: la resolucion DIAN {number} de {agency} no sirve el {args.vigente_al}:")
    for problem in problems:
        print(f"    - {problem}")
    print("  Se corrige en Access antes de la copia final, o se reingresa en la web con los datos que de el area.")
    return 0 if args.solo_avisar else 1


if __name__ == "__main__":
    raise SystemExit(main())
