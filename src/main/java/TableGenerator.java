import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
public class TableGenerator {
    
    Cube c = new Cube();

    String[] G1 = {"R", "R'", "R2", "L", "L'", "L2", 
            "U", "U'", "U2", "D", "D'", "D2", "F", "F'", "F2", "B", "B'", "B2"}; 
    String[] G2 = {"U", "U'", "U2", "D", "D'", "D2", "R2", "L2", "F2", "B2"};
    String[] G2fb = {"U2", "D2", "R2", "L2", "F", "F'", "F2", "B", "B'", "B2"};
    String[] G2rl = {"U2", "D2", "R", "R'", "R2", "L", "L'", "L2", "F2", "B2"};
    String[] G2all = {"U2","D2","R2","L2","F2","B2"};
    static int[] p1TableCount = {1,1,5,44,487,5841,68364,776568,7950748,52098876,76236234,3771112,129};
    static int[] p1TablePrefixSum = {0,1,2,7,51,538,6379,74743,851311,8802059,60900935,137137169,140908281,140908410};

    String [][] twoMovers = new String[243][2];
    HashSet<String> udSet = new HashSet<String>(Arrays.asList(G2));
    HashSet<String> fbSet = new HashSet<String>(Arrays.asList(G2fb));
    HashSet<String> rlSet = new HashSet<String>(Arrays.asList(G2rl));

    int [][]moveTableEO;
    int [][]moveTableCO;
    int [][]moveTableEPe;
    int [][]moveTableEPud;
    int [][]moveTableCPp1;
    int [][]moveTableCPp2;
    int [][]moveTableUDSlice;
    int [][]symTableUDSlice;
    int [][]symTableFlipUDSlice;
    int [][]symTableEO;
    int [][]symTableCO;
    int [][]symMove;
    int [][]symMult;
    int [][]symMultAlt = new int[16][16];
    int []symInverse = new int[16];
    int [][]moveTableFlipUDSlice;
    int [][]moveTableFlipUDSliceRep;
    int [][]conjTableCO;
    HashMap<Integer, HashSet<Integer>>moveTableFlipUDSliceRepAlts = new
            HashMap<Integer, HashSet<Integer>>();

    long tableTime;

    private boolean useSymReduction = true;


    int[] classFlipUDSliceTable = new int[64430];
    HashMap<Integer,Integer> classFlipUDSliceMoves;
    HashMap<Integer,Integer> classFlipUDSliceIndex = new HashMap<Integer,Integer>();

    BufferedWriter testWriter;

    public TableGenerator(boolean empty) {

    }

    public TableGenerator() throws IOException
    {
        // process twoMovers
        int count = 0;
        for (int i = 0; i < 18; i++)
        {
            int g1Index = 0;
            while (g1Index < 18 && count < 243)
            {
                twoMovers[count][0] = G1[i];
                if(G1[g1Index].charAt(0) == G1[i].charAt(0) 
                        || Solver.commutativeRedundant(G1[i], G1[g1Index]))
                {
                    g1Index += 3;
                }
                else
                {
                    twoMovers[count][1] = G1[g1Index];
                    count++;
                    g1Index++;
                }
            }
        }


        moveTableCO=genMoveTableCO();
        moveTableEO=genMoveTableEO();
        moveTableCPp1=genMoveTableCPp1();
        moveTableCPp2=genMoveTableCPp2();
        moveTableUDSlice=genMoveTableUDSlice();
        moveTableEPud=genMoveTableEPud();
        moveTableEPe=genMoveTableEPe();
        symTableCO=genSymTableCO();
        symTableFlipUDSlice=readSymTableFlipUDSlice();
        symMove=genSymMove();
        conjTableCO=genConjTableCO();
        symMult=genSymMult();
        for (int i = 0; i < 16;i++) {
            for(int j = 0; j<16;j++) {
                if(symMult[i][j] == 0)
                    symInverse[i]=j;
            }
        }
        classFlipUDSliceMoves=genECTable();
        moveTableFlipUDSliceRep=readMoveTableFlipUDSliceRep("moveTableFlipUDSliceRep.txt");
        moveTableFlipUDSliceRepAlts = readMoveTableFlipUDSliceRepAlts("moveTableFlipUDSliceRepAlts.txt");
    }

