# Crowdin Google Sheet Sync Tool

Платформа для двосторонньої автоматизованої синхронізації та імпорту локалізації між **Google Sheet** та **Crowdin**.

[![Java Version](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![Framework](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)

[![Crowdin](https://badges.crowdin.net/detroit-become-human-ua/localized.svg)](https://crowdin.com/project/detroit-become-human-ua)

> **Примітка щодо прогресу локалізації:**
> 
> Наведений вище відсоток локалізації відображає готовність перекладу Detroit: Become Human.
>
> Показує готовність перекладу тих матеріалу, які вже **додані на Crowdin**. Ми додаємо локалізацією на платформу поступово - разом з контекстом, описом сцен та умовами відображення.

---

## Можливості

* **Багатопотоковий / Асинхроний імпорт:** Прискорене завантаженння великих массивіх даних без блокування основних потоку.
* **Двостороння синхронізація (`/sync`):** Автоматична синхронізація між новим текстом та перекладом між Google Sheets та Crowdin.
* **Гнучке управління директоріями Crowdin:** Можливість встановити кореневу теку для локалізації яка привязана до Google Sheets.
* **CLI Інтерфейс:** Зручне управління через консольні команди.

---

## Стек

* **Framework:** `Spring Boot` (Spring Context)
* **Crowding Integration:** `com.github.crowdin:crowdin-api-client-java`
* **Google Sheets Integration:** `com.google.apis:google-api-services-sheets`
* **Data Processing & Serialization:** `Jackson Databind` (JSON), `Apache Common CSV`
* **Testing:** `JUnit 5`

---

## Доступні CLI Команди

Для перегляду повного списку у програмі використовуйте `/help`.


| Команда                     | Опис                                                                                                                                                    |
|:----------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------|
| `/sync`                     | Повна двостороння синхронізація (Crowdin <-> Google Sheets).                                                                                            |
| `/sync-crowdin`             | Синхронізувати `Crowdin` з `Google Sheets` отримує зміни у оригінальних реченнях, чи нові переклади.                                                    |
| `/sync-google-sheets`       | Синхронізувати `Google Sheets` з `Crowdin` отримує актуальний переклад з сервісу.                                                                       |
| `/async-import`             | Асинхроний (багатопотоковий) імпорт перекладів з `Google Sheets` до `Crowdin`.                                                                          |
| `/import`                   | Однопотоковий імпорт перекладів з `Google Sheets` до `Crowdin`.                                                                                         |
| `/update-crowdin-dir`       | Зміна кореневого шляху директорії в Crowdin для конфігу. *(Шлях не повинен містити спецсимволів)* Приклад: `/update-crowdin-dir 'Detroit Become Human'` |
| `/update-crowdin-dir-title` | Оновлення заголовка (Title) кореневої теки в Crowdin.                                                                                                   |
| `/help`                     | Вивести список усіх команд та їхній опис.                                                                                                               |
| `/exit`                     | Коректно завершити застосунок.                                                                                                                          |