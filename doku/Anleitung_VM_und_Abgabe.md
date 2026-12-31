# Gruppenarbeit 1 – OffeneStellen #3: vom Projekt zur Abgabe

Fällig: **Do 31.12.2026, 23:59**, nur eine Abgabe pro Gruppe. 📸 = Screenshot für den Bericht.

> **Schnellster Weg:** Das fertige JAR liegt im Repo unter `jar/OffeneStellen-1.0.jar`. Wer nichts am Code ändert, kann Schritt 1 und 2 überspringen und in Schritt 3 dieses JAR kopieren.
>
> `bigdata` steht in den Befehlen für die eigene VM, also z. B. `student@<IP der VM>` einsetzen. Ausgeführt wird auf der VM als `hduser`.

## 1 Projekt öffnen (Windows)

1. Repo klonen oder auf GitHub mit **Code → Download ZIP** laden und entpacken.
2. IntelliJ: **File → Open** → Ordner mit der `build.gradle` → als Gradle-Projekt öffnen.
3. Falls „Project JDK is misconfigured“ erscheint: **Setup SDK → 17**, wie bei Übung 3.

## 2 JAR bauen

Im IntelliJ-Terminal:

```powershell
.\gradlew.bat clean jar
tar -tf build\libs\OffeneStellen-1.0.jar
```

Erwartet: **BUILD SUCCESSFUL** und 10 `.class`-Dateien unter `at/fhj/`. 📸

*Warum JDK 17, wenn Java 11 verlangt ist?* Das JDK darf neuer sein. In `build.gradle` steht `VERSION_11`, dadurch entsteht Java-11-Bytecode. Der läuft auch auf der VM mit Java 17.