    public TableGenerator(long startTime) throws IOException
    {
        long timeElapsed = 0;
        long timeForStep = 0;
        // process twoMovers
        int count = 0;
        for (int i = 0; i < 18; i++)
        {
            int g1Index = 0;
            while (g1Index < 18 && count < 243)
            {
                twoMovers[count][0] = G1[i];
                if(G1[g1Index].charAt(0) == G1[i].charAt(0) 
                        || Solver.commutativeRedundant(G1[i], G1[g1Index]))
                {
                    g1Index += 3;
                }
                else
                {
                    twoMovers[count][1] = G1[g1Index];
                    count++;
                    g1Index++;
                }
            }
        }

        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("twoMovers complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();


        moveTableCO=genMoveTableCO();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableCO complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();


        moveTableEO=genMoveTableEO();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableEO complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        moveTableCPp1=genMoveTableCPp1();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableCPp1 complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        moveTableCPp2=genMoveTableCPp2();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableCPp2 complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        moveTableUDSlice=genMoveTableUDSlice();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("genMoveTableUDSlice complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        moveTableEPud=genMoveTableEPud();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableEPud complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        moveTableEPe=genMoveTableEPe();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableEPe complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        symTableCO=genSymTableCO();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("symTableCO complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        symTableFlipUDSlice=readSymTableFlipUDSlice();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("symTableFlipUDSlice complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        symMove=genSymMove();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("symMove complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        conjTableCO=genConjTableCO();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("conjTableCO complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        symMult=genSymMult();
        for (int i = 0; i < 16;i++) {
            for(int j = 0; j<16;j++) {
                if(symMult[i][j] == 0)
                    symInverse[i]=j;
            }
        }
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("symMult and symInverse complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();


        classFlipUDSliceMoves=genECTable();
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("classFlipUDSliceMoves complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();


        moveTableFlipUDSliceRep=readMoveTableFlipUDSliceRep("moveTableFlipUDSliceRep.txt");
        timeForStep = System.currentTimeMillis() - startTime - timeElapsed;
        timeElapsed = System.currentTimeMillis() - startTime;
        System.out.println("moveTableFlipUDSliceRep complete");
        System.out.println("Time for step: " + timeForStep/1000 + " s (" + timeForStep + " ms)");
        System.out.println("Total time elapsed: " + timeElapsed/1000 + " s (" + timeElapsed + " ms)");
        System.out.println();

        tableTime = timeElapsed;
    }

    private HashMap<Integer,Integer> test(int[] table, int depth) throws IOException {
        //testWriter=new BufferedWriter(new FileWriter("alttest.txt", false));;
        c = new Cube();
        HashSet<Integer> hs = new HashSet<Integer>();
        HashMap<Integer,Integer> hsIndex = new HashMap<Integer,Integer>();
        HashMap<Integer,Integer> symCoords = new HashMap<Integer,Integer>();
        for(int i =0; i < table.length;i++) {
            hs.add(table[i]);
            hsIndex.put(table[i], i);
        }

        long startTime = System.currentTimeMillis();
        symCoords.put(0,0);
        for (int j = 1; j <= depth;j++) {
            for (int i = 0; i < 18;i++) {
                String [] moves = new String[depth];
                moves[0] = G1[i];

                int co = 0;
                HashSet<Integer> coords = new HashSet<Integer>();
                int[] movesInt = Notation.movesStringToInt(moves);
                for(int f2 = 0; f2<2;f2++) {
                    for(int u4 = 0;u4<4;u4++) {
                        for(int rl = 0; rl<2;rl++) {
                            int sym = 8*f2 + 2*u4 + rl;
                            int symInv = symInverse[sym];
                            int state = symTableFlipUDSlice[0][symInv];
                            for (int k = 0; k < 1;k++) {
                                state = moveTableFlipUDSlice[state][movesInt[k]];
                            }
                            state = symTableFlipUDSlice[state][sym];

                            //min = Math.min(min,state);
                            if(hsIndex.containsKey(state)) {
                                co=0;
                                co = symTableCO[co][symInv];
                                for (int k = 0; k < 1;k++) {
                                    co = moveTableCO[co][movesInt[k]];
                                }
                                co = symTableCO[co][sym];
                                int ecIndex = hsIndex.get(state);
                                int coord = 2187*ecIndex + co;
                                coords.add(coord);
                            }
                        }
                    }
                }


                for (int coord:coords) {
                    HashSet<Integer> visited=new HashSet<Integer>();
                    visited.add(0);
                    visited.add(coord);
                    testHelper(moves,j,1,hs,hsIndex,symCoords,visited,coord);
                }
            }
        }
        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime);
        System.out.println("Duration: " + duration);

        //testWriter.close();
        return symCoords;
    }

    private void testHelper(String[] moves, int depth, int index, HashSet<Integer> hs,
            HashMap<Integer,Integer> hsIndex,HashMap<Integer,Integer> symCoords,
            HashSet<Integer> visited, int prevCoord) throws IOException {
        if(index==depth) {

            if (!symCoords.containsKey(prevCoord)) {
                symCoords.put(prevCoord,index);
                //                    StringBuilder sb=new StringBuilder();
                //                    for(int i = 0; i < depth;i++) {
                //                        //System.out.print(moves[i] + " ");
                //                        sb.append(moves[i] + " ");
                //                    }
                //                    //System.out.println(": " + prevCoord);
                //                    sb.append(": " + prevCoord+ "\n");
                //                    testWriter.append(sb.toString());
            }
        }
        else {
            for (int i = 0;i<18;i++) {
                if(G1[i].charAt(0) == moves[index-1].charAt(0) 
                        || (moves[index-1].charAt(0) == 'L' && G1[i].charAt(0)=='R')
                        || (moves[index-1].charAt(0) == 'B' && G1[i].charAt(0)=='F')
                        || (moves[index-1].charAt(0) == 'D' && G1[i].charAt(0)=='U')
                        ) {
                    i+=2;
                    continue;
                }
                moves[index]=G1[i];

                int co = 0;
                HashSet<Integer> coords = new HashSet<Integer>();
                int[] movesInt = Notation.movesStringToInt(moves);
                for(int f2 = 0; f2<2;f2++) {
                    for(int u4 = 0;u4<4;u4++) {
                        for(int rl = 0; rl<2;rl++) {

                            int sym = 8*f2 + 2*u4 + rl;
                            int symInv = symInverse[sym];
                            int state = symTableFlipUDSlice[0][symInv];
                            for (int j = 0; j < index+1;j++) {
                                state = moveTableFlipUDSlice[state][movesInt[j]];
                            }
                            state = symTableFlipUDSlice[state][sym];
                            if(hsIndex.containsKey(state)) {
                                if(sym==0)
                                    co=0;
                                co = symTableCO[co][symInv];
                                for (int j = 0; j < index+1;j++) {
                                    co = moveTableCO[co][movesInt[j]];
                                }
                                co = symTableCO[co][sym];
                                int ecIndex = hsIndex.get(state);
                                int coord = 2187*ecIndex + co;
                                coords.add(coord);
                            }
                        }
                    }
                }
                for (int coord:coords) {
                    if((!symCoords.containsKey(coord) || symCoords.get(coord)==index+1)
                            && !visited.contains(coord)
                            ) {
                        boolean a = false;
                        if(visited.contains(coord))
                            a = true;
                        visited.add(coord);
                        int size = symCoords.size();
                        testHelper(moves, depth,index+1,hs,hsIndex,symCoords,visited,coord);
                        int sizeA = symCoords.size();
                        if(a && size != sizeA) {
                            size+=0;
                        }
                    }
                }
                moves[index]=null;
            }
        }
    }




    public int applyConj(int[] moves, int len, int sym) {
        int temp = sym;
        int f2 = temp/8;
        temp-= f2*8;
        int u4 = temp/2;
        temp-= u4*2;
        int rl = temp;
        temp-= rl;
        return applyConj(moves,len,f2,u4,rl);
    }

    public int applyConj(int[] moves, int len, int f2, int u4, int rl) {
        int conj = 8*f2 + 2*u4 + rl;


        int raw= 0;

        if(rl==1) {
            raw = symTableFlipUDSlice[raw][1];
        }
        if (u4!=0) {

            raw = symTableFlipUDSlice[raw][2*((4-u4)%4)];
        }
        if (f2==1) {
            raw = symTableFlipUDSlice[raw][8];
        }
        int flip=raw/495;
        int udslice=raw%495;

        for (int i = 0; i < len;i++) {
            int move = moves[i];
            flip = moveTableEO[flip][move];
            udslice = moveTableUDSlice[udslice][move];
        }

        int coord =  Cube.getFlipUDSlice(flip,udslice);
        coord = symTableFlipUDSlice[coord][conj];

        return coord;
    }


    public int applyConjForCO(int[] moves, int len,int sym) {
        int temp = sym;
        int f2 = temp/8;
        temp-= f2*8;
        int u4 = temp/2;
        temp-= u4*2;
        int rl = temp;
        temp-= rl;
        return applyConjForCO(moves,len,f2,u4,rl);
    }

    public int applyConjForCO(int[] moves, int len, int f2, int u4, int rl) {
        if(moves[0]==12 && u4==3)
            len+=0;


        int conj = 8*f2 + 2*u4 + rl;

        int co=0;

        if(rl==1) {
            co = symTableCO[co][1];
        }
        if (u4!=0) {
            co=symTableCO[co][2*(4-u4)%4];
        }
        if (f2==1) {
            co = symTableCO[co][8];
        }


        for (int i = 0; i < len;i++) {
            int move = moves[i];
            co = moveTableCO[co][move];
        }
        co = symTableCO[co][conj];

        return co;
    }

    public int findEC(int[] moves, int len) {
        int min = 495*2048;
        for (int f2=0; f2<2;f2++) {
            for (int u4 = 0; u4<4;u4++) {
                for (int rl = 0; rl<2;rl++) {
                    int state = applyConj(moves,len,f2,u4,rl);
                    min = Math.min(min, state);

                }
            }
        }
        return min;
    }

    public int getFlipUDSliceSym(int[] moves, int len) {
        int min = 495*2048;
        int sym = 0;
        for (int f2=0; f2<2;f2++) {
            for (int u4 = 0; u4<4;u4++) {
                for (int rl = 0; rl<2;rl++) {
                    int state = applyConj(moves,len,f2,u4,rl);

                    min = Math.min(min, state);
                    if(min==state) {
                        sym = 8*f2 + 2*u4 + rl;
                    }
                    if (classFlipUDSliceIndex.containsKey(min)) {
                        int ind = classFlipUDSliceIndex.get(min);
                        int coord = 16*ind + sym;
                        return coord;
                    }
                }
            }
        }
        int ind = classFlipUDSliceIndex.get(min);
        int coord = 16*ind + sym;


        return coord;
    }

    public HashMap<Integer,Integer> genECTable() {
        int table[] = new int[64430];
        Arrays.fill(table, -1);
        table[0]=0;
        int count = 1;
        HashMap<Integer,Integer> hm = new HashMap<Integer,Integer>();
        hm.put(0,0);
        //findEC(new int[0],0, hs);
        for (int j = 1; j < 10;j++) {
            for (int i = 0; i < G1.length;i++) {


                int[] moves = new int[10];
                Arrays.fill(moves, -1);
                moves[0] = i;
                int ec = findEC(moves,1);
                boolean[] visited = new boolean[64430*16];
                if(ec!=-1)
                    count=genECTableHelper(j,1,count,moves,table,hm,ec,visited);
            }
            if(count>=64430)
                break;

        }

        Arrays.fill(classFlipUDSliceTable,495*2048);

        for(int i = 0; i < count;i++) {
            classFlipUDSliceTable[i] = table[i];
            classFlipUDSliceIndex.put(table[i],i);
        }
        return hm;
    }

    public int[] genTableP1BFS(int maxDepth) {
        int[] counts = new int[13];
                                    
        int size = 2187 * 64430;                                                                                               
        int[] table = new int[size];                                                                                           
        Arrays.fill(table, -1);           
        table[0] = 0;

                                                                                                                               
        int prevFlipUDSlice=0;
        int prevSym = prevFlipUDSlice%16;
        int prevECIndex = prevFlipUDSlice/16;
        int move = symMove[prevSym][0];
        int rjm = moveTableFlipUDSliceRep[prevECIndex][move];
        int ecIndex = rjm/16;
        int sym1 = rjm%16;

        int symProd = symMult[sym1][prevSym];
        int flipudslice = 16*ecIndex + symProd;
        int symProdInv = symInverse[symProd];
        int co = symTableCO[0][symProdInv];
        co = moveTableCO[co][0];
        co = symTableCO[co][symProd];
        int coord = 2187*ecIndex + co;
        int prevCO = moveTableCO[0][0]; 
        prevFlipUDSlice = flipudslice; 
        int coSym = conjTableCO[co][symProd];
        int [][] q = new int[3][size];
        int head = 0;
        int tail = 1;
        q[0][0] = coord;
        q[1][0] = prevFlipUDSlice;
        q[2][0] = prevCO;
        //queue.add(new int[]{coord,prevFlipUDSlice,prevCO});
        table[coord] = 1;

        // foundCount[d] tracks how many states have been assigned distance d.
        // Once all states at depth d+1 are known, the remaining depth-d nodes
        // in the queue can be skipped because they cannot generate any new state.
        int[] foundCount = new int[p1TableCount.length];
        foundCount[0] = 1; // the solved state
                                                                                           
                                                                                                                               
        while (head < tail) {                                                                                             
            
            coord = q[0][head];
            prevFlipUDSlice = q[1][head];
            prevCO = q[2][head];
            head++;
                                                                                      
            int dist = table[coord];                                                                                           
            // if (foundCount[dist+1] == TableGenerator.p1TableCount[dist+1]){
            //     System.out.println("here");

            //     if (dist+1 == maxDepth)
            //         break;
            //     // else{
            //     //     int disti = dist+1;
            //     //     System.out.println("depth: " + disti);
            //     //     System.out.println(head);
            //     //     head = TableGenerator.p1TablePrefixSum[dist+1];
            //     //     System.out.println(head);
            //     //     continue;      
            //     // }                                                                           
            // }

            co = coord % 2187;                                                                                             
            int rawFlipUDSlice = classFlipUDSliceTable[coord / 2187];                                                               
                                                                                                                               
            for (int i = 0; i < 18; i++) {      
                prevSym = prevFlipUDSlice%16;
                prevECIndex = prevFlipUDSlice/16;
                move = symMove[prevSym][i];
                rjm = moveTableFlipUDSliceRep[prevECIndex][move];
                ecIndex = rjm/16;
                sym1 = rjm%16;


                symProd = symMult[sym1][prevSym];
                flipudslice = 16*ecIndex + symProd;                
                co = moveTableCO[prevCO][i];
                coSym = conjTableCO[co][symProd];

                coord = 2187*ecIndex + coSym;
                                                                                                                               
                if (table[coord] == -1) {                                                                                  
                    table[coord] = dist + 1;
                    foundCount[dist +1]++;
                    if (dist+1 < maxDepth){
                        q[0][tail] = coord;
                        q[1][tail] = flipudslice; 
                        q[2][tail] = co;
                        tail += 1;                                                                              
                    } 
                    // The representative move table picks one symmetry for the
                    // flipUDSlice coordinate, but several symmetries may map the
                    // resulting raw state to the same equivalence class.  Each
                    // alternative symmetry conjugates the CO differently, so it
                    // can lead to a different combined coordinate that must also
                    // be explored.
                    int symKey = ecIndex*16 + sym1;
                    if (moveTableFlipUDSliceRepAlts.containsKey(symKey)) {
                        HashSet<Integer> alts = moveTableFlipUDSliceRepAlts.get(symKey);
                        for (int altSym : alts) {
                            int symProdAlt = symMult[altSym][prevSym];
                            int flipudsliceAlt = 16*ecIndex + symProdAlt;
                            int coAlt = moveTableCO[prevCO][i];
                            int coSymAlt = conjTableCO[coAlt][symProdAlt];
                            int coordAlt = 2187*ecIndex + coSymAlt;
                            if (table[coordAlt] == -1) {
                                table[coordAlt] = dist + 1;
                                foundCount[dist+1]++;
                                // if (dist+1 < maxDepth){
                                //     q[0][tail] = coordAlt;
                                //     q[1][tail] = flipudsliceAlt; 
                                //     q[2][tail] = coAlt;
                                //     tail += 1;   
                                // }
                            }
                        }
                    }
                }                                                                          
            }                                                                                                                 
        }
                                                                                                                               
        // for (int i = 0; i < table.length; i++) {                                                                               
        //     if (table[i] == -1) table[i] = maxDepth + 1;                                                                       
        // }
        for (int i = 0; i < table.length; i++) {
            if (table[i] != -1) 
                counts[table[i]]++;
        }
        for (int i = 0; i < counts.length; i++) {
            System.out.println("Count " + i + ": " + counts[i]);
        }
        return table;
    }                                                                                                                     
        

    public int[] genTableP1(int depth) throws IOException {
        c = new Cube();
        int[]table = new int[2187*64430];
        Arrays.fill(table,-1);
        table[0] = 0;
        for (int j = 1; j<=depth;j++) {
            boolean[]visited = new boolean[2187*64430];
            visited[0] = true;
            for (int i = 0; i < 1;i++) {
                int[] moves = new int[j];
                Arrays.fill(moves,-1);
                moves[0] = i;
                int prevFlipUDSlice=0;
                int prevSym = prevFlipUDSlice%16;
                int prevECIndex = prevFlipUDSlice/16;
                int move = symMove[prevSym][i];
                int rjm = moveTableFlipUDSliceRep[prevECIndex][move];
                int ecIndex1 = rjm/16;
                int sym1 = rjm%16;

                int symProd = symMult[sym1][prevSym];
                int flipudslice = 16*ecIndex1 + symProd;
                int symProdInv = symInverse[symProd];
                int co = symTableCO[0][symProdInv];
                co = moveTableCO[co][0];
                co = symTableCO[co][symProd];
                int coord = 2187*ecIndex1 + co;
                int origCO = moveTableCO[0][0];
                if(!visited[coord]) {
                    visited[coord] = true;
                    genTableP1Helper(moves, j, 1, table, visited, flipudslice,origCO,coord);
                }
            }
            System.out.println("Completed depth " + j);
        }

        int[] counts = new int[13];
        int count11 = 0;
        int count12 = 0;
        for (int i = 0; i < table.length; i++) {
            // if (table[i] == -1) {
            //     table[i] = depth+1;
            // }
            if (table[i] != -1)
                counts[table[i]]++;
        }
        for (int i = 0; i < counts.length; i++) {
            System.out.println("Count " + i + ": " + counts[i]);
        }

        return table;
    }

    private void genTableP1Helper(int[] moves, int depth, int index,int[]table,
            boolean[] visited, int prevFlipUDSlice, int prevCO, int prevCoord) throws IOException {

        if(index==depth) {
            if(table[prevCoord] == -1) {
                visited[prevCoord]=true;
                table[prevCoord]=index;
            }
        }

        else {
            for(int i = 0; i < 18;i++) {
                int currGen = i/3;
                int prevGen = moves[index-1]/3;
                if(currGen==prevGen) {
                    i+=2;
                    continue;
                }
                if(prevGen%2 == 1 && (currGen == prevGen-1)) {
                    i+=2;
                    continue;
                }
                String moveNoSym = G1[i];
                moves[index] = i;
                if (useSymReduction
                    && moves[1]!=3 //
                    && moves[1]!=6 //
                    && moves[1]!=8 //
                    &&moves[1]!=12 //
                    &&moves[1]!=14)
                    continue;

                int prevSym = prevFlipUDSlice%16;
                int prevECIndex = prevFlipUDSlice/16;
                int move = symMove[prevSym][i];


                int rjm = moveTableFlipUDSliceRep[prevECIndex][move];
                int ecIndex1 = rjm/16;
                int sym1 = rjm%16;


                int symProd = symMult[sym1][prevSym];
                int flipudslice = 16*ecIndex1 + symProd;                
                int co = moveTableCO[prevCO][i];
                int coSym = conjTableCO[co][symProd];
                int coord = 2187*ecIndex1 + coSym;

                int movesLeft = table[coord];
                if((movesLeft == index+1 || movesLeft==-1) 
                        && !visited[coord]
                        ) {
                    visited[coord] = true;
                    genTableP1Helper(moves, depth, index+1, table, visited, 
                            flipudslice, co,coord);
                    int symKey = ecIndex1*16+sym1;
                    if (moveTableFlipUDSliceRepAlts.containsKey(symKey)) {
                        HashSet<Integer> alts = moveTableFlipUDSliceRepAlts.get(symKey);
                        for (int altSym:alts) {
                            int symProdAlt = symMult[altSym][prevSym];
                            int flipudsliceAlt = 16*ecIndex1 + symProdAlt;
                            int coAlt = moveTableCO[prevCO][i];
                            int coSymAlt = conjTableCO[coAlt][symProdAlt];
                            int coordAlt = 2187*ecIndex1 + coSymAlt;
                            if((table[coordAlt]==-1 || table[coordAlt]==index+1) 
                                    && !visited[coordAlt]
                                    ) {
                                visited[coordAlt] = true;
                                genTableP1Helper(moves, depth, index+1, table, visited, 
                                        flipudsliceAlt, coAlt,coordAlt);
                            }
                        }
                    }
                }
                moves[index] = -1;
            }
        }

    }


    private int genECTableHelper(int maxLength, int index, int count, int[] moves,
            int[]table, HashMap<Integer,Integer> hm, int prevEC,
            boolean []visited) {
        if (count >= 64430)
            return count;

        if (index == maxLength) {

            if(!hm.containsKey(prevEC)) {
                hm.put(prevEC,index);
                table[count]=prevEC;
                count++;
            }
            return count;
        }

        for (int i = 0; i < G1.length;i++) {
            moves[index] = -1;
            int prev = moves[index-1]/3;
            int curr = i/3;
            moves[index] = i;

            if (prev!=curr) {
                if (prev%2==0 || curr+1 != prev) {
                    int ec = findEC(moves,index+1);
                    if((!hm.containsKey(ec) || hm.get(ec)==index+1)
                            && visited[ec] == false
                            ) {
                        visited[ec]=true;
                        count = genECTableHelper(maxLength, index+1, 
                                count,moves, table,hm,ec,visited);
                    }
                }
            }
        }
        moves[index] = -1;
        return count;
    }

    public int[] genCPTable() {
        int[]table = new int[40320];
        Arrays.fill(table, -1);
        table[0]=0;
        int count = 1;
        for(int j = 1; j < 14;j++) {
            for (int i = 0; i < G2.length;i++) {
                int cp = moveTableCPp2[0][i];
                count = genCPTableHelper(j,1,count,cp,table);
            }
        }
        return table;
    }

    public int[] genEPudTable() {
        int[]table = new int[40320];
        Arrays.fill(table, -1);
        table[0]=0;
        int count = 1;
        for(int j = 1; j < 14;j++) {
            for (int i = 0; i < G2.length;i++) {
                int epud = moveTableEPud[0][i];
                count = genEPudTableHelper(j,1,count,epud,table);
            }
        }
        return table;
    }

    // phase 2
    public int[][] genCPEPeTable() {
        int [] [] table = new int[40320][24];
        for (int[] row: table)
            Arrays.fill(row, -1);
        table[0][0] = 0;
        int count = 1;
        for (int j = 1; j < 13;j++) {
            for (int i = 0; i < G2.length;i++) {
                int cp = moveTableCPp2[0][i];
                int epe = moveTableEPe[0][i];
                count=genCPEPeTableHelper(j, 1, count, cp,epe,table);
            }
        }

        for (int i = 0; i < 40320;i++) {
            for (int j = 0; j < 24;j++) {
                if(table[i][j]==-1) {
                    table[i][j]=13;
                    count++;
                }
            }
        }    
        return table;
    }


    public int[][] genCOEOTable() {
        int [] [] table = new int[2187][2048];
        for (int[] row: table)
            Arrays.fill(row, -1);
        table[0][0] = 0;
        int count = 1;
        int[] first = {0,3,12,15};
        for (int j = 1; j < 9;j++) {
            for (int i = 0; i < first.length;i++) {

                int pos = first[i];
                //String move = G1[pos];
                int co = moveTableCO[0][pos];
                int eo = moveTableEO[0][pos];
                if(table[co][eo] == -1 || table[co][eo]==1)
                    count=genCOEOTableHelper(j, 1, count, co,eo,table);
            }
        }

        for (int i = 0; i < 2187;i++) {
            for (int j = 0; j < 2048;j++) {
                if(table[i][j]==-1) {
                    table[i][j]=9;
                    count++;
                }
            }
        }        
        //System.out.println(count);

        return table;
    }


    public int getSymCoordIndex(int[] moves,int len,int flipudslice) {
        int newCO =-1;
        int ec = classFlipUDSliceTable[flipudslice/16];
        //int ecIndex = classFlipUDSliceIndex.get(ec);


        for (int f2=0; f2<2;f2++) {
            for (int u4 = 0; u4<4;u4++) {
                for (int rl = 0; rl<2;rl++) {
                    int state = applyConj(moves,len,f2,u4,rl);
                    if(state == ec) {
                        newCO = applyConjForCO(moves,len,f2,u4,rl);
                        return newCO;

                    }
                }
            }
        }
        return -1;

    }

    private int genCOEOTableHelper(int maxLength, int index, int count, int prevCO,
            int prevEO, int[][]table) {
        if (count == table.length *table[0].length)
            return count;
        if (index == maxLength) {
            if (table[prevCO][prevEO] == -1) {
                table[prevCO][prevEO]=index;
                count++;
            }
            return count;
        }
        for (int i = 0; i < G1.length;i++) {
            int co = moveTableCO[prevCO][i];
            int eo = moveTableEO[prevEO][i];
            int val = table[co][eo];
            if (val == index+1 || val==-1) {
                count = genCOEOTableHelper(maxLength, index+1, count, co, eo, table);
            }
        }
        return count;
    }

    private int genCPEPeTableHelper(int maxLength, int index, int count, int prevCP,
            int prevEPe, int[][]table) {
        if (count == table.length *table[0].length)
            return count;
        if (index == maxLength) {
            if (table[prevCP][prevEPe] == -1) {
                table[prevCP][prevEPe]=index;
                count++;
            }
            return count;
        }
        for (int i = 0; i < G2.length;i++) {
            //String move = G1[i];
            int cp = moveTableCPp2[prevCP][i];
            int epe = moveTableEPe[prevEPe][i];
            //            if (co == 1000 && eo == 1500)
            //                co+=0;
            int val = table[cp][epe];
            if (val == index+1 || val==-1) {
                count = genCPEPeTableHelper(maxLength, index+1, count, cp, epe, table);
            }
        }
        return count;
    }



    private int genCPTableHelper(int maxLength, int index, int count, int prevCP, 
            int[]table) {
        if (count==40320)
            return count;
        if(index==maxLength) {
            if (table[prevCP] == -1) {
                table[prevCP] = index;
                count++;
            }
            return count;
        }
        for(int i =0; i < G2.length;i++) {
            int cp = moveTableCPp2[prevCP][i];
            int val = table[cp];
            if(val==index+1 || val ==-1) {
                count = genCPTableHelper(maxLength,index+1, count, cp, table);
            }
        }
        return count;
    }

    private int genEPudTableHelper(int maxLength, int index, int count, int prevEPud, 
            int[]table) {
        if (count==40320)
            return count;
        if(index==maxLength) {
            if (table[prevEPud] == -1) {
                table[prevEPud] = index;
                count++;
            }
            return count;
        }
        for(int i =0; i < G2.length;i++) {
            int epud = moveTableEPud[prevEPud][i];
            int val = table[epud];
            if(val==index+1 || val ==-1) {
                count = genCPTableHelper(maxLength,index+1, count, epud, table);
            }
        }
        return count;
    }


    public int[][] genMoveTableFlipUDSliceRep() {
        int table[][] = new int[64430][18];
        for (int[] row: table)
            Arrays.fill(row, -1);
        for(int i = 0; i < 64430;i++) {
            int ec = classFlipUDSliceTable[i];
            c.setFlipUDSlice(ec);
            for (int j=0; j <18;j++) {
                boolean init = false;
                boolean esc = false;
                String move = G1[j];
                c.move(move);
                int raw = c.getFlipUDSlice();
                List<Integer> alts = new ArrayList<Integer>();
                int ecIndex=-1;
                int coord = -1;
                for (int f2=0; f2<2;f2++) {
                    for (int u4 = 0; u4<4;u4++) {
                        for (int rl = 0; rl<2;rl++) {
                            Cube cSym = new Cube();
                            cSym.processSymInv(0,f2,u4,rl);
                            cSym.setFlipUDSlice(raw);
                            cSym.processSym(0,f2,u4,rl);
                            int newRaw = cSym.getFlipUDSlice();
                            if(classFlipUDSliceIndex.containsKey(newRaw)
                                    ) {
                                ecIndex = classFlipUDSliceIndex.get(newRaw);
                                int sym = 8*f2 + 2*u4 + rl;
                                int coordTemp = ecIndex * 16 + sym;
                                if (moveTableFlipUDSliceRepAlts.containsKey(coordTemp)) {
                                    esc = true;
                                }
                                if(!init) {
                                    coord = ecIndex * 16 + sym;

                                    table[i][j] = coord;
                                    init = true;
                                }
                                else {
                                    alts.add(sym);
                                }
                            }
                            if(esc)
                                break;
                        }
                        if(esc)
                            break;
                    }    
                    if(esc)
                        break;
                }
                if (alts.size()!=0) {
                    HashSet<Integer> alts1 = new HashSet<Integer>();
                    for(int k = 0; k<alts.size();k++) {
                        alts1.add(alts.get(k));
                        moveTableFlipUDSliceRepAlts.put(coord,alts1);
                    }
                }

                if (j%3==0)
                    c.move(G1[j+1]);
                else if (j%3==1)
                    c.move(G1[j-1]);
                else
                    c.move(G1[j]);
            }
        }
        //System.out.println(moveTableFlipUDSliceRepAlts.size());
        return table;
    }

    public int[][] genMoveTableFlipUDSlice() {
        int table[][] = new int[495*2048][18];
        for (int i = 0; i < 495*2048; i++) {
            //            int ec = classFlipUDSliceTable[i];
            //            c.setFlipUDSlice(ec);
            c.setFlipUDSlice(i);
            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int raw = c.getFlipUDSlice(); //
                table[i][j]=raw;
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else {
                    c.move(G1[j]);
                }
            }
        }
        return table;
    }

    public int[][] genMoveTableUDSlice() {
        int [][] table = new int[495][18];
        for (int i = 0; i < 495;i++) {
            c.setUDSlice(i); //

            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int newUDSlice = c.getUDSlice(); //
                table[i][j] = newUDSlice; //
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else {
                    c.move(G1[j]);
                }
            }
        }  
        return table;
    }

    public int[][] genMoveTableUDSliceSorted() {
        int [][] table = new int[11880][18];
        for (int i = 0; i < 11880;i++) {
            c.setUDSliceSorted(i); 

            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int newUDSlice = c.getUDSliceSorted(); 
                table[i][j] = newUDSlice; 
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else {
                    c.move(G1[j]);
                }
            }
        }  
        return table;
    }

    public int [][] genMoveTableCO() {
        int [][] table = new int[2187][18];
        for (int i = 0; i < 2187;i++) {
            c.setCO(i);

            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int newCO = c.getCO();
                table[i][j] = newCO;
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else {
                    c.move(G1[j]);
                }
            }
        }  
        return table;
    }

    public int [][] genMoveTableEO() {
        int [][] table = new int[2048][18];
        for (int i = 0; i < 2048;i++) {
            c.setEO(i);

            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int newEO = c.getEO();
                table[i][j] = newEO;
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else {
                    c.move(G1[j]);
                }
            }
        }  
        return table;
    }


