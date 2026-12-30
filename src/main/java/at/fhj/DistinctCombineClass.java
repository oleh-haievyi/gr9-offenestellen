package at.fhj;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Job 1, Combine: entfernt doppelte Berufscodes je Monat schon beim Mapper,
 * damit weniger Daten durch die Shuffle-Phase muessen.
 * Hier darf noch NICHT gezaehlt werden: derselbe Beruf kann auch bei einem
 * anderen Mapper vorkommen und wuerde sonst mehrfach zaehlen.
 */
public class DistinctCombineClass extends Reducer<Text, Text, Text, Text> {

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        Set<String> seen = new HashSet<>();
        for (Text code : values) {
            // add() liefert nur beim ersten Vorkommen true
            if (seen.add(code.toString())) {
                context.write(key, code);
            }
        }
    }
}
