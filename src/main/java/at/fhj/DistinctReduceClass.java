package at.fhj;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Job 1, Reduce: bekommt alle Berufscodes eines Monats und schreibt
 * (Jahr-Monat, Anzahl verschiedener Berufscodes).
 */
public class DistinctReduceClass extends Reducer<Text, Text, Text, IntWritable> {

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        // Ein Set speichert jeden Wert nur einmal. Es passt leicht in den
        // Speicher, weil es insgesamt nur einige hundert Berufscodes gibt.
        Set<String> distinctCodes = new HashSet<>();
        for (Text code : values) {
            distinctCodes.add(code.toString());
        }
        context.write(key, new IntWritable(distinctCodes.size()));
    }
}
