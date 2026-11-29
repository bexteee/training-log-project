package edu.augustana.traininglog.model;
import java.time.LocalDate;

// one set from the set log, who swam it (athleteId), when (practiceDate), and the set itself (swimSet)
public record LoggedSet(String athleteId, LocalDate practiceDate, SwimSet swimSet) {
  public LoggedSet {
    if(athleteId == null || athleteId.isBlank()) {
      throw new IllegalArgumentException("athlete ID must not be empty.");
    }

    if(practiceDate == null || practiceDate.isAfter(LocalDate.now())) {
      throw new IllegalArgumentException("date must not be empty or a future date.");
    }

    if(swimSet == null) {
      throw new IllegalArgumentException("swim set must not be null.");
    }
  }
}
