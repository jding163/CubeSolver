# CubeSolver

An optimal Rubik's Cube solver written in Java. It uses a Kociemba-style two-phase algorithm with pruning tables to find short solutions for a given scramble.

## What it is

CubeSolver is a from-scratch, Kociemba-style two-phase Rubik's Cube solver implemented in Java. The codebase is about **5,100 lines** across **9 classes** (7 main classes plus 2 JUnit test classes).

### Algorithmic core

- **Two-phase search**: phase 1 reduces the cube to the `<U,D,F2,B2,L2,R2>` group, and phase 2 finishes the solve using only half-turns of the side faces.
- **IDA\* / iterative-deepening search**: each phase searches in deepening bounds using a cost heuristic.
- **Precomputed move and pruning tables**: generated at start-up by `TableGenerator`; includes phase-1 pruning, corner-permutation pruning, and move tables for the reduced coordinate spaces.
- **Symmetry-reduced coordinates**: symmetry classes over the `flip × UDSlice` coordinate, with symmetry multiplication tables (`symMult`, `symMove`) to keep table sizes manageable.
- **Corner-orientation conjugation**: a conjugation table (`conjTableCO`) is used to handle symmetry for corner-orientation coordinates.
- **Optimal-solver mode**: `Solver.solveOptimal` searches for a shortest solution by increasing depth bounds.
- **Parallel search over orientations**: `SolverThread` runs the same scramble in 6 rotated orientations concurrently and cancels the remaining threads once any orientation finds a solution.

## Requirements

- Java 11 or later
- Maven 3.6 or later

## Build

Compile the project with Maven:

```bash
mvn compile
```

To package it as a JAR:

```bash
mvn package
```

## Run the tests

The project uses JUnit 5 (Jupiter). To run all tests:

```bash
mvn test
```

### Test files

- `src/test/java/rubik/ScrambleTest.java` reads `testscramble.txt` and verifies that applying each scramble produces the expected cube state.
- `src/test/java/rubik/SolverPerformanceTest.java` reads the first 5 scrambles from `scramble_list.txt` and checks that the solver finds a solution of depth ≤ 20 for each within a 5-minute timeout.

## Usage

### Interactive solver

Run the interactive solver from the command line:

```bash
mvn exec:java -Dexec.mainClass="rubik.Solver"
```

You will be prompted to enter a scramble. Then choose:

- `d` — solve within a specified depth (default 20)
- `o` — find an optimal solution
- `t` — solve using multiple threads and orientations

Enter `q` at any prompt to quit.

### Multi-threaded solver demo

Run a demo that searches the same scramble in 6 different orientations in parallel:

```bash
mvn exec:java -Dexec.mainClass="rubik.SolverThread"
```

### Generate pruning tables

Generate phase-1 pruning tables to a file:

```bash
mvn exec:java -Dexec.mainClass="rubik.TableGenerator" -Dexec.args="<depth>"
```

The depth argument is read but the current implementation writes a fixed table to `p1Table.txt`.

### Notation helper

`rubik.Notation` provides the move parsing and scramble generation utilities used by the solver.

## Project layout

```
CubeSolver/
├── pom.xml
├── testscramble.txt
├── scramble_list.txt
├── p1Table12.txt
├── src/
│   ├── main/java/rubik/
│   │   ├── Corner.java
│   │   ├── Cube.java
│   │   ├── Edge.java
│   │   ├── Notation.java
│   │   ├── Solver.java
│   │   ├── SolverThread.java
│   │   └── TableGenerator.java
│   └── test/java/rubik/
│       ├── ScrambleTest.java
│       └── SolverPerformanceTest.java
```

## License

This project is provided as-is for educational and personal use.