    public int [][] genMoveTableCPp1() {
        int [][] table = new int[40320][18];
        for (int i = 0; i < 40320;i++) {
            c.setCP(i);

            for (int j = 0; j < 18; j++) {
                String move = G1[j];
                c.move(move);
                int newCP = c.getCP();
                table[i][j] = newCP;
                if (j%3==0) {
                    c.move(G1[j+1]);
                }
                else if (j%3==1) {
                    c.move(G1[j-1]);
                }
                else
                    c.move(move);

            }
        }  
        return table;
    }

    public int [][] genMoveTableCPp2() {
        int [][] table = new int[40320][10];
        for (int i = 0; i < 40320;i++) {
            c.setCP(i);

            for (int j = 0; j < 10; j++) {
                String move = G2[j];
                c.move(move);
                int newCP = c.getCP();
                table[i][j] = newCP;
                if (j <6) {
                    if (j%3==0) {
                        c.move(G2[j+1]);
                    }
                    else if (j%3==1) {
                        c.move(G2[j-1]);
                    }
                    else
                        c.move(move);
                }
                else 
                    c.move(move);
            }
        }  
        return table;
    }

    public int[][] genSymTableUDSlice() {
        int[][] table = new int[495][16];
        for (int i = 0;i<495;i++) {
            c.setUDSlice(i);
            for (int f2=0; f2<2;f2++) {
                for (int u4 = 0; u4<4;u4++) {
                    for (int rl = 0; rl<2;rl++) {
                        c.processSym(0,f2,u4,rl); 
                        int newUDSlice = c.getUDSlice();
                        int symIndex = 8*f2 + 2* u4 + rl;
                        table[i][symIndex] = newUDSlice;
                        c = new Cube();
                        c.setUDSlice(i);
                    }
                }
            }
        }
        return table;
    }

