"""
Pruebas del anexo 3 (Juan Manuel Ortega, 11-dic), sin base ni Access: python scripts/test_accdb_viejos.py
Datos inventados.

Caso 48 (prefijo del punto): correcciones.csv fija las iniciales que pidio el area (Mallama MLL, Pasto Las Lunas PLL,
Funes FU) y la numeracion sigue desde el ultimo numero de Access aunque cambien las letras (PA2876 -> MLL2877).
Caso 49 (Access viejo de Ancuya, Mallama y Pasto Las Lunas): Forma_de_Pago EFECTIVO o CHEQUE (u otra distinta de
VALIDA/ANULADA) es una compra VALIDA pagada asi. Esos .accdb no tienen fpef/fpch/fptx/fpdat: el pago sale de
Forma_de_Pago.
Caso 50 (Tunja): una compra pagada en Caja y en Suministros se carga pagada con cheque (pago_cheque, con su numero):
queda en Suministros y no en Caja.
Caso 51 (Tunja): un cheque de Suministros copiado a Caja con otra fecha se guarda una sola vez, con la fecha de
Suministros (antes quedaba dos veces y Suministros RP daba una diferencia frente a Access).
Caso 52 (resoluciones): el informe muestra la resolucion de cada punto aunque este vigente.
"""
from decimal import Decimal

import migrar_punto
from ajustar_consecutivo_remision import next_remission
from carga_definitiva import agency_settings, resolution_summary
from cargar_remesas_access import load_sql
from comprobar_resolucion import resolution_message
from migrar_punto import (CORRECTIONS, STOPS, cash_entry_target, corrections_for, normal_remission_last,
                          payment_mismatches, payment_of, payment_parts, remission_numbers, split_parts,
                          supply_check_copies, unknown_payment_state)

OLD = {"id_access": "901", "factura": "61000", "fecha_compra": "2026-06-27 00:00:00", "kilos_netos": "342.0",
       "neto_a_pagar": "6309224", "numcheque": "0"}
AGENCIES = [(20, "Mallama", "MALLAMA"), (8, "Pasto Las Lunas", "PASTO LAS LUNAS"), (19, "Funes", "FUNES"),
            (22, "Buesaco 2", "BUESACO2"), (23, "LAS LAJAS", None)]


def fix(point, action, value="", table="", ident=""):
    return {"punto": point, "tabla": table, "id_access": ident, "accion": action, "campo": "", "valor": value,
            "motivo": "anexo 3", "confirmado_por": "Juan Manuel Ortega, anexo 3 11/12/2026"}


def expect_stop(function, *args):
    try:
        function(*args)
    except SystemExit:
        return
    raise AssertionError(f"debia detenerse: {args}")


def check_case_48_prefix_and_numbering():
    # El prefijo de Access solo se pone si la agencia no tiene uno; el del area (correcciones.csv) manda despues.
    plan = {"PA2876": {"fondo": "RP", "fondos": {"RP": 1}, "fecha": "2026-06-27 00:00:00", "facturas": [61000]}}
    assert "AND prefijo_punto IS NULL" in load_sql(20, plan)
    numbers = remission_numbers([{"remision": "PA2876", "fecha_compra": "2026-06-27 00:00:00"},
                                 {"remision": "PA2875", "fecha_compra": "2026-06-20 00:00:00"}])
    last, _ = normal_remission_last(numbers)
    assert next_remission("MLL", last) == "MLL2877"
    assert next_remission("PLL", 678) == "PLL0679"
    assert next_remission("FU", 658) == "FU0659"


def check_case_48_prefix_from_corrections():
    rows = [fix("Mallama", "fijar_prefijo", "MLL"), fix("Pasto Las Lunas", "fijar_prefijo", "PLL"),
            fix("Funes", "fijar_prefijo", "FU"), fix("Buesaco 2", "desactivar_agencia"),
            fix("LAS LAJAS", "desactivar_agencia"), fix("Mallama", "excluir", table="Asociados", ident="5285436")]
    assert agency_settings(rows, AGENCIES) == [
        (20, "Mallama", "prefijo_punto", "MLL"), (8, "Pasto Las Lunas", "prefijo_punto", "PLL"),
        (19, "Funes", "prefijo_punto", "FU"), (22, "Buesaco 2", "activa", False), (23, "LAS LAJAS", "activa", False)]
    # migrar_punto no las toma como correcciones del punto (las aplica carga_definitiva, una vez, al empezar).
    assert list(corrections_for(rows, "Mallama")) == [("asociados", "5285436")]
    expect_stop(agency_settings, [fix("Mallama", "fijar_prefijo", "ml1")], AGENCIES)
    expect_stop(agency_settings, [fix("Nadie", "desactivar_agencia")], AGENCIES)


def check_case_49_old_payment_form_is_valid():
    STOPS.clear()
    assert unknown_payment_state({**OLD, "forma_de_pago": "EFECTIVO"}) is False, "EFECTIVO debe ser una compra VALIDA"
    assert unknown_payment_state({**OLD, "forma_de_pago": "CHEQUE"}) is False, "CHEQUE debe ser una compra VALIDA"
    assert STOPS == {}
    # Vacia sigue deteniendo la carga (no se supone nada).
    assert unknown_payment_state({**OLD, "forma_de_pago": ""}) is True
    STOPS.clear()


