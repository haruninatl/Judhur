# جُذُور — Judhur

**Arabic Roots & Morphology**

Judhur is a native Android study app for exploring Arabic roots, word patterns (أوزان), and relationships between words. It is a separate project from Hadiqat.

## Current starter features

- Root explorer with a small sample set of roots
- Related-word cards showing Arabic forms, patterns, and introductory glosses
- Pattern reference for a few common forms
- Simple root-recognition practice
- Arabic-first display with a restrained purple visual identity

## Important scope notes

The current entries are a small learning/demo set, not a comprehensive or authoritative lexicon. Pattern labels and glosses are introductory aids; actual word meanings depend on established usage and context. Future dictionary expansion should use sources whose licensing permits redistribution, with source attribution recorded for each entry.

## Build

Open this repository in Android Studio (current stable version recommended) and allow Gradle sync to complete. The project uses Kotlin, Jetpack Compose, Material 3, and Java 17. Application ID: `com.judhur.app`.

## Planned next steps

1. Verify the starter project builds and runs on an Android device.
2. Separate lexical data from the UI and add source/provenance metadata.
3. Improve root normalization and word search.
4. Build and test the morphology engine, including weak and irregular roots.
5. Expand the verified lexicon and add study/export features.
