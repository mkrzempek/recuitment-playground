from pathlib import Path
import re
import subprocess
import sys
import shutil


def normalize_alias(alias):
    return re.sub(r"[^A-Za-z0-9_]", "_", alias)


def convert_c4(path):
    text = path.read_text(encoding="utf-8")
    title_match = re.search(r"^title\s+(.+)$", text, re.MULTILINE)
    title = title_match.group(1) if title_match else path.stem

    components = {}
    relationships = []

    component_pattern = re.compile(
        r'Component\s*\(\s*([^,]+),\s*"([^"]*)".*?\)'
    )
    relationship_pattern = re.compile(
        r'Rel\s*\(\s*([^,]+),\s*([^,]+),\s*"([^"]*)"'
    )

    for alias, name in component_pattern.findall(text):
        components[alias.strip()] = name

    for source, target, label in relationship_pattern.findall(text):
        relationships.append((source.strip(), target.strip(), label))

    lines = ["@startuml", f"title {title}", "left to right direction"]
    for alias, name in components.items():
        lines.append(
            f'rectangle "{name}" as {normalize_alias(alias)}'
        )
    for source, target, label in relationships:
        lines.append(
            f"{normalize_alias(source)} --> {normalize_alias(target)}"
            f' : {label}'
        )
    lines.append("@enduml")

    plain = path.with_suffix(".plain.puml")
    plain.write_text("\n".join(lines) + "\n", encoding="utf-8")
    if not shutil.which("plantuml"):
        raise RuntimeError("PlantUML executable was not found in PATH")
    subprocess.run(["plantuml", "-tsvg", str(plain)], check=True)

    rendered = plain.with_suffix(".svg")
    rendered.replace(path.with_suffix(".svg"))
    plain.unlink()

    return path.with_suffix(".svg")


def rewrite_adoc(path):
    text = path.read_text(encoding="utf-8")
    text = re.sub(
        r"plantuml::([^[]+)\.puml\[[^]]*\]",
        lambda match: f"image::{match.group(1)}.svg[]",
        text,
    )
    path.write_text(text, encoding="utf-8")


def main(root):
    root = Path(root)
    for puml in sorted(root.rglob("*.puml")):
        convert_c4(puml)
    for adoc in sorted(root.rglob("*.adoc")):
        rewrite_adoc(adoc)


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: render_modulith_docs.py <site-root>")
    main(sys.argv[1])
