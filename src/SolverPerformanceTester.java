import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class SolverPerformanceTester {
    
    private static Solver s;
    private static final String FILE = "scramble_list.txt";
    private static List<String> scrambleList = new ArrayList<String>();
    private static String [] scrambleArr;
    
    static {
        
        try {
            s = new Solver(true);
            processScrambleList();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void processScrambleList() throws IOException {
        BufferedReader reader = 
                new BufferedReader(new FileReader(FILE));
        String line = reader.readLine();
        while(line != null) {
            scrambleList.add(line.trim());
            line = reader.readLine();
        }
        reader.close();
        scrambleArr = new String[scrambleList.size()];
        for (int i = 0; i < scrambleArr.length; i++) {
            scrambleArr[i] = scrambleList.get(i);
        }
    }
    
    public static void runTestThreads(int numThreads, int size, int depth) throws InterruptedException {
        System.out.println("Started");
        long startTime = System.currentTimeMillis();
        ThreadPoolExecutor executor = 
                (ThreadPoolExecutor) Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(size);

        for (int i = 0; i < size; i++) {
            String scram = scrambleArr[i];
            executor.submit(() -> {
                try {
                    Solver s1 = new Solver(false);
                    s1.solve(scram, depth, false);
                    latch.countDown();
                    int completed = (int) executor.getCompletedTaskCount();

                    if(completed == (int) (size * 0.25) 
                            || completed == (int) (size * 0.5) 
                            || completed == (int) (size * 0.75)) {
                        System.out.println("Completed " + executor.getCompletedTaskCount() 
                                + "/" + size);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
        executor.shutdown();

        latch.await();
        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime);
        long min = (duration/1000) / 60;
        int sec = (int)((duration/1000) % 60);
        long ms = duration % 1000;
        System.out.println("\nTotal time: " + min + ":" + String.format("%02d", sec) 
            + "." + String.format("%03d", ms) + " (" + duration + " ms)");
        double completionRate = ((double)size/duration) * 1000 * 60 * 60;
        System.out.println("Completion Rate: " + String.format("%.2f", completionRate) + " cubes solved/hr");
    }
    

    
    public static void main(String[] args) throws IOException, InterruptedException {
        SolverPerformanceTester.runTestThreads(8, 100, 20);
    }
}
