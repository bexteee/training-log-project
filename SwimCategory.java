package edu.augustana.traininglog.classifier;

/** Energy-system category assigned to a swim set by SetClassifier
 *  
 * This file has the sole purpose of defining the vocabulary
 * we could use strings but enum has the nice feature of making
 * typos compile time errors. 
*/
public enum SwimCategory {
    RECOVERY,
    AEROBIC,
    HYBRID,
    ANAEROBIC
}