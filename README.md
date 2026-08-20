# CubeSolver

An optimal Rubik's Cube solver written in Java. It uses a Kociemba-style two-phase algorithm with pruning tables to find short solutions for a given scramble.

## What it is

CubeSolver is a from-scratch, Kociemba-style two-phase Rubik's Cube solver implemented in Java. The codebase contains 7 main classes and 2 JUnit test classes.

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

## Setup

The files `p1Table.txt` and `symTableFlipUDSlice.txt` are stored in the repository as compressed `.gz` files because the uncompressed versions exceed GitHub's file-size limits. After cloning, decompress them before building or running the solver:

```bash
./decompress_tables.sh
```

This produces the uncompressed `.txt` files that the solver reads at start-up. If you prefer to decompress manually:

```bash
gunzip -k p1Table.txt.gz symTableFlipUDSlice.txt.gz
```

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

You will be prompted to enter a scramble with Rubik's Cube notation. Then choose:

- `d` — solve within a specified depth (default 20)
- `o` — find an optimal solution
- `t` — solve using multiple threads and orientations

Enter `q` at any prompt to quit.

### Why depth 20?

The default depth is 20 because "God's number" for Rubik's Cube is 20: 
every scrambled cube can be solved in 20 moves or fewer. That makes 20 
a safe upper bound. Depth 18 will is sufficient for most scrambles, but 
exhaustively proving that no shorter solution exists can be extremely 
time-consuming, so 20 is a good, practical default. 

Counterintuitively, relaxing constraints by allowing a depth > 20 often leads to worse performance. 
This is because the solver uses a pruning table that gives a lower bound on how many
moves are still needed from any state. A branch is only explored if

```
lower_bound <= remaining_moves_allowed
```

With a tight depth limit (e.g., 20), the remaining budget is small, so
the lower bound frequently exceeds it and huge parts of the search tree
are pruned away.

With a loose limit (e.g., 25), the remaining budget is larger, so the
same lower bound passes the cutoff much more often. Far fewer branches
are pruned, and the search space grows close to exponentially. In a
two-phase solver this effect is doubled: phase 1 has more slack, and
phase 2 also has more slack to explore for every phase-1 candidate.

So pruning is most effective when `maxLength` is slightly greater than the actual
solution length. Because the vast 
majority of scrambles can be optimally solved in 17-18 moves, depth 20 provides 
great performance in most cases. 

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
├── p1Table.txt.gz
├── symTableFlipUDSlice.txt.gz
├── decompress_tables.sh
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
