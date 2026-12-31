# Ergebnisinterpretation – OffeneStellen #3 (Aufgabe 9)

Grundlage sind die beiden Ausgabedateien in `output/` (`output_yearmonth.txt` mit 47 Monatsstichtagen von Jänner 2019 bis November 2022 und `output_month.txt` mit den 12 Kalendermonaten).

## Hauptergebnisse

* **Höchste Vielfalt an Berufen (`yearmonth`):** Im **September 2021** gab es auf dem Land zeitgleich die meisten verschiedenen offenen Berufe (**377 Berufscodes**), gefolgt von **Jänner 2022 (374)** und **September 2022 (374)** sowie **Februar 2022 (372)** und **Juli 2022 (372)**.
* **Durchschnitt pro Kalendermonat (`month`):** Auch im langjährigen Schnitt liegt der **September** mit **359,00** verschiedenen Berufscodes auf Platz 1, vor **Juli (356,00)** und **Februar (355,00)**. Am niedrigsten liegt der **Dezember (347,33)** knapp hinter **April (347,75)**.

## Entwicklung über die Jahre und Jahreszeitentrend

* **Geringer Jahreszeiteffekt:** Zwischen dem stärksten Kalendermonat (September: `359,00`) und dem schwächsten (Dezember: `347,33`) liegen lediglich rund **12 Berufscodes** (etwa **3 %**). Ein ausgeprägter saisonaler Einbruch existiert in den Daten somit nicht.
* **Deutlicherer Jahreseffekt:** Die Unterschiede zwischen den einzelnen Jahren sind deutlich größer als jene zwischen den Monaten. Der Jahresschnitt sank von **350,1 (2019)** auf **332,9 (2020)** und stieg danach auf **359,8 (2021)** sowie **369,2 (2022, bis November)**. Der Tiefststand trat im **April 2020 (317 Berufscodes)** auf – zeitlich passend zum ersten Corona-Lockdown (die Daten selbst belegen jedoch keine Kausalität).
* **Sondereffekt im Dezember:** Da der Datensatz im November 2022 endet, fehlen die Daten für Dezember 2022. Der Dezember-Durchschnitt basiert daher nur auf den drei Jahren 2019 bis 2021 ohne das besonders starke Jahr 2022. Vergleicht man einheitlich nur die Jahre 2019 bis 2021, liegt der Dezember mit **347,33** im Mittelfeld (Platz 7), der **April** ist mit **340,67** am schwächsten und der **September** bleibt mit **354,00** an der Spitze.
```[cite: 16]

Danach kannst du im Terminal direkt committen und pushen:

```powershell
git add -f src/test/resources/test_reducer.csv
git add docs/reducer.md docs/interpretation.md
git commit -m "Add reducer test dataset, technical docs and result interpretation (birgit)"
git push origin feature/birgit-reducer
