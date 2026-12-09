"""
Genera los diagramas de docs/diagramas/ desde el codigo y la base (4-dic):
  - clases-<modulo>.puml: un diagrama de clases por modulo del backend (los de compras, por submodulo), leido de los .java;
  - entidad-relacion.puml: tablas, columnas, PK y FK de la base migrada por Flyway (information_schema).
Uso (desde la raiz):  python scripts/generar_diagramas.py [--base cafeoccidente_test]
La base debe estar en la ultima migracion (la deja asi cualquier `./mvnw verify`). Luego se renderizan a PNG con
PlantUML:  java -jar plantuml.jar -tpng docs/diagramas/*.puml
"""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA = ROOT / "cafeoccidente-backend/src/main/java/com/cafeoccidente/backend"
OUT = ROOT / "docs/diagramas"
HEADER = ["!pragma layout smetana", "skinparam shadowing false", "skinparam classAttributeIconSize 0",
          "skinparam defaultFontName Arial", "hide empty members"]

TYPE = re.compile(r"^public\s+(?:abstract\s+|final\s+|sealed\s+)*(class|interface|record|enum)\s+(\w+)"
                  r"(?:<[^>]*>)?(\([^)]*\))?(?:\s+extends\s+([\w<>, .]+?))?(?:\s+implements\s+([\w<>, .]+?))?\s*\{",
                  re.MULTILINE | re.DOTALL)
FIELD = re.compile(r"^\s{4}(?:@\w+(?:\([^)]*\))?\s+)*private\s+(?:final\s+)?([\w<>, .?\[\]]+?)\s+(\w+)\s*[;=]",
                   re.MULTILINE)
METHOD = re.compile(r"^\s{4}(?:public\s+|default\s+)?(?!return|new|throw)([\w<>, .?\[\]]+?)\s+(\w+)\(([^)]*)\)\s*;",
                    re.MULTILINE)


def modules():
    """{nombre del diagrama: carpeta}: un diagrama por paquete; compras, uno por submodulo."""
    result = {}
    for folder in sorted(p for p in JAVA.iterdir() if p.is_dir()):
        if folder.name == "purchases":
            for sub in sorted(p for p in folder.iterdir() if p.is_dir()):
                result[f"purchases-{sub.name}"] = sub
        else:
            result[folder.name] = folder
    return result


def strip_comments(text):
    return re.sub(r"/\*.*?\*/|//[^\n]*", "", text, flags=re.DOTALL)


def simple(type_name):
    """Nombres de tipo que aparecen en una firma (List<Foo> -> {List, Foo})."""
    return set(re.findall(r"[A-Z]\w*", type_name or ""))


def read_types(folder):
    """[(paquete, tipo, nombre, campos, metodos, extiende, implementa)] de los .java de la carpeta."""
    types = []
    for path in sorted(folder.rglob("*.java")):
        text = strip_comments(path.read_text(encoding="utf-8"))
        match = TYPE.search(text)
        if not match:
            continue
        kind, name, components, extends, implements = match.groups()
        package = path.parent.relative_to(folder).as_posix() or "."
        if kind == "record":
            fields = [tuple(c.rsplit(None, 1)) for c in split_params(components[1:-1])]
        else:
            fields = [(t.strip(), n) for t, n in FIELD.findall(text)]
        methods = [(r.strip(), n, p) for r, n, p in METHOD.findall(text)] if kind == "interface" else []
        types.append((package, kind, name, fields, methods, extends, implements))
    return types


def split_params(text):
    """Parametros separados por coma, sin cortar dentro de <...>; sin anotaciones."""
    parts, depth, current = [], 0, ""
    for ch in text:
        depth += ch == "<"
        depth -= ch == ">"
        if ch == "," and depth == 0:
            parts.append(current)
            current = ""
        else:
            current += ch
    parts.append(current)
    return [re.sub(r"@\w+(\([^)]*\))?\s*", "", p).strip() for p in parts if p.strip()]


def outer(type_list):
    """Nombres de fuera de los genericos (JpaRepository<Foo, Long> -> {JpaRepository})."""
    text = type_list or ""
    while "<" in text:
        text = re.sub(r"<[^<>]*>", "", text)
    return simple(text)


