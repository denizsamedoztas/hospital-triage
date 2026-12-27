# Hospital Patient Priority Management System

Individual term project for Data Structures 2026/2027 (Project 5).

A console application that simulates the triage of an emergency department. Patients are treated by
urgency (1 = critical, 5 = non-urgent). Patients with the same urgency are treated in order of arrival.
The same patients can also be processed with an ordinary FIFO queue to compare the waiting times.

- Student: Deniz Samed Oztas
- GitHub: https://github.com/denizsamedoztas/hospital-triage

## Requirements

- JDK 11 or newer (developed with JDK 21). `javac` must be on the PATH.
- The Princeton `algs4.jar` library is included in `lib`.

## How to run

On Windows, in the project folder:

| Command | What it does |
|---|---|
| `compile.bat` | compiles everything into `out` (run it again after changing the code) |
| `run.bat` | starts the application |
| `run.bat test` | runs all 15 tests |
| `run.bat bench` | runs the performance experiments and writes `results/*.csv` |
| `run.bat data` | creates `data/patients.csv` again (120 patients, seed 2026) |

On macOS or Linux:

```
javac --release 11 -cp lib/algs4.jar -sourcepath src:test -d out src/hospital/ui/HospitalApp.java src/hospital/bench/Benchmark.java test/hospital/AllTests.java
java -cp out:lib/algs4.jar hospital.ui.HospitalApp
java -cp out:lib/algs4.jar hospital.AllTests
```

In IntelliJ IDEA, open the project folder and run `HospitalApp`, `AllTests` or `Benchmark`.

## Quick demonstration

Start the application and enter `1`, press Enter (loads the default file), then
`6` and `60` (advance one hour), `4` (waiting list), `3` (treat next patient),
`9` (priority queue against FIFO), `7` (treat everybody) and `8` (shift report).

## Structure

| Folder | Content |
|---|---|
| `src/hospital/ds` | `TriageHeap`: own binary heap priority queue |
| `src/hospital/model` | `Patient`, its status, and the two orderings (`Comparator`) |
| `src/hospital/service` | waiting lines, hospital system, shift simulator, statistics |
| `src/hospital/data` | patient generator and CSV file reader/writer |
| `src/hospital/ui` | console menu |
| `src/hospital/bench` | performance experiments |
| `test/hospital` | `AllTests` |
| `data` | simulated patients (all names are made up) |
| `results` | saved output of the tests, experiments and a sample session |
| `report` | technical report |

## Own code and library code

- Own implementation: `TriageHeap` (binary heap with swim, sink and array resizing) and all other classes in `src` and `test`.
- From algs4: `Queue`, `SeparateChainingHashST`, `MaxPQ`, `MergeX`. `MinPQ` is used only to check and compare `TriageHeap`.

## Data format

`id,name,urgency,arrivalMinute,treatmentMinutes`, for example `2,Vera Novak,3,20,19`.
Times are minutes from the start of the shift.
