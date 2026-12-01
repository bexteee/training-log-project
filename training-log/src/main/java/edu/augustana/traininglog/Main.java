package edu.augustana.traininglog;

import edu.augustana.traininglog.io.BestTimesReader;
import edu.augustana.traininglog.io.SetsReader;
import edu.augustana.traininglog.model.LoggedSet;
import edu.augustana.traininglog.model.StrokeType;
import edu.augustana.traininglog.results.DataSummary;
import edu.augustana.traininglog.model.BestTimes;
import edu.augustana.traininglog.results.SetClassification;
import edu.augustana.traininglog.results.ClassifiedSet;
import edu.augustana.traininglog.classifier.SwimCategory;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.io.IOException;

public class Main {
    // it reads the clean sets and best times and prints the results tables. it also
    // classifies each set.
    public static void main(String[] args) throws IOException {
        // without both paths, the program can't run, so it prints how to use it
        if (args.length < 2) {
            System.out.println("Usage: Main <sets.csv> <best_times.csv>");
            return;
        }

        // loads the clean CSVs (invalid sets are skipped by the reader, with a message)
        String setsPath = args[0];
        String bestTimesPath = args[1];

        List<LoggedSet> sets = SetsReader.readSets(setsPath);
        BestTimes bestTimes = BestTimesReader.readBestTimes(bestTimesPath);

        // counts sets per swimmer, sets per stroke and best times per swimmer, they are
        // all sorted (TreeMap)
        Map<String, Integer> setsPerSwimmer = DataSummary.setsPerSwimmer(sets);

        Map<StrokeType, Integer> setsPerStroke = DataSummary.setsPerStroke(sets);

        Map<String, Integer> bestTimesPerSwimmer = bestTimes.bestTimesPerSwimmer();

        // some swimmers have sets but no best times (A01, A04), and A03 the other way
        // around, so the table needs every ID from both maps
        Set<String> allAthletesIds = new TreeSet<>(setsPerSwimmer.keySet());
        allAthletesIds.addAll(bestTimesPerSwimmer.keySet());

        System.out.println("Sets and best times per swimmer");
        System.out.println();
        System.out.printf("%-8s %6s %11s%n", "ID", "Sets", "Best Times");

        int totalSetsCount = 0;
        int totalBestTimesCount = 0;

        for (String athlete : allAthletesIds) {
            int setCount = setsPerSwimmer.getOrDefault(athlete, 0);
            int bestTimeCount = bestTimesPerSwimmer.getOrDefault(athlete, 0);

            totalSetsCount += setCount;
            totalBestTimesCount += bestTimeCount;

            System.out.printf("%-8s %6d %11d%n", athlete, setCount, bestTimeCount);
        }

        System.out.printf("%-8s %6d %11d%n", "Total", totalSetsCount, totalBestTimesCount);
        System.out.println();
        System.out.println("Sets per Stroke");
        for (Map.Entry<StrokeType, Integer> stroke : setsPerStroke.entrySet()) {
            System.out.printf("%-12s %4d%n", stroke.getKey(), stroke.getValue());
        }

        // classifies every set with a best time, sets without one print a "missing
        // reference time" message here
        System.out.println();
        System.out.println("Sets without a best time");

        List<ClassifiedSet> classifiedSets = SetClassification.classifySets(sets, bestTimes);

        // prints one row per classified set: effort %, average rest (m:ss), category,
        // and whether the start matched ("flagged" = compared with the other start)
        System.out.println("Effort and category per set");
        System.out.println();
        System.out.printf("%-8s %12s %5s %9s %11s %11s %8s%n", "ID", "date", "set", "effort %", "rest (m:ss)",
                "category", "start");

        for (ClassifiedSet classified : classifiedSets) {
            LoggedSet loggedSet = classified.loggedSet();

            int totalRest = (int) Math.round(classified.averageRest());

            int minutes = totalRest / 60;
            int seconds = totalRest % 60;

            String restText = String.format("%d:%02d", minutes, seconds);

            System.out.printf("%-8s %12s %5d %9.1f %11s %11s %8s%n", loggedSet.athleteId(), loggedSet.practiceDate(),
                    loggedSet.swimSet().position(), classified.averageEffort(), restText, classified.category(),
                    classified.startMatched() ? "match" : "flagged");
        }

        // counts the classified sets per category, in the enum's order from recovery to
        // anaerobic
        System.out.println();
        System.out.println("Sets per category");

        Map<SwimCategory, Integer> setsPerCategory = DataSummary.setsPerCategory(classifiedSets);

        for (Map.Entry<SwimCategory, Integer> entry : setsPerCategory.entrySet()) {
            System.out.printf("%-12s %4d%n", entry.getKey(), entry.getValue());
        }

        // subtracts: the classified list only holds sets with a best time, so total −
        // classified = missing
        System.out.println();
        System.out.printf("Missing reference time: %d sets%n", sets.size() - classifiedSets.size());
    }
}
