#!/usr/bin/env python3
"""Convert CAMeL Morph MSA verb lexicon CSVs to provenance-preserving JSONL.

This is a transparent source adapter, not a Classical Arabic dictionary and
not a complete CAMeL morphology engine. Buckwalter strings remain explicitly
labelled as such; this script does not pretend they are Arabic display text.
"""
from __future__ import annotations

import argparse
import csv
import hashlib
import json
import sys
from collections import Counter
from pathlib import Path

SOURCE_TITLE = "CAMeL Morph · LREC-COLING 2024 MSA release"
SOURCE_VERSION = "lrec-coling2024_release"
SOURCE_LICENSE = "CC BY 4.0"
SOURCE_URL = (
    "https://github.com/CAMeL-Lab/camel_morph/tree/main/"
    "official_releases/lrec-coling2024_release/data/camel-morph-msa/msa_ramaY"
)
LAYERS = {
    "PV": "perfective-verb-stem",
    "IV": "imperfective-verb-stem",
    "CV": "conjugated-verb-stem",
}
REQUIRED = {
    "LINE", "ROOT", "ROOT_CLASS", "PATTERN_ABSTRACT", "PATTERN_LEMMA", "PATTERN",
    "DEFINE", "CLASS", "LEMMA", "FORM", "BW", "GLOSS", "FEAT",
    "COND-T", "COND-S", "COMMENTS", "STATUS",
}
FILES = {"PV": "MSA-Verb-LEX-PV.csv", "IV": "MSA-Verb-LEX-IV.csv",
         "CV": "MSA-Verb-LEX-CV.csv"}


def read_layer(path: Path, expected_layer: str) -> list[dict]:
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        fields = set(reader.fieldnames or [])
        missing = sorted(REQUIRED - fields)
        if missing:
            raise ValueError(f"{path}: missing required columns: {', '.join(missing)}")
        rows = list(reader)

    converted = []
    for index, row in enumerate(rows, 2):
        layer = (row.get("BW") or "").strip()
        if layer != expected_layer:
            raise ValueError(
                f"{path}:{index}: expected BW layer {expected_layer!r}, got {layer!r}"
            )
        root = (row.get("ROOT") or "").strip()
        lemma = (row.get("LEMMA") or "").strip()
        gloss = (row.get("GLOSS") or "").strip()
        if not root or not lemma or not gloss:
            raise ValueError(
                f"{path}:{index}: ROOT, LEMMA, and GLOSS must be populated"
            )

        source_line = (row.get("LINE") or "").strip()
        identity = "\x1f".join(
            (SOURCE_VERSION, path.name, source_line or str(index), root, lemma, layer)
        )
        record_id = hashlib.sha256(identity.encode("utf-8")).hexdigest()[:20]
        converted.append({
            "record_id": record_id,
            "record_type": "morphology_lexeme_layer",
            "language_scope": "Modern Standard Arabic (MSA)",
            "source_title": SOURCE_TITLE,
            "source_version": SOURCE_VERSION,
            "source_license": SOURCE_LICENSE,
            "source_url": SOURCE_URL,
            "source_file": path.name,
            "source_line": source_line or str(index),
            "encoding": "Buckwalter-style transliteration as supplied by CAMeL",
            "root_bw": root,
            "root_class_raw": (row.get("ROOT_CLASS") or "").strip(),
            "lemma_bw": lemma,
            "pattern_abstract_bw": (row.get("PATTERN_ABSTRACT") or "").strip(),
            "pattern_lemma_bw": (row.get("PATTERN_LEMMA") or "").strip(),
            "pattern_bw": (row.get("PATTERN") or "").strip(),
            "define_raw": (row.get("DEFINE") or "").strip(),
            "class_raw": (row.get("CLASS") or "").strip(),
            "layer": layer,
            "layer_description": LAYERS[layer],
            "form_field_raw": (row.get("FORM") or "").strip(),
            "gloss_en_raw": gloss,
            "features_raw": (row.get("FEAT") or "").strip(),
            "condition_t_raw": (row.get("COND-T") or "").strip(),
            "condition_s_raw": (row.get("COND-S") or "").strip(),
            "comments_raw": (row.get("COMMENTS") or "").strip(),
            "status_raw": (row.get("STATUS") or "").strip(),
            "review_status": "machine-mapped",
            "scholarly_verification": "not-reviewed",
        })
    return converted


