# Gruppe 9 – OffeneStellen #3

FH JOANNEUM – Software Design & Cloud Computing  
Big Data – Gruppenprojekt 1 (MapReduce)

## Aufgabenstellung

Ziel des Projekts ist es, mithilfe von Hadoop MapReduce zu ermitteln,
in welchen Monaten es außerhalb von Wien die größte Vielfalt an Berufen gibt.

Als Datengrundlage dient die Datei `data/offene_stellen.csv` aus dem [BigData-Kursrepository](https://github.com/Woberegger/BigData).

- Datensätze aus Wien (RGSCode beginnt mit 9) werden ignoriert.
- Jahr, Monat und Berufscode werden aus den Daten extrahiert.
- Die Anzahl der unterschiedlichen Berufscodes wird ermittelt.
- Die Ergebnisse werden absteigend sortiert.

Über Kommandozeilenparameter stehen zwei Auswertungsmodi zur Verfügung:

- `yearmonth` – Anzahl unterschiedlicher Berufe pro Jahr und Monat.
- `month` – Durchschnittliche Anzahl unterschiedlicher Berufe pro
  Kalendermonat über mehrere Jahre (saisonaler Trend).

## Team und Aufgabenverteilung

| Teammitglied | Aufgabenbereich | Branch |
|---|---|---|
| Oleh Haievyi | Mapper, CSV-Validierung, Wien-Filterung, finale Integration und Tests auf der FH-VM | `feature/oleh-mapper` |
| Birgit Justine Schuster | Überprüfung von Reducer, Average und Sort, zusätzlicher Testdatensatz, technische Dokumentation und Ergebnisinterpretation | `feature/birgit-reducer` |
| Ali Reza Shirzad | Architektur, initiale MapReduce-Implementierung, Driver, Gradle-Build und Tests | `feature/reza-driver` |

## Lösungsweg

1. CSV-Datei einlesen und relevante Daten extrahieren.
2. Datensätze aus Wien herausfiltern.
3. Unterschiedliche Berufscodes pro Jahr und Monat ermitteln.
4. Je nach Auswertungsmodus die monatlichen Durchschnittswerte berechnen.
5. Ergebnisse absteigend sortieren und ausgeben.

## Technologien

- Java 11 (Kompatibilität)
- Apache Hadoop 3.5.0
- HDFS
- MapReduce
- Gradle
- Git / GitHub

## Build und Ausführung

### JAR-Datei erstellen

```bash
bash ./gradlew clean jar
```

Die erstellte JAR-Datei befindet sich unter `build/libs/`.

### Auswertungsmodus yearmonth

```bash
hadoop jar jar/OffeneStellen-1.0.jar \
  /input/offene_stellen.csv \
  /output/gr9-yearmonth yearmonth
```

### Auswertungsmodus month

```bash
hadoop jar jar/OffeneStellen-1.0.jar \
  /input/offene_stellen.csv \
  /output/gr9-month month
```

Die Ein- und Ausgabepfade sind an die jeweilige Hadoop-Umgebung anzupassen.
Die Ausgabeverzeichnisse dürfen vor der Ausführung noch nicht existieren.

## Projektdokumentation

- [Finaler Gruppenbericht (PDF)](doku/Bericht_Gruppenarbeit1.pdf)
- [Anleitung zur Ausführung](doku/Anleitung_VM_und_Abgabe.md)
- [Gruppenmitglieder](doku/namen.txt)

- [Mapper und CSV-Verarbeitung](docs/mapper.md)
- [Reducer, Berechnungen und Sortierung](docs/reducer.md)
- [Referenzergebnisse](docs/reference-results.md)
- [Ergebnisinterpretation](docs/interpretation.md)

## Ergebnisse

Beide Auswertungsmodi wurden erfolgreich auf der FH-VM mit Hadoop
im Local-Modus und HDFS getestet.

| Kennzahl | Ergebnis |
|---|---:|
| Verarbeitete Datensätze außerhalb von Wien | 463.396 |
| Ignorierte Datensätze aus Wien | 50.751 |
| Ausgewertete Jahr-Monat-Zeiträume | 47 |
| Höchste Anzahl unterschiedlicher Berufe (September 2021) | 377 |
| Höchster Monatsdurchschnitt (September) | 359,00 |

### Output-Dateien

- [Jahr und Monat](output/output_yearmonth.txt)
- [Durchschnitt pro Kalendermonat](output/output_month.txt)

### Exportierte JAR-Datei

- [OffeneStellen-1.0.jar](jar/OffeneStellen-1.0.jar)

## Funktionstests und Build

### Erfolgreicher Mapper-Test

![Mapper-Test](docs/screenshots/mapper-test-success.png)

### Erfolgreicher Gradle-Build

![Gradle-Build](docs/screenshots/build-success.png)

### Java-11-Kompatibilität und JAR-Verifikation

![JAR-Verifikation](docs/screenshots/jar-verification.png)

### Integrationstest beider Modi

![Integrationstest](docs/screenshots/integration-test-success.png)

### Ergebnisse mit dem vollständigen Datensatz

![Ergebnisse](docs/screenshots/full-dataset-results.png)

### Zusätzlicher Reducer-Test

![Reducer-Test](docs/screenshots/reducer-test-success.png)