"""Collect only native dependencies and the two EPUB readers from the matching upstream release."""
import hashlib
from pathlib import Path
import shutil
import subprocess
import tempfile
import tomllib
import zipfile


# Update both checksums after reviewing each new upstream release.
CHECKSUMS = {
    "0.20.0": {
        "android-universal.apk": "12b3e79f889d3ccafd3f9f7c15f0838c08a431892bdf5a7dbdd68ee541fcf3a7",
        "windows-x64.msi": "befd730d4a4a3360015e976ae6c2c5b727ae566845a257d09b552b0521726a5e",
    }
}
version = tomllib.loads(Path("gradle/libs.versions.toml").read_text())["versions"]["app-version"]
if version not in CHECKSUMS:
    raise SystemExit(f"Review the upstream {version} native libraries and add their SHA-256 pins first")
out = Path("runtime")


def download(folder, target):
    name = f"Komelia-{version}-{target}"
    path = folder / name
    url = f"https://github.com/Snd-R/Komelia/releases/download/{version}/{name}"
    subprocess.run(["curl", "-fsSL", "--retry", "3", "--output", path, url], check=True)
    with path.open("rb") as source:
        digest = hashlib.file_digest(source, "sha256").hexdigest()
    if digest != CHECKSUMS[version][target]:
        raise SystemExit(f"Checksum mismatch for {name}")
    return path


def android(apk):
    resources = out / "komelia-ui/src/commonMain/composeResources/files"
    resources.mkdir(parents=True, exist_ok=True)
    abi_dirs = ("arm64-v8a", "armeabi-v7a", "x86_64")
    with zipfile.ZipFile(apk) as archive:
        for name in ("komga.html", "ttsu.html"):
            src = f"assets/composeResources/io.github.snd_r.komelia.ui.komelia_ui.generated.resources/files/{name}"
            (resources / name).write_bytes(archive.read(src))
        for abi in abi_dirs:
            dest = out / "komelia-app/androidApp/src/main/jniLibs" / abi
            dest.mkdir(parents=True, exist_ok=True)
            for path in archive.namelist():
                if not path.startswith(f"lib/{abi}/") or not path.endswith(".so"):
                    continue
                name = Path(path).name
                # Gradle supplies these two libraries through AndroidX.
                if name not in ("libandroidx.graphics.path.so", "libdatastore_shared_counter.so"):
                    (dest / name).write_bytes(archive.read(path))
            for name in ("libkomelia_android_bitmap.so", "libkomelia_vips.so", "libsqlitejdbc.so"):
                if not (dest / name).is_file():
                    raise SystemExit(f"Missing {abi}/{name}")


def windows(msi):
    dest = out / "komelia-app/desktopApp/desktopUnpackedResources/windows"
    dest.mkdir(parents=True, exist_ok=True)
    files = msi.parent / "extracted"
    files.mkdir()
    subprocess.run(["msiextract", "-C", files, msi], check=True, stdout=subprocess.DEVNULL)
    (vips,) = files.rglob("libkomelia_vips.dll")
    for dll in vips.parent.glob("*.dll"):
        shutil.copyfile(dll, dest / dll.name)
    for name in ("libkomelia_vips.dll", "libkomelia_onnxruntime.dll", "libkomelia_webview.dll"):
        if not (dest / name).is_file():
            raise SystemExit(f"Missing {name}")


with tempfile.TemporaryDirectory() as temp:
    android(download(Path(temp), "android-universal.apk"))
    windows(download(Path(temp), "windows-x64.msi"))
