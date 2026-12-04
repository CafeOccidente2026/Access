"""
Check de carga_definitiva.py sin base ni Access (sin framework): python scripts/test_carga_definitiva.py
Datos inventados.
"""
from pathlib import Path

from datetime import date

from carga_definitiva import (ENSAYO_BANNER, confirmed_ensayo, estimate_minutes, pending_rows, point_name, report_header,
                              resolution_problems, run_step, steps)


def check_point_name():
    # El nombre del punto sale del archivo, sin el ano: asi lo reconoce correcciones.csv ("ElTambo" = "El Tambo").
    assert point_name(Path("ElTambo2026.accdb")) == "ElTambo"
    assert point_name(Path("Pasto Sede 2026.accdb")) == "Pasto Sede"
    assert point_name(Path("Consaca.accdb")) == "Consaca"


def check_pending():
    # Una correccion PENDIENTE (o sin quien confirme) detiene la carga definitiva antes de tocar la base.
    rows = [{"punto": "Prueba", "accion": "excluir", "confirmado_por": "Area"},
            {"punto": "Prueba", "accion": "fijar_remision", "confirmado_por": "PENDIENTE"},
            {"punto": "Otro", "accion": "excluir", "confirmado_por": " "}]
    assert [r["punto"] for r in pending_rows(rows)] == ["Prueba", "Otro"]


def check_steps():
    # Cada punto: exportar, comparar el .accdb con el CSV, cargar con --definitiva y correcciones.csv, remesas,
    # contador de remision, prefijo del anuncio y comparar contra el .accdb. Todo con --aplicar salvo las comparaciones.
    names = [name for name, _ in steps(Path("A/Prueba2026.accdb"), Path("T/csv/Prueba"), Path("T/logs"),
                                       Path("c.csv"), "base_prueba", "https://x/api")]
    assert names == ["exportar", "comparar .accdb con CSV", "migrar_punto", "remesas", "contador de remision",
                     "prefijo del anuncio", "comparar con la base", "resolucion DIAN"]
    commands = dict(steps(Path("A/Prueba2026.accdb"), Path("T/csv/Prueba"), Path("T/logs"), Path("c.csv"),
                          "base_prueba", "https://x/api"))
    assert "--definitiva" in commands["migrar_punto"] and "--aplicar" in commands["migrar_punto"]
    assert "--correcciones" in commands["remesas"] and "--correcciones" in commands["contador de remision"]


def check_ensayo_steps():
    # Ensayo (2-dic): los mismos pasos y en el mismo orden, pero migrar_punto va SIN --definitiva (una PENDIENTE solo
    # avisa). Sin --ensayo todo sigue igual: --definitiva va siempre.
    args = (Path("A/Prueba2026.accdb"), Path("T/csv/Prueba"), Path("T/logs"), Path("c.csv"), "base_prueba", "https://x/api")
    assert [n for n, _ in steps(*args, ensayo=True)] == [n for n, _ in steps(*args)]
    ensayo = dict(steps(*args, ensayo=True))
    assert "--definitiva" not in ensayo["migrar_punto"] and "--aplicar" in ensayo["migrar_punto"]
    assert "--definitiva" in dict(steps(*args))["migrar_punto"]
    # La resolucion DIAN: en el ensayo solo avisa; en la definitiva detiene.
    assert "--solo-avisar" in ensayo["resolucion DIAN"] and "--solo-avisar" not in dict(steps(*args))["resolucion DIAN"]
    assert "2026-12-09" in dict(steps(*args, valid_on=date(2026, 12, 9)))["resolucion DIAN"]


def check_ensayo_report():
    # El informe del ensayo dice ENSAYO en grande y lista las PENDIENTES como provisionales; el de la definitiva no.
    pending = [{"punto": "Sandoná", "accion": "fijar_remision", "valor": "475", "motivo": "m"}]
    ensayo = "\n".join(report_header("20261202_080000", "cafeoccidente", 14, True, pending))
    assert "ENSAYO" in ensayo and "PROVISIONAL" in ensayo and "Sandoná" in ensayo and "475" in ensayo
    assert ENSAYO_BANNER.count("ENSAYO") >= 6
    definitiva = "\n".join(report_header("20261208_080000", "cafeoccidente", 14, False, []))
    assert "ENSAYO" not in definitiva and definitiva.startswith("# Carga definitiva")


def check_estimate():
    # Tras el primer punto: estimado de los 14 por tamano del .accdb y por cantidad de puntos (minutos).
    by_size, by_count = estimate_minutes(120, 100, [100, 300, 600])
    assert (by_size, by_count) == (20.0, 6.0)


def check_confirm_ensayo():
    # El ensayo solo empieza si se escribe la palabra ENSAYO (no basta con SI): el 8 no se puede correr por error.
    assert confirmed_ensayo("ENSAYO") and confirmed_ensayo("  ENSAYO ")
    assert not confirmed_ensayo("SI") and not confirmed_ensayo("ensayo") and not confirmed_ensayo("")


def check_resolution():
    # Resolucion DIAN vigente para el dia de abrir (9-dic): fecha + vigencia en meses, y que quede numeracion.
    day = date(2026, 12, 9)
    assert resolution_problems(date(2026, 7, 6), 24, 31567, 28090, day) == []
    expired = resolution_problems(date(2024, 5, 19), 24, 46741, 45704, day)  # Sandona en el ensayo local
    assert len(expired) == 1 and "2026-05-19" in expired[0]
    assert resolution_problems(date(2024, 11, 13), 24, 33059, 29870, day)  # La Florida: vencio el 2026-11-13
    assert resolution_problems(date(2026, 1, 1), 24, 100, 101, day) == ["la numeracion llega hasta 100 y la"
                                                                       " proxima factura es la 101"]
    assert resolution_problems(None, 24, 100, 1, day) == ["no tiene fecha de resolucion o vigencia"]


def check_run_step_stops(tmp):
    # Un paso que falla devuelve su codigo y deja la salida en su log; no sigue con el siguiente.
    import sys

    log = tmp / "paso.log"
    code = run_step([sys.executable, "-c", "print('hola'); raise SystemExit(3)"], log)
    assert code == 3 and "hola" in log.read_text(encoding="utf-8")
    # 4-dic: cada paso recibe el respaldo del inicio y no saca el suyo.
    show = [sys.executable, "-c", "import os; print(os.environ.get('RESPALDO_DE_LA_CARGA'))"]
    assert run_step(show, log, "inicio.dump") == 0 and "inicio.dump" in log.read_text(encoding="utf-8")


def main():
    import tempfile

    check_point_name()
    check_pending()
    check_steps()
    check_ensayo_steps()
    check_ensayo_report()
    check_estimate()
    check_confirm_ensayo()
    check_resolution()
    with tempfile.TemporaryDirectory() as folder:
        check_run_step_stops(Path(folder))
    print("OK")


if __name__ == "__main__":
    main()
