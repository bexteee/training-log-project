package edu.augustana.traininglog.results;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import edu.augustana.traininglog.model.LoggedSet;
import edu.augustana.traininglog.model.StrokeType;
import edu.augustana.traininglog.model.SwimSet;

// counts the logged sets for the results table, per swimmer and per stroke
public class DataSummary {

  // counts the sets each swimmer logged, sorted by athlete ID (TreeMap).
  public static Map<String, Integer> setsPerSwimmer(List<LoggedSet> loggedSets) {
    Map<String, Integer> setsPerSwimmer = new TreeMap<>();

    for(LoggedSet loggedSet : loggedSets) {
      String athleteId = loggedSet.athleteId();

      setsPerSwimmer.put(athleteId, setsPerSwimmer.getOrDefault(athleteId, 0) + 1);
    }

    return setsPerSwimmer;
  }

  // counts the sets per stroke over all swimmers together, sorted by stroke type, which its order is declared in the enum (TreeMap as well)
  public static Map<StrokeType, Integer> setsPerStroke(List<LoggedSet> loggedSets) {
    Map<StrokeType, Integer> setsPerStroke = new TreeMap<>();

    for(LoggedSet loggedSet : loggedSets) {
      SwimSet swimSet = loggedSet.swimSet();
      StrokeType stroke = swimSet.stroke();

      setsPerStroke.put(stroke, setsPerStroke.getOrDefault(stroke, 0) + 1);
    }

    return setsPerStroke;
  }
}
