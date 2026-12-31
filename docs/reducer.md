# Technische Dokumentation – Reducer, Berechnungen und Sortierung

Dieser Teil der MapReduce-Pipeline umfasst die Zählung der distinkten Berufscodes, die optionale Durchschnittsbildung je Kalendermonat sowie die abschließende absteigende Sortierung.

## Übersicht der Klassen

| Klasse | Job / Phase | Aufgabe |
|---|---|---|
| `DistinctReduceClass` | Job 1 – Reduce | Zählt die verschiedenen Berufscodes je `Jahr-Monat` mithilfe eines `HashSet<String>`. |
| `AverageMapClass` | Job 2 (nur `month`) – Map | Entfernt das Jahr aus dem Key (`YYYY-MM` → `MM`) und gibt den Monatswert als `IntWritable` weiter. |
| `AverageReduceClass` | Job 2 (nur `month`) – Reduce | Berechnet pro Kalendermonat den Durchschnitt über alle Jahre (`Locale.ROOT` für Dezimalpunkt). |
| `SortMapClass` | Letzter Job – Map | Setzt die Kennzahl als `DoubleWritable`-Key, damit Hadoop nach ihr sortiert; der Value enthält die fertige Ausgabezeile. |
| `DescendingComparator` | Letzter Job – Shuffle/Sort | Dreht die Standardsortierung von `DoubleWritable` um (`Double.compare(b, a)`), sodass die höchsten Werte zuerst erscheinen. |
| `SortReduceClass` | Letzter Job – Reduce | Gibt die absteigend sortierten Einträge aus; bei Gleichstand sorgt ein `TreeSet<String>` für eine chronologische Reihenfolge. |

## Wichtige Designentscheidungen

* **Warum `HashSet` in `DistinctReduceClass`?** Im vorliegenden Datensatz gibt es pro Monat maximal 377 verschiedene Berufscodes. Diese Datenmenge passt problemlos in den Arbeitsspeicher. Durch `code.toString()` wird zudem verhindert, dass Hadoops Wiederverwendung von `Text`-Objekten die gespeicherten Werte überschreibt.
* **Warum kein Combiner bei `AverageReduceClass`?** Der Durchschnitt von Teildurchschnitten entspricht im Allgemeinen nicht dem Gesamtdurchschnitt. Daher darf die Durchschnittsbildung erst im Reducer erfolgen.
* **`Locale.ROOT` bei der Formatierung:** Stellt sicher, dass immer ein Punkt (z. B. `351.00`) als Dezimaltrennzeichen verwendet wird, unabhängig von den Spracheinstellungen der VM. Das ist notwendig, damit `SortMapClass` den Wert fehlerfrei mit `Double.parseDouble(...)` einlesen kann.
* **Warum ein eigener Sort-Job mit `DescendingComparator`?** Hadoop sortiert in der Shuffle-Phase ausschließlich nach dem Key. Da die gezählten bzw. gemittelten Werte erst nach dem Reduce feststehen, tauscht `SortMapClass` Key und Value. `DoubleWritable` deckt sowohl die Ganzzahlen (`yearmonth`) als auch die Kommazahlen (`month`) ab.
* **Tie-Breaker mit `TreeSet`:** Mehrere Monate können denselben Wert haben (z. B. `2022-01` und `2022-09` mit je 374). Das `TreeSet` in `SortReduceClass` sortiert diese Einträge deterministisch und chronologisch.

## Verifizierung mit Testdatensatz (`src/test/resources/test_reducer.csv`)

Zur gezielten Überprüfung von Distinct-Zählung, Wien-Filter, Durchschnittsbildung, absteigender Sortierung und Gleichstandsbehandlung wurde der kleine Testdatensatz `src/test/resources/test_reducer.csv` angelegt (10 Datensätze über die Monate `2019-01`, `2020-01` und `2019-02`, inklusive eines Wien-Eintrags `970-Wien` sowie doppelter Berufscodes):

* **Wien-Filter:** Der Datensatz `31.01.2019;970;970-Wien;777;Testberuf;5` wird ignoriert; Berufscode `777` taucht in der Zählung nicht auf.
* **Distinct (`yearmonth`):**
  * `2019-01`: `{254, 271}` → **2** (Code `254` kommt zweimal vor, wird aber nur einmal gezählt)
  * `2020-01`: `{254, 271, 301, 401}` → **4**
  * `2019-02`: `{254, 301}` → **2**
* **Erwartete Ausgabe (`yearmonth`, absteigend, Gleichstand chronologisch):**
  ```text
  2020-01	4
  2019-01	2
  2019-02	2

  ```

* **Durchschnitt (`month`):**
  * Januar: (2 + 4) / 2 = 3.00
  * Februar: 2 / 1 = 2.00

  ```text
  01    3.00
  02    2.00
  ```

## Testlauf auf der FH-VM

Der von Birgit erstellte Testdatensatz wurde von Oleh
in beiden Modi auf der FH-VM erfolgreich getestet.
Alle tatsächlichen Ergebnisse stimmen mit den erwarteten Werten überein.

![Reducer-Test](screenshots/reducer-test-success.png)