# Qabas source and integration audit

Audit date: 8 November 2026

## What the official project says

Qabas is maintained by SinaLab at Birzeit University. The university's launch announcement describes approximately 58,000 lemmas: about 45,000 nominal, 12,500 verbal, and 500 function-word lemmas. Entries are linked to 110 lexicons and 12 morphologically annotated corpora (about two million tokens).

Official pages:

- Qabas: https://sina.birzeit.edu/qabas
- About and download information: https://sina.birzeit.edu/qabas/about
- Birzeit University launch announcement (13 August 2024): https://www.birzeit.edu/en/news/birzeit-university-launches-qabas-open-source-lexicographic-database-arabic
- SinaLab resources catalogue: https://sina.birzeit.edu/resources/index.html

The Qabas About page states that Qabas is licensed under Creative Commons Attribution-NoDerivatives 4.0 International (CC BY-ND 4.0). It permits commercial and noncommercial use, but says a modified version must not be distributed. It also requires the authors' names and the relevant Qabas article to be displayed prominently whenever the resource is used.

The About page further explains that source dictionaries are identified for each Qabas entry, and that Qabas shares its own lexical entries, morphological properties, and links rather than reproducing the underlying copyright-protected dictionary contents. Therefore, a Qabas lemma/link is not the same thing as a redistributable definition from one of its linked dictionaries.

## Judhur fit

Qabas is a strong candidate for broad lemma discovery and cross-lexicon linking. Its verbal-lemma coverage could complement the current small Academy-reviewed lexical layer. It does not replace:

- the CAMeL MSA morphology resource;
- the Qur'anic Arabic Corpus annotations;
- direct verification against classical dictionaries and sarf references.

Qabas records must retain Qabas provenance and must not be relabeled as Classical Arabic merely because a lemma links to a classical dictionary.

## Rights decision: pending clarification

Do not download, transform, or bundle Qabas data into Judhur yet.

The CC BY-ND 4.0 notice is not a blanket prohibition on all use. However, Judhur's intended pipeline would likely map fields, normalize search keys, split or combine records, and generate a new SQLite/JSON asset. We should not assume that distributing such a transformed dataset is permitted under NoDerivatives.

Before implementation, obtain written clarification from SinaLab/Birzeit covering these exact intended uses:

1. Download the Qabas dataset through its official process for local, offline use.
2. Convert its records into Judhur's internal schema and generate a searchable SQLite/JSON asset.
3. Distribute that asset inside a free Android application, while retaining prominent Qabas attribution and the required article citation.
4. Whether unchanged Qabas records may instead be redistributed as a separate, clearly identified data asset inside the APK, and what counts as an adaptation for their purposes.
5. Whether any additional conditions apply to the download form, dataset version, API, or source-level records.

Until clarification is obtained, Qabas remains a research candidate only. Do not scrape the website or reverse-engineer a download endpoint to bypass the official download process.

## Integration options after clarification

- **Permission for transformed offline integration:** build a dedicated Qabas adapter, preserve original Qabas identifiers and source links, retain source attribution at the point of use and in the app's notices, and keep Qabas-origin records distinguishable from Academy-reviewed entries.
- **Permission only for unchanged redistribution:** package the original dataset separately, do not normalize or rewrite its records, and build a read-only adapter that indexes it at runtime only if that does not create a distributed derivative. Confirm this design with Birzeit first.
- **No redistribution permission:** use Qabas only as an online research/reference source if its terms permit that use; do not cache or ship its data. Continue with independently licensed sources for offline lexical coverage.

## Current conclusion

Qabas is worth pursuing, but it is not yet an approved input to Judhur's distributable offline database. The next source task is a permission/terms clarification, not an importer. The generic lexical CSV validator can be developed independently of Qabas and is now part of the repository.
