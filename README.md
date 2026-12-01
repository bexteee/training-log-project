# Training Log Project

A rule-based classifier for sprint swimmers' training, built by Vitor Sa and Owen Bartee as a course project.
The core is written in Java: the data model, the effort calculation and the classifier, a decision tree we wrote
by hand. A small Python wrapper cleans the data we collect with Google Forms.

## Goal

Our research question: **can set-level data (distance, effort % and rest) put a swim set into an energy-system
category**, such as aerobic or anaerobic?

We haven't answered it yet, but we've built everything the question needs: a format for logging sets, real data
from six swimmers on our team, a way to measure how hard each rep was compared with the swimmer's best time, and
a first version of the classifier that gives every set a category. Next, we'll measure how often those categories
agree with labels from our coach.

Why we care: we want a simple way for our team to see whether what we do at the pool matches what our coach
planned.

## What works now

| Part | Status |
|---|---|
| Python cleaner (Google Forms exports → clean CSVs) | works |
| Java data model and best-time lookup (push/dive) | works, tested |
| Java reader for best times | works, tested |
| Java reader for logged sets (skips invalid sets with a message) | works, checked by hand (no unit tests yet) |
| Results table: sets and best times per swimmer, sets per stroke (`Main`) | works, checked by hand |
| Effort % and rest per set, decision tree, category per set (`Main`) | works, checked against two sets worked out by hand (no unit tests yet) |
| Decision tree version 2 (rest and distance also split) | not yet |
| Agreement % with the coach's labels | not yet (needs the coach's labels) |

* **Python cleaner** (`wrapper/clean_data.py`): reads the CSV files we export from the Google Sheets behind our
  forms (`data/raw/`), turns times like `1:02.35` into seconds and dates into ISO format, and writes clean files
  to `data/clean/` in the format the Java side expects. It skips sets swum with equipment (fins, paddles) and
  sets without a start (dive or push), and prints a message for each one it skips.

* **Java data model**: classes for what matters in a swim practice: a set (stroke, start, rep distance, send-off
  interval, rep times), a workout (one swimmer's sets on one day, in order) and a best time (race or practice
  test, dive or push). Every class checks its input and rejects values that can't happen.

* **Best-time lookup**: a symbol table (a Java `HashMap`) keyed by swimmer, stroke, distance, kind (race or test)
  and start (dive or push). For each logged set, it looks for a best time in this order: a race best with the
  same start, then a practice best with the same start. If neither exists, it tries the other start (race, then
  practice) and flags the set as a start mismatch. For example, if a swimmer logs 3 × 50 free @ 4:00 from a push,
  each rep is compared with their 50 free race best from a push (or their push practice best if there's no race
  best), and each rep's effort is best time ÷ rep time × 100.

* **Best-times reader** (`BestTimesReader`): loads `data/clean/best_times.csv` into the symbol table above.

* **Sets reader** (`SetsReader`): loads `data/clean/sets.csv` as a list of logged sets (swimmer, practice date
  and the set itself). If the data model rejects a row, say a send-off of 0, that row is skipped with a message
  naming the swimmer, date and set number, and the rest of the file is still read.

* **Results table** (`DataSummary` and `Main`): counts sets and best times per swimmer and sets per stroke using
  ordered symbol tables (Java `TreeMap`), so the output comes out sorted. A swimmer who shows up in only one of
  the two files is still listed, with 0 for whatever is missing.

* **Decision tree** (`SetClassifier` and `SwimCategory`, written by Owen): sorts a set by its average effort into
  RECOVERY (under 60%), AEROBIC (60 to 75.5%), HYBRID (75.5 to 91%) or ANAEROBIC (91% and up). The ranges come
  from Vitor's coach in Brazil (aerobic 60–75%, hybrid 76–90%, anaerobic 92%+; F. Nilton, personal communication,
  November 26, 2026). We split the gaps between the ranges at their midpoints, and a value right on a boundary
  goes to the harder zone. RECOVERY is a catch-all so that every set gets a category; we don't evaluate it yet.
  This first version looks at effort only.

* **Classification** (`SetClassification` and `ClassifiedSet`): for each logged set, it looks up the best time,
  works out the average effort and average rest, and asks the decision tree for a category. If a set has no best
  time, we don't guess: it's reported as "missing reference time". Each result also notes whether the best time
  had the same start as the set ("match") or the other one ("flagged").

## Requirements

* Java 21 or newer, and Maven
* Python 3 (we use 3.11), standard library only, no extra packages

## How to run

Clone the repository and open a terminal in its main folder (`training-log-project`).

**1. Clean the data** (from the main folder, since the script uses paths like `data/raw/...`):

```
python wrapper/clean_data.py
```

This writes `data/clean/best_times.csv` and `data/clean/sets.csv`, and prints a line for every set it skips
(equipment used or start missing).

**2. Run the Java tests:**

```
cd training-log
mvn clean test
```

