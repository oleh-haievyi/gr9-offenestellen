
# Datenverarbeitung und Mapper

**Verantwortlich:** Oleh Haievyi

## Lösungsweg

Die Klasse `OffeneStellenMapper` liest die CSV-Datei zeilenweise ein.
Als Trennzeichen wird ein Semikolon verwendet.

Für die Verarbeitung werden drei Spalten benötigt:

- Datum
- RGSCode
- Berufscode

Die Kopfzeile und unvollständige Datensätze werden ignoriert.
Datensätze aus Wien werden anhand des RGSCode ausgeschlossen.

Das Datum wird in das Format `YYYY-MM` umgewandelt.
Anschließend werden Jahr und Monat als Key und der Berufscode
als Value an den Reducer weitergegeben.

### Beispiel

Input: `31.01.2019;101;101-Eisenstadt;254;...;1`

Output:

- Key: `2019-01`
- Value: `254`

## Überprüfung

Der Mapper wurde erfolgreich mit Java-11-Kompatibilität kompiliert.
Die Überprüfung des erzeugten Bytecodes ergab Major Version 55.

Die vollständige funktionale Überprüfung erfolgt nach der
Integration mit dem Reducer und Driver.

## Funktionstest auf der FH-VM

Der Mapper wurde mit einem Map-only Job unter Hadoop 3.5.0
im LocalJobRunner-Modus mit HDFS erfolgreich getestet.

| Counter | Erwartet | Erhalten |
|---|---:|---:|
| Map input records | 13 | 13 |
| Map output records | 9 | 9 |
| InvalidRows | 1 | 1 |
| ViennaRows | 2 | 2 |

Die Ausgabedaten entsprechen den erwarteten Key-Value-Paaren.
Der Funktionstest wurde erfolgreich abgeschlossen.

### Screenshot des Funktionstests

![Erfolgreicher Mapper-Test unter Hadoop mit HDFS](screenshots/mapper-test-success.png)
