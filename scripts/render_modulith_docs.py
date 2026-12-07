from pathlib import Path
import base64
import re
import sys
import zlib


PLANTUML_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_"


def encode3bytes(b1, b2, b3):
    c1 = b1 >> 2
    c2 = ((b1 & 0x3) << 4) | (b2 >> 4)
    c3 = ((b2 & 0xF) << 2) | (b3 >> 6)
    c4 = b3 & 0x3F
    return (
        PLANTUML_ALPHABET[c1]
        + PLANTUML_ALPHABET[c2]
        + PLANTUML_ALPHABET[c3]
        + PLANTUML_ALPHABET[c4]
    )


def encode_plantuml(source):
    compressed = zlib.compress(source.encode("utf-8"), 9)[2:-4]
    encoded = []

    for index in range(0, len(compressed), 3):
        b1 = compressed[index]
        b2 = compressed[index + 1] if index + 1 < len(compressed) else 0
        b3 = compressed[index + 2] if index + 2 < len(compressed) else 0
        encoded.append(encode3bytes(b1, b2, b3))

    return "".join(encoded)


def rewrite_adoc(path):
    text = path.read_text(encoding="utf-8")

    def replace_diagram(match):
        puml_name = match.group(1)
        puml_path = path.parent / f"{puml_name}.puml"
        if not puml_path.exists():
            return "NOTE: Diagram source not found."

        encoded = encode_plantuml(puml_path.read_text(encoding="utf-8"))
        return f"image::https://kroki.io/plantuml/svg/{encoded}[Diagram]"

    text = re.sub(
        r"plantuml::([^[]+)\.puml\[[^]]*\]",
        replace_diagram,
        text,
    )
    path.write_text(text, encoding="utf-8")


def main(root):
    root = Path(root)
    for adoc in sorted(root.rglob("*.adoc")):
        rewrite_adoc(adoc)


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: render_modulith_docs.py <site-root>")
    main(sys.argv[1])
