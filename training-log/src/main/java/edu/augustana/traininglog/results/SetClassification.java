package edu.augustana.traininglog.results;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import edu.augustana.traininglog.classifier.SetClassifier;
import edu.augustana.traininglog.classifier.SwimCategory;
import edu.augustana.traininglog.model.BestTimes;
import edu.augustana.traininglog.model.LoggedSet;
import edu.augustana.traininglog.model.ReferenceTime;
import edu.augustana.traininglog.model.SwimSet;

// classifies logged sets: for each set it finds the swimmer's best time, then asks the decision tree (SetClassifier).
public class SetClassification {

  // a list with logged sets and the best times go in. It returns a list: one classified set for each set that has a best time.
  // a set without a best time is not classified, and a missing reference time message is printed instead.
  // the returned list can be shorter than the input (missing = total - list)
  public static List<ClassifiedSet> classifySets(List<LoggedSet> loggedSets, BestTimes bestTimes) {

    List<ClassifiedSet> classifiedSets = new ArrayList<>();

    for(LoggedSet loggedSet : loggedSets) {

      SwimSet set = loggedSet.swimSet();
      Optional<ReferenceTime> lookup = bestTimes.findReferenceTime(loggedSet.athleteId(), set.stroke(), set.repDistance(), set.start());

      if(lookup.isEmpty()) {
        System.out.println("Missing reference time: " + loggedSet.athleteId() + " " + loggedSet.practiceDate() + " set " + set.position());
        continue;
      }
      
      ReferenceTime referenceTime = lookup.get();

      double effort = set.averageEffort(referenceTime.time());

      double rest = set.averageRest();

      SwimCategory category = SetClassifier.classify(effort);

      classifiedSets.add(new ClassifiedSet(loggedSet, effort, rest, category, referenceTime.startMatch()));
    }

    return classifiedSets;
  }
}
