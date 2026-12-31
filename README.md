
# Gruppe 9 – OffeneStellen #3

FH JOANNEUM – Software Design & Cloud Computing  
Big Data – Gruppenprojekt 1 (MapReduce)

## Aufgabenstellung

Ziel des Projekts ist es, mithilfe von Hadoop MapReduce zu ermitteln,
in welchen Monaten es außerhalb von Wien die größte Vielfalt an
Berufen gibt.

Als Datengrundlage dient die Datei `offene_stellen.csv`.

- Datensätze aus Wien (RGSCode beginnt mit 9) werden ignoriert.
- Jahr, Monat und BerufsCode werden aus den Daten extrahiert.
- Die Anzahl der unterschiedlichen Berufscodes wird ermittelt.
- Die Ergebnisse werden absteigend sortiert.

Über Kommandozeilenparameter sollen zwei Auswertungen möglich sein:

1. Anzahl der unterschiedlichen Berufe pro Jahr und Monat.
2. Durchschnittliche Anzahl der unterschiedlichen Berufe pro
   Kalendermonat über mehrere Jahre (saisonaler Trend).

## Aufgabenverteilung

| Teammitglied | Aufgabenbereich | Branch |
|---|---|---|
| Oleh | CSV-Verarbeitung, Datenfilterung und Mapper | `feature/oleh-mapper` |
| Birgit | Reducer, Berechnungen und Sortierung | `feature/birgit-reducer` |
| Reza | Driver, Integration, JAR-Erstellung und Tests | `feature/reza-driver` |

## Geplanter Lösungsweg

1. CSV-Datei einlesen und relevante Daten extrahieren.
2. Datensätze aus Wien herausfiltern.
3. Unterschiedliche Berufscodes pro Jahr und Monat ermitteln.
4. Je nach Auswertungsmodus die monatlichen Durchschnittswerte berechnen.
5. Ergebnisse absteigend sortieren und ausgeben.

## Technologien

- Java 11 (Kompatibilität)
- Apache Hadoop
- MapReduce
- Gradle
- Git / GitHub

## Projektdokumentation

Jedes Teammitglied dokumentiert seinen eigenen Aufgabenbereich
und Lösungsweg. Die Dokumentation wird nach der Integration
der einzelnen Komponenten ergänzt.

## Ergebnisse

Werden nach der Ausführung und Überprüfung der MapReduce-Jobs ergänzt.

## Funktionstest und Build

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