def check_case_49_old_payment_method_comes_from_forma_de_pago():
    CORRECTIONS.clear()
    assert payment_of({**OLD, "forma_de_pago": "CHEQUE", "numcheque": "52"}) == ("CHEQUE", "52")
    assert payment_of({**OLD, "forma_de_pago": "EFECTIVO"}) == ("EFECTIVO", None)
    net = Decimal("6309224")
    assert payment_parts({**OLD, "forma_de_pago": "CHEQUE"}) == [0, net, 0, 0]
    assert payment_parts({**OLD, "forma_de_pago": "EFECTIVO"}) == [net, 0, 0, 0]
    assert payment_parts({**OLD, "forma_de_pago": "ANULADA"}) == [0, 0, 0, 0]
    assert split_parts({**OLD, "forma_de_pago": "CHEQUE"}, net, None) == [0, net, 0, 0]
    # Con las columnas nuevas manda el desglose, como hoy.
    new = {**OLD, "forma_de_pago": "VALIDA", "fpef": "0", "fpch": "100", "fptx": "0", "fpdat": "0", "numcheque": "7"}
    assert payment_of(new) == ("CHEQUE", "7")


def check_case_49_state_for_the_other_steps():
    assert migrar_punto.purchase_state({"forma_de_pago": "CHEQUE"}) == "VALIDA"
    assert migrar_punto.purchase_state({"forma_de_pago": "EFECTIVO"}) == "VALIDA"
    assert migrar_punto.purchase_state({"forma_de_pago": "VALIDA"}) == "VALIDA"
    assert migrar_punto.purchase_state({"forma_de_pago": "ANULADA"}) == "ANULADA"
    assert migrar_punto.purchase_state({"forma_de_pago": ""}) is None


def check_case_50_paid_by_cheque():
    purchase = {"id_access": "9101", "factura": "7001", "fecha_compra": "2026-03-02 10:00:00",
                "neto_a_pagar": "250000", "forma_de_pago": "VALIDA", "fpef": "250000", "fpch": "0", "fptx": "0",
                "fpdat": "0", "numcheque": "0"}
    cash = [{"id_access": "31", "id_transaccion": "7001", "fecha": "2026-03-02", "entradas": "0",
             "salidas": "250000"}]
    supply = [{"id_access": "41", "id_transaccion": "7001", "fecha": "2026-03-02", "valor_suministro": "0",
               "vr_gastos_o_comp": "250000"}]
    CORRECTIONS.clear()
    assert payment_mismatches([purchase], cash, supply), "sin correccion, pagada dos veces detiene la carga"
    CORRECTIONS.update(corrections_for([fix("Tunja", "pago_cheque", "8888", "COMPRAS", "9101")], "Tunja"))
    assert payment_of(purchase) == ("CHEQUE", "8888")
    assert payment_parts(purchase) == [0, Decimal("250000"), 0, 0]
    assert payment_mismatches([purchase], cash, supply) == []
    expect_stop(corrections_for, [fix("Tunja", "pago_cheque", "", "COMPRAS", "9101")], "Tunja")
    expect_stop(corrections_for, [fix("Tunja", "pago_cheque", "8888", "Caja", "1")], "Tunja")
    CORRECTIONS.clear()


def check_case_51_cheque_copied_to_cash_with_another_date():
    supply = [{"id_transaccion": "800", "fecha": "2026-02-01 00:00:00", "vr_gastos_o_comp": "500000",
               "forma_de_pago": "CHEQUE", "cheque": "123"}]
    cash = {"id_transaccion": "800", "fecha": "2026-04-15 00:00:00", "entradas": "0", "salidas": "500000",
            "forma_de_pago": "CHEQUE", "cheque": "123"}
    table, method, day, _ = cash_entry_target(cash, supply_check_copies(supply))
    # Se guarda en Suministros con la fecha de Suministros: la fila propia de Suministros ya no entra otra vez.
    assert (table, method, str(day)) == ("suministros", "CHEQUE", "2026-02-01")
    other = {**cash, "id_transaccion": "500", "cheque": "0", "forma_de_pago": "EFECTIVO"}
    table, method, day, _ = cash_entry_target(other, supply_check_copies(supply))
    assert (table, method, str(day)) == ("movimientos_caja", "EFECTIVO", "2026-04-15")


def check_case_52_resolution_in_report():
    code, lines = resolution_message("Tunja", "1876400000", "2026-12-14", [],
                                     detail="expedida 2026-11-30, vence 2028-11-30, del 5001 al 9000, proxima 5150")
    assert code == 0
    assert resolution_summary("\n".join(lines)) == ("resolucion DIAN 1876400000 (expedida 2026-11-30, vence"
                                                    " 2028-11-30, del 5001 al 9000, proxima 5150): vigente el"
                                                    " 2026-12-14")
    code, lines = resolution_message("Tunja", "1876400000", "2026-12-14", ["vencio el 2026-11-13"],
                                     detail="expedida 2024-11-13, vence 2026-11-13, del 1 al 9, proxima 10")
    assert code == 0
    assert resolution_summary("\n".join(lines)).endswith("NO sirve el 2026-12-14: vencio el 2026-11-13")


def main():
    results = []
    for name, check in [(k, v) for k, v in globals().items() if k.startswith("check_")]:
        try:
            check()
            results.append(f"PASA   {name}")
        except (AssertionError, AttributeError, TypeError) as error:
            results.append(f"FALLA  {name}: {error!r}")
    print("\n".join(results))
    return 1 if any(r.startswith("FALLA") for r in results) else 0


if __name__ == "__main__":
    raise SystemExit(main())
