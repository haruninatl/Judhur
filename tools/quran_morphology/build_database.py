#!/usr/bin/env python3
"""Build a searchable SQLite database from the unchanged QAC v0.4 source."""
from collections import defaultdict
from pathlib import Path
import json
import re
import sqlite3
import sys

from validate_morphology import SOURCE, validate, read_source

ROOT = Path(__file__).resolve().parent
OUTPUT = ROOT.parents[1] / "app" / "src" / "main" / "assets" / "quranic_morphology.db"

def build(source=SOURCE, output=OUTPUT):
    stats = validate(source)
    _, rows = read_source(source)
    words = defaultdict(list)
    for row in rows:
        chapter, verse, word, segment, form, tag, feature_text = row
        features = feature_text.split("|")
        parsed = {}
        for feature in features:
            if ":" in feature and not feature.startswith("("):
                key, value = feature.split(":", 1)
                parsed.setdefault(key, []).append(value)
        words[(chapter, verse, word)].append({
            "segment": segment,
            "form": form,
            "tag": tag,
            "features": features,
            "parsed": parsed,
        })

    output = Path(output)
    output.parent.mkdir(parents=True, exist_ok=True)
    if output.exists():
        output.unlink()
    db = sqlite3.connect(output)
    try:
        db.executescript("""
            PRAGMA journal_mode=DELETE;
            PRAGMA synchronous=FULL;
            CREATE TABLE metadata (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            );
            CREATE TABLE quran_word (
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                word INTEGER NOT NULL,
                segment_count INTEGER NOT NULL,
                buckwalter TEXT NOT NULL,
                root TEXT,
                lemma TEXT,
                lemma_key TEXT,
                pos TEXT,
                PRIMARY KEY (chapter, verse, word)
            );
            CREATE TABLE quran_segment (
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                word INTEGER NOT NULL,
                segment INTEGER NOT NULL,
                form TEXT NOT NULL,
                tag TEXT NOT NULL,
                segment_type TEXT,
                features TEXT NOT NULL,
                root TEXT,
                lemma TEXT,
                pos TEXT,
                PRIMARY KEY (chapter, verse, word, segment),
                FOREIGN KEY (chapter, verse, word)
                    REFERENCES quran_word(chapter, verse, word)
            );
            CREATE INDEX idx_word_root ON quran_word(root);
            CREATE INDEX idx_word_lemma ON quran_word(lemma);
            CREATE INDEX idx_word_lemma_key ON quran_word(lemma_key);
            CREATE INDEX idx_word_pos ON quran_word(pos);
            CREATE INDEX idx_segment_root ON quran_segment(root);
            CREATE INDEX idx_segment_lemma ON quran_segment(lemma);
        """)
        word_rows, segment_rows = [], []
        for (chapter, verse, word), parts in sorted(words.items()):
            stem = next((p for p in parts if "STEM" in p["features"]), parts[0])
            root = (stem["parsed"].get("ROOT") or [None])[0]
            lemma = (stem["parsed"].get("LEM") or [None])[0]
            lemma_key = re.sub(r"[aiuFNK~o]", "", lemma).replace("`", "A") if lemma else None
            pos = (stem["parsed"].get("POS") or [None])[0]
            word_rows.append((
                chapter, verse, word, len(parts),
                "".join(p["form"] for p in parts), root, lemma, lemma_key, pos
            ))
            for part in parts:
                parsed = part["parsed"]
                segment_type = next(
                    (f for f in part["features"] if f in ("PREFIX", "STEM", "SUFFIX")),
                    None
                )
                segment_rows.append((
                    chapter, verse, word, part["segment"], part["form"], part["tag"],
                    segment_type, "|".join(part["features"]),
                    (parsed.get("ROOT") or [None])[0],
                    (parsed.get("LEM") or [None])[0],
                    (parsed.get("POS") or [None])[0],
                ))
        db.executemany("INSERT INTO quran_word VALUES (?,?,?,?,?,?,?,?,?)", word_rows)
        db.executemany("INSERT INTO quran_segment VALUES (?,?,?,?,?,?,?,?,?,?,?)", segment_rows)
        metadata = {
            "source": "Quranic Arabic Corpus",
            "version": "0.4",
            "copyright": "Copyright (C) 2011 Kais Dukes",
            "license": "GNU General Public License",
            "source_url": "https://corpus.quran.com/",
            "source_file": "quranic-corpus-morphology-0.4.txt",
            "source_file_must_remain_unchanged": "true",
            **{k: str(v) for k, v in stats.items()},
        }
        db.executemany("INSERT INTO metadata VALUES (?,?)", sorted(metadata.items()))
        db.commit()
        actual_words = db.execute("SELECT COUNT(*) FROM quran_word").fetchone()[0]
        actual_segments = db.execute("SELECT COUNT(*) FROM quran_segment").fetchone()[0]
        if actual_words != stats["words"] or actual_segments != stats["records"]:
            raise RuntimeError("Database row counts do not match validated source")
        integrity = db.execute("PRAGMA integrity_check").fetchone()[0]
        if integrity != "ok":
            raise RuntimeError(f"SQLite integrity check failed: {integrity}")
    finally:
        db.close()
    print(f"Built {output} ({stats['words']} words, {stats['records']} segments)")

if __name__ == "__main__":
    source = Path(sys.argv[1]) if len(sys.argv) > 1 else SOURCE
    output = Path(sys.argv[2]) if len(sys.argv) > 2 else OUTPUT
    build(source, output)