    // input: index of equivalence class
    // table entry: the equivalence class 
    public int[][] genSymTableFlipUDSlice() {
        int table[][] = new int[2048*495][16];
        for (int i = 0; i < 2048*495; i++) {
            c.setFlipUDSlice(i);
            for (int f2=0; f2<2;f2++) {
                for (int u4 = 0; u4<4;u4++) {
                    for (int rl = 0; rl<2;rl++) { 
                        int sym = 8*f2 + 2*u4 + rl;

                        c.processSym(0,f2,u4,rl);
                        int newFlipUDSlice = c.getFlipUDSlice(); //
                        table[i][sym] = newFlipUDSlice; //

                        c = new Cube();
                        c.setFlipUDSlice(i);

                    }
                }
            }
        }
        return table;
    }

    public int[][] genConjTableCO() {
        int[][] table = new int[2187][16];
        for (int i = 0; i < 2187;i++) {
            for (int f2 = 0; f2 < 2; f2++) {
                for (int u4 = 0; u4 < 4; u4++) {
                    for (int rl = 0; rl < 2; rl++) {
                        Cube c1 = new Cube();
                        c1.processSymInv(0,f2,u4,rl);
                        c1.setCO(i);
                        c1.processSym(0,f2,u4,rl);
                        int sym = 8*f2 + 2*u4 + rl; 
                        int co = c1.getCO();
                        table[i][sym] = co;
                    }
                }
            }
        }

        return table;
    }

