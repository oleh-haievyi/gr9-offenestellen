package at.fhj;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Job 1, Map: liest eine CSV-Zeile
 * (Datum;RGSCode;RGSName;Berufscode;Berufsbezeichnung;Offene Stellen),
 * verwirft Wien (RGSCode 9*) und schreibt (Jahr-Monat, Berufscode).
 */
public class DistinctMapClass extends Mapper<LongWritable, Text, Text, Text> {

    /** eigene Zaehler, sie erscheinen am Ende des Jobs in der Ausgabe */
    enum Zeilen { KOPFZEILE, UNGUELTIG, WIEN_IGNORIERT, LAND_VERWENDET }

    private final Text yearMonth = new Text();
    private final Text jobCode = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        // Die Datei ist in ISO-8859-1 kodiert, Text.toString() wuerde UTF-8 annehmen
        String line = new String(value.getBytes(), 0, value.getLength(), StandardCharsets.ISO_8859_1);

        if (line.startsWith("Datum;")) {
            context.getCounter(Zeilen.KOPFZEILE).increment(1);
            return;
        }

        String[] f = line.split(";", -1);
        if (f.length != 6
                || !f[0].matches("\\d{2}\\.\\d{2}\\.\\d{4}")
                || !f[1].matches("\\d+")
                || !f[3].matches("\\d+")) {
            context.getCounter(Zeilen.UNGUELTIG).increment(1);
            return;
        }

        if (f[1].startsWith("9")) {
            context.getCounter(Zeilen.WIEN_IGNORIERT).increment(1);
            return;
        }

        // 31.01.2019 -> 2019-01 (so ist die Textsortierung zugleich chronologisch)
        yearMonth.set(f[0].substring(6) + "-" + f[0].substring(3, 5));
        jobCode.set(f[3]);
        context.getCounter(Zeilen.LAND_VERWENDET).increment(1);
        context.write(yearMonth, jobCode);
    }
}
