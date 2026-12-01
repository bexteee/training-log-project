package edu.augustana.traininglog.results;

import edu.augustana.traininglog.classifier.SwimCategory;
import edu.augustana.traininglog.model.LoggedSet;

// one logged set after classification, it takes its effort, rest, category and whether the start matched
public record ClassifiedSet(LoggedSet loggedSet, double averageEffort, double averageRest, SwimCategory category, boolean startMatched) {
  public ClassifiedSet {
    if(loggedSet == null) {
      throw new IllegalArgumentException("Logged set must not be null.");
    }

    if(category == null) {
      throw new IllegalArgumentException("Category must not be null.");
    }
  }
}
