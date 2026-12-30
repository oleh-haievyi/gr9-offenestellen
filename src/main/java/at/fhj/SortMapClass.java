package at.fhj;

import java.io.IOException;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Letzter Job, Map: macht die Anzahl zum Key, weil Hadoop in der
 * Shuffle-Phase immer nach dem Key sortiert. Der Value ist die fertige Ausgabezeile.
 */
public class SortMapClass extends Mapper<Text, Text, DoubleWritable, Text> {

    @Override
    protected void map(Text key, Text value, Context context)
            throws IOException, InterruptedException {
        double number = Double.parseDouble(value.toString());
        context.write(new DoubleWritable(number), new Text(key + "\t" + value));
    }
}
