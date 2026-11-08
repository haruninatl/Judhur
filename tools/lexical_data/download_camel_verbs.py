#!/usr/bin/env python3
"""Download the pinned CAMeL Morph MSA verb source CSVs unchanged.

The script downloads only the three verb lexicon CSVs used by the Judhur
adapter. It pins the upstream Git commit and writes a SHA-256 manifest.
"""
from __future__ import annotations

import argparse
import csv
import hashlib
import json
import sys
import urllib.error
import urllib.request
from pathlib import Path

UPSTREAM_COMMIT = "15f5aede4b609db54abd6f87aded1f5ec5d930af"
UPSTREAM_DIRECTORY = (
    "official_releases/lrec-coling2024_release/data/camel-morph-msa/msa_ramaY"
)
BASE_URL = (
    "https://raw.githubusercontent.com/CAMeL-Lab/camel_morph/"
    + UPSTREAM_COMMIT + "/" + UPSTREAM_DIRECTORY + "/"
)
FILES = (
    "MSA-Verb-LEX-PV.csv",
    "MSA-Verb-LEX-IV.csv",
    "MSA-Verb-LEX-CV.csv",
)


def sha256_bytes(content: bytes) -> str:
    return hashlib.sha256(content).hexdigest()


def has_expected_csv_header(content: bytes) -> bool:
    """Recognize the source header while tolerating a UTF-8 BOM."""
    if not content:
        return False
    try:
        first_line = content.decode("utf-8-sig").splitlines()[0]
        columns = set(next(csv.reader([first_line])))
    except (UnicodeDecodeError, IndexError, csv.Error):
        return False
    return {"LINE", "ROOT", "LEMMA", "BW"}.issubset(columns)


def download_sources(output_dir: Path) -> dict:
    output_dir.mkdir(parents=True, exist_ok=True)
    entries = []
    for filename in FILES:
        url = BASE_URL + filename
        request = urllib.request.Request(
            url, headers={"User-Agent": "Judhur-lexical-data-pipeline/1.0"}
        )
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                content = response.read()
        except (urllib.error.URLError, TimeoutError) as error:
            raise RuntimeError(f"Could not download {filename}: {error}") from error
        if not has_expected_csv_header(content):
            raise RuntimeError(f"Unexpected or empty CSV response for {filename}")
        destination = output_dir / filename
        destination.write_bytes(content)
        entries.append({
            "file": filename,
            "url": url,
            "bytes": len(content),
            "sha256": sha256_bytes(content),
        })

    manifest = {
        "source": "CAMeL Morph",
        "release": "LREC-COLING 2024 MSA",
        "upstream_repository": "https://github.com/CAMeL-Lab/camel_morph",
        "upstream_commit": UPSTREAM_COMMIT,
        "data_license": "CC BY 4.0",
        "license_scope_note": (
            "This is the upstream data license stated by the CAMeL release; "
            "retain the release attribution and verify notices for any other files."
        ),
        "files": entries,
    }
    (output_dir / "source_manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return manifest


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=Path, required=True)
    args = parser.parse_args()
    try:
        manifest = download_sources(args.output_dir)
    except (OSError, RuntimeError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1) from error
    print(json.dumps(manifest, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
