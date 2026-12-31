# Datenverarbeitung und Mapper

**Verantwortlich:** Oleh Haievyi

## Lösungsweg

Die Klasse `DistinctMapClass` liest die CSV-Datei zeilenweise ein.
Als Trennzeichen wird ein Semikolon verwendet.

Für die Verarbeitung werden drei Spalten benötigt:

- Datum
- RGSCode
- Berufscode

Die Kopfzeile und ungültige Datensätze werden ignoriert.
Datensätze aus Wien werden anhand des RGSCode ausgeschlossen.

Das Datum wird mit `LocalDate` überprüft und anschließend
in das Format `YYYY-MM` umgewandelt.

Jahr und Monat werden als Key und der Berufscode als Value ausgegeben.

## Beispiel

Input: `31.01.2019;101;101-Eisenstadt;254;...;1`

Output:

- Key: `2019-01`
- Value: `254`

## Combiner

Die Klasse `DistinctCombineClass` entfernt doppelte Berufscodes
pro Monat mithilfe eines HashSet bereits vor der Shuffle-Phase.
Die endgültige Zählung erfolgt im Reducer.

## Funktionstest auf der FH-VM

Der ursprüngliche Mapper-Prototyp `OffeneStellenMapper`
wurde zunächst separat mit einem Map-only Job getestet.

| Counter | Erwartet | Erhalten |
|---|---:|---:|
| Map input records | 13 | 13 |
| Map output records | 9 | 9 |
| InvalidRows | 1 | 1 |
| ViennaRows | 2 | 2 |

![Mapper-Test](screenshots/mapper-test-success.png)

Die Datumsvalidierung und CSV-Verarbeitung wurden anschließend
in `DistinctMapClass` integriert.

Die finale Implementierung wurde mit Java-11-Kompatibilität
kompiliert und in beiden Auswertungsmodi erfolgreich auf
der FH-VM getestet.

![Integrationstest](screenshots/integration-test-success.png)