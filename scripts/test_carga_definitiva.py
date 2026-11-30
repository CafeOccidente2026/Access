"""
Check de carga_definitiva.py sin base ni Access (sin framework): python scripts/test_carga_definitiva.py
Datos inventados.
"""
from pathlib import Path

from carga_definitiva import pending_rows, point_name, run_step, steps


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
                     "prefijo del anuncio", "comparar con la base"]
    commands = dict(steps(Path("A/Prueba2026.accdb"), Path("T/csv/Prueba"), Path("T/logs"), Path("c.csv"),
                          "base_prueba", "https://x/api"))
    assert "--definitiva" in commands["migrar_punto"] and "--aplicar" in commands["migrar_punto"]
    assert "--correcciones" in commands["remesas"] and "--correcciones" in commands["contador de remision"]


def check_run_step_stops(tmp):
    # Un paso que falla devuelve su codigo y deja la salida en su log; no sigue con el siguiente.
    import sys

    log = tmp / "paso.log"
    code = run_step([sys.executable, "-c", "print('hola'); raise SystemExit(3)"], log)
    assert code == 3 and "hola" in log.read_text(encoding="utf-8")


def main():
    import tempfile

    check_point_name()
    check_pending()
    check_steps()
    with tempfile.TemporaryDirectory() as folder:
        check_run_step_stops(Path(folder))
    print("OK")


if __name__ == "__main__":
    main()
