package rubik;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class SolverThread extends Thread{

    private String scramble;
    private Solver solver;
    private static Notation n = new Notation();
    private int index;
    private int depth;
    // claimed by the first thread that finds a solution
    private static final AtomicBoolean found = new AtomicBoolean(false);
    // counted down by every thread as they exit
    private static volatile CountDownLatch doneLatch;
    private static String[][] initRotation = {null, {"y"}, {"x"}, {"x","y"}, {"z"}, 
            {"z","y"}};
    private static String[][] initRotationRev = {null, {"y'"}, {"x'"}, {"y'","x'"}, 
            {"z'"}, {"y'","z'"}};
    
    public SolverThread(String scramble, int depth, int index) {
        this.scramble = scramble;
        try {
            solver = new Solver(false, true);
            this.index = index;
            this.depth = depth;
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // resets the state shared by one group of solver threads
    public static CountDownLatch newRound(int threadCount) {
        found.set(false);
        doneLatch = new CountDownLatch(threadCount);
        return doneLatch;
    }

    public static boolean solutionFound() {
        return found.get();
    }

    @Override
    public void run() {
        CountDownLatch latch = doneLatch;
        try {
            String solveInfo = solver.solve(scramble,depth,false);
            // determine which orientation produced the solution
            if (solveInfo != null && solver.isSolved() 
                    && found.compareAndSet(false, true)) {
                System.out.println(unrotate(solveInfo));
            }
        } finally {
            if (latch != null) {
                latch.countDown();
            }
        }
    }

    // rewrites the scramble and the solution back into original orientation
    private String unrotate(String solveInfo) {
        String[] infoArr = solveInfo.split(System.lineSeparator());
        for (int i = 0; i < infoArr.length; i++) {
            infoArr[i] = unrotateLine(infoArr[i], "Scramble: ");
            infoArr[i] = unrotateLine(infoArr[i], "Solution: ");
        }
        return String.join(System.lineSeparator(), infoArr);
    }

    private String unrotateLine(String line, String label) {
        if (!line.startsWith(label)) {
            return line;
        }
        String moves = line.substring(label.length()).trim();
        return label + n.rotateDimension(moves, initRotationRev[index]);
    }

    public static void main(String[] args) {
        Solver s;
        try {
            s = new Solver(true);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        String scramble = "D L' R2 F2 R2 U2 L2 D R2 U' F2 D' L2 R2 F R' U B' D' R F2";
        s.solveThreaded(scramble, 20, true);
    }

}
