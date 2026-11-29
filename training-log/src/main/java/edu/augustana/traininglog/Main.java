package edu.augustana.traininglog;

import edu.augustana.traininglog.io.BestTimesReader;
import edu.augustana.traininglog.io.SetsReader;
import edu.augustana.traininglog.model.LoggedSet;
import edu.augustana.traininglog.model.StrokeType;
import edu.augustana.traininglog.results.DataSummary;
import edu.augustana.traininglog.model.BestTimes;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.io.IOException; 

public class Main 
{
    // it reads the clean sets and best times and prints the results tables.
    public static void main ( String[] args ) throws IOException
    {
        // without both paths, the program can't run, so it prints how to use it
        if(args.length < 2) {
            System.out.println("Usage: Main <sets.csv> <best_times.csv>");
            return;
        }

        // loads the clean CSVs (invalid sets are skipped by the reader, with a message)
        String setsPath = args[0];
        String bestTimesPath = args[1];

        List<LoggedSet> sets = SetsReader.readSets(setsPath);
        BestTimes bestTimes = BestTimesReader.readBestTimes(bestTimesPath);

        // counts sets per swimmer, sets per stroke and best times per swimmer, they are all sorted (TreeMap)
        Map<String, Integer> setsPerSwimmer = DataSummary.setsPerSwimmer(sets);

        Map<StrokeType, Integer> setsPerStroke = DataSummary.setsPerStroke(sets);

        Map<String, Integer> bestTimesPerSwimmer = bestTimes.bestTimesPerSwimmer();

        // some swimmers have sets but no best times (A01, A04), and A03 the other way around, so the table needs every ID from both maps
        Set<String> allAthletesIds = new TreeSet<>(setsPerSwimmer.keySet());
        allAthletesIds.addAll(bestTimesPerSwimmer.keySet());

        System.out.println("Sets and best times per swimmer");
        System.out.println();
        System.out.printf("%-8s %6s %11s%n", "ID", "Sets", "Best Times");

        int totalSetsCount = 0;
        int totalBestTimesCount = 0;

        for(String athlete : allAthletesIds) {
            int setCount = setsPerSwimmer.getOrDefault(athlete, 0);
            int bestTimeCount = bestTimesPerSwimmer.getOrDefault(athlete, 0);

            totalSetsCount += setCount;
            totalBestTimesCount += bestTimeCount;

            System.out.printf("%-8s %6d %11d%n", athlete, setCount, bestTimeCount);
        }

        System.out.printf("%-8s %6d %11d%n", "Total", totalSetsCount, totalBestTimesCount);
        System.out.println();
        System.out.println("Sets per Stroke");
        for(Map.Entry<StrokeType, Integer> stroke : setsPerStroke.entrySet()) {
            System.out.printf("%-12s %4d%n", stroke.getKey(), stroke.getValue());
        }
    }
}
