package at.fhj;

import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Letzter Job, Reduce: die Keys kommen bereits absteigend sortiert an.
 * Monate mit gleicher Anzahl werden chronologisch ausgegeben.
 */
public class SortReduceClass extends Reducer<DoubleWritable, Text, Text, NullWritable> {

    @Override
    protected void reduce(DoubleWritable key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        Set<String> lines = new TreeSet<>();
        for (Text line : values) {
            lines.add(line.toString());
        }
        for (String line : lines) {
            context.write(new Text(line), NullWritable.get());
        }
    }
}
