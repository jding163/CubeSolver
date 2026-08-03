import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.CountDownLatch;
public class Solver {
    private Cube c = new Cube();
    private Cube cx = new Cube();
    private Cube cz = new Cube();
    private Cube[] states = {c,cx,cz};

    private Cube initState = new Cube();
    private Cube initStateX = new Cube();
    private Cube initStateZ = new Cube();
    private Cube[] initStates = {initState,initStateX,initStateZ};

    private static final String[] g1 = {"R", "R'", "R2", "L", "L'", "L2", 
            "U", "U'", "U2", "D", "D'", "D2", "F", "F'", "F2", "B", "B'", "B2"}; 
    private static final String[] g1x = {"R", "R'", "R2", "L", "L'", "L2",
            "B", "B'", "B2", "F", "F'", "F2", "U", "U'", "U2","D", "D'", "D2"};
    private static final String[] g1z = {"D", "D'", "D2","U", "U'", "U2",
            "R", "R'", "R2", "L", "L'", "L2","F", "F'", "F2", "B", "B'", "B2"};
    //String[][] g1s = {g1,g1x,g1z};


    private static final String[] g2 = {"U", "U'", "U2", "D", "D'", "D2", "R2", "L2", "F2", "B2"};
    private static final String[] g2fb = {"F","F'", "F2", "B", "B'", "B2","R2", "L2", "D2", "U2"};
    private static final String[] g2rl = {"L", "L'", "L2","R", "R'", "R2", "U2", "D2", "F2", "B2"};
    private static final String[][] g2s = {g2,g2fb,g2rl};
    
    private static final int[] mto = {0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17};
    private static final int[] mtox = {0,1,2,3,4,5,15,16,17,12,13,14,6,7,8,9,10,11};
    private static final int[] mtoz = {9,10,11,6,7,8,0,1,2,3,4,5,12,13,14,15,16,17};
    private static final int[][] mtos = {mto,mtox,mtoz}; 

    private String[] fullSol = new String[20];
    private static final String [][] twoMovers = new String[243][2];
    private static final String [][] twoMoversX = new String[243][2];
    private static final String [][] twoMoversZ = new String[243][2];
    private static final int[][] twoMoversInt = new int[243][2];
    
    
    private static Notation n = new Notation();
    private boolean dominoFound = false;
    private boolean solved = false;
    static volatile boolean solvedThread = false;
    private long solCount = 0; // number of times p2 is called

    
    private boolean timeLimit = false;

    private TableGenerator tg;

    private static int [][]moveTableEO;
    private static int [][]moveTableCO;
    private static int [][]moveTableCPp1;
    private static int [][]moveTableCPp2;
    private static int [][]moveTableEPe;
    private static int [][]moveTableEPud;
    private static int[][] pruneTableCOEO;
    private static int[] pruneTableCP;
    private static int [] pruneTableP1;
    private static int [][]symMove;
    private static int[][]moveTableFlipUDSliceRep;
    private static int[][]symMult;
    private static int[][]conjTableCO;
    
    private static HashMap<Integer,Integer> classFlipUDSliceIndex = new HashMap<Integer,Integer>();
    
    private int oneMoveLeft=0;
    private long duration;

    public Solver (boolean initTable) throws IOException {
        if (initTable) {
            int count = 0;
            for (int i = 0; i < 18; i++)
            {
                int g1Index = 0;
                while (g1Index < 18 && count < 243)
                {
                    twoMoversInt[count][0] = i;
                    twoMovers[count][0] = g1[i];
                    twoMoversX[count][0] = g1x[i];
                    twoMoversZ[count][0] = g1z[i];
                    if(g1[g1Index].charAt(0) == g1[i].charAt(0) 
                            || commutativeRedundant(g1[i], g1[g1Index]))
                    {
                        g1Index += 3;
                    }
                    else
                    {
                        twoMoversInt[count][1] = g1Index;
                        twoMovers[count][1] = g1[g1Index];
                        twoMoversX[count][1] = g1x[g1Index];
                        twoMoversZ[count][1] = g1z[g1Index];
                        count++;
                        g1Index++;
                    }
                }
            }
            long startTime = System.currentTimeMillis();
            tg = new TableGenerator(startTime);
            fillTables(startTime,tg.tableTime);
        }
    }
    
    public boolean getSolved() {
        return solved;
    }
    
