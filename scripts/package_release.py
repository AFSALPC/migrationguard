"""Stage candidate assets locally after clean verify. Requires Python 3.10+."""
import hashlib
import json
import shutil
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "target"
OUT = BUILD / "assets"
NAME = "migrationguard-0.1.0"


def put(archive, path, data, mode=0o644):
    entry = ZipInfo(path)
    entry.create_system = 3
    entry.external_attr = (0o100000 | mode) << 16
    archive.writestr(entry, data, ZIP_DEFLATED)


def digest(file):
    return hashlib.sha256(file.read_bytes()).hexdigest()


def main():
    sbom = BUILD / f"{NAME}-sbom.json"
    bom = json.loads(sbom.read_bytes())
    component = bom["metadata"]["component"]
    if (bom["bomFormat"], bom["specVersion"], component["name"], component["version"]) != (
        "CycloneDX", "1.6", "migrationguard", "0.1.0"
    ):
        raise ValueError("Unexpected SBOM metadata")
    inventory = (ROOT / "docs/THIRD_PARTY_NOTICES.md").read_bytes()
    rows = inventory.decode().split("## Embedded components")[0].splitlines()
    expected = {row.split("](")[1].split(")")[0].split("/maven2/")[1].rsplit("/", 1)[0]
                for row in rows if row.startswith("| [")}
    actual = {c["group"].replace(".", "/") + "/" + c["name"] + "/" + c["version"]
              for c in bom["components"]}
    if not expected or actual != expected:
        raise ValueError(f"Review runtime inventory: {actual ^ expected}")

    OUT.mkdir()
    jar = OUT / f"{NAME}.jar"
    shutil.copyfile(BUILD / "migrationguard.jar", jar)
    shutil.copyfile(sbom, OUT / sbom.name)
    notices = OUT / f"{NAME}-notices.zip"
    distribution = OUT / f"{NAME}.zip"
    with ZipFile(jar) as source, ZipFile(notices, "x") as bundle, ZipFile(distribution, "x") as dist:
        if source.testzip() or source.read("version.properties").strip() != b"version=0.1.0":
            raise ValueError("Invalid candidate JAR")
        if source.read("META-INF/THIRD_PARTY_NOTICES.md") != inventory:
            raise ValueError("Rebuild after editing notices")
        if source.read("META-INF/LICENSE") != (ROOT / "LICENSE").read_bytes():
            raise ValueError("License mismatch")
        for archive in (bundle, dist):
            put(archive, "LICENSE", source.read("META-INF/LICENSE"))
            put(archive, "THIRD_PARTY_NOTICES.md", inventory)
            put(archive, "META-INF/NOTICE", source.read("META-INF/NOTICE"))
            for key in sorted(source.namelist()):
                if key.startswith(("META-INF/upstream/", "META-INF/licenses/", "META-INF/third-party/")) and not key.endswith("/"):
                    put(archive, key, source.read(key))
        put(dist, "lib/" + jar.name, jar.read_bytes())
        put(dist, sbom.name, sbom.read_bytes())
        put(dist, "QUICKSTART.md", (ROOT / "docs/releases/QUICKSTART.md").read_bytes())
        for name in ("bin/migrationguard", "bin/migrationguard.cmd"):
            put(dist, name, (ROOT / name).read_bytes(), 0o755)
        for folder in ("baseline", "valid-migrations", "invalid-migrations/rollback"):
            for file in sorted((ROOT / "examples" / folder).glob("*.sql")):
                put(dist, file.relative_to(ROOT).as_posix(), file.read_bytes())

    sidecar = OUT / (jar.name + ".sha256")
    sidecar.write_bytes(f"{digest(jar)}  {jar.name}\n".encode())
    files = [jar, sidecar, notices, OUT / sbom.name, distribution]
    sums = "".join(f"{digest(file)}  {file.name}\n" for file in files)
    (OUT / "SHA256SUMS.txt").write_bytes(sums.encode())
    print(sums)


if __name__ == "__main__":
    main()
