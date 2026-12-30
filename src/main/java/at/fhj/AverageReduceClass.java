package at.fhj;

import java.io.IOException;
import java.util.Locale;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Job 2 (nur Modus "month"), Reduce: bildet je Kalendermonat den Durchschnitt
 * ueber die Jahre, z.B. (01, [350, 341, 339, 374]) -> (01, 351.00).
 * Diese Klasse darf nicht als Combiner verwendet werden, weil der Durchschnitt
 * von Teildurchschnitten im Allgemeinen nicht der Gesamtdurchschnitt ist.
 */
public class AverageReduceClass extends Reducer<Text, IntWritable, Text, Text> {

    @Override
    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {
        long sum = 0;
        int years = 0;
        for (IntWritable v : values) {
            sum += v.get();
            years++;
        }
        // Locale.ROOT: Dezimalpunkt unabhaengig von der Spracheinstellung der VM
        context.write(key, new Text(String.format(Locale.ROOT, "%.2f", (double) sum / years)));
    }
}
