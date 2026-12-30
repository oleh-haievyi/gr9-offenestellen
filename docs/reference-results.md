# Referenzergebnisse

Die folgenden Werte wurden für den späteren Vergleich
mit den Hadoop-MapReduce-Ergebnissen unabhängig ermittelt.

## Jahr und Monat – Top 5

| Zeitraum | Unterschiedliche Berufe |
|---|---:|
| 2021-09 | 377 |
| 2022-09 | 374 |
| 2022-01 | 374 |
| 2022-07 | 372 |
| 2022-02 | 372 |

## Durchschnitt pro Kalendermonat

| Monat | Durchschnitt |
|---|---:|
| September | 359.00 |
| Juli | 356.00 |
| Februar | 355.00 |
| August | 354.75 |
| November | 354.75 |
| Oktober | 354.00 |
| Juni | 352.00 |
| Januar | 351.00 |
| März | 350.00 |
| Mai | 348.75 |
| April | 347.75 |
| Dezember | 347.33 |

Die Werte dienen als Referenz für die späteren
Integrationstests und sind noch keine Hadoop-Ausgabe.

## Testdatensatz

Datei: `src/test/resources/offene_stellen_test.csv`

Der Testdatensatz enthält 12 Datensätze:

- 9 gültige Datensätze außerhalb von Wien
- 2 Datensätze aus Wien
- 1 Datensatz mit ungültigem Datum

### Erwartete Ergebnisse

| Zeitraum | Unterschiedliche Berufe |
|---|---:|
| 2020-01 | 3 |
| 2019-01 | 2 |
| 2020-02 | 2 |
| 2019-02 | 1 |

| Monat | Durchschnitt |
|---|---:|
| Januar | 2.5 |
| Februar | 1.5 |
