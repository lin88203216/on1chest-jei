#!/usr/bin/env python3
"""Remove the Fabric-Loom-Version marker from jars in libs/.

Loom refuses to load a mod jar whose Fabric-Loom-Version is newer than the
Loom running the build (for static-mixin jars that check is inverted and
stricter). We only need these jars as compile-time API references, so the
"built by" marker is irrelevant for us.

Usage: python3 scripts/strip-loom-version.py [dir]
"""
import sys, zipfile, os, shutil

MARKER = b"Fabric-Loom-Version"

def strip(path):
    tmp = path + ".tmp"
    changed = False
    with zipfile.ZipFile(path) as zin, zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename == "META-INF/MANIFEST.MF" and MARKER in data:
                lines = data.split(b"\r\n")
                out, skip = [], False
                for line in lines:
                    if line.startswith(MARKER):
                        skip = True
                        continue
                    if skip and line.startswith(b" "):
                        continue
                    skip = False
                    out.append(line)
                data = b"\r\n".join(out)
                changed = True
            zout.writestr(item, data)
    if changed:
        shutil.move(tmp, path)
        print("stripped:", os.path.basename(path))
    else:
        os.remove(tmp)
        print("unchanged:", os.path.basename(path))

target = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "libs")
for name in sorted(os.listdir(target)):
    if name.endswith(".jar"):
        strip(os.path.join(target, name))