    public int[][] genSymMove() {
        int[][] table = new int[16][18];
        for (int i = 0; i < 18; i++){
            table[0][i] = i;
        }


        for (int i = 1; i<16;i++) {
            int sym = i;
            int f2 = sym/8;
            sym-= 8*f2;
            int u4 = sym/2;
            sym-= 2*u4;
            int rl = sym;
            sym-=rl;
            for (int j = 0; j < 18;j++) {
                Cube c1 = new Cube();
                c1.move(G1[j]);
                for (int k = 0; k < 18;k++) {
                    //if(i==6 && j==12)
                    Cube c2 = new Cube();
                    c2.processSymInv(0,f2,u4,rl);
                    c2.move(G1[k]);
                    c2.processSym(0,f2,u4,rl);
                    if (c1.isEqual(c2))
                        table[i][k]=j;
                }
            }
        }
        return table;
    }

    public int[][] genSymMult() {
        int[][]table = new int[16][16];
        for(int[] row:table) {
            Arrays.fill(row,-1);
        }
        for(int[] row:symMultAlt) {
            Arrays.fill(row,-1);
        }
        for (int i = 0; i < 16;i++) {
            int sym1 = i;
            int f2_1 = sym1/8;
            sym1-= 8*f2_1;
            int u4_1 = sym1/2;
            sym1-= 2*u4_1;
            int rl_1 = sym1;
            sym1-=rl_1;

            for (int j = 0; j<16;j++) {
                int sym2 = j;
                int f2_2 = sym2/8;
                sym2-= 8*f2_2;
                int u4_2 = sym2/2;
                sym2-= 2*u4_2;

                int rl_2 = sym2;
                sym1-=rl_2;

                Cube c1 = new Cube();
                c1.processSym(0,f2_2,u4_2,rl_2);
                c1.processSym(0,f2_1,u4_1,rl_1);

                int count = 0;
                for (int k = 0; k<16;k++) {
                    int sym3 = k;
                    int f2_3 = sym3/8;
                    sym3-= 8*f2_3;
                    int u4_3 = sym3/2;
                    sym3-= 2*u4_3;
                    int rl_3 = sym3;
                    sym1-=rl_3;

                    Cube c2 = new Cube();
                    c2.processSym(0,f2_3,u4_3,rl_3);

                    if (c1.isEqual(c2)) {
                        table[i][j]=k;
                    }
                }
            }
        }
        //        for(int i = 0;i < 16;i++) {
        //            for(int j = 0;j<16;j++) {
        //                System.out.print(table[i][j] + " ");
        //            }
        //            System.out.println();
        //        }
        return table;
    }


