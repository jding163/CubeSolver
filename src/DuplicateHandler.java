//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashSet;
//import java.io.BufferedWriter;
//import java.io.File;  // Import the File class
//import java.io.FileNotFoundException;  // Import this class to handle errors
//import java.io.FileWriter;
//import java.io.IOException;
//import java.util.Scanner; // Import the Scanner class to read text files
//
///*
// * txt files: dupe_x.txt means that the file contains all dupe solutions to 
// * sequences of x length; solutions should be at least length x;
// */
//public class DuplicateHandler {
//    String[] G1 = {"R", "R'", "R2", "L", "L'", "L2", 
//            "U", "U'", "U2", "D", "D'", "D2", "F", "F'", "F2", "B", "B'", "B2"};
//    private String [][] twoMovers = new String[243][2];
//    private String [] dupeSol = new String[20];
//    private Cube c1 = new Cube();
//    private Cube c2 = new Cube();
//    private StateCheckerDomino dsc = new StateCheckerDomino();
//    private Solver s;
//    private HashSet<String> reducedMoves = new HashSet<String>();
//    private int solCount = 0;
//    private int skipped = 0;
//    private String [] scrambleArr; 
//    private String scramble = ""; 
//    private Notation n = new Notation();
//    private String file;
//    private BufferedWriter writer;
//    String first = null;
//    
//    
//
//    public DuplicateHandler() throws IOException
//    {
//        // process twoMovers
//        int count = 0;
//        for (int i = 0; i < 18; i++)
//        {
//            int g1Index = 0;
//            while (g1Index < 18 && count < 243)
//            {
//                twoMovers[count][0] = G1[i];
//                if(G1[g1Index].charAt(0) == G1[i].charAt(0) 
//                        || Solver.commutativeRedundant(G1[i], G1[g1Index]))
//                {
//                    g1Index += 3;
//                }
//                else
//                {
//                    twoMovers[count][1] = G1[g1Index];
//                    count++;
//                    g1Index++;
//                }
//            }
//        }
//        s = new Solver();
//      
//    }
//    public DuplicateHandler(String filename) throws IOException {
//        this();
//        file = filename;
//        writer = new BufferedWriter(new FileWriter(filename, false));
//    }
//    
//    public String getFirst() {
//        return first;
//    }
//
//    public boolean checkStates(String[] seq1, String[] seq2) {
//        if (seq1 != null)
//        {
//            getC1().reset();
//            getC1().processMoves(seq1);
//        }
//        if (seq2 != null) {
//            c2.reset();
//            c2.processMoves(seq2);
//        }
//        return getC1().isEqual(c2);
//    }
//
//    public void checkStates(int maxLength, boolean write) throws IOException {
//
//        first = null;
//        if (maxLength > 2)
//        {
//            for (int i = 2; i < maxLength; i++)
//            {
//                String [] sol = new String[20];
//                for (int j = 0; j < 243; j++)
//                {
//                    sol[0] = twoMovers[j][0];
//                    sol[1] = twoMovers[j][1];
//                    checkStatesHelper(i + 1, sol, 2, write);
//                }
//            }
//        }
//    }
//
//    private void checkStatesHelper(int maxLength, String [] sol, int index, 
//            boolean write) throws IOException
//    {
//        // U2 R' L F2 R F2 L'
////        if (index > 4 && sol[0] == "U2" && sol[1] == "R'" && sol[2] == "L"
////                && sol[3] == "F2" && sol[4] == "R" //&& sol[5] == "B2"
////                ) {
////            System.out.println("hi");
////        }
//        sol[index] = null;
//        if (maxLength == index)
//            return;
//        else if (index == maxLength - 1) {
//            c2.reset();
//            c2.processMoves(sol);
//            c2.processFacesInt(false);
//
//            if (c2.computeCommonColors(getC1()) < 28) {
//                skipped++;
//                c2.reset();
//                return;
//            }
//            oneMoveLeftDupe(getC1(), c2);
//
//            if (reducedMoves == null || reducedMoves.size() == 0) {
//                skipped++;
//                return;
//            }
//            Cube temp = new Cube();
//            temp.copy(c2);
//            String [] arr = new String[reducedMoves.size()];
//            reducedMoves.toArray(arr);
//            Arrays.sort(arr, Collections.reverseOrder());
//            for (int i = 0; i < arr.length; i++) {    
//                String move = arr[i];
//                char curr = move.charAt(0);
//                char prev = sol[index - 1].charAt(0);
//                char prev2 = ' ';
//                if (index > 2)
//                    prev2 = sol[index - 2].charAt(0);
//                if (!Solver.validNextMove(prev2, prev, curr))
//                {
//                    skipped++;
//                    i+=2;
//                    continue;
//                }
//                solCount++;
//                c2.processMoves(new String[] {move});
//                if (c2.isEqual(getC1())) {
//                    StringBuilder sb = new StringBuilder();
//                    sol[index] = move;
//                    for (int j = 0; j < sol.length; j++)
//                    {
//                        if (sol[j] == null) {
//                            break;
//                        }
//                        dupeSol[j] = sol[j];
//                        sb.append(dupeSol[j]);
//                        
//                        if (j != sol.length - 1 && !(sol[j+1] == null)){
//                            sb.append(" ");
//                        }
//                        
//                    }
//                    if (first == null) {
//                        first = sb.toString();
//                        if (!first.equals(scramble)) {
//                            System.out.println(sb);
//                            if (write) {
//                                writer.append(sb);
//                                String inv = " " + n.inverse(scramble);
//                                writer.append(inv + "\n");
//                            }
//                        }
//                    }
//                    else {
//                        System.out.println(sb);
//                        if (write) {
//                            writer.append(sb);
//                            String inv = " " + n.inverse(scramble);
//                            writer.append(inv + "\n");
//                        }
//                        
//                    }              
//                    sol[index] = null;
//                    
//                }
//                c2.copy(temp);
//            }
//            c2.reset();
//            reducedMoves = null;
//            return;
//        }
//
//        else if (index == maxLength - 2) {
//            c2.reset();
//            c2.processMoves(sol);
//            c2.processFacesInt(false);
//
//            if (c2.computeCommonColors(getC1()) < 8) {
//                skipped++;
//                c2.reset();
//                return;  
//            }
//
//            twoMoveLeftDupe(getC1(), c2);
//
//            if (reducedMoves == null || reducedMoves.size() == 0) {
//                skipped++;
//                return;
//            }
//            sol[index] = null;
//            Cube temp = new Cube();
//            temp.copy(c2);
//            String [] arr = new String[reducedMoves.size()];
//            reducedMoves.toArray(arr);
//            Arrays.sort(arr, Collections.reverseOrder());
//            for (int i = 0; i < arr.length; i++) {    
//                String move = arr[i];
//                char curr = move.charAt(0);
//                char prev = sol[index - 1].charAt(0);
//                char prev2 = ' ';
//                if (index > 2)
//                    prev2 = sol[index - 2].charAt(0);
//                if (!Solver.validNextMove(prev2, prev, curr))
//                {
//                    skipped++;
//                    continue;
//                }
//                solCount++;
//                c2.processMoves(new String[] {move});
//                sol[index] = move;
//                String [] sol1 = Arrays.copyOf(sol, sol.length);
//                checkStatesHelper(maxLength, sol1, index + 1, write);
//                sol[index] = null;
//                c2.copy(temp);
//            }
//            c2.reset();
//            reducedMoves = null;
//            return;
//        }
//
//        for (int i = 0; i < G1.length; i++)
//        {
//            sol[index] = null;
//            solCount++;
//            String move = G1[i];
//            char curr = move.charAt(0);
//            char prev = sol[index - 1].charAt(0);
//            char prev2 = sol[index - 2].charAt(0);
//            if (!Solver.validNextMove(prev2, prev, curr))
//            {
//                i+=2;
//            }
//            else
//            {
//
//                if (index > 3 && sol[index] == "L2" && sol[index-1] == "R2" && sol[index-2]
//                        == "D2" && sol[index-3] == "U2" && sol[index-4] == "L2") {
//                    continue;
//                    //c.processFaces(true);
//                }
//                sol[index] = G1[i];
//                sol[index+1] = null;
//
//                String [] sol1 = Arrays.copyOf(sol, sol.length);
//                checkStatesHelper(maxLength, sol1, index + 1, write);
//
//            }
//        }
//        reducedMoves = null;
//        return;
//    }
//
//    // assumes fixed orientation
//    // l1Locs = 10101010 means that at positions 1,3,5,7, a and b have the same 
//    // colors at some layer
//    // the idea is both if you are one move away from reaching state b,
//    // a must have a 2x3x1 block 
//    public void oneMoveLeftDupe(Cube a, Cube b) {
//        reducedMoves = new HashSet<String>();
//        for (int i = 0; i < Cube.pairs.length; i++) {
//            int c1 = Cube.pairs[i][0];
//            int c2 = Cube.pairs[i][1];
//            int l1Other = 0;
//            int l2Other = 0;
//            int l1Locs = 0;
//            int l2Locs = 0;
//            boolean stop = false;
//            for (int j = 0; j < 8; j++) {
//                if (a.faces2D[c1][j] != b.faces2D[c1][j]) {
//                    l1Other++;
//                    if (l1Other > 3) {
//                        stop = true;
//                        break;
//                    }
//
//                }
//                else {
//                    l1Locs |= 1;
//                }
//                l1Locs <<= 1;
//                if (a.faces2D[c2][j] != b.faces2D[c2][j]) {
//                    l2Other++;
//                    if (l2Other > 3) {
//                        stop = true;
//                        break;
//                    }
//
//                }
//                else {
//                    l2Locs |= 1;
//                }
//                l2Locs <<= 1;
//            }
//            if (stop) 
//                continue;
//            l1Locs >>= 1;
//                l2Locs >>= 1;
//                OMLDupeHelper(l1Locs, l2Locs, i);
//        }
//    }
//
//    // faces = 0 for UD, 1 for FB, 2 for RL
//    private boolean OMLDupeHelper(int f1, int f2, int faces) {
//        int f1bits = f1;
//        int f2bits = f2;
//        switch (faces) {
//            case 0:
//                if (f1 == 0b11111111) {
//                    reducedMoves.add("U");
//                    reducedMoves.add("U'");
//                    reducedMoves.add("U2");
//                }
//                if (f2 == 0b11111111) {
//                    reducedMoves.add("D");
//                    reducedMoves.add("D'");
//                    reducedMoves.add("D2");
//                }
//                f1bits = f1 & 0b11000111;
//                f2bits = f2 & 0b11000111;
//                if (f1bits == 0b11000111 && f2bits == 0b11000111) {
//                    reducedMoves.add("R");
//                    reducedMoves.add("R'");
//                    reducedMoves.add("R2");
//                }
//
//                f1bits = f1 & 0b1111100;
//                f2bits = f2 & 0b1111100;
//                if (f1bits == 0b1111100 && f2bits == 0b1111100) {
//                    reducedMoves.add("L");
//                    reducedMoves.add("L'");
//                    reducedMoves.add("L2");
//
//                }
//
//                f1bits = f1 & 0b11110001;
//                f2bits = f2 & 0b11111;
//                if (f1bits == 0b11110001 && f2bits == 0b11111) {
//                    reducedMoves.add("F");
//                    reducedMoves.add("F'");
//                    reducedMoves.add("F2");
//
//                }
//
//                f1bits = f1 & 0b11111;
//                f2bits = f2 & 0b11110001;
//                if (f1bits == 0b11111 && f2bits == 0b11110001) {
//                    reducedMoves.add("B");
//                    reducedMoves.add("B'");
//                    reducedMoves.add("B2");
//
//                }
//                break;
//            case 1:
//                if (f1 == 0b11111111) {
//                    reducedMoves.add("F");
//                    reducedMoves.add("F'");
//                    reducedMoves.add("F2");
//                }
//                if (f2 == 0b11111111) {
//                    reducedMoves.add("B");
//                    reducedMoves.add("B'");
//                    reducedMoves.add("B2");
//                }
//                f1bits = f1 & 0b11000111;
//                f2bits = f2 & 0b1111100;
//                if (f1bits == 0b11000111 && f2bits == 0b1111100) {
//                    reducedMoves.add("R");
//                    reducedMoves.add("R'");
//                    reducedMoves.add("R2");
//
//                }
//
//                f1bits = f1 & 0b1111100;
//                f2bits = f2 & 0b11000111;
//                if (f1bits == 0b1111100 && f2bits == 0b11000111) {
//                    reducedMoves.add("L");
//                    reducedMoves.add("L'");
//                    reducedMoves.add("L2");
//
//                }
//
//                f1bits = f1 & 0b11110001;
//                f2bits = f2 & 0b11110001;
//                if (f1bits == 0b11110001 && f2bits == 0b11110001) {
//                    reducedMoves.add("D");
//                    reducedMoves.add("D'");
//                    reducedMoves.add("D2");
//
//                }
//
//                f1bits = f1 & 0b11111;
//                f2bits = f2 & 0b11111;
//                if (f1bits == 0b11111 && f2bits == 0b11111) {
//                    reducedMoves.add("U");
//                    reducedMoves.add("U'");
//                    reducedMoves.add("U2");
//
//                }
//                break;
//            case 2:
//                if (f1 == 0b11111111) {
//                    reducedMoves.add("R");
//                    reducedMoves.add("R'");
//                    reducedMoves.add("R2");
//                }
//                if (f2 == 0b11111111) {
//                    reducedMoves.add("L");
//                    reducedMoves.add("L'");
//                    reducedMoves.add("L2");
//                }
//                f1bits = f1 & 0b11000111;
//                f2bits = f2 & 0b1111100;
//                if (f1bits == 0b11000111 && f2bits == 0b1111100) {
//                    reducedMoves.add("F");
//                    reducedMoves.add("F'");
//                    reducedMoves.add("F2");
//
//                }
//
//                f1bits = f1 & 0b1111100;
//                f2bits = f2 & 0b11000111;
//                if (f1bits == 0b1111100 && f2bits == 0b11000111) {
//                    reducedMoves.add("B");
//                    reducedMoves.add("B'");
//                    reducedMoves.add("B2");
//
//                }
//
//                f1bits = f1 & 0b11110001;
//                f2bits = f2 & 0b11110001;
//                if (f1bits == 0b11110001 && f2bits == 0b11110001) {
//                    reducedMoves.add("D");
//                    reducedMoves.add("D'");
//                    reducedMoves.add("D2");
//
//                }
//
//                f1bits = f1 & 0b11111;
//                f2bits = f2 & 0b11111;
//                if (f1bits == 0b11111 && f2bits == 0b11111) {
//                    reducedMoves.add("U");
//                    reducedMoves.add("U'");
//                    reducedMoves.add("U2");
//
//                }
//                break;
//        }
//        if (reducedMoves == null || reducedMoves.size() == 0) {
//            return false;
//        }
//        return true;
//    }
//
//    // out[0]: 0: 2x3x1; 1: 2x2x1 and 1x1x2; 2: 2x2x1; 3: line;
//    // out[1]: 0: ud; 1: fb; 2: rl
//    // {-1,-1} means skip
//    public void twoMoveLeftDupe(Cube a, Cube b) {
//        reducedMoves = new HashSet<String>();
//        boolean stop = false;
//        for (int i = 0; i < Cube.pairs.length; i++) {
//            int c1 = Cube.pairs[i][0];
//            int c2 = Cube.pairs[i][1];
//            int l1Other = 0;
//            int l2Other = 0;
//            int l1Locs = 0;
//            int l2Locs = 0;
//            stop = false;
//            for (int j = 0; j < 8; j++) {
//                if (a.faces2D[c1][j] != b.faces2D[c1][j]) {
//                    l1Other++;
//                    if (l1Other > 6) {
//                        stop = true;
//                        break;
//                    }
//
//                }
//                else {
//                    l1Locs |= 1;
//                }
//                l1Locs <<= 1;
//                if (a.faces2D[c2][j] != b.faces2D[c2][j]) {
//                    l2Other++;
//                    if (l2Other > 6) {
//                        stop = true;
//                        break;
//                    }
//
//                }
//                else {
//                    l2Locs |= 1;
//                }
//                l2Locs <<= 1;
//            }
//            if (stop) {
//                continue;
//            }
//            l1Locs >>= 1;
//                l2Locs >>= 1;
//                TMLDupeHelper(l1Locs, l2Locs, i);
//        }
//    }
//
//    private void TMLDupeHelper(int f1, int f2, int i) {
//        
//        if (f1 == 0b11111111 && f1 == f2) {
//            twoMoveSolved(i);
//        }
//        
//        int f1bits = f1;
//        int f2bits = f2;
//        boolean hasf1 = false;
//        boolean hasf2 = false;
//        for (int config : dsc.block231) {
//            f1bits = f1 & config;
//            f2bits = f2 & config;
//            if (!hasf1 && dsc.block231.contains(f1bits)) {
//                hasf1 = true;
//            }
//            if (!hasf2 && dsc.block231.contains(f2bits)) {
//                hasf2 = true;     
//            } 
//            if (hasf1 && hasf2) {
//                Collections.addAll(reducedMoves, G1);
//                return;
//            }
//        }
//
//        hasf1 = false;
//        hasf2 = false;
//        for (int config : dsc.block221) {
//            f1bits = f1 & config;
//            f2bits = f2 & config;
//            if (!hasf1 && dsc.block221.contains(f1bits)) {
//                hasf1 = true;
//            }
//            if (!hasf2 && dsc.block221.contains(f2bits)) {
//                hasf2 = true;     
//            } 
//            if (hasf1 && hasf2) {
//                twoMoveLineAnd221(i);
//                break;
//            }
//        }
//
//        hasf1 = false;
//        hasf2 = false;
//        for (int config : dsc.line0c) {
//            f1bits = f1 & config;
//            f2bits = f2 & config;
//            if (!hasf1 && dsc.line0c.contains(f1bits)) {
//                hasf1 = true;
//            }
//            if (!hasf2 && dsc.line0c.contains(f2bits)) {
//                hasf2 = true;     
//            } 
//            if (hasf1 && hasf2) {
//                twoMoveLineAnd221(i);
//                break;
//            }
//        }
//    }
//    
//    public void twoMoveSolved(int scheme) {
//        String [] a;
//        switch (scheme) {
//            case 0: 
//                a = new String []{"U", "U'", "U2", "D", "D'", "D2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            case 1:
//                a = new String []{"F", "F'", "F2", "B", "B'", "B2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            case 2:
//                a = new String []{"R", "R'", "R2", "L", "L'", "L2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            default:
//                break;
//        }
//    }
//    
//    public void twoMoveLineAnd221(int scheme) {
//        String [] a;
//        switch (scheme) {
//            case 0: 
//                a = new String []{"R","L", "F", "B", "R'", "L'", "F'", "B'",
//                        "R2", "L2", "F2", "B2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            case 1:
//                a = new String []{"R","L", "U", "D", "R'", "L'", "U'", "D'",
//                        "R2", "L2", "U2", "D2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            case 2:
//                a = new String []{"F","B", "U", "D", "F'", "B'", "U'", "D'",
//                        "F2", "B2", "U2", "D2"};
//                Collections.addAll(reducedMoves, a);
//                break;
//            default:
//                break;
//        }
//    }
//
//    public static void main (String [] args) throws IOException {
//        String seq = "R U2 R'";
////        DuplicateHandler dh = new DuplicateHandler("dupeR2L2.txt");
//        DuplicateHandler dh = new DuplicateHandler();
////        dh.scrambleArr = dh.getC1().readSequence();
////        for (int i = 0; i < dh.scrambleArr.length; i++) {
////            if (i != dh.scrambleArr.length - 1)
////                dh.scramble += dh.scrambleArr[i] + " ";
////            else
////                dh.scramble += dh.scrambleArr[i];
////            
////        }
//
//        dh.c1 = new Cube(seq);
//        dh.scramble = seq;
//        dh.getC1().processFaces(false);
//        dh.getC1().processFacesInt(false);
//        //String s1 = "R2 L2 B2 F2";
//        //String s2 = "F2 B2 R2 L2";
//        //String [] seq1 = s1.split(" ");
//        //String [] seq2 = s2.split(" ");
//        HashSet<String> hs = new HashSet<String>();
//        long startTime = System.currentTimeMillis();
//        dh.checkStates(7, false);
//        
////        try {
////            File myObj = new File("dupe_1.txt");
////            Scanner myReader = new Scanner(myObj);
////            BufferedWriter writer = 
////                    new BufferedWriter(new FileWriter("dupe1_deriv1.txt", true));
////            //writer.write("");
////            while (myReader.hasNextLine()) {
////              String data = myReader.nextLine();
////              String r1 = dh.n.comm(dh.n.rotateAlg(data, "x"));
////              String r2 = dh.n.comm(dh.n.rotateAlg(data, "x'"));
////              String r3 = dh.n.comm(dh.n.rotateAlg(data, "z"));
////              String r4 = dh.n.comm(dh.n.rotateAlg(data, "z'"));
////              String r5 = dh.n.comm(dh.n.mirror(data, "UD"));
////              String [] newSols = {r1,r2,r3,r4,r5};
////              
////              for (int i = 0; i < newSols.length; i++) {
////                  String sol = newSols[i];
////                  int size = hs.size();
////                  hs.add(sol);
////                  if (hs.size() != size) {
////                      writer.append(sol + "\n");
////                  }
////              }
////            }
////            myReader.close();
////            writer.close();
////          } catch (IOException e) {
////            System.out.println("An error occurred.");
////            e.printStackTrace();
////          }
//        
//        long endTime = System.currentTimeMillis();
//        long duration = (endTime - startTime);
//        System.out.println("Duration: " + duration + " ms");
////        System.out.println("Solution Count: " + dh.solCount);
////        System.out.println("Skipped: " + dh.skipped);
//        if (dh.writer != null)
//            dh.writer.close();
//    }
//
//    public Cube getC1() {
//        return c1;
//    }
//
//    public void setC1(Cube c1) {
//        this.c1 = c1;
//    }
//
//}
