"""Restore selected files from the Nagi migration ZIPs. No network or third-party modules."""
import argparse
import csv
import hashlib
from pathlib import Path, PurePosixPath
from zipfile import ZipFile


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive", type=Path, help="directory with INDEX.csv and downloaded parts")
    parser.add_argument("output", type=Path, help="new directory (must not exist)")
    parser.add_argument("--prefix", default="", help="path of a file or directory in INDEX.csv")
    parser.add_argument("--list", action="store_true", help="show required ZIPs without writing files")
    args = parser.parse_args()
    index = args.archive / "INDEX.csv"
    expected = "cedaf700ead6acc0b3922b915437b3c406696c91b30ab5ee4423f0531c08e7df"
    if hashlib.sha256(index.read_bytes()).hexdigest() != expected:
        parser.error("INDEX.csv checksum mismatch")
    groups = {}
    prefix = args.prefix.rstrip("/")
    with index.open(encoding="utf-8", newline="") as stream:
        for row in csv.DictReader(stream):
            name = row["path"]
            if prefix and name != prefix and not name.startswith(prefix + "/"):
                continue
            if PurePosixPath(name).is_absolute() or ".." in name.split("/") or "\\" in name or ":" in name:
                parser.error("Unsafe path")
            part = args.archive / ("nagi-%03d.zip" % int(row["part"]))
            groups.setdefault(part, []).append(row)
    if not groups:
        parser.error("No matching paths")
    for part in sorted(groups):
        print(part.name, len(groups[part]))
    if args.list:
        return
    if not all(part.is_file() for part in groups):
        parser.error("Download all listed ZIPs first")
    args.output.mkdir(parents=True, exist_ok=False)
    count = 0
    for part, rows in groups.items():
        with ZipFile(part) as archive:
            for row in rows:
                data = archive.read(row["entry"])
                if len(data) != int(row["bytes"]) or hashlib.sha256(data).hexdigest() != row["sha256"]:
                    raise ValueError(row["path"])
                out = args.output / row["path"]
                out.parent.mkdir(parents=True, exist_ok=True)
                with out.open("xb") as file:
                    file.write(data)
                if row["mode"] == "100755":
                    out.chmod(0o755)
                count += 1
    print("Verified and restored", count)


if __name__ == "__main__":
    main()