package rubik;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScrambleTest {

    private static final String TEST_FILE = "testscramble.txt";

    static Stream<Arguments> scrambleCases() throws IOException {
        List<Arguments> cases = new ArrayList<>();
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(TEST_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        int i = 0;
        while (i < lines.size()) {
            // skip leading blank lines
            while (i < lines.size() && lines.get(i).trim().isEmpty()) {
                i++;
            }
            if (i >= lines.size()) {
                break;
            }

            String scramble = lines.get(i).trim();
            i++;

            // skip blank line after scramble
            while (i < lines.size() && lines.get(i).trim().isEmpty()) {
                i++;
            }

            // read next 7 non-blank lines as expected output
            List<String> expected = new ArrayList<>();
            while (i < lines.size() && expected.size() < 7) {
                String l = lines.get(i).trim();
                i++;
                if (!l.isEmpty()) {
                    expected.add(l);
                }
            }

            if (!scramble.isEmpty() && expected.size() == 7) {
                cases.add(Arguments.of(scramble, expected));
            }

            // skip trailing blank lines before next entry
            while (i < lines.size() && lines.get(i).trim().isEmpty()) {
                i++;
            }
        }

        return cases.stream();
    }

    @ParameterizedTest(name = "scramble = {0}")
    @MethodSource("scrambleCases")
    void scrambleProducesExpectedState(String scramble, List<String> expected) {
        Cube cube = new Cube(scramble);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));
        try {
            cube.processFaces(true);
            cube.printCenters();
        } finally {
            System.out.flush();
            System.setOut(originalOut);
        }

        List<String> actual = Arrays.stream(baos.toString().split("\r?\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        assertEquals(7, actual.size(), "Cube should produce 7 state lines (6 faces + centers)");

        for (int j = 0; j < 7; j++) {
            assertEquals(expected.get(j).trim(), actual.get(j).trim(),
                    "Mismatch on line " + (j + 1) + " for scramble: " + scramble);
        }
    }
}
