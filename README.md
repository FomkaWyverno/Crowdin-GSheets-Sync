# Crowdin ↔ Google Sheets Sync

[![CI](https://github.com/FomkaWyverno/Crowdin-GSheets-Sync/actions/workflows/ci.yml/badge.svg)](https://github.com/FomkaWyverno/Crowdin-GSheets-Sync/actions/workflows/ci.yml)
[![Java Version](https://img.shields.io/badge/Java-20%2B-orange.svg)](https://www.oracle.com/java/)
[![Framework](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Crowdin](https://badges.crowdin.net/detroit-become-human-ua/localized.svg)](https://crowdin.com/project/detroit-become-human-ua)

**English** | [Українська](README.uk.md)

A CLI tool built with Java and Spring Boot. It syncs localization data between **Google Sheets** and **Crowdin** in both directions.
In the sheet, one translation entry is spread across several rows, so the tool has a custom parser and a diff step for it.
It is used to localize the game Detroit: Become Human.

> The percentage on the Crowdin badge shows the progress only for the content that is **already added to Crowdin**.
> The localization is added to the platform step by step, together with context, scene descriptions, and display conditions.

---

## Why this tool exists

All localization data is stored in Google Sheets, but translators prefer to work in Crowdin. When the localization grew, we needed to:

1. Upload the text from the sheet to Crowdin, so translators can work on it.
2. Bring the finished translations from Crowdin back to the sheet.

The problem is that in the sheet **one entry takes several rows**, so a regular CSV import does not work.
The tool parses such entries, compares them with Crowdin, and writes only what has changed.

---

## Features

* **Two-way sync (`/sync`):** the source text goes from the sheet to Crowdin, and the finished translations come back from Crowdin to the sheet.
* **One-way sync:** `Sheets → Crowdin` (`/sync-crowdin`) and `Crowdin → Sheets` (`/sync-google-sheets`) can run separately.
* **Import from the sheet to Crowdin:** single-threaded (`/import`) and multi-threaded (`/async-import`).
* **Batch update:** only the changed ranges are sent to Google Sheets, in one batch request.
* **Line count warning:** if a translation in Crowdin has a different number of lines than the sheet, the entry is not changed and a warning is written to the log.
* **Sheet skipping:** when the tool sees a new sheet, it asks whether to sync it and saves the answer to `synchronize.sheets.json`.
* **Configurable Crowdin root directory:** `/update-crowdin-dir`, `/update-crowdin-dir-title`.

---

## How it works

```mermaid
flowchart LR
    GS[(Google Sheets)] -->|read sheets| P[Parser: multi-row entries]
    P --> D[Crowdin: directories and files]
    CR[(Crowdin)] -->|translations| F[Fetcher]
    F --> DIFF[TranslationDiffer]
    P --> DIFF
    DIFF -->|changed ranges only| B[Batch update]
    B --> GS
```

The `/sync` command has two steps:

1. **Sheets → Crowdin:** directories are synced first, then files.
2. **Crowdin → Sheets:** translations are downloaded, `TranslationDiffer` compares them with the sheet, and the changes are written in one batch request.

If the first step fails, the second step does not start.

### Modules

| Module | Purpose |
|:--|:--|
| `core-module` | CLI, commands, configuration, sync logic |
| `crowdin-api-module` | wrapper around the Crowdin API |
| `shared-module` | shared models and utilities |

More documentation: [`docs/`](./docs).

---

## Tech stack

* **Java 17+**, **Spring Boot 3.x** (DI, CLI commands with a custom `@ConsoleCommand` annotation)
* **Crowdin:** `com.github.crowdin:crowdin-api-client-java`
* **Google Sheets:** `google-api-client`, `google-oauth-client-jetty`, `google-api-services-sheets`
* **Serialization:** `Jackson Databind`
* **Logging:** `Log4j2`
* **Tests:** `JUnit 5`, `Mockito`, `AssertJ`
* **Build:** `Maven` (multi-module), CI with `GitHub Actions`

---

## Build and run

```bash
git clone https://github.com/FomkaWyverno/Crowdin-GSheets-Sync.git
cd Crowdin-GSheets-Sync
mvn -B package
java -jar core-module/target/<jar-name>.jar
```

> Build from the **root** of the project, not from a single module.

### Configuration

On the first launch, the program creates empty config files in the working directory. Fill them in:

| File | Purpose |
|:--|:--|
| `core-config.properties` | Crowdin access (token, project ID) and the Google Sheets spreadsheet ID |
| `sync-config.properties` | Crowdin root directory and its title |

Files with tokens and keys are **not committed**: they are listed in `.gitignore`.

**Google Sheets:** the tool uses OAuth. A browser window opens for authorization on the first launch.

---

## CLI commands

The full list is available in the program: `/help`.

| Command | Description |
|:--|:--|
| `/sync` | Full two-way sync (Crowdin ↔ Google Sheets). |
| `/sync-crowdin` | Sync from the sheet to Crowdin: changed source sentences and new entries. |
| `/sync-google-sheets` | Sync from Crowdin to the sheet: up-to-date translations. |
| `/async-import` | Multi-threaded import of translations from the sheet to Crowdin. |
| `/import` | Single-threaded import of translations from the sheet to Crowdin. |
| `/update-crowdin-dir` | Changes the root directory in Crowdin. The path cannot contain `\ / : * ? " < > \|`. Example: `/update-crowdin-dir 'Detroit Become Human'` |
| `/update-crowdin-dir-title` | Changes the title of the root directory. Example: `/update-crowdin-dir-title "Detroit: Become Human"` |
| `/help` | Prints all commands with descriptions. |
| `/exit` | Exits the application. |

---

## Tests

```bash
mvn test
```

What is covered:

* path validation and the `/update-crowdin-dir` and `/update-crowdin-dir-title` commands;
* `/help` (formatting, sorting, multi-line descriptions) and `/sync`;
* column letter conversion in A1 notation (`A`, `Z`, `AA`, `AAA`);
* `TranslationDiffer`: unchanged and changed keys, wrong line count, unknown sheet;
* `SynchronizeSheetManager`: asking to skip a sheet and saving the decision between runs;
* sync orchestration: order of steps and behavior on errors.

CI runs `mvn verify` (build and tests) on every push.
