# Лабораторна робота №2 — Gradle та Java Collections Framework

**Дисципліна:** Технології розробки на платформі Java (КПІ ім. Ігоря Сікорського)  
**Виконав:** Антон Зайцев ІО-46  
**Пакет:** `ua.kpi.comsys.collections`

---

## 1. Опис проєкту

Проєкт реалізує **аналізатор логів вебсервера (`LogAnalyzer`)** у форматі **Common Log Format (CLF)** із використанням стандартних колекцій `java.util.*` та системи збірки **Gradle** (Kotlin DSL + **Version Catalogs**).

Основні можливості класу `LogAnalyzer`:
* `Set<String> getUniqueIps(List<String> logLines)` — виділяє та повертає множину унікальних коректних IP-адрес із записів формату Common Log Format, ігноруючи `null` та невалідні рядки;
* `List<String> getTopIps(List<String> logLines, int topN)` — підраховує частоту запитів за кожною IP-адресою та повертає `topN` найчастіших адрес, відсортованих за спаданням частоти, а при однаковій частоті (tie-breaking) — лексикографічно за зростанням.

---

## 2. Розрахунок варіанта

Згідно з методичними вказівками, варіант визначається остачею від ділення номера залікової книжки на 3:

$$V = N \bmod 3$$

де $N = 4602$ — номер залікової книжки студента групи ІО-46:

$$V = 4602 \bmod 3 = 0$$

**Обраний варіант:** **V = 0 — Аналізатор логів серверів**.

---

## 3. Структура проєкту

```text
├── build.gradle.kts
├── settings.gradle.kts
├── README.md
├── gradle
│   ├── libs.versions.toml
│   └── wrapper
│       └── gradle-wrapper.properties
└── src
    ├── main/java/ua/kpi/comsys/collections
    │   └── LogAnalyzer.java
    └── test/java/ua/kpi/comsys/collections
        └── LogAnalyzerTest.java
```

---

## 4. Інструкція із запуску тестів

### Вимоги
* **JDK 21** або новіша версія
* **Gradle 8.12+** (або Gradle Wrapper `./gradlew`)

### Ініціалізація Gradle Wrapper (якщо файли `gradlew` ще не згенеровані)

```bash
gradle wrapper
```

### Збірка проєкту та запуск юніт-тестів (JUnit 5)

```bash
./gradlew test
```

Повна збірка з перевіркою всіх завдань:

```bash
./gradlew build
```
