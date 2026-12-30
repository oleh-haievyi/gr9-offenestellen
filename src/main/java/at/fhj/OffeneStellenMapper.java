package at.fhj;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class OffeneStellenMapper
        extends Mapper<LongWritable, Text, Text, Text> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String line = value.toString();

        // CSV-Kopfzeile ignorieren
        if (line.startsWith("Datum;") || line.startsWith("\uFEFFDatum;")) {
            return;
        }

        String[] columns = line.split(";", -1);

        // Unvollständige Datensätze ignorieren
        if (columns.length < 4) {
            context.getCounter("Input", "InvalidRows").increment(1);
            return;
        }

        String datum = columns[0].trim();
        String rgsCode = columns[1].trim();
        String berufsCode = columns[3].trim();

        if (rgsCode.isEmpty() || berufsCode.isEmpty()) {
            context.getCounter("Input", "InvalidRows").increment(1);
            return;
        }

        // Wien ausschließen
        if (rgsCode.startsWith("9")) {
            context.getCounter("Input", "ViennaRows").increment(1);
            return;
        }

        try {
            LocalDate date = LocalDate.parse(datum, DATE_FORMAT);
            YearMonth yearMonth = YearMonth.from(date);

            context.write(
                    new Text(yearMonth.toString()),
                    new Text(berufsCode)
            );

        } catch (DateTimeParseException e) {
            context.getCounter("Input", "InvalidRows").increment(1);
        }
    }
}