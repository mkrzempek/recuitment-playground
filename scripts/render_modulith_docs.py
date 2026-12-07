from pathlib import Path
import re
import shutil
import subprocess
import sys


def render_uml(path):
    if not shutil.which("plantuml"):
        raise RuntimeError("PlantUML executable was not found in PATH")

    subprocess.run(["plantuml", "-tsvg", str(path)], check=True)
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
        render_uml(puml)

    for adoc in sorted(root.rglob("*.adoc")):
        rewrite_adoc(adoc)


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: render_modulith_docs.py <site-root>")
    main(sys.argv[1])