    public int[][] genSymTableCO() {
        int[][] table = new int[2187][16];
        for (int i = 0;i<2187;i++) {
            c.setCO(i);
            for (int f2=0; f2<2;f2++) {
                for (int u4 = 0; u4<4;u4++) {
                    for (int rl = 0; rl<2;rl++) {
                        c.processSym(0,f2,u4,rl); 
                        int newCO = c.getCO();
                        int symIndex = 8*f2 + 2* u4 + rl;
                        table[i][symIndex] = newCO;
                        c = new Cube();
                        c.setCO(i);
                    }
                }
            }
        }
        return table;
    }

    public int[][] genSymTableEO() {
        int[][] table = new int[2048][16];
        for (int i = 0;i<2048;i++) {
            if(i==550)
                i+=0;
            c.setEO(i);
            for (int f2=0; f2<2;f2++) {
                for (int u4 = 0; u4<4;u4++) {
                    for (int rl = 0; rl<2;rl++) {
                        c = new Cube();
                        c.setEO(i);
                        c.processSym(0,f2,u4,rl);
                        int newEO = c.getEO();
                        int symIndex = 8*f2 + 2* u4 + rl;
                        table[i][symIndex] = newEO;

                    }
                }
            }
        }
        return table;
    }



    public int [][] genMoveTableEPud() {
        int [][] table = new int[40320][10];
        for (int i = 0; i < 40320;i++) {
            c.setEPud(i);

            for (int j = 0; j < G2.length; j++) {
                String move = G2[j];
                c.move(move);
                int newEP = c.getEPud();
                table[i][j] = newEP;
                if (j <6) {
                    if (j%3==0) {
                        c.move(G2[j+1]);
                    }
                    else if (j%3==1) {
                        c.move(G2[j-1]);
                    }
                    else
                        c.move(move);
                }
                else 
                    c.move(move);
            }
        }  
        return table;
    }

