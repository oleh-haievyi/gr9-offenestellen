package at.fhj;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class DistinctMapClass
        extends Mapper<LongWritable, Text, Text, Text> {

    enum Zeilen {
        KOPFZEILE, UNGUELTIG, WIEN_IGNORIERT, LAND_VERWENDET
    }

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final Text yearMonth = new Text();
    private final Text jobCode = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = new String(value.getBytes(), 0,
                value.getLength(), StandardCharsets.ISO_8859_1);

        // Kopfzeile ignorieren
        if (line.startsWith("Datum;")
                || line.startsWith("\u00EF\u00BB\u00BFDatum;")) {
            context.getCounter(Zeilen.KOPFZEILE).increment(1);
            return;
        }

        String[] f = line.split(";", -1);

        // Ungültige Datensätze ignorieren
        if (f.length != 6
                || !f[1].trim().matches("\\d+")
                || !f[3].trim().matches("\\d+")) {
            context.getCounter(Zeilen.UNGUELTIG).increment(1);
            return;
        }

        // Wien ausschließen
        if (f[1].trim().startsWith("9")) {
            context.getCounter(Zeilen.WIEN_IGNORIERT).increment(1);
            return;
        }

        try {
            // Datum prüfen und Jahr-Monat extrahieren
            LocalDate date = LocalDate.parse(f[0].trim(), DATE_FORMAT);

            yearMonth.set(YearMonth.from(date).toString());
            jobCode.set(f[3].trim());

            context.getCounter(Zeilen.LAND_VERWENDET).increment(1);
            context.write(yearMonth, jobCode);

        } catch (DateTimeParseException e) {
            context.getCounter(Zeilen.UNGUELTIG).increment(1);
        }
    }
}