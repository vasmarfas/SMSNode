"""Bundle the JDK sources used by this build next to the installer."""

import argparse
import hashlib
import json
import re
import shutil
import subprocess
import tarfile
import tempfile
from pathlib import Path


def source(release):
    info = dict(re.findall(r'^([A-Z_]+)="([^"]*)"', release, re.M))
    vendor = info["IMPLEMENTOR"]
    version = info["JAVA_VERSION"]
    build = info["JAVA_RUNTIME_VERSION"]
    if vendor == "JetBrains s.r.o.":
        match = re.fullmatch(r"([\d.]+)\+\d+-b([\d.]+)(?:-.*)?", build)
        if not match or match[1] != version:
            raise ValueError(f"Unknown JetBrains build {build}")
        tag = f"jbr-release-{version}b{match[2]}"
        revision = re.search(r"\.:git:([0-9a-f]{12,40})", info["SOURCE"])[1]
        return f"https://codeload.github.com/JetBrains/JetBrainsRuntime/tar.gz/{tag}", revision
    if vendor == "Eclipse Adoptium":
        match = re.fullmatch(r"([\d.]+)\+([\d.]+)(?:-.*)?", build)
        if not match or match[1] != version:
            raise ValueError(f"Unknown Temurin build {build}")
        major = version.split(".")[0]
        name = f"OpenJDK{major}U-jdk-sources_{version}_{match[2]}.tar.gz"
        return (f"https://github.com/adoptium/temurin{major}-binaries/releases/download/"
                f"jdk-{version}%2B{match[2]}/{name}"), None
    raise ValueError(f"No source mapping for {vendor} {build}")


def download(url, path):
    subprocess.run(["curl", "--fail", "--silent", "--show-error", "--location", "--proto", "=https",
                    "--retry", "4", "--retry-all-errors", "--connect-timeout", "20", "--max-time", "300",
                    "--output", str(path), url], check=True)


def bundle(release, output):
    url, revision = source(release.read_text(encoding="utf-8"))
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as temp:
        dest = Path(temp)
        archive = dest / "jdk-sources.tar.gz"
        download(url, archive)
        checksum = hashlib.sha256()
        with archive.open("rb") as stream:
            for chunk in iter(lambda: stream.read(1024 * 1024), b""):
                checksum.update(chunk)
        digest = checksum.hexdigest()
        if revision:
            with tarfile.open(archive, "r:gz") as tree:
                commit = tree.pax_headers.get("comment", "")
                if not commit.startswith(revision):
                    raise ValueError(f"JBR source {commit} does not match {revision}")
        else:
            download(url + ".sha256.txt", dest / "upstream.sha256")
            if (dest / "upstream.sha256").read_text().split()[0].lower() != digest:
                raise ValueError("Temurin source checksum mismatch")
        with tarfile.open(archive, "r:gz") as tree:
            names = {item.name.partition("/")[2] for item in tree if item.isfile()}
        if not {"configure", "make/autoconf/boot-jdk.m4", "src/java.base/share/classes/java/lang/Object.java"} <= names:
            raise ValueError("Incomplete JDK source tree")
        shutil.copyfile(release, dest / "JDK-release")
        (dest / "source.json").write_text(json.dumps({"url": url, "sha256": digest}, indent=2) + "\n")
        root = Path(__file__).resolve().parents[2]
        with tarfile.open(dest / "bundle.tar.gz", "w:gz", compresslevel=1) as tar:
            for name in ("jdk-sources.tar.gz", "JDK-release", "source.json"):
                tar.add(dest / name, name)
            for name in ("licenses/GPL-2.0.txt", "licenses/Classpath-exception-2.0.txt",
                         "THIRD-PARTY-NOTICES.md", "THIRD_PARTY_LICENSES.md",
                         "app/desktopApp/build.gradle.kts", "composeApp/build.gradle.kts",
                         "server/build.gradle.kts", "server/Dockerfile", "tools/release/runtime_sources.py"):
                if (root / name).is_file():
                    tar.add(root / name, name)
        (dest / "bundle.tar.gz").replace(output)
        print(f"{output.name} {digest} {url}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("release", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    bundle(args.release, args.output)
