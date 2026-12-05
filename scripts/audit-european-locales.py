#!/usr/bin/env python3
"""Check staged locale resource identifiers and format arguments without assembling an APK."""
from collections import Counter
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
PENDING = ROOT / "localization" / "pending"
LOCALES = ("pt", "cs", "ro", "hu", "el", "sk", "bg", "hr", "sl", "uk", "is")
FORMAT = re.compile(r"%(?:\d+\$)?[a-zA-Z]")

def load(path):
    root = ET.parse(path).getroot()
    assert root.tag == "resources", path
    result = {}
    for entry in root:
        assert entry.tag == "string" and entry.get("name"), (path, entry.tag)
        key = entry.get("name")
        assert key not in result, (path, key, "duplicate")
        value = "".join(entry.itertext())
        assert value.strip(), (path, key, "empty")
        result[key] = value
    return result

def main():
    count = 0
    for module in ("app", "tarkastus"):
        reference = load(ROOT / module / "src/main/res/values-en/strings.xml")
        for locale in (*LOCALES, "nl"):
            path = PENDING / locale / module / "strings.xml"
            if not path.exists():
                raise AssertionError(f"Missing staged translation: {path}")
            actual = load(path)
            packaged = ROOT / module / f'src/main/res/values-{locale}/strings.xml'
            if locale in LOCALES or packaged.exists():
                assert packaged.exists(), (packaged, 'missing packaged translation')
                assert load(packaged) == actual, (packaged, 'packaged translation differs from reviewed source')
            missing = reference.keys() - actual.keys()
            extra = actual.keys() - reference.keys()
            assert not missing and not extra, (path, "missing", sorted(missing), "extra", sorted(extra))
            for key, source in reference.items():
                assert Counter(FORMAT.findall(source)) == Counter(FORMAT.findall(actual[key])), (path, key, "format arguments")
            count += len(actual)
            print(f"{locale}/{module}: {len(actual)} staged strings verified")
    print(f"Verified {count} staged resource strings in {(len(LOCALES)+1)*2} files. Locale availability is controlled separately.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
