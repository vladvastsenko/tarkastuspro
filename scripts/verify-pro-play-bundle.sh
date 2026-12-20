#!/usr/bin/env bash
set -euo pipefail

tool="$1"
bundle="$2"
mode="$3"
expected_sha256='ED:1F:6E:42:D8:F8:CE:0A:2A:2D:3E:72:A3:89:61:65:1F:D9:8D:4F:0E:5A:4E:3A:B8:68:83:EB:D5:B1:63:BA'
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

java -jar "$tool" validate --bundle="$bundle"
java -jar "$tool" dump config --bundle="$bundle" > "$tmp/config.txt"
grep -q PAGE_ALIGNMENT_16K "$tmp/config.txt"
# Bundletool prints SplitDimension entries; LANGUAGE must explicitly be disabled.
python3 - "$tmp/config.txt" <<'PYCONFIG'
import pathlib
import re
import sys
config = pathlib.Path(sys.argv[1]).read_text()
assert any(
    re.search(r'\bvalue"?\s*:\s*"?LANGUAGE\b', entry)
    and re.search(r'\bnegate"?\s*:\s*true\b', entry)
    for entry in re.findall(r'\{([^{}]*)\}', config)
), "AAB must include all UI languages in the base APK"
PYCONFIG
java -jar "$tool" dump manifest --bundle="$bundle" --module=base > "$tmp/manifest.xml"
python3 - "$tmp/manifest.xml" "$bundle" "$tmp" "$mode" <<'PY'
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

manifest, bundle, tmp, mode = sys.argv[1:]
assert mode in {"unsigned", "signed"}
a = "{http://schemas.android.com/apk/res/android}"
root = ET.parse(manifest).getroot()
assert root.get("package") == "fi.vladi.tarkastuspro"
assert root.get(a + "versionCode") == "22"
assert root.get(a + "versionName") == "0.1.21"
sdk = root.find("uses-sdk")
assert sdk.get(a + "targetSdkVersion") == "36"
assert sdk.get(a + "minSdkVersion") == "26"
app = root.find("application")
assert app.get(a + "debuggable") in (None, "false")
assert app.get(a + "allowBackup") == "false"
assert app.get(a + "usesCleartextTraffic") == "false"
assert any(p.get(a + "authorities") == "fi.vladi.tarkastuspro.fileprovider" for p in app.findall("provider"))
assert any(el.get(a + "name") == "com.google.android.gms.permission.AD_ID" for el in root.findall("uses-permission"))
meta = {node.get(a + "name"): node.get(a + "value") for node in app.findall("meta-data")}
assert meta["com.google.android.gms.ads.APPLICATION_ID"] == "ca-app-pub-5274592019802045~8794033040"
assert meta["com.google.android.play.billingclient.version"] == "8.1.0"
assert any(el.get(a + "name") == "com.android.vending.BILLING" for el in root.findall("uses-permission"))

with zipfile.ZipFile(bundle) as archive:
    forbidden = {
        b"ca-app-pub-3940256099942544": "test AdMob publisher",
        b"fi.vladi.tarkastuspro.trialqa": "isolated trial QA package",
        b"TarkastusProUMP": "developer UMP diagnostics",
        b"UMP: ": "developer UMP diagnostic pane",
    }
    for name in archive.namelist():
        if "/dex/" not in name or not name.endswith(".dex"):
            continue
        dex = archive.read(name)
        assert re.search(rb"PRO-[0-9A-F]{24}", dex) is None, f"Plaintext reviewer credential in {name}"
        for marker, description in forbidden.items():
            assert marker not in dex, f"Forbidden {description} in {name}"
    signature = any(n.startswith("META-INF/") and n.endswith((".RSA", ".DSA", ".EC")) for n in archive.namelist())
    assert signature == (mode == "signed"), "Unexpected bundle signing state"
    libs = [n for n in archive.namelist() if len(n.split("/")) >= 4
            and n.split("/")[1] == "lib" and n.endswith(".so")]
    abis = {n.split("/")[2] for n in libs}
    assert not libs or "arm64-v8a" in abis, abis
    if "x86" in abis:
        assert "x86_64" in abis, abis
    for name in libs:
        if name.split("/")[2] not in {"arm64-v8a", "x86_64"}:
            continue
        path = os.path.join(tmp, "lib.so")
        with open(path, "wb") as file:
            file.write(archive.read(name))
        elf = subprocess.check_output(["readelf", "-Wl", path], text=True)
        alignment = [int(line.split()[-1], 0) for line in elf.splitlines() if line.strip().startswith("LOAD ")]
        assert alignment and min(alignment) >= 16384, (name, alignment)
        print(f"{name}: 16 KiB ELF alignment")
    print("Bundle native ABIs:", sorted(abis) if libs else "none")
print("AAB identity, SDK, app permissions, billing and advertising markers verified")
PY

test -s app/build/outputs/mapping/release/mapping.txt
config=app/build/generated/source/buildConfig/release/fi/vladi/valvontapoytakirja/BuildConfig.java
test -s "$config"
grep -Fq 'DEBUG = false;' "$config"
grep -Fq 'PRO_DEVELOPER_TEST = false;' "$config"
grep -Fq 'OFFLINE_PREVIEW = false;' "$config"
grep -Fq 'PREMIUM_CHECKOUT_ENABLED = true;' "$config"
grep -Fq 'PRO_REVIEW_ENABLED = true;' "$config"
grep -Eq 'PRO_REVIEW_CODE_SHA256 = "[0-9a-f]{64}";' "$config"
grep -Fq '"ca-app-pub-5274592019802045/8126597447"' "$config"
grep -Fq '"ca-app-pub-5274592019802045/5968879955"' "$config"
if grep -Fq 'ca-app-pub-3940256099942544' "$config"; then
  echo 'Test AdMob IDs are forbidden in release config.' >&2
  exit 1
fi

if [[ "$mode" == signed ]]; then
  LC_ALL=C jarsigner -verify "$bundle" | tee "$tmp/signing.txt"
  grep -Fq 'jar verified.' "$tmp/signing.txt"
  LC_ALL=C keytool -printcert -jarfile "$bundle" | tee "$tmp/cert.txt"
  fingerprints="$(awk -F ': ' '/SHA256: /{print $2}' "$tmp/cert.txt" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
  [[ "$fingerprints" == "$expected_sha256" ]] || { echo 'Unexpected Tarkastus Pro upload signer.' >&2; exit 1; }
fi