You should see `Tests run: 60, Failures: 0` and `BUILD SUCCESS`.

**3. Print the results** (still inside `training-log`, after step 2 or `mvn clean compile`):

```
java -cp target/classes edu.augustana.traininglog.Main ../data/clean/sets.csv ../data/clean/best_times.csv
```

The two arguments are the clean sets file and the clean best-times file. With the data in this repository, the
output looks like this:

```
Skipped 'A06 2026-11-21 set 1': send-off interval must be greater than 0
Sets and best times per swimmer

ID         Sets  Best Times
A01           4           0
A02           4           6
A03           0           1
A04           5           0
A05           9           5
A06           1           1
Total        23          13

Sets per Stroke
FREESTYLE      15
BACKSTROKE      1
BREASTSTROKE    4
BUTTERFLY       3

Sets without a best time
Missing reference time: A05 2026-11-20 set 1
Missing reference time: A05 2026-11-20 set 2
Missing reference time: A05 2026-11-20 set 3
Missing reference time: A04 2026-11-17 set 1
Missing reference time: A04 2026-11-17 set 2
Missing reference time: A04 2026-11-17 set 3
Missing reference time: A04 2026-11-21 set 1
Missing reference time: A04 2026-11-21 set 3
Missing reference time: A01 2026-11-17 set 1
Missing reference time: A01 2026-11-21 set 1
Missing reference time: A01 2026-11-21 set 2
Missing reference time: A01 2026-11-21 set 3
Effort and category per set

ID               date   set  effort % rest (m:ss)    category    start
A06        2026-11-17     1      97.3        3:34   ANAEROBIC  flagged
A02        2026-11-17     1      94.3        3:36   ANAEROBIC    match
A02        2026-11-21     1     103.9       14:39   ANAEROBIC    match
A02        2026-11-21     2     100.2       14:12   ANAEROBIC    match
A02        2026-11-21     3     112.2        9:07   ANAEROBIC    match
A05        2026-11-20     4     100.9        4:49   ANAEROBIC  flagged
A05        2026-11-21     1     100.5        9:35   ANAEROBIC    match
A05        2026-11-21     2      96.7        9:02   ANAEROBIC    match
A05        2026-11-21     3     101.0        8:57   ANAEROBIC    match
A05        2026-11-17     1      76.1        0:26      HYBRID  flagged
A05        2026-11-17     2      86.8        0:41      HYBRID  flagged

Sets per category
HYBRID          2
ANAEROBIC       9

Missing reference time: 12 sets
```

Effort is a percentage of the swimmer's best time; rest is the average rest per rep, in minutes and seconds.

What this tells us:

* A01 and A04 logged sets but haven't sent best times yet, and A05's 25-yard butterfly, backstroke and
  breaststroke sets have no matching best time either. That leaves 12 of the 23 sets without a category for now.
* 9 of the 11 classified sets are anaerobic. Almost all of our sets come from the Nov 17 and Nov 21 race-pace
  practices (on Nov 21, swimmers rested 9 to 15 minutes per rep), so most of the data is speed work.
* A05's Nov 17 set 1 comes out hybrid at 76.1%. That set mixed easy reps with two fast ones, and the average
  hides the difference.
* A03's only set was swum with equipment, so the cleaner left it out. Most sets (15 of 23) are freestyle.

## Data pipeline

Each stage writes a file that the next stage reads.

```
Google Forms → Google Sheets → data/raw/ (CSV exports)
            → wrapper/clean_data.py → data/clean/ (clean CSVs)
            → Java (training-log/): best times and sets read → effort % and rest per set
            → decision tree → results tables (Main)
            → (planned) agreement % with the coach's labels
```

## Repository layout

| Folder | Contents |
|---|---|
| `training-log/` | Java project (Maven): data model in `model/`, CSV readers in `io/`, decision tree in `classifier/`, classification and counts in `results/`, `Main` (entry point), JUnit tests |
| `wrapper/` | Python cleaner |
| `data/raw/` | exports from the Google Forms (best times, set log) |
| `data/clean/` | clean CSVs written by the Python cleaner |
| `data/reference-labels.csv` | reference categories for the test set |
| `docs/` | design notes |

## Data and privacy

The data comes from two Google Forms (best times and a set log) filled in by six swimmers on our team about
practices in November 2026. Swimmers only appear as anonymous IDs (A01 to A06); the list that links IDs to names
is kept privately and never goes into this repository.

## Team and AI use

* Vitor Sa: data model, best-time lookup, readers, classification step, results tables, Python cleaner, data
  collection.
* Owen Bartee: decision tree (`SetClassifier`, `SwimCategory`).

Our team's rule is that AI doesn't write our code. We used Claude (Anthropic) to review our code, explain
concepts, design test cases, and help draft this README, our pull request descriptions and our presentation.
Every use is described, with dates, in the AI-use statement of our sprint reports.
