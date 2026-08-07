package rubik;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SolverPerformanceTest {

    private static final String SCRAMBLE_FILE = "scramble_list.txt";
    private static final int TEST_COUNT = 5;
    private static final int MAX_SOLUTION_LENGTH = 20;

    private static Solver solver;

    @BeforeAll
    static void setUp() throws IOException {
        solver = new Solver(true);
    }

    static Stream<Arguments> scrambleCases() throws IOException {
        List<String> scrambles = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(SCRAMBLE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    scrambles.add(trimmed);
                }
            }
        }

        List<Arguments> cases = new ArrayList<>();
        for (int i = 0; i < Math.min(TEST_COUNT, scrambles.size()); i++) {
            cases.add(Arguments.of(i + 1, scrambles.get(i)));
        }
        return cases.stream();
    }

    @ParameterizedTest(name = "scramble #{0}")
    @MethodSource("scrambleCases")
    @Timeout(value = 5, unit = TimeUnit.MINUTES)
    void solverFindsSolutionForScramble(int index, String scramble) {
        String solution = solver.solve(scramble, MAX_SOLUTION_LENGTH, false);
        assertNotNull(solution, "Solver should find a solution for scramble: " + scramble);
        assertFalse(solution.trim().isEmpty(), "Solution should not be empty");
    }
}
