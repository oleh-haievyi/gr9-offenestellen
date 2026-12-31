package at.fhj;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.KeyValueTextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

/**
 * Gruppenarbeit 1, Aufgabe 9 (OffeneStellen #3).
 * In welchem Monat gibt es auf dem Land (ohne Wien, RGS 9*) zeitgleich die
 * meisten verschiedenen Jobs?
 *
 * Aufruf: hadoop jar OffeneStellen-1.0.jar &lt;input&gt; &lt;output&gt; &lt;yearmonth|month&gt;
 *   yearmonth: Anzahl verschiedener Berufscodes pro Jahr+Monat (Job 1 + Sortierung)
 *   month:     Durchschnitt pro Kalendermonat ueber alle Jahre (Job 1 + Job 2 + Sortierung)
 */
public class OffeneStellen extends Configured implements Tool {

    public static void main(String[] args) throws Exception {
        System.exit(ToolRunner.run(new OffeneStellen(), args));
    }

    @Override
    public int run(String[] args) throws Exception {
        if (args.length != 3 || !(args[2].equals("yearmonth") || args[2].equals("month"))) {
            System.err.println("Usage: OffeneStellen <input> <output> <yearmonth|month>");
            return -1;
        }
        boolean averagePerMonth = args[2].equals("month");

        Path input = new Path(args[0]);
        Path output = new Path(args[1]);
        // Zwischenergebnisse der verketteten Jobs, bleiben zur Kontrolle erhalten
        Path distinctDir = new Path(args[1] + "_distinct");
        Path averageDir = new Path(args[1] + "_average");

        // sofort abbrechen statt erst beim letzten Job
        FileSystem fs = output.getFileSystem(getConf());
        for (Path p : new Path[] {output, distinctDir, averageDir}) {
            if (fs.exists(p)) {
                System.err.println("Verzeichnis existiert bereits, bitte zuerst loeschen: " + p);
                return -1;
            }
        }

        if (!run(distinctJob(input, distinctDir))) {
            return 1;
        }
        Path sortInput = distinctDir;
        if (averagePerMonth) {
            if (!run(averageJob(distinctDir, averageDir))) {
                return 1;
            }
            sortInput = averageDir;
        }
        return run(sortJob(sortInput, output)) ? 0 : 1;
    }

    /** Job 1: verschiedene Berufscodes pro Jahr+Monat zaehlen */
    private Job distinctJob(Path in, Path out) throws Exception {
        Job job = newJob("OffeneStellen 1: distinct", in, out);
        job.setMapperClass(DistinctMapClass.class);
        job.setCombinerClass(DistinctCombineClass.class);
        job.setReducerClass(DistinctReduceClass.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(Text.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);
        return job;
    }

    /** Job 2: Durchschnitt pro Kalendermonat (nur Modus "month") */
    private Job averageJob(Path in, Path out) throws Exception {
        Job job = newJob("OffeneStellen 2: average", in, out);
        job.setInputFormatClass(KeyValueTextInputFormat.class);
        job.setMapperClass(AverageMapClass.class);
        job.setReducerClass(AverageReduceClass.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);
        return job;
    }

    /** Letzter Job: absteigend nach der Anzahl sortieren */
    private Job sortJob(Path in, Path out) throws Exception {
        Job job = newJob("OffeneStellen 3: sort", in, out);
        job.setInputFormatClass(KeyValueTextInputFormat.class);
        job.setMapperClass(SortMapClass.class);
        job.setSortComparatorClass(DescendingComparator.class);
        job.setReducerClass(SortReduceClass.class);
        job.setMapOutputKeyClass(DoubleWritable.class);
        job.setMapOutputValueClass(Text.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(NullWritable.class);
        // genau ein Reducer, damit die Ausgabe insgesamt sortiert ist
        job.setNumReduceTasks(1);
        return job;
    }

    private Job newJob(String name, Path in, Path out) throws Exception {
        Configuration conf = getConf();
        Job job = Job.getInstance(conf, name);
        job.setJarByClass(OffeneStellen.class);
        FileInputFormat.addInputPath(job, in);
        FileOutputFormat.setOutputPath(job, out);
        return job;
    }

    private boolean run(Job job) throws Exception {
        boolean ok = job.waitForCompletion(true);
        System.out.println(job.getJobName() + (ok ? ": Job was successful" : ": Job was not successful"));
        return ok;
    }
}