    public int [][] genMoveTableEPe() {
        int [][] table = new int[24][10];
        for (int i = 0; i < 24;i++) {
            c.setEPe(i);

            for (int j = 0; j < G2.length; j++) {
                String move = G2[j];
                c.move(move);
                int newEP = c.getEPe();
                table[i][j] = newEP;
                if (j <6) {
                    if (j%3==0) {
                        c.move(G2[j+1]);
                    }
                    else if (j%3==1) {
                        c.move(G2[j-1]);
                    }
                    else
                        c.move(move);
                }
                else 
                    c.move(move);
            }
        }  
        return table;
    }

    public int findMaxMovesForEO() {
        moveTableEO=genMoveTableEO();
        int [] movesEO = new int[2048];
        for (int i = 1; i < movesEO.length;i++)
            movesEO[i]=-1;
        int count = 1;
        int max = 0;
        int [] moveDistribution = new int[8];
        moveDistribution[0] = 1;
        while (count<2048) {
            max++;
            if(max==6)
                max+=0;
            for(int i = 0; i < movesEO.length;i++) {
                if (movesEO[i]==max-1) {
                    int currEO = i;
                    for (int j = 0; j < 18;j++) {
                        int newEO = moveTableEO[currEO][j];
                        if(movesEO[newEO] == -1) {
                            movesEO[newEO] = max;
                            count++;
                            moveDistribution[max]++;
                        }     
                    }
                }
            }
        }

        for (int i = 0; i < 8;i++) {
            System.out.println(moveDistribution[i]);
        }


        return max;
    }




