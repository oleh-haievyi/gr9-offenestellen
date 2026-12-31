package at.fhj;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.WritableComparable;
import org.apache.hadoop.io.WritableComparator;

/** Letzter Job: dreht die Standardsortierung um, groesste Zahl zuerst. */
public class DescendingComparator extends WritableComparator {

    public DescendingComparator() {
        super(DoubleWritable.class, true);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public int compare(WritableComparable a, WritableComparable b) {
        return Double.compare(((DoubleWritable) b).get(), ((DoubleWritable) a).get());
    }
}
