# Crowdin ↔ Google Sheets Sync

[![CI](https://github.com/FomkaWyverno/Crowdin-GSheets-Sync/actions/workflows/ci.yml/badge.svg)](https://github.com/FomkaWyverno/Crowdin-GSheets-Sync/actions/workflows/ci.yml)
[![Java Version](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![Framework](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Crowdin](https://badges.crowdin.net/detroit-become-human-ua/localized.svg)](https://crowdin.com/project/detroit-become-human-ua)

[English](README.md) | **Українська**

Консольна програма на Java та Spring Boot для двосторонньої синхронізації та імпорту локалізації між **Google Sheets** та **Crowdin**.
У таблиці один запис перекладу займає кілька рядків, тому в програмі є власний парсер і крок порівняння (diff) для таких записів.
Використовується для локалізації гри Detroit: Become Human.

> Відсоток на бейджі Crowdin показує готовність лише тих матеріалів, які вже **додані на Crowdin**.
> Локалізація додається на платформу поступово, разом з контекстом, описом сцен та умовами відображення.

---

## Навіщо це потрібно

Усі дані локалізації зберігаються в Google Sheets, а перекладачам зручніше працювати в Crowdin. Коли локалізація розрослась, потрібно було:

1. Завантажити текст з таблиці в Crowdin, щоб його могли перекладати.
2. Повертати готові переклади з Crowdin назад у таблицю.

Складність у тому, що в таблиці **один запис займає кілька рядків**, тому звичайний імпорт CSV тут не працює.
Програма розбирає такі записи, порівнює їх з Crowdin і записує лише те, що змінилось.

---

## Можливості

* **Двостороння синхронізація (`/sync`):** оригінальний текст з таблиці йде в Crowdin, готові переклади з Crowdin повертаються в таблицю.
* **Синхронізація в один бік:** окремо `Sheets → Crowdin` (`/sync-crowdin`) та `Crowdin → Sheets` (`/sync-google-sheets`).
* **Імпорт перекладів з таблиці в Crowdin:** однопотоковий (`/import`) та багатопотоковий (`/async-import`).
* **Запис змін пакетом:** у Google Sheets надсилається один batch-запит лише зі зміненими діапазонами.
* **Попередження про розбіжність рядків:** якщо кількість рядків перекладу в Crowdin не збігається з таблицею, запис не змінюється, а в лог виводиться попередження.
* **Пропуск аркушів:** при першій зустрічі програма питає, чи синхронізувати аркуш, і запам'ятовує відповідь у `synchronize.sheets.json`.
* **Налаштовувана коренева тека Crowdin:** `/update-crowdin-dir`, `/update-crowdin-dir-title`.

---

## Як це працює

```mermaid
flowchart LR
    GS[(Google Sheets)] -->|читання аркушів| P[Parser: багаторядкові записи]
    P --> D[Crowdin: директорії та файли]
    CR[(Crowdin)] -->|переклади| F[Fetcher]
    F --> DIFF[TranslationDiffer]
    P --> DIFF
    DIFF -->|тільки змінені діапазони| B[Batch update]
    B --> GS
```

`/sync` виконує два етапи в такому порядку:

1. **Sheets → Crowdin:** синхронізуються директорії, потім файли.
2. **Crowdin → Sheets:** завантажуються переклади, `TranslationDiffer` порівнює їх з таблицею, і зміни записуються одним batch-запитом.

Якщо перший етап завершився помилкою, другий не запускається.

### Модулі

| Модуль | Призначення |
|:--|:--|
| `core-module` | CLI, команди, конфігурація, логіка синхронізації |
| `crowdin-api-module` | обгортка над Crowdin API |
| `shared-module` | спільні моделі та утиліти |

Детальніша документація: [`docs/`](./docs).

---

## Стек

* **Java 17+**, **Spring Boot 3.x** (DI, CLI-команди через власну анотацію `@ConsoleCommand`)
* **Crowdin:** `com.github.crowdin:crowdin-api-client-java`
* **Google Sheets:** `google-api-client`, `google-oauth-client-jetty`, `google-api-services-sheets`
* **Serialization:** `Jackson Databind`
* **Logging:** `Log4j2`
* **Тести:** `JUnit 5`, `Mockito`, `AssertJ`
* **Збірка:** `Maven` (multi-module), CI на `GitHub Actions`

---

## Збірка та запуск

```bash
git clone https://github.com/FomkaWyverno/Crowdin-GSheets-Sync.git
cd Crowdin-GSheets-Sync
mvn -B package
java -jar core-module/target/<назва-jar>.jar
```

> Збирати потрібно з **кореня** проєкту, не з окремого модуля.

### Конфігурація

При першому запуску програма створює порожні файли конфігурації в робочій теці. Заповніть їх:

| Файл | Призначення |
|:--|:--|
| `core-config.properties` | доступ до Crowdin (токен, ID проєкту) та ID таблиці Google Sheets |
| `sync-config.properties` | коренева тека та її заголовок у Crowdin |

Файли з токенами та ключами **не комітяться**, вони додані в `.gitignore`.

**Google Sheets:** використовується OAuth, при першому запуску відкриється браузер для авторизації.

---

## CLI-команди

Повний список у програмі: `/help`.

| Команда | Опис |
|:--|:--|
| `/sync` | Повна двостороння синхронізація (Crowdin ↔ Google Sheets). |
| `/sync-crowdin` | Синхронізація з таблиці в Crowdin: зміни в оригінальних реченнях та нові записи. |
| `/sync-google-sheets` | Синхронізація з Crowdin у таблицю: актуальні переклади. |
| `/async-import` | Багатопотоковий імпорт перекладів з таблиці в Crowdin. |
| `/import` | Однопотоковий імпорт перекладів з таблиці в Crowdin. |
| `/update-crowdin-dir` | Змінює кореневу теку в Crowdin. Шлях не може містити `\ / : * ? " < > \|`. Приклад: `/update-crowdin-dir 'Detroit Become Human'` |
| `/update-crowdin-dir-title` | Змінює заголовок кореневої теки. Приклад: `/update-crowdin-dir-title "Detroit: Become Human"` |
| `/help` | Виводить список команд з описом. |
| `/exit` | Завершує застосунок. |

---

## Тести

```bash
mvn test
```

Покрито:

* валідація шляху та команди `/update-crowdin-dir`, `/update-crowdin-dir-title`;
* `/help` (форматування, сортування, багаторядкові описи) та `/sync`;
* перетворення літер колонок у A1-нотації (`A`, `Z`, `AA`, `AAA`);
* `TranslationDiffer`: незмінні та змінені ключі, неправильна кількість рядків, невідомий аркуш;
* `SynchronizeSheetManager`: запит про пропуск аркуша, збереження рішення між запусками;
* оркестрація синхронізації: порядок кроків і поведінка при помилці.

CI на кожен пуш виконує `mvn verify` (збірка та тести).