    public static boolean commutativeRedundant(String a, String b)
    {
        char x = a.charAt(0);
        char y = b.charAt(0);
        return (x == 'L' && y == 'R') || (x == 'D' && y == 'U') || 
                (x == 'B' && y == 'F');
    }

    public static boolean validNextMove(char prev2, char prev, char curr)
    {
        if (curr == prev)
            return false;
        if (commutativeRedundant(Character.toString(prev), Character.toString(curr)))
            return false;
        if (n.isOR(prev2, prev, curr))
            return false;
        return true;
    }

    public boolean checkUDEdgeDomino(Cube cube) {
        for (int i = 8; i < 12;i++) {
            if (cube.edges[i].getPiece()<8)
                return false;
        }
        return true;
    }

    public void fillTables(long startTime, long initTimeElapsed) throws IOException {
        long timeForStep=0;
        long timeElapsed = initTimeElapsed;
        moveTableCO = tg.moveTableCO;
        moveTableEO = tg.moveTableEO;
        moveTableCPp1 = tg.moveTableCPp1;
        moveTableCPp2 = tg.moveTableCPp2;
        moveTableEPe= tg.moveTableEPe;
        moveTableEPud=tg.moveTableEPud;
        classFlipUDSliceIndex=tg.classFlipUDSliceIndex;
        symMove = tg.symMove;
        moveTableFlipUDSliceRep=tg.moveTableFlipUDSliceRep;
        symMult=tg.symMult;
        conjTableCO=tg.conjTableCO;
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("Table copying complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();
        
//        pruneTableCOEO = tg.genCOEOTable();
//        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
//        timeElapsed = System.currentTimeMillis() - startTime;
//        System.out.println("pruneTableCOEO complete");
//        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
//        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
//        System.out.println();
        
        pruneTableCP = tg.genCPTable();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("pruneTableCP complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();
        
        //pruneTableP1 = tg.genTableP1(10);
        pruneTableP1 = tg.readP1Table("p1Table.txt");
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("pruneTableP1 complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();
    }
    // maxLength is max length of the domino solution
    // maxTotal is max length of whole solution
    public boolean phase1(int maxLength, int maxTotal) {
        //System.out.println("maxLength: "+maxLength + "; maxTotal: " + maxTotal);
        int []co = {c.getCO(),cx.getCO(),cz.getCO()};
        int []eo = {c.getEO(),cx.getEO(),cz.getEO()};
        


        if(maxLength==0)
        {
            if(co[0] == 0&& eo[0]==0 && initStates[0].getFlipUDSlice()==0) {
                String[]p1sol=new String[0];
                int depth = Math.min(14,maxTotal);
                phase2(depth,0,p1sol,0,initStates[0].initCP);
                return true;
            }
            
        }


        if(maxLength>=1) {
            states[0].copy(initState);
            states[1].copy(initStateX);
            states[2].copy(initStateZ);
            String [] sol = new String[maxLength];
            int [] solInt = new int[maxLength];
            Arrays.fill(solInt,-1);
            for(int i = 0; i < 18;i++) {
                states[0].move(g1[i]);

                sol[0]=g1[i];
                solInt[0]=i;
                
                int currCO = states[0].getCO();
                int currFlipUDSlice=-1;
                int raw =states[0].getFlipUDSlice();
                states[0].copy(initStates[0]);
                int sym=-1;
                boolean esc = false;
                for (int f2=0; f2<2;f2++) {
                    for (int u4 = 0; u4<4;u4++) {
                        for (int rl = 0; rl<2;rl++) {
                            Cube cube = new Cube();
                            cube.processSymInv(0,f2,u4,rl);
                            cube.setFlipUDSlice(raw);
                            cube.processSym(0,f2,u4,rl);
                            int state = cube.getFlipUDSlice();
                            if(classFlipUDSliceIndex.containsKey(state)) {
                                sym=8*f2+2*u4+rl;
                                int ecIndex = classFlipUDSliceIndex.get(state);
                                currFlipUDSlice = 16*ecIndex+sym;
                                esc=true;
                                break;
                            }
                        }
                        if(esc)
                            break;
                    }
                    if(esc)
                        break;
                }
                phase1Helper(maxLength,1,sol, solInt, currCO,currFlipUDSlice,
                        maxTotal);
            }
        }
        return dominoFound;
    }

    private void phase1Helper(int maxLength, int index, String [] sol,
            int[] solInt, int prevCO, int prevFlipUDSlice,
            int maxTotal) {
        
        if (solved || solvedThread)
            return;
        if (index == maxLength) {

            if(prevCO == 0 && prevFlipUDSlice/16==0) {
                int currCP = initState.initCP;

                for (int i = 0; i < solInt.length;i++) {
                    int moveInt = solInt[i];
                    currCP = moveTableCPp1[currCP][moveInt];
                }
                solCount++;
                int movesLeft=maxTotal-index;
                if(pruneTableCP[currCP]<=movesLeft) {
                    phase2(maxTotal,index,sol,0,currCP);
                    if(solved || solvedThread)
                        return;
                }
            }
        }
        
        else {
            if(prevCO == 0 && prevFlipUDSlice/16==0) {
                return;
            }
            for (int i = 0; i < g1.length; i++)
            {
                sol[index] = null;
                solInt[index] = -1;
                int currGen = i/3;
                int prevGen = solInt[index-1]/3;
                if(currGen==prevGen) {
                    i+=2;
                    continue;
                }
                if(prevGen%2 == 1 && (currGen == prevGen-1)) {
                    i+=2;
                    continue;
                }
                else
                {
                    String move = g1[mto[i]];

                    int co = 0;
                    int moveRot = i;
                    co = moveTableCO[prevCO][moveRot];                        

                    int prevSym = prevFlipUDSlice%16;
                    int prevECIndex = prevFlipUDSlice/16;
                    int moveInt = symMove[prevSym][moveRot];


                    int rjm = moveTableFlipUDSliceRep[prevECIndex][moveInt];
                    int ecIndex1 = rjm/16;
                    int sym1 = rjm%16;

                    int symProd = symMult[sym1][prevSym];
                    int flipudslice = 16*ecIndex1 + symProd;   

                    int coSym = conjTableCO[co][symProd];

                    int coord = 2187*ecIndex1 + coSym;
                    

                    int movesLeft;              
                    int movesLeftUD=pruneTableP1[coord];

                    int movesLeftForP1 = maxLength-index;
                    movesLeft = movesLeftUD;
                    if(movesLeft <= movesLeftForP1) {
                        sol[index] = move;
                        solInt[index] = i;
                        phase1Helper(maxLength, index+1, sol, solInt,
                                co,flipudslice,maxTotal);
                    }
    
                }
            }
            sol[index] = null;
            solInt[index] = -1;
        }
    }
    
    

    // maxLength is max length of the domino solution
    // maxTotal is max length of whole solution
    public boolean phase1Optimal(int maxTotal) {
        System.out.println("maxTotal: " + maxTotal);
        long startTime = System.currentTimeMillis();
        
        if(maxTotal==0)
        {

            if(c.isSolved()) {
                fullSol[0] = null;
                solved = true;
                solvedThread = true;
                return solved;
            }
        }
        
        int []co = {c.getCO(),cx.getCO(),cz.getCO()};
        int []eo = {c.getEO(),cx.getEO(),cz.getEO()};
        
        int []flipudslice = {c.getFlipUDSlice(),cx.getFlipUDSlice(),cz.getFlipUDSlice()};

        initState.copy(c);
        initStateX.copy(cx);
        initStateZ.copy(cz);




//        if (maxLength == 1)
//        {
//            // 1 move
//            for (int i = 0; i < g1.length; i++) { 
//                for (int j = 0; j <3;j++) {
//                    states[j].copy(initStates[j]);
//                    int currCO = co[j];
//                    int currEO = eo[j];
//                    int moveInd = mtos[j][i];
//                    if (moveTableCO[currCO][moveInd] == 0 
//                            && moveTableEO[currEO][moveInd]==0) {
//                        states[j].move(g1[moveInd]);
//                        if (checkUDEdgeDomino(states[j])) {
//                            dominoSol[0] = g1[i];
//                            dominoFound = true;
//                            states[j].copy(initStates[j]);
//                            return true;
//                        }
//                    }
//                }
//
//            }
//        }

        if(maxTotal>=1) {
            states[0].copy(initState);
            states[1].copy(initStateX);
            states[2].copy(initStateZ);
            String [] sol = new String[maxTotal];
            int [] solInt = new int[maxTotal];
            Arrays.fill(solInt,-1);
            for(int i = 0; i < 18;i++) {
                states[0].move(g1[i]);
                states[1].move(g1x[i]);
                states[2].move(g1z[i]);
                sol[0]=g1[i];
                solInt[0]=i;
                
                for (int j = 0; j<3;j++) {
                    int currCO = states[j].getCO();
                    co[j] = currCO;
                    int raw =states[j].getFlipUDSlice();
                    states[j].copy(initStates[j]);
                    int sym=-1;
                    boolean esc = false;
                    for (int f2=0; f2<2;f2++) {
                        for (int u4 = 0; u4<4;u4++) {
                            for (int rl = 0; rl<2;rl++) {
                                Cube cube = new Cube();
                                cube.processSymInv(0,f2,u4,rl);
                                cube.setFlipUDSlice(raw);
                                cube.processSym(0,f2,u4,rl);
                                int state = cube.getFlipUDSlice();
                                if(classFlipUDSliceIndex.containsKey(state)) {
                                    sym=8*f2+2*u4+rl;
                                    int ecIndex = classFlipUDSliceIndex.get(state);
                                    flipudslice[j] = 16*ecIndex+sym;
                                    esc=true;
                                    break;
                                }
                            }
                            if(esc)
                                break;
                        }
                        if(esc)
                            break;
                    }
                }
                // 
//                int movesLeft;              
//                int movesLeftUD=pruneTableP1[coords[0]];
//                int movesLeftFB=pruneTableP1[coords[1]];
//                int movesLeftRL=pruneTableP1[coords[2]];
//                
//                
//                movesLeft = Math.max(movesLeftUD,movesLeftFB);
//                movesLeft = Math.max(movesLeft,movesLeftRL);
//                if (movesLeftUD==movesLeftFB && movesLeftFB==movesLeftRL)
//                    movesLeft++;
                
                
                phase1OptimalHelper(1,sol, solInt, co,flipudslice,
                        maxTotal);
            }
        }
        long endTime = System.currentTimeMillis();
        System.out.println("Duration: " + (endTime-startTime));
        if(maxTotal==16)
            System.out.println("oneMoveLeft: " + oneMoveLeft);
        return dominoFound;
    }

    private void phase1OptimalHelper(int index, String [] sol,
            int[] solInt, int []prevCO, int[] prevFlipUDSlice,
            int maxTotal) {
        
        if (solved)
            return;
        if (index == maxTotal) {            
                int currCP = initState.initCP;

                for (int i = 0; i < solInt.length;i++) {
                    int moveInt = solInt[i];
                    currCP = moveTableCPp1[currCP][moveInt];
                }
                if(currCP==0) {
                    
                    Cube ctest = new Cube();
                    ctest.copy(initStates[0]);
                    for(int i = 0; i < sol.length;i++) {
                        if(sol[i]==null)
                            break;
                        ctest.move(sol[i]);
                    }
                    if(ctest.isSolved()) {
                        solved = true;
                        solvedThread = true;
                        for(int i = 0; i < sol.length;i++) {
                            if(sol[i]==null)
                                break;
                            fullSol[i]=sol[i];
                        }
                        return;
                    }
                }
        }
        else {
            for (int i = 0; i < g1.length; i++)
            {
                sol[index] = null;
                solInt[index] = -1;
                int currGen = i/3;
                int prevGen = solInt[index-1]/3;
                if(currGen==prevGen) {
                    i+=2;
                    continue;
                }
                if(prevGen%2 == 1 && (currGen == prevGen-1)) {
                    i+=2;
                    continue;
                }
                else
                {
                    String move = g1[mto[i]];

                    int[]co = new int[3];
                    int[] flipudslice =  new int[3];
                    int[] coords = new int[3];
                    for (int j = 0; j < 3;j++) {
                        int moveRot = mtos[j][i];
                        co[j] = moveTableCO[prevCO[j]][moveRot];                        
                         
                        int prevSym = prevFlipUDSlice[j]%16;
                        int prevECIndex = prevFlipUDSlice[j]/16;
                        int moveInt = symMove[prevSym][moveRot];

                        
                        int rjm = moveTableFlipUDSliceRep[prevECIndex][moveInt];
                        int ecIndex1 = rjm/16;
                        int sym1 = rjm%16;
                        
                        int symProd = symMult[sym1][prevSym];
                        int flipudsliceThis = 16*ecIndex1 + symProd;   
                        flipudslice[j]=flipudsliceThis;
                        
                        int coSym = conjTableCO[co[j]][symProd];
                        
                        int coord = 2187*ecIndex1 + coSym;
                        coords[j]=coord;                        
                    }
                    
                    int movesLeft;              
                    int movesLeftUD=pruneTableP1[coords[0]];
                    int movesLeftFB=pruneTableP1[coords[1]];
                    int movesLeftRL=pruneTableP1[coords[2]];
                    
                    
                    movesLeft = Math.max(movesLeftUD,movesLeftFB);
                    movesLeft = Math.max(movesLeft,movesLeftRL);
//                    if(movesLeft==0)
//                        System.out.print("");
                    if (movesLeftUD==movesLeftFB && movesLeftFB==movesLeftRL
                            && movesLeft!=0)
                        movesLeft++;
                    
                    if(movesLeft==1 && maxTotal==16)
                        oneMoveLeft++;
                    if (movesLeft <= maxTotal-index-1) {
                            sol[index] = move;
                            solInt[index] = i;
                            phase1OptimalHelper(index+1, sol, solInt,
                                    co,flipudslice,maxTotal);
                    }
    
                }
            }
            sol[index] = null;
            solInt[index] = -1;
        }
    }
    
    public boolean phase2(int maxLength, int index, String[] p1sol, 
            int scheme, int prevCP) {
        if (solved)
            return true;
        if (prevCP == 0) {
            Cube ctest = new Cube();
            ctest.copy(initStates[0]);
            for(int i = 0; i < p1sol.length;i++) {
                if(p1sol[i]==null)
                    break;
                ctest.move(p1sol[i]);
            }
            if (ctest.getEP()==0) {  
                solved = true;
                solvedThread = true;
                for(int i = 0; i < p1sol.length;i++) {
                    if(p1sol[i]==null)
                        break;
                    fullSol[i] = p1sol[i];
                }
                return solved;
            }
        }
        int p2Length = maxLength-index;
        
        for (int i = 1; i < p2Length+1;i++) {
            String[] p2Sol = new String[i];
            for (int j = 0; j < g2.length;j++) {
                String move = g2s[scheme][j];
                if(index>=1) {
                    String lastMove= p1sol[index-1];
                    if(lastMove.charAt(0)==move.charAt(0))
                        continue;
                    if(commutativeRedundant(lastMove,move)) {
                        continue;
                    }
                }
                // note: move table should use g2[j], not g2s[scheme][j],
                // to get the correct indices for the move tables
                int cp = moveTableCPp2[prevCP][j];

                int movesLeft = pruneTableCP[cp];
                if(movesLeft <=maxLength-index) {
                    // however, p2sol should be loaded with g2s[scheme][j] 
                    // to keep notational consistency
                    p2Sol[0] = move;
                    phase2Helper(maxLength, index+1,index, p1sol,
                            p2Sol, scheme, cp,p2Length);
                    if(solved || solvedThread)
                        return true;
                }

            }  
        }
        return false;
    }
    
    private void phase2Helper(int maxLength, int index,int orig, 
            String[]p1sol, String[]p2sol, int scheme, int prevCP, int p2Length) {
        if(solved || solvedThread)
            return;
        if (index-orig==p2sol.length) {
            if (prevCP == 0) {
                Cube ctest = new Cube();
                ctest.copy(initStates[0]);
                for(int i = 0; i < orig;i++) {
                    ctest.move(p1sol[i]);
                }
                for(int i = 0; i < p2sol.length;i++) {
                    if(p2sol[i]==null)
                        break;
                    ctest.move(p2sol[i]);
                }
                if (ctest.getEP()==0) {  
                    solved = true;
                    solvedThread = true;
                    for(int i = 0; i < orig;i++) {
                        fullSol[i] = p1sol[i];
                    }
                    for (int i = 0; i<p2sol.length;i++) {
                        if(p2sol[i]==null)
                            break;
                        fullSol[i+orig] = p2sol[i];
                    }
                }
                return;
            }
        }
        else {
            String[] group = g2s[scheme];
            for (int i = 0; i < group.length;i++) {
                p2sol[index-orig] = null;
                String move = group[i];
                String prevMove = p2sol[index-orig - 1];
                char curr = move.charAt(0);
                char prev = prevMove.charAt(0);
                if (curr==prev|| commutativeRedundant(move,prevMove)) {
                    continue;
                }
                
                // note: move table should use g2[i], not g2s[scheme][i],
                // to get the correct indices for the move tables
                int cp = moveTableCPp2[prevCP][i];

                //int movesLeft = Math.max(tableCP[cp],tableEPud[epud]);
                int movesLeft=pruneTableCP[cp];
                if(movesLeft<=maxLength-index) {
                    // however, p2sol should be loaded with g2s[scheme][j] 
                    // to keep notational consistency
                    p2sol[index-orig] = move;
                    phase2Helper(maxLength, index+1,orig, p1sol,p2sol, scheme, 
                            cp,p2Length);
                }
            }
            p2sol[index-orig]=null;
        }
    }
    
    public int findECIndexFromRaw(int raw) {
        for (int f2 = 0; f2 < 2;f2++) {
            for (int u4 = 0; u4<4;u4++) {
                for (int rl = 0; rl<2;rl++) {
                    Cube cube = new Cube();
                    cube.processSymInv(0,f2,u4,rl);
                    cube.setFlipUDSlice(raw);
                    cube.processSym(0,f2,u4,rl);
                    int state = cube.getFlipUDSlice();
                    if(classFlipUDSliceIndex.containsKey(state)) {
                        int index = classFlipUDSliceIndex.get(state);
                        return index;
                    }
                }
            }
        }
        return -1;
    }

    public String solve(Cube cube, int maxLength, boolean print) {
        solved = false;
        solvedThread = false;
        dominoFound=false;
        solCount=0;
        c.copy(cube);
        initState.copy(cube);
        initState.processFaces(false);
        initState.initCP = initState.getCP();
        
        long startTime = System.currentTimeMillis();
        for (int i = 0; i <=maxLength;i++) {
            ///for (int j = 0; j<i;j++) {
                //phase1(j,i);
                phase1(i,maxLength);
                c.copy(initState);

                if(solved || solvedThread)
                    break;
//            }
//            if(solved)
//                break;
        }
        long endTime = System.currentTimeMillis();
        duration = (endTime - startTime);
        return getSolveInfo(maxLength, "none", print);
    }
    
    public String solve(String seq, int maxLength, boolean print) {
        solved = false;
        solvedThread = false;
        dominoFound=false;
        solCount=0;
        
        if(seq==null || seq=="" || solved) {
            //System.out.println("Cube already solved");
            return null;
        }
        String seqx = n.rotateDimension(seq,'x');
        String seqz = n.rotateDimension(seq,'z');
        c = new Cube(seq);
        if(!c.validState)
            return null;
        cx = new Cube(seqx);
        cz = new Cube(seqz);

        initState.copy(c);
        initState.processFaces(false);
        initState.initCP = initState.getCP();

        initStateX.copy(cx);
        initStateX.processFaces(false);
        initStateX.initCP = initStateX.getCP();

        initStateZ.copy(cz);
        initStateZ.processFaces(false);
        initStateZ.initCP = initStateZ.getCP();
        
        long startTime = System.currentTimeMillis();
        for (int i = 0; i <=maxLength;i++) {
            ///for (int j = 0; j<i;j++) {
                //phase1(j,i);
                phase1(i,maxLength);
                c.copy(initState);
                cx.copy(initStateX);
                cz.copy(initStateZ);
                if(solved || solvedThread)
                    break;
//            }
//            if(solved)
//                break;
        }
        long endTime = System.currentTimeMillis();
        duration = (endTime - startTime);
        return getSolveInfo(maxLength, seq, print);
    }
    
    public String getSolveInfo(int maxLength, String seq, boolean print) {
        String ret = "";
        String info = "\nScramble: " + seq + "\nSolution: ";
        if(!solved)
            return null;
        if (solved)
        {
            int len = 0;
            for (int i = 0; i < fullSol.length; i++) {
                if (fullSol[i] == null) {
                    break;
                }
                info += fullSol[i] + " ";
                len++;
            } 
            if(len==0) {
                info = "Cube already solved";
                return info;
            }
            ret = info;
            info += "\nMoves: "+len;
        }
        else {
            info = "No solution found for depth " + maxLength;
        }
        //return ret.trim();
        info += "\nSearch time: " + duration + " ms";
        info += "\nDominos found: " + solCount + "\n";
        if(print) {
            System.out.println(info);
        }
        return info;
    }
    
    public static boolean verifySolution(String info) {
        try {
            int scramStart = info.indexOf("e: ") + 3; // scramble: ...
            int scramEnd = info.indexOf("Sol");
            int solStart = info.indexOf("n: ") + 3; // solution: ...
            int solEnd = info.length();
            String scram = info.substring(scramStart, scramEnd).trim();
            String sol = info.substring(solStart, solEnd).trim();
            
            Cube c = new Cube();
            c.processMoves(scram.split(" "));
            c.processMoves(sol.split(" "));
            return c.isSolved();
        }
        catch (Exception e) {
            System.out.println("bruh");
            e.printStackTrace();
            return false;
        }
    }
    
    public void solveOptimal(String seq) {
        fullSol = new String[20];
        dominoFound=false;
        solved=false;
        solCount=0;
        oneMoveLeft=0;
        
        if(seq==null || seq=="") {
            System.out.println("Cube already solved");
            return;
        }
        String seqx = n.rotateDimension(seq,'x');
        String seqz = n.rotateDimension(seq,'z');
        c = new Cube(seq);
        if(!c.validState)
            return;
        cx = new Cube(seqx);
        cz = new Cube(seqz);

        initState.copy(c);
        initState.processFaces(false);
        initState.initCP = initState.getCP();

        initStateX.copy(cx);
        initStateX.processFaces(false);
        initStateX.initCP = initStateX.getCP();

        initStateZ.copy(cz);
        initStateZ.processFaces(false);
        initStateZ.initCP = initStateZ.getCP();
        
        long startTime = System.currentTimeMillis();
        int solLen=0;
        for (int i = 0; i <=20;i++) {
            if(i>=17)
                break;

            phase1Optimal(i);
            c.copy(initState);
            cx.copy(initStateX);
            cz.copy(initStateZ);
            if(solved || solvedThread) {
                solLen=i;
                break;
            }
            //            }
            //            if(solved)
            //                break;
        }
        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime);
        System.out.println("Duration: " + duration + " ms");
        System.out.println("Domino count: " + solCount);
        if (solved || solvedThread)
        {
            int len = 0;
            for (int i = 0; i < fullSol.length; i++) {
                if (fullSol[i] == null) {
                    break;
                }
                System.out.print(fullSol[i] + " ");
                len++;
            } 
            if(len==0)
                System.out.println("\nCube already solved");
            System.out.println("\nMoves: "+solLen);
        }
    }
    
    public static boolean isNumeric(String str)  
    {  
      try  
      {  
        int d = Integer.parseInt(str);  
      }  
      catch(NumberFormatException nfe)  
      {  
        return false;  
      }  
      return true;  
    }
    
    public void solveThreaded(String scramble, int depth, boolean print) {
        solvedThread = false;
        solved = false;
        SolverThread [] solvers = new SolverThread[6];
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
            solvers[i] = new SolverThread(scrambles[i], depth, i);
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
        try {
            latch.await();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) throws IOException
    {
        Solver s = new Solver(true);
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in));
        String seq = "";
        while (!seq.equals("q")) {
            System.out.println("Enter a cube state to be solved, or 'q' to quit:");

            seq = reader.readLine();
            String state = seq;
            if(!seq.equals("q")) {       
                System.out.println("Enter 'd' for a solve within a "
                        + "certain depth \nEnter 'o' to find the optimal solution");
                seq = reader.readLine();
                if (seq.equals("d")) {
                    System.out.println("Enter depth: ");
                    System.out.println("(default 20 on non-numeric input besides "
                            + "'q')");
                    String depthStr = reader.readLine();
                    if(depthStr.equals("q"))
                        seq = "q";
                    else {
                        int depth = 20;
                        if (Solver.isNumeric(depthStr)) 
                            depth = Integer.parseInt(depthStr);
                        s.solve(state,depth, true);
                    }
                }
                if (seq.equals("t")) {
                    System.out.println("Enter depth: ");
                    System.out.println("(default 20 on non-numeric input besides "
                            + "'q')");
                    String depthStr = reader.readLine();
                    if(depthStr.equals("q"))
                        seq = "q";
                    else {
                        int depth = 20;
                        if (Solver.isNumeric(depthStr)) 
                            depth = Integer.parseInt(depthStr);
                        s.solveThreaded(state,depth, true);
                    }
                }
                else if (seq.equals("o")) {
                    s.solveOptimal(state);
                }
                
            }
            
        }


    }
}