def convert(input_dir: Path, output_path: Path, report_path: Path) -> dict:
    all_records: list[dict] = []
    per_layer: dict[str, list[dict]] = {}
    for layer, filename in FILES.items():
        path = input_dir / filename
        if not path.is_file():
            raise FileNotFoundError(f"Required CAMeL source file not found: {path}")
        records = read_layer(path, layer)
        per_layer[layer] = records
        all_records.extend(records)

    output_path.parent.mkdir(parents=True, exist_ok=True)
    with output_path.open("w", encoding="utf-8", newline="\n") as handle:
        for record in all_records:
            handle.write(json.dumps(record, ensure_ascii=False, sort_keys=True) + "\n")

    roots = {r["root_bw"] for r in all_records}
    root_lemma_pairs = {(r["root_bw"], r["lemma_bw"]) for r in all_records}
    root_lemma_pattern_gloss = {
        (r["root_bw"], r["lemma_bw"], r["pattern_lemma_bw"], r["gloss_en_raw"])
        for r in all_records
    }
    layer_counts = Counter(r["layer"] for r in all_records)
    root_classes = Counter(r["root_class_raw"] for r in all_records)
    # ROOT_CLASS is a source-specific positional specification, not a traditional
    # Arabic root-type label. Preserve every raw value with coverage and examples.
    root_class_inventory: dict[str, dict] = {}
    for record in all_records:
        raw_class = record["root_class_raw"]
        item = root_class_inventory.setdefault(raw_class, {
            "record_count": 0,
            "records_by_layer": Counter(),
            "examples_by_layer": {},
        })
        item["record_count"] += 1
        item["records_by_layer"][record["layer"]] += 1
        if record["layer"] not in item["examples_by_layer"]:
            item["examples_by_layer"][record["layer"]] = {
                key: record[key] for key in (
                    "source_file", "source_line", "root_bw", "lemma_bw",
                    "pattern_abstract_bw", "gloss_en_raw", "layer",
                )
            }
    root_class_inventory_report = [
        {
            "root_class_raw": raw_class,
            "record_count": values["record_count"],
            "records_by_layer": dict(sorted(values["records_by_layer"].items())),
            "examples": [values["examples_by_layer"][layer]
                         for layer in sorted(values["examples_by_layer"])],
        }
        for raw_class, values in sorted(
            root_class_inventory.items(),
            key=lambda item: (-item[1]["record_count"], item[0]),
        )
    ]
    pattern_lemmas = Counter(r["pattern_lemma_bw"] for r in all_records)
    pattern_abstracts = Counter(r["pattern_abstract_bw"] for r in all_records)
    abstract_to_lemma_patterns = Counter(
        (r["pattern_abstract_bw"], r["pattern_lemma_bw"]) for r in all_records
    )
    abstract_by_layer = {
        layer: Counter(r["pattern_abstract_bw"] for r in records).most_common(30)
        for layer, records in per_layer.items()
    }
    lexical_classes = Counter(r["class_raw"] for r in all_records)
    pattern_samples: dict[str, list[dict]] = {}
    pattern_coverage: dict[str, dict] = {}
    sample_keys = (
        "source_file", "source_line", "root_bw", "root_class_raw", "lemma_bw", "form_field_raw",
        "pattern_abstract_bw", "pattern_lemma_bw", "pattern_bw",
        "gloss_en_raw", "layer",
    )
    for record in all_records:
        abstract = record["pattern_abstract_bw"]
        samples = pattern_samples.setdefault(abstract, [])
        # Keep up to three examples per layer so PV/IV/CV are not crowded out.
        layer_count = sum(sample["layer"] == record["layer"] for sample in samples)
        if layer_count < 3:
            samples.append({key: record[key] for key in sample_keys})
        coverage = pattern_coverage.setdefault(abstract, {
            "record_count": 0,
            "roots_bw": set(),
            "lemma_patterns_bw": set(),
            "concrete_patterns_bw": set(),
            "root_class_labels_raw": set(),
            "records_by_layer": Counter(),
        })
        coverage["record_count"] += 1
        coverage["roots_bw"].add(record["root_bw"])
        coverage["lemma_patterns_bw"].add(record["pattern_lemma_bw"])
        coverage["concrete_patterns_bw"].add(record["pattern_bw"])
        coverage["root_class_labels_raw"].add(record["root_class_raw"])
        coverage["records_by_layer"][record["layer"]] += 1
    pattern_coverage_report = {
        abstract: {
            "record_count": values["record_count"],
            "distinct_roots": len(values["roots_bw"]),
            "distinct_lemma_patterns": len(values["lemma_patterns_bw"]),
            "distinct_concrete_patterns": len(values["concrete_patterns_bw"]),
            "distinct_root_class_labels": len(values["root_class_labels_raw"]),
            "records_by_layer": dict(sorted(values["records_by_layer"].items())),
        }
        for abstract, values in sorted(pattern_coverage.items())
    }
    sample_records = [
        {key: record[key] for key in (
            "source_file", "source_line", "root_bw", "root_class_raw",
            "lemma_bw", "form_field_raw", "pattern_abstract_bw", "pattern_lemma_bw", "pattern_bw",
            "gloss_en_raw", "layer", "class_raw",
        )}
        for record in all_records[:12]
    ]
    report = {
        "source_title": SOURCE_TITLE,
        "source_version": SOURCE_VERSION,
        "source_license": SOURCE_LICENSE,
        "scope": "MSA morphology data; not a Classical Arabic dictionary",
        "record_type": "morphology_lexeme_layer; not dictionary senses",
        "records_written": len(all_records),
        "distinct_roots_bw": len(roots),
        "distinct_root_lemma_pairs_bw": len(root_lemma_pairs),
        "distinct_root_lemma_pattern_gloss_groups": len(root_lemma_pattern_gloss),
        "records_by_layer": dict(sorted(layer_counts.items())),
        "distinct_root_class_labels_raw": len(root_classes),
        "top_root_class_labels_raw": root_classes.most_common(20),
        "root_class_inventory_raw": root_class_inventory_report,
        "root_class_interpretation_warning": (
            "ROOT_CLASS is a CAMeL positional matching specification, not a "
            "traditional Arabic root category. Preserve raw labels; do not map "
            "them directly to sound, hamzated, doubled, assimilated, hollow, "
            "defective, or lafif categories."
        ),
        "distinct_form_stem_values_raw": len({r["form_field_raw"] for r in all_records}),
        "top_form_stem_values_raw": Counter(r["form_field_raw"] for r in all_records).most_common(30),
        "distinct_pattern_abstract_values_raw": len(pattern_abstracts),
        "top_pattern_abstract_values_raw": pattern_abstracts.most_common(50),
        "representative_records_by_pattern_abstract_raw": pattern_samples,
        "pattern_abstract_coverage_raw": pattern_coverage_report,
        "top_pattern_lemma_values_raw": pattern_lemmas.most_common(30),
        "top_pattern_abstract_to_lemma_pairs_raw": [
            {"pattern_abstract_bw": abstract, "pattern_lemma_bw": lemma, "records": count}
            for (abstract, lemma), count in abstract_to_lemma_patterns.most_common(100)
        ],
        "top_pattern_abstract_values_by_layer_raw": abstract_by_layer,
        "top_lexical_class_values_raw": lexical_classes.most_common(20),
        "sample_records_raw": sample_records,
        "source_files": {
            layer: {"file": FILES[layer], "records": len(per_layer[layer])}
            for layer in FILES
        },
        "output_jsonl": str(output_path),
        "review_warning": (
            "Buckwalter fields are retained as source encodings. Pattern "
            "abstract/lemma distributions and representative records are audit "
            "data only; no traditional "
            "Form I-X mapping, weak-root classification, Arabic display "
            "transliteration, or Classical Arabic attestation is inferred."
        ),
    }
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    return report


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input-dir", type=Path, required=True,
                        help="Directory containing the three official CAMeL verb CSVs")
    parser.add_argument("--output", type=Path, required=True,
                        help="Output JSONL path (generated intermediate data)")
    parser.add_argument("--report", type=Path, required=True,
                        help="Output JSON coverage report")
    args = parser.parse_args()
    try:
        report = convert(args.input_dir, args.output, args.report)
    except (OSError, ValueError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1) from error
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
