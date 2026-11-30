package edu.augustana.traininglog.io;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

import edu.augustana.traininglog.model.LoggedSet;
import edu.augustana.traininglog.model.StartType;
import edu.augustana.traininglog.model.StrokeType;
import edu.augustana.traininglog.model.SwimSet;

public class SetsReader {
  public static List<LoggedSet> readSets(String filePath) throws IOException {
    List<String> swimSetLines = Files.readAllLines(Path.of(filePath));

    List<LoggedSet> swimSets = new ArrayList<>();

    for(int line = 1; line < swimSetLines.size(); line++) {

      String[] fields = swimSetLines.get(line).split(",");

      try {

        String swimmerId = fields[0];

        LocalDate practiceDate = LocalDate.parse(fields[1]);

        int setNumber = Integer.parseInt(fields[2]);

        StrokeType stroke = StrokeType.valueOf(fields[3]);

        StartType start = StartType.valueOf(fields[4]);

        double repDistance = Double.parseDouble(fields[5]);

        double sendOffInSeconds = Double.parseDouble(fields[6]);


        List<Double> repTimes = new ArrayList<>();
        String[] times = fields[7].split(";");

        for(String time : times) {
          double repTime = Double.parseDouble(time);
          repTimes.add(repTime);
        }

        SwimSet swimSet = new SwimSet(setNumber, stroke, start, repDistance, sendOffInSeconds, repTimes);

        LoggedSet loggedSet = new LoggedSet(swimmerId, practiceDate, swimSet);

        swimSets.add(loggedSet);

      } catch (IllegalArgumentException e) {
        System.out.println("Skipped '"+ fields[0] + " " + fields[1] + " set " + fields[2] + "': " + e.getMessage());
      }
    }

    return swimSets;
  }
}