    public void writeMap(Map<Integer, Integer> map, String filename) 
            throws IOException {
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter(filename, false));
        Iterator<Map.Entry<Integer, Integer>> iterator = map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<Integer, Integer> entry = iterator.next();
            int key = entry.getKey();
            int value = entry.getValue();
            writer.append(key + " " + value + "\n");
        }
        writer.close();
    }

    public void writeMap(Map<Long, Integer> map, String filename, int bruh) 
            throws IOException {
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter(filename, false));
        Iterator<Map.Entry<Long, Integer>> iterator = map.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<Long, Integer> entry = iterator.next();
            Long key = entry.getKey();
            int value = entry.getValue();
            writer.append(key + " " + value + "\n");
        }
        writer.close();
    }

    public int[] writeP1Table(String filename) throws IOException {
        int[] p1Table = genTableP1(11);
        //        BufferedWriter writer = new 
        //                BufferedWriter(new FileWriter("p1Table11.txt", false));
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter(filename, false));
        for(int i = 0; i < 2187; i++) {
            StringBuilder sb = new StringBuilder();
            for(int j = 0; j < 64430; j++) {
                int ind = 64430 * i + j;
                sb.append(p1Table[ind] + " ");
            }
            int last = sb.length() - 1;
            sb.replace(last, last + 1, "\n");
            writer.append(sb.toString());
        }
        writer.close();
        return p1Table;
    }

    public int[] readP1Table(String filename) throws IOException {
        //System.out.println("started");
        int [] table = new int[2187*64430];
        //        BufferedReader reader = 
        //                new BufferedReader(new FileReader("p1Table11.txt"));
        BufferedReader reader = 
                new BufferedReader(new FileReader(filename));
        for (int i = 0; i < 2187;i++) {
            String line = reader.readLine();
            Iterable<String> splitter = Splitter.on(' ').split(line);
            String [] splits = Iterables.toArray(splitter, String.class);
            for (int j = 0; j < 64430; j++) {
                table[i * 64430 + j] = Integer.parseInt(splits[j]);
            }
        }
        reader.close();
        return table;
    }

    public int[][] writeMoveTableFlipUDSliceRep(String filename) throws IOException{
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter(filename, false));
        for (int i = 0; i < 64430; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < 18; j++) {
                sb.append(moveTableFlipUDSliceRep[i][j] + " ");
            }
            int last = sb.length() - 1;
            sb.replace(last, last + 1, "\n");
            writer.append(sb.toString());
        }
        writer.close();
        return moveTableFlipUDSliceRep;
    }

    public int[][] readMoveTableFlipUDSliceRep(String filename) throws IOException {
        //System.out.println("started");
        int [][] table = new int[64430][18];
        BufferedReader reader = 
                new BufferedReader(new FileReader(filename));
        for (int i = 0; i < 64430;i++) {
            String line = reader.readLine();
            Iterable<String> splitter = Splitter.on(' ').split(line);
            String [] splits = Iterables.toArray(splitter, String.class);
            for (int j = 0; j < 18; j++) {
                table[i][j] = Integer.parseInt(splits[j]);
            }
            //System.out.println("Completed row " + i);

        }
        reader.close();
        return table;
    }

    public void writeSymTableFlipUDSlice() throws IOException{
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter("symTableFlipUDSlice.txt", false));
        for (int i = 0; i < 2048*495; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < 16; j++) {
                sb.append(symTableFlipUDSlice[i][j] + " ");
            }
            int last = sb.length() - 1;
            sb.replace(last, last + 1, "\n");
            writer.append(sb.toString());
        }
        writer.close();
    }

    public int[][] readSymTableFlipUDSlice() throws IOException {
        //System.out.println("started");
        int [][] table = new int[2048*495][16];
        BufferedReader reader = 
                new BufferedReader(new FileReader("symTableFlipUDSlice.txt"));
        for (int i = 0; i < 2048*495;i++) {
            String line = reader.readLine();
            Iterable<String> splitter = Splitter.on(' ').split(line);
            String [] splits = Iterables.toArray(splitter, String.class);
            for (int j = 0; j < 16; j++) {
                table[i][j] = Integer.parseInt(splits[j]);
            }
            //System.out.println("Completed row " + i);

        }
        reader.close();
        return table;
    }
    
    public HashMap<Integer,HashSet<Integer>> writeMoveTableFlipUDSliceRepAlts(String filename) throws IOException {
        BufferedWriter writer = new 
                BufferedWriter(new FileWriter("moveTableFlipUDSliceRepAlts.txt", false));
        for (Entry<Integer, HashSet<Integer>> entry : moveTableFlipUDSliceRepAlts.entrySet()) {
            StringBuilder sb = new StringBuilder();
            int key = entry.getKey();
            sb.append(key + " ");
            HashSet<Integer> value = entry.getValue();
            for (int sym : value) {
                sb.append(sym + " ");
            }
            int last = sb.length() - 1;
            sb.replace(last, last + 1, "\n");
            writer.append(sb.toString());
        }
        writer.close();
        return moveTableFlipUDSliceRepAlts;
    }
    
    public HashMap<Integer,HashSet<Integer>> readMoveTableFlipUDSliceRepAlts(String filename) throws IOException {
        HashMap<Integer,HashSet<Integer>> map = new HashMap<Integer,HashSet<Integer>>();
        BufferedReader reader = 
                new BufferedReader(new FileReader("moveTableFlipUDSliceRepAlts.txt"));
        String line = reader.readLine();
        while (line!=null) {
            Iterable<String> splitter = Splitter.on(' ').split(line);
            String [] splits = Iterables.toArray(splitter, String.class);
            int key = Integer.parseInt(splits[0]);
            HashSet<Integer> set = new HashSet<Integer>();
            for (int j = 1; j < splits.length; j++) {
                set.add(Integer.parseInt(splits[j]));
            }
            map.put(key, set);
            line = reader.readLine();
        }
        reader.close();
        return map;
    }
    
    public boolean checkMapEquality(HashMap<Integer,HashSet<Integer>> m) {
        if (!m.keySet().equals(moveTableFlipUDSliceRepAlts.keySet())) {
            System.out.println("error");
            return false;
        }
        for (Entry<Integer, HashSet<Integer>> entry : moveTableFlipUDSliceRepAlts.entrySet()) {
            int key = entry.getKey();
            HashSet<Integer> value = entry.getValue();
            
            HashSet<Integer> altvalue = m.get(key);
            for (int sym : value) {
                if(!altvalue.contains(sym)) {
                    System.out.println("error");
                    return false;
                }
            }
            for (int sym : altvalue) {
                if(!value.contains(sym)) {
                    System.out.println("error");
                    return false;
                }
            }
        }
        for (Entry<Integer, HashSet<Integer>> entry : m.entrySet()) {
            int key = entry.getKey();
            HashSet<Integer> value = entry.getValue();
            
            HashSet<Integer> altvalue = moveTableFlipUDSliceRepAlts.get(key);
            for (int sym : value) {
                if(!altvalue.contains(sym)) {
                    System.out.println("error");
                    return false;
                }
            }
            for (int sym : altvalue) {
                if(!value.contains(sym)) {
                    System.out.println("error");
                    return false;
                }
            }
        }
        return true;
    }


    public static void main(String [] args) throws IOException
    {
        int depth = Integer.parseInt(args[0]);

        System.out.println("Testing P1 table generation at depth " + depth);
        System.out.println("G1 move order: R R' R2 L L' L2 U U' U2 D D' D2 F F' F2 B B' B2");
        System.out.println("If-block allows moves[1] in {L(3), U(6), U2(8), F(12), F2(14)} when moves[0]=R(0)");
        System.out.println();

        // With symmetry-reduction block
        TableGenerator tgWith = new TableGenerator();
        tgWith.useSymReduction = true;
        long t0 = System.currentTimeMillis();
        int[] tableWith = tgWith.genTableP1(depth);
        long tWith = System.currentTimeMillis() - t0;
        System.out.println("With block:    " + tWith + " ms");

        // Without symmetry-reduction block
        TableGenerator tgWithout = new TableGenerator();
        tgWithout.useSymReduction = false;
        long t1 = System.currentTimeMillis();
        int[] tableWithout = tgWithout.genTableP1BFS(depth);
        long tWithout = System.currentTimeMillis() - t1;
        System.out.println("With BFS: " + tWithout + " ms");

        // Compare tables
        int diffs = 0;
        int firstDiff = -1;
        long sumWith = 0, sumWithout = 0;
        for (int i = 0; i < tableWith.length; i++) {
            sumWith += tableWith[i];
            sumWithout += tableWithout[i];
            if (tableWith[i] != tableWithout[i]) {
                diffs++;
                if (firstDiff == -1) firstDiff = i;
            }
        }
        System.out.println();
        System.out.println("Table entries: " + tableWith.length);
        System.out.println("Differences:   " + diffs);
        if (firstDiff >= 0) {
            System.out.println("First diff at index " + firstDiff
                + ": with=" + tableWith[firstDiff]
                + " without=" + tableWithout[firstDiff]);
        }
        System.out.println("Sum of entries (checksum) with=" + sumWith
                + " without=" + sumWithout);
        System.out.println(diffs == 0 ? "RESULT: Tables are identical -> block appears correct for this depth."
                                       : "RESULT: Tables differ -> block is NOT a safe symmetry reduction.");
        //        BufferedWriter writer = new 
        //                BufferedWriter(new FileWriter("p1Table11.txt", false));
        BufferedWriter writer = new BufferedWriter(new FileWriter("p1Table12.txt", false));
        StringBuilder sb = new StringBuilder();
        int count12 = 0;
        for(int i =0; i < tableWith.length;i++) {
            
            if (tableWith[i] == -1){
                count12+=1;
                sb.append(i + ",");
            }
            
        }
        System.out.println(count12);
        int last = sb.length() - 1;
        sb.replace(last, last + 1, "");
        writer.append(sb.toString());
        writer.close();
    }
}
