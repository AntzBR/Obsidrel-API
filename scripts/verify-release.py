"""Check release coordinates and artifact contents without publishing."""
import argparse
import re
import subprocess
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
NS = {"m": "http://maven.apache.org/POM/4.0.0"}
API = "me.antzbr.obsidrel.api"


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def coordinates(path, version):
    root = ElementTree.parse(path).getroot()
    require(root.findtext("m:groupId", namespaces=NS) == "io.github.antzbr", "Unexpected groupId")
    require(root.findtext("m:artifactId", namespaces=NS) == "ObsidrelAPI", "Unexpected artifactId")
    require(root.findtext("m:version", namespaces=NS) == version, f"Version mismatch: {path}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("version")
    parser.add_argument("--source-only", action="store_true")
    args = parser.parse_args()
    version = args.version
    require(re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", version), "Expected a numeric release version")
    coordinates(ROOT / "pom.xml", version)
    api = ROOT / "src/main/java/me/antzbr/obsidrel/api"
    source = (api / "ObsidrelApiVersion.java").read_text(encoding="utf-8")
    require(f'VERSION = "{version}"' in source, "Runtime API version mismatch")
    require("LEVEL = 1;" in source, "Unexpected API level")
    require("REVISION = 6;" in (api / "service/VisualUiService.java").read_text(encoding="utf-8"), "Unexpected visual UI revision")
    if args.source_only:
        print("PASS: API release source metadata")
        return
    coordinates(ROOT / ".flattened-pom.xml", version)
    flattened = ElementTree.parse(ROOT / ".flattened-pom.xml").getroot()
    require(flattened.find("m:dependencies/m:dependency", NS) is None, "Published POM must not expose provided Spigot dependency")
    target = ROOT / "target"
    jar = target / f"ObsidrelAPI-{version}.jar"
    prefix = API.replace(".", "/")
    for path, expected in [
        (jar, f"{prefix}/ObsidrelApiVersion.class"),
        (target / f"ObsidrelAPI-{version}-sources.jar", f"{prefix}/service/VisualUiService.java"),
        (target / f"ObsidrelAPI-{version}-javadoc.jar", f"{prefix}/service/VisualUiService.html"),
    ]:
        require(path.is_file() and path.stat().st_size > 0, f"Missing artifact: {path}")
        with ZipFile(path) as archive:
            require(archive.testzip() is None, f"Corrupt archive: {path}")
            names = archive.namelist()
            if path.name.endswith("-javadoc.jar"):
                # Javadoc may place package pages under a module or documentation
                # directory. Require the exact package/class suffix, not a fixed root.
                matches = [name for name in names
                           if name == expected or name.endswith("/" + expected)]
                if len(matches) != 1:
                    candidates = [name for name in names if "VisualUiService" in name]
                    raise SystemExit(f"Expected one Javadoc page for {expected}; found {matches}; candidates: {candidates[:10]}")
                page = archive.read(matches[0]).decode("utf-8")
                require("VisualUiService" in page and "<html" in page.lower(),
                        f"Invalid Javadoc page: {matches[0]}")
                print(f"PASS: Javadoc page {matches[0]}")
            else:
                require(expected in names, f"Missing API entry: {expected}")
            if path == jar:
                names = archive.namelist()
                for class_name in ["service/VisualUiService", "ui/ScreenBindings", "ui/ScreenRegistration", "view/ScreenOpenResult", "importer/SourceImportRequest"]:
                    require(f"{prefix}/{class_name}.class" in names, f"Missing class: {class_name}")
                require(all(name.startswith(prefix + "/") for name in names if name.endswith(".class")), "Unexpected bundled implementation or dependency")
                manifest = archive.read("META-INF/MANIFEST.MF").decode("utf-8").splitlines()
                require(f"Implementation-Version: {version}" in manifest, "JAR manifest version mismatch")
    for class_name, constants in [
        ("ObsidrelApiVersion", ["LEVEL = 1;", f'VERSION = "{version}";']),
        ("service.VisualUiService", ["REVISION = 6;"]),
    ]:
        output = subprocess.check_output(["javap", "-constants", "-classpath", str(jar), f"{API}.{class_name}"], text=True)
        for constant in constants:
            require(constant in output, f"Compiled API constant mismatch: {constant}")
    print(f"PASS: ObsidrelAPI {version} binary, sources, Javadoc and flattened POM")


if __name__ == "__main__":
    main()