def class_diagram(name, folder):
    types = read_types(folder)
    names = {t[2] for t in types}
    lines = [f"@startuml clases-{name}", f"title Clases — {name}"] + HEADER
    by_package = {}
    for t in types:
        by_package.setdefault(t[0], []).append(t)
    for package, members in sorted(by_package.items()):
        lines.append(f'package "{package}" {{')
        for _, kind, type_name, fields, methods, _, _ in members:
            keyword = {"record": "class", "enum": "enum"}.get(kind, kind)
            stereotype = " <<record>>" if kind == "record" else ""
            lines.append(f"  {keyword} {type_name}{stereotype} {{")
            # Campos de dependencias (servicios, repositorios) se ven como flechas, no como atributos.
            for field_type, field_name in fields:
                if not (simple(field_type) & names) or kind in ("record",):
                    lines.append(f"    {field_name} : {field_type}")
            for returns, method, params in methods:
                lines.append(f"    + {method}({', '.join(p.rsplit(None, 1)[-1] for p in split_params(params))}) : {returns}")
            lines.append("  }")
        lines.append("}")
    for _, kind, type_name, fields, _, extends, implements in types:
        for parent in outer(extends) & names:
            lines.append(f"{parent} <|-- {type_name}")
        for parent in outer(implements) & names:
            lines.append(f"{parent} <|.. {type_name}")
        # Repositorio de una entidad (JpaRepository<Foo, Long>): depende de ella.
        for used in (simple(extends) | simple(implements)) - outer(extends) - outer(implements) & names:
            lines.append(f"{type_name} ..> {used}")
        for target in sorted(set().union(*[simple(t) for t, _ in fields]) & names - {type_name}) if fields else []:
            lines.append(f"{type_name} --> {target}")
    lines.append("@enduml")
    return "\n".join(lines) + "\n"


def er_diagram(base):
    sys.path.insert(0, str(ROOT / "scripts"))
    import bd

    columns = bd.psql(base, "SELECT c.table_name, c.column_name, c.data_type, c.is_nullable FROM information_schema.columns c"
                            " JOIN information_schema.tables t ON t.table_schema = c.table_schema AND t.table_name ="
                            " c.table_name WHERE c.table_schema = 'public' AND t.table_type = 'BASE TABLE'"
                            " AND c.table_name <> 'flyway_schema_history' ORDER BY c.table_name, c.ordinal_position")
    keys = bd.psql(base, "SELECT tc.table_name, kcu.column_name, tc.constraint_type, ccu.table_name"
                         " FROM information_schema.table_constraints tc JOIN information_schema.key_column_usage kcu"
                         " ON kcu.constraint_name = tc.constraint_name AND kcu.table_schema = tc.table_schema"
                         " LEFT JOIN information_schema.constraint_column_usage ccu ON ccu.constraint_name ="
                         " tc.constraint_name AND tc.constraint_type = 'FOREIGN KEY'"
                         " WHERE tc.table_schema = 'public' AND tc.constraint_type IN ('PRIMARY KEY', 'FOREIGN KEY')")
    version = bd.psql(base, "SELECT max(version::int) FROM flyway_schema_history WHERE success AND version IS NOT NULL")
    pk, fk = set(), {}
    for line in keys.splitlines():
        table, column, kind, target = line.split("|")
        if kind == "PRIMARY KEY":
            pk.add((table, column))
        else:
            fk[(table, column)] = target
    tables = {}
    for line in columns.splitlines():
        table, column, data_type, nullable = line.split("|")
        tables.setdefault(table, []).append((column, data_type, nullable == "NO"))
    lines = ["@startuml entidad-relacion", f"title Entidad-relación (Flyway V{version.strip()})"] + HEADER
    for table, cols in tables.items():
        lines.append(f"entity {table} {{")
        for column, data_type, required in cols:
            mark = "*" if (table, column) in pk else ("#" if (table, column) in fk else "")
            lines.append(f"  {mark}{column} : {data_type}{'' if required else ' (null)'}")
        lines.append("}")
    for (table, column), target in sorted(fk.items()):
        lines.append(f"{target} ||--o{{ {table} : {column}")
    lines.append("@enduml")
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__.strip().splitlines()[0])
    parser.add_argument("--base", default="cafeoccidente_test")
    args = parser.parse_args()
    OUT.mkdir(parents=True, exist_ok=True)
    for name, folder in modules().items():
        (OUT / f"clases-{name}.puml").write_text(class_diagram(name, folder), encoding="utf-8", newline="\n")
        print(f"clases-{name}.puml")
    (OUT / "entidad-relacion.puml").write_text(er_diagram(args.base), encoding="utf-8", newline="\n")
    print("entidad-relacion.puml")


if __name__ == "__main__":
    main()