> Falls der Build nicht klappt: Das fertige JAR unter `jar\` verwenden.

## 3 JAR und Daten auf die VM kopieren

```powershell
scp build\libs\OffeneStellen-1.0.jar bigdata:/tmp/
```

Die CSV liegt in der Repo-ZIP unter `BigData-main\data`. Pfad anpassen:

```powershell
scp C:\PFAD\ZU\BigData-main\data\offene_stellen.csv bigdata:/tmp/
```

## 4 HDFS prüfen und Daten hochladen (VM, als `hduser`)

```bash
script -q -f /tmp/gruppenarbeit1_log.txt
cp /tmp/OffeneStellen-1.0.jar ~/
hdfs dfsadmin -report | grep -E "Live datanodes|Dead datanodes"
hdfs dfs -mkdir -p /input /output
hdfs dfs -put -f /tmp/offene_stellen.csv /input/
hdfs dfs -ls /input/offene_stellen.csv
```

Die Datei muss **43589436** Byte haben. Kommt „Connection refused“, läuft HDFS nicht: `start-dfs.sh`. YARN ist nicht nötig (`mapreduce.framework.name` = `local`).

## 5 Beide Modi ausführen

Der dritte Parameter ist der geforderte Kommandozeilenparameter:

```bash
hadoop jar ~/OffeneStellen-1.0.jar /input/offene_stellen.csv /output/ga1_yearmonth yearmonth
hadoop jar ~/OffeneStellen-1.0.jar /input/offene_stellen.csv /output/ga1_month month
```

`yearmonth` startet 2 Jobs, `month` startet 3. Nach jedem steht **„Job was successful“**. 📸

Bei Job 1 müssen diese eigenen Zähler erscheinen: `KOPFZEILE=1`, `LAND_VERWENDET=463396`, `WIEN_IGNORIERT=50751`. `UNGUELTIG` erscheint nicht, weil keine Zeile ungültig ist. 📸

**Zum Wiederholen** zuerst die alten Ausgaben löschen, Hadoop überschreibt nichts:

```bash
hdfs dfs -rm -r /output/ga1_yearmonth /output/ga1_yearmonth_distinct
hdfs dfs -rm -r /output/ga1_month /output/ga1_month_distinct /output/ga1_month_average
```

## 6 Ergebnis kontrollieren

```bash
hdfs dfs -cat /output/ga1_yearmonth/part-r-00000 | head -10
hdfs dfs -cat /output/ga1_yearmonth/part-r-00000 | wc -l
hdfs dfs -cat /output/ga1_month/part-r-00000
```

Erwartet (📸):

| `yearmonth`, Top 5 von 47 | | `month`, alle 12 | |
|---|---|---|---|
| 2021-09 | 377 | 09 | 359.00 |
| 2022-01 | 374 | 07 | 356.00 |
| 2022-09 | 374 | 02 | 355.00 |
| 2022-02 | 372 | 08 / 11 | 354.75 |
| 2022-07 | 372 | … 12 | 347.33 |

## 7 Output-Dateien holen

VM:

```bash
hdfs dfs -get -f /output/ga1_yearmonth/part-r-00000 /tmp/output_yearmonth.txt
hdfs dfs -get -f /output/ga1_month/part-r-00000 /tmp/output_month.txt
chmod 644 /tmp/output_*.txt
exit    # beendet nur die script-Aufzeichnung
```

Windows (IntelliJ-Terminal, im Projektordner):

```powershell
scp bigdata:/tmp/output_yearmonth.txt bigdata:/tmp/output_month.txt .
```

## 8 Bericht fertig machen

In `Bericht_Gruppenarbeit1.docx` die **gelb markierten** Stellen bearbeiten: Screenshots einfügen und den KI-Hinweis so anpassen, dass er stimmt.

## 9 Abgabe-ZIP bauen

Im Projektordner:

```powershell
mkdir abgabe
copy jar\OffeneStellen-1.0.jar abgabe\   # bei geändertem Code: build\libs\OffeneStellen-1.0.jar
copy output_yearmonth.txt abgabe\
copy output_month.txt abgabe\
copy doku\namen.txt abgabe\
copy doku\Bericht_Gruppenarbeit1.docx abgabe\
Compress-Archive -Force -Path src,gradle,build.gradle,settings.gradle,gradlew,gradlew.bat,abgabe -DestinationPath Gruppenarbeit1_OffeneStellen3.zip
```

Checkliste:

- [ ] Java-Klassen (`src`) und Build-Files
- [ ] JAR (Java 11)
- [ ] beide Output-Dateien
- [ ] `namen.txt` mit allen Namen
- [ ] Bericht mit Aufgabenbeschreibung und Lösungsweg, nichts mehr gelb
- [ ] nur **eine** Person lädt hoch

## Mögliche Rückfragen vom Professor

**Warum zählt der Combiner nicht schon?** Derselbe Beruf kann bei mehreren Mappern vorkommen. Findet Mapper A die Berufe {1631, 1761} und Mapper B {1631}, ergäbe das Addieren 2 + 1 = 3, richtig sind 2. Der Combiner darf nur Duplikate entfernen.

**Warum ein eigener Job zum Sortieren?** Hadoop sortiert in der Shuffle-Phase nur nach dem Key. In Job 1 ist der Key der Monat, die Anzahl steht erst nach dem Reduce fest. Der letzte Job macht deshalb die Anzahl zum Key.

**Warum nur ein Reducer beim Sortieren?** Jeder Reducer sortiert nur seinen Teil. Mit zwei Reducern gäbe es zwei Dateien, die nur für sich sortiert sind.

**Warum ist der Durchschnitt kein Combiner?** Der Durchschnitt von Teildurchschnitten ist meist falsch: Ø(350, 341) = 345,5 und Ø(374) = 374 ergeben 359,75, richtig ist Ø(350, 341, 374) = 355.

**Warum passt das `HashSet` in den Speicher?** Pro Monat gibt es höchstens 377 verschiedene Codes. Bei Millionen verschiedener Werte würde man stattdessen den Beruf in den Key aufnehmen und Hadoop sortieren lassen.
