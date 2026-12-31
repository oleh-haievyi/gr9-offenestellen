package at.fhj;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Job 2 (nur Modus "month"), Map: schneidet das Jahr weg,
 * aus (2019-01, 350) wird (01, 350).
 */
public class AverageMapClass extends Mapper<Text, Text, Text, IntWritable> {

    @Override
    protected void map(Text key, Text value, Context context)
            throws IOException, InterruptedException {
        String month = key.toString().substring(5);
        context.write(new Text(month), new IntWritable(Integer.parseInt(value.toString())));
    }
}
