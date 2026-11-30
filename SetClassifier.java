package edu.augustana.traininglog.classifier;

/**
 * decision tree that assigns a swim set to an energy-system category.
 *
 * Input:
 * the set's effort %, i.e. the average of the rep efforts
 * (reference time / rep time x 100), as computed by SwimSet.averageEffort.
 *
 * The set ranges are aerobic 60-75, hybrid 76-90 and
 * anaerobic 91+ (from Vitor's coach in Brasil). The gaps between 
 * them are split evenly at their midpoints and anything <60 counts as
 * recovery. A value exactly on a boundary goes to the higher category.
 *
 * Categories
 *   effort 
 *            <60          RECOVERY
 *   60   to  75.5         AEROBIC
 *   75.5 to  91           HYBRID
 *   91 and above          ANAEROBIC
 * 
 */

public final class SetClassifier {

    
    static final double AEROBIC_MIN = 60.0;
    static final double HYBRID_MIN = 75.5;     // midpoint of the 75-76 gap
    static final double ANAEROBIC_MIN = 91.0;  // midpoint of the 90-92 gap

    private SetClassifier() {
    }
    /**
     * Classifies a set by its average effort.
     *
     * returns the category for that effort
     * throws IllegalArgumentException if the effort is NaN
     */
    public static SwimCategory classify(double averageEffort) {
        //checks the input to make sure that nothing weird has happened
        if (Double.isNaN(averageEffort) || Double.isInfinite(averageEffort) || averageEffort < 0) {
            throw new IllegalArgumentException("Invalid effort: " + averageEffort);
        }

        // decision tree
        if (averageEffort >= ANAEROBIC_MIN) {
            return SwimCategory.ANAEROBIC;
        } else if (averageEffort >= HYBRID_MIN) {
            return SwimCategory.HYBRID;
        } else if (averageEffort >= AEROBIC_MIN) {
            return SwimCategory.AEROBIC;
        } else {
            return SwimCategory.RECOVERY;
        }
    }
}