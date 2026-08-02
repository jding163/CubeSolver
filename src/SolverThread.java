import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public class SolverThread extends Thread{

    private String scramble;
    private Solver solver;
    private static Solver s;
    private static Notation n = new Notation();
    private int index;
    private int depth;
    private volatile static boolean found = false;
    private static String[][] initRotation = {null, {"y"}, {"x"}, {"x","y"}, {"z"}, 
            {"z","y"}};
    private static String[][] initRotationRev = {null, {"y'"}, {"x'"}, {"y'","x'"}, 
            {"z'"}, {"y'","z'"}};

        
//    static {
//        try {
//            s = new Solver(true);
//            System.out.println("Finished tables");
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
    
    public SolverThread(String scramble, int depth, int index) {
        this.scramble = scramble;
        try {
            solver = new Solver(false);
            this.index = index;
            this.depth = depth;
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    
    @Override
    public synchronized void run() {
            String solveInfo = solver.solve(scramble,depth,false);
            if (solveInfo != null && !Thread.interrupted()) {

                    String []infoArr = solveInfo.split(System.lineSeparator());
                    infoArr[1] = n.rotateDimension(infoArr[1], initRotationRev[index]);
                    infoArr[2] = n.rotateDimension(infoArr[2], initRotationRev[index]);
                    solveInfo = String.join("\n", infoArr);
                    System.out.println(solveInfo);
                    throw new RuntimeException();
            }
    }

    public static void main(String[] args) {
        try {
            s = new Solver(true);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        SolverThread [] solvers = new SolverThread[6];
        String scramble = "D L' R2 F2 R2 U2 L2 D R2 U' F2 D' L2 R2 F R' U B' D' R F2";
        String[] scrambles = new String[6];
        scrambles[0] = scramble;
        scrambles[1] = n.rotateDimension(scramble, 'y');
        
        scrambles[2] = n.rotateDimension(scramble, 'x');
        scrambles[3] = n.rotateDimension(scramble, 'x');
        scrambles[3] = n.rotateDimension(scrambles[3], 'y');
        
        scrambles[4] = n.rotateDimension(scramble, 'z');
        scrambles[5] = n.rotateDimension(scramble, 'z');
        scrambles[5] = n.rotateDimension(scrambles[5], 'y');
        for (int i = 0; i < 6; i++) {
            solvers[i] = new SolverThread(scrambles[i], 20,i);
        }
        
        CountDownLatch latch = new CountDownLatch(1);
        Thread.UncaughtExceptionHandler h = (thread, exception) -> {
            for (int i = 0; i < 6; i++) {
                solvers[i].interrupt();
            }
            latch.countDown();
        };
        
        for (int i = 0; i < 6; i++) {
            solvers[i].setUncaughtExceptionHandler(h);
            solvers[i].start();
        }
    }

}
