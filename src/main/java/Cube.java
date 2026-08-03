import java.util.*;
import javax.swing.JFrame;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;


public class Cube
{
    Notation n = new Notation();
    final static int WHITE = 0;
    final static int YELLOW = 1;
    final static int BLUE = 2;
    final static int ORANGE = 3;
    final static int GREEN = 4;
    final static int RED = 5;
    static int U = 0x0;
    static int D = 0x249249;
    static int B = 0x492492;
    static int L = 0x6DB6DB;
    static int F = 0x924924;
    static int R = 0xB6DB6D;
    static final String [] COLORS = 
        {"white", "yellow", "blue", "orange", "green", "red"};
    int [] faces = {U, D, B, L, F, R};
    int [][] faces2D = new int[6][8];
    int [] centers = {0, 1, 2, 3, 4, 5}; // U, D, B, L, F, R
    String [][] facesString = new String[6][8];
    static int [][] pairs = {{0,1},{2,4},{3,5}};
    int ufr = 0;
    int ufl = 1;
    int ubl = 2;
    int ubr = 3;
    int dfr = 4;
    int dfl = 5;
    int dbl = 6;
    int dbr = 7;

    int ur = 0;
    int uf = 1;
    int ul = 2;
    int ub = 3;
    int dr = 4;
    int df = 5;
    int dl = 6;
    int db = 7;
    int fr = 8;
    int fl = 9;
    int bl = 10;
    int br = 11;
    
    int initCP;
    
    boolean validState = true;

    Corner [] corners = new Corner[8];
    Edge [] edges = new Edge[12];
    
    static int[] fact = {1,1,2,6,24,120,720,5040,40320,362880,3628800,39916800};
    static int[][] binomialTable =new int[12][4];
    
    static int[] ec3 = {0, 91, 474, 85, 93, 68142, 63, 448, 68289, 1, 3, 81, 438, 
            86, 84, 87, 12580, 67896, 55, 68141, 68138, 57, 2, 89, 138, 102, 68133,
            68140, 65, 71294, 11894, 68682, 75731, 75694, 68553, 72093, 72167,
            80033, 72184, 72105, 80040, 226156, 107377, 68131, 27, 59};
    
    static String[] G1 = {"R", "R'", "R2", "L", "L'", "L2", 
            "U", "U'", "U2", "D", "D'", "D2", "F", "F'", "F2", "B", "B'", "B2"}; 
    
    
    static {
        fillBinomialTable();
    }


    public Cube()
    {
        //        for (int i = 0; i < 6; i++)
        //        {
        //            for (int j = 0; j < 8; j++)
        //                facesString[i][j] = "";
        //        }
        processFacesInt(false);
        for (int i = 0 ; i < 8; i++) {
            corners[i] = new Corner(i,0);
        }
        for (int i = 0 ; i < 12; i++) {
            edges[i] = new Edge(i,0);
        }
    }

    public Cube(String state) {
        this();
        
        if(!(state==null || state.equals(""))) {
            String[] moves = state.trim().split("\\s+");
            validState=processMoves(moves);
            if(validState)
                processFacesInt(false);
        }
    }

    // equal from a fixed orientation
//    public boolean isEqual(Cube c) {
//        for (int i = 0; i < centers.length - 1; i++) {
//            if (this.centers[i] != c.centers[i])
//                return false;
//            if (this.faces[i] != c.faces[i])
//                return false;
//        }
//        return true;
//    }
    
    public boolean isEqual(Cube other) {
        for (int i = 0; i < corners.length;i++) {
            if (!corners[i].equals(other.corners[i]))
                return false;
        }
        for (int i = 0; i < edges.length;i++) {
            if (!edges[i].equals(other.edges[i]))
                return false;
        }
        return true;
    }

    public void copy(Cube toCopy)
    {
        for (int i = 0; i < 6; i++) {
            faces[i] = toCopy.faces[i];
            centers[i] = toCopy.centers[i];
            for (int j = 0; j < 8; j++) {
                faces2D[i][j] = toCopy.faces2D[i][j];
            }
        }
        for (int i = 0; i < 8;i++) {
            corners[i].copy(toCopy.corners[i]);
        }
        for (int i = 0; i < 12;i++) {
            edges[i].copy(toCopy.edges[i]);
        }
    }

    private void toBin(int whatever)
    {
        System.out.println(Integer.toBinaryString(whatever));
    }

    public boolean isSolved()
    {
//        for (int i = 0; i < 5; i++) {
//            switch(centers[i]) {
//                case 0:
//                    if (faces[i] != U)
//                        return false;
//                    break;
//                case 1:
//                    if (faces[i] != D)
//                        return false;
//                    break;
//                case 2:
//                    if (faces[i] != B)
//                        return false;
//                    break;
//                case 3:
//                    if (faces[i] != L)
//                        return false;
//                    break;
//                case 4:
//                    if (faces[i] != F)
//                        return false;
//                    break;
//                case 5:
//                    if (faces[i] != R)
//                        return false;
//                    break;
//            }
//        }
//        return true;
        
        if(getCO()==0 && getFlipUDSlice()==0 && getEP()==0 && getCP()==0)
            return true;
        return false;
    }

    public void reset()
    {
        Cube c1 = new Cube();
        copy(c1);
    }

    public void resetFaces() {
        faces[0] = U;
        faces[1] = D;
        faces[2] = B;
        faces[3] = L;
        faces[4] = F;
        faces[5] = R;
    }
    
    public void resetCorners() {
        for (int i = 0 ; i < 8; i++) {
            corners[i] = new Corner(i,0);
        }
    }
    
    public void resetEdges() {
        for (int i = 0 ; i < 12; i++) {
            edges[i] = new Edge(i,0);
        }
    }



    // assumes faces are processed already
    // assumes same orientation
    // returns number of colors from c that are the same as this
    public int computeCommonColors(Cube c) {
        int count = 0;
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 8; j++) {
                if (faces2D[i][j] == c.faces2D[i][j])
                    count++;
            }
        }
        return count;
    }

    public void processCorner(String move) {
        int times = 1;
        if (move.length() == 2) {
            times++;
            if (move.charAt(1) == '\'') 
                times++;
        }
        char gen = move.charAt(0);
        for (int i = 0; i < times; i++) {
            processCO(gen);
            processCP(gen);
        }
    }

    public void processEdge(String move) {
        int times = 1;
        if (move.length() == 2) {
            times++;
            if (move.charAt(1) == '\'') 
                times++;
        }
        char gen = move.charAt(0);
        for (int i = 0; i < times; i++) {
            processEO(gen);
            processEP(gen);
        }
    }

    public void processCP(char gen) {

        Corner temp;
        // 0:ufr 1: ufl 2: ubl 3: ubr 4: dfr 5: dfl 6: dbl 7: dbr
        switch(gen) {
            case 'U':
                temp = corners[ufr];
                corners[ufr] = corners[ubr];
                corners[ubr] = corners[ubl];
                corners[ubl]  = corners[ufl];
                corners[ufl] = temp;
                break;
            case 'D':
                temp = corners[dfr];
                corners[dfr] = corners[dfl];
                corners[dfl] = corners[dbl];
                corners[dbl] = corners[dbr];
                corners[dbr] = temp;
                break;
            case 'R':
                temp = corners[ufr];
                corners[ufr] = corners[dfr];
                corners[dfr] = corners[dbr];
                corners[dbr] = corners[ubr];
                corners[ubr] = temp;
                break;
            case 'L':
                temp = corners[ufl];
                corners[ufl] = corners[ubl];
                corners[ubl] = corners[dbl];
                corners[dbl] = corners[dfl];
                corners[dfl] = temp;
                break;
            case 'F':
                temp = corners[ufr];
                corners[ufr] = corners[ufl];
                corners[ufl] = corners[dfl];
                corners[dfl] = corners[dfr];
                corners[dfr] = temp;
                break;
            case 'B':
                temp = corners[ubr];
                corners[ubr] = corners[dbr];
                corners[dbr] = corners[dbl];
                corners[dbl] = corners[ubl];
                corners[ubl] = temp;
                break;
            case 'x':
                processCP('R');
                processCP('L');
                processCP('L');
                processCP('L');
                break;
            case 'y':
                processCP('U');
                processCP('D');
                processCP('D');
                processCP('D');
                break;
            case 'z':
                processCP('F');
                processCP('B');
                processCP('B');
                processCP('B');
                break;
            default:
                return;
        }

    }

    public void processEP(char gen) {

        Edge temp;

        switch(gen) {
            case 'U':
                temp = edges[ur];
                edges[ur] = edges[ub];
                edges[ub] = edges[ul];
                edges[ul]  = edges[uf];
                edges[uf] = temp;
                break;
            case 'D':
                temp = edges[dr];
                edges[dr] = edges[df];
                edges[df] = edges[dl];
                edges[dl] = edges[db];
                edges[db] = temp;
                break;
            case 'R':
                temp = edges[ur];
                edges[ur] = edges[fr];
                edges[fr] = edges[dr];
                edges[dr] = edges[br];
                edges[br] = temp;
                break;
            case 'L':
                temp = edges[ul];
                edges[ul] = edges[bl];
                edges[bl] = edges[dl];
                edges[dl] = edges[fl];
                edges[fl] = temp;
                break;
            case 'F':
                temp = edges[uf];
                edges[uf] = edges[fl];
                edges[fl] = edges[df];
                edges[df] = edges[fr];
                edges[fr] = temp;
                break;
            case 'B':
                temp = edges[ub];
                edges[ub] = edges[br];
                edges[br] = edges[db];
                edges[db] = edges[bl];
                edges[bl] = temp;
                break;
            case 'x':
                processEP('R');
                processEP('L');
                processEP('L');
                processEP('L');
                break;
            case 'y':
                processEP('U');
                processEP('D');
                processEP('D');
                processEP('D');
                break;
            case 'z':
                processEP('F');
                processEP('B');
                processEP('B');
                processEP('B');
                break;
            default:
                return;
        }

    }

    public void processEO(char gen) {
        switch(gen) {
            case 'F':
                edges[uf].addOrientation(1);
                edges[fr].addOrientation(1);
                edges[df].addOrientation(1);
                edges[fl].addOrientation(1);
                break;
            case 'B': 
                edges[ub].addOrientation(1);
                edges[br].addOrientation(1);
                edges[db].addOrientation(1);
                edges[bl].addOrientation(1);
                break;
            default:
                return;
        }

    }


    public void processCO(char gen) {
        //for (int i = 0; i < times; i++) {
        // 0:ufr 1: ufl 2: ubl 3: ubr 4: dfr 5: dfl 6: dbl 7: dbr
        switch(gen) {
            case 'U':
            case 'D':
                break;
            case 'R':
                corners[ufr].addOrientation(2);
                corners[ubr].addOrientation(1);
                corners[dfr].addOrientation(1);
                corners[dbr].addOrientation(2);
                break;
            case 'L':
                corners[ufl].addOrientation(1);
                corners[ubl].addOrientation(2);
                corners[dfl].addOrientation(2);
                corners[dbl].addOrientation(1);
                break;
            case 'F':
                corners[ufr].addOrientation(1);
                corners[ufl].addOrientation(2);
                corners[dfr].addOrientation(2);
                corners[dfl].addOrientation(1);
                break;
            case 'B':
                corners[ubr].addOrientation(2);
                corners[ubl].addOrientation(1);
                corners[dbr].addOrientation(1);
                corners[dbl].addOrientation(2);
                break;
            default:
                return;
        }
        //}

    }

    public void processEdgeSym(int a, int b, int c, int d) {
        Edge temp;
        // 0: ur 1: uf 2: ul 3: ub 4: dr 5: df 6: dl 7: db 
        // 8: fr 9: fl 10: bl 11:br
        for (int i = 0; i < a; i++) {
            temp = edges[ur];
            edges[ur] = edges[uf];
            edges[ur].addOrientation(1);
            edges[uf] = edges[fr];
            edges[fr] = temp;
            edges[fr].addOrientation(1);

            temp = edges[ul];
            edges[ul] = edges[df];
            edges[ul].addOrientation(1);
            edges[df] = edges[br];
            edges[br] = temp;
            edges[br].addOrientation(1);

            temp = edges[ub];
            edges[ub] = edges[fl];
            edges[fl] = edges[dr];
            edges[fl].addOrientation(1);
            edges[dr] = temp;
            edges[dr].addOrientation(1);

            temp = edges[dl];
            edges[dl] = edges[db];
            edges[dl].addOrientation(1);
            edges[db] = edges[bl];
            edges[bl] = temp;
            edges[bl].addOrientation(1);


        }

        // f2 180
        for (int i = 0; i < b; i++) {
            processEP('F');
            processEP('F');
            processEP('B');
            processEP('B');
            temp = edges[ur];
            edges[ur] = edges[dl];
            edges[dl] = temp;
            temp = edges[ul];
            edges[ul] = edges[dr];
            edges[dr] = temp;
        }

        // u4 90
        for (int i = 0; i < c; i++) {
            processEP('y');



            temp = edges[br];
            edges[br] = edges[bl];
            edges[bl] = edges[fl];
            edges[fl] = edges[fr];
            edges[fr] = temp;
            
            for (int j = 0; j < edges.length;j++) {
                if (j<8) {
                    if (edges[j].getPiece()>=8) {
                        edges[j].addOrientation(1);
                    }
                }
                else {
                    if (edges[j].getPiece()<8) {
                        edges[j].addOrientation(1);
                    }
                }
            }
        }

        
        // lr
        for (int i = 0; i < d;i++) {
            temp = edges[ur];
            edges[ur] = edges[ul];
            edges[ul] = temp;

            temp = edges[dr];
            edges[dr] = edges[dl];
            edges[dl] = temp;

            temp = edges[fr];
            edges[fr] = edges[fl];
            edges[fl] = temp;

            temp = edges[br];
            edges[br] = edges[bl];
            edges[bl] = temp;
        }
    }
    
    public void processEdgeSymInv(int a, int b, int c, int d) {
        Edge temp;
        // lr
        for (int i = 0; i < d;i++) {
            temp = edges[ur];
            edges[ur] = edges[ul];
            edges[ul] = temp;

            temp = edges[dr];
            edges[dr] = edges[dl];
            edges[dl] = temp;

            temp = edges[fr];
            edges[fr] = edges[fl];
            edges[fl] = temp;

            temp = edges[br];
            edges[br] = edges[bl];
            edges[bl] = temp;
        }
        
        // u4 90
        for (int i = 0; i < (4-c)%4; i++) {
            processEP('y');



            temp = edges[br];
            edges[br] = edges[bl];
            edges[bl] = edges[fl];
            edges[fl] = edges[fr];
            edges[fr] = temp;
            
            for (int j = 0; j < edges.length;j++) {
                if (j<8) {
                    if (edges[j].getPiece()>=8) {
                        edges[j].addOrientation(1);
                    }
                }
                else {
                    if (edges[j].getPiece()<8) {
                        edges[j].addOrientation(1);
                    }
                }
            }
        }
        

        // f2 180
        for (int i = 0; i < b; i++) {
            processEP('F');
            processEP('F');
            processEP('B');
            processEP('B');
            temp = edges[ur];
            edges[ur] = edges[dl];
            edges[dl] = temp;
            temp = edges[ul];
            edges[ul] = edges[dr];
            edges[dr] = temp;
        }
        
        // 0: ur 1: uf 2: ul 3: ub 4: dr 5: df 6: dl 7: db 
        // 8: fr 9: fl 10: bl 11:br
        for (int i = 0; i < a; i++) {
            temp = edges[ur];
            edges[ur] = edges[uf];
            edges[ur].addOrientation(1);
            edges[uf] = edges[fr];
            edges[fr] = temp;
            edges[fr].addOrientation(1);

            temp = edges[ul];
            edges[ul] = edges[df];
            edges[ul].addOrientation(1);
            edges[df] = edges[br];
            edges[br] = temp;
            edges[br].addOrientation(1);

            temp = edges[ub];
            edges[ub] = edges[fl];
            edges[fl] = edges[dr];
            edges[fl].addOrientation(1);
            edges[dr] = temp;
            edges[dr].addOrientation(1);

            temp = edges[dl];
            edges[dl] = edges[db];
            edges[dl].addOrientation(1);
            edges[db] = edges[bl];
            edges[bl] = temp;
            edges[bl].addOrientation(1);


        }
    }

    public void processCornerSym(int a, int b, int c, int d) {

        Corner temp;
        // 0:ufr 1: ufl 2: ubl 3: ubr 4: dfr 5: dfl 6: dbl 7: dbr
        // ufr 120 deg rotation 
        for (int i = 0; i < a; i++) {
            corners[ufr].addOrientation(1);
            temp = corners[ufl];
            corners[ufl] = corners[dfr];
            corners[ufl].addOrientation(2);
            corners[dfr] = corners[ubr];
            corners[dfr].addOrientation(2);
            corners[ubr] = temp;
            corners[ubr].addOrientation(2);

            temp = corners[ubl];
            corners[ubl] = corners[dfl];
            corners[ubl].addOrientation(1);
            corners[dfl] = corners[dbr];
            corners[dfl].addOrientation(1);
            corners[dbr] = temp;
            corners[dbr].addOrientation(1);
            corners[dbl].addOrientation(2);
        }

        // f2 180
        for (int i = 0; i < b; i++) {
            processCP('F');
            processCP('F');
            processCP('B');
            processCP('B');
        }

        // u4 90
        for (int i = 0; i < c; i++) {
            processCO('U');
            processCO('D');
            processCO('D');
            processCO('D');
            processCP('y');
        }

        // rl reflection 
        for (int i = 0; i < d; i++) {
            temp = corners[ufr];
            corners[ufr] = corners[ufl];
            corners[ufl] = temp;

            temp = corners[ubr];
            corners[ubr] = corners[ubl];
            corners[ubl] = temp; 

            temp = corners[dfr];
            corners[dfr] = corners[dfl];
            corners[dfl] = temp;

            temp = corners[dbr];
            corners[dbr] = corners[dbl];
            corners[dbl] = temp; 
            for (int j = 0; j < corners.length;j++) {
                int ori = corners[j].getOrientation();
                corners[j].addOrientation(ori);
            }
        }

    }
    
    public void processCornerSymInv(int a, int b, int c, int d) {

        Corner temp;
        // rl reflection 
        for (int i = 0; i < d; i++) {
            temp = corners[ufr];
            corners[ufr] = corners[ufl];
            corners[ufl] = temp;

            temp = corners[ubr];
            corners[ubr] = corners[ubl];
            corners[ubl] = temp; 

            temp = corners[dfr];
            corners[dfr] = corners[dfl];
            corners[dfl] = temp;

            temp = corners[dbr];
            corners[dbr] = corners[dbl];
            corners[dbl] = temp; 
            for (int j = 0; j < corners.length;j++) {
                int ori = corners[j].getOrientation();
                corners[j].addOrientation(ori);
            }
        }

        
        // u4 90
        for (int i = 0; i < (4-c)%4; i++) {
            processCO('U');
            processCO('D');
            processCO('D');
            processCO('D');
            processCP('y');
        }
        
        // f2 180
        for (int i = 0; i < b; i++) {
            processCP('F');
            processCP('F');
            processCP('B');
            processCP('B');
        }
        
        // 0:ufr 1: ufl 2: ubl 3: ubr 4: dfr 5: dfl 6: dbl 7: dbr
        // ufr 120 deg rotation 
        for (int i = 0; i < a; i++) {
            corners[ufr].addOrientation(1);
            temp = corners[ufl];
            corners[ufl] = corners[dfr];
            corners[ufl].addOrientation(2);
            corners[dfr] = corners[ubr];
            corners[dfr].addOrientation(2);
            corners[ubr] = temp;
            corners[ubr].addOrientation(2);

            temp = corners[ubl];
            corners[ubl] = corners[dfl];
            corners[ubl].addOrientation(1);
            corners[dfl] = corners[dbr];
            corners[dfl].addOrientation(1);
            corners[dbr] = temp;
            corners[dbr].addOrientation(1);
            corners[dbl].addOrientation(2);
        }
    }

    public void processSym(int a, int b, int c, int d) {
        processCornerSym(a,b,c,d);
        processEdgeSym(a,b,c,d);
    }
    
    public void processSymInv(int a, int b, int c, int d) {
        processCornerSymInv(a,b,c,d);
        processEdgeSymInv(a,b,c,d);
    }
    


    public int getCO() {
        int res = 0;
        for (int i = 0; i < corners.length-1; i++) {
            res = (3 * res) + corners[i].getOrientation();
        }
        return res;
    }

    public int getEO() {
        int res = 0;
        for (int i = 0; i < edges.length-1; i++) {
            res = (2 * res) + edges[i].getOrientation();
        }
        return res;
    }

    private int fact(int num) {
        int res = 1;
        for (int i = 2; i <= num; i++) {
            res*=i;
        }
        return res;
    }

    public int getCP() {
        int res = 0;
        for (int i = 1; i < corners.length;i++) {
            int count = 0;
            Corner curr = corners[i];
            for (int j = 0; j < i; j++) {
                if (curr.getPiece() < corners[j].getPiece())
                    count++;
            }
            res += count * fact(i);
        }
        return res;
    }

    public int getEP() {
        int res = 0;
        for (int i = 1; i < edges.length;i++) {
            int count = 0;
            Edge curr = edges[i];
            for (int j = 0; j < i; j++) {
                if (curr.getPiece() < edges[j].getPiece())
                    count++;
            }
            res += count * fact(i);
        }
        return res;
    }
    
    // only accurate for phase 2
    public int getEPud() {
        int res = 0;
        for (int i = 1; i < 8;i++) {
            int count = 0;
            Edge curr = edges[i];
            for (int j = 0; j < i; j++) {
                if (curr.getPiece() < edges[j].getPiece())
                    count++;
            }
            res += count * fact(i);
        }
        return res;
    }
    
    // only accurate for phase 2
    public int getEPe() {
        int res = 0;
        for (int i = 1; i < 4;i++) {
            int count = 0;
            Edge curr = edges[i+8];
            for (int j = 0; j < i; j++) {
                if (curr.getPiece() < edges[j+8].getPiece())
                    count++;
            }
            res += count * fact(i);
        }
        return res;
    }
    
    public void setUDSlice(int udslice) {
        if(udslice==44)
            udslice+=0;
        int incr = 3;
        int[] inds = new int[4];
        for (int i = 11; i>=0;i--) {
            if (incr==-1) {
                break;
            }
            int num = binomialTable[i][incr];
            if (udslice >= num && udslice>0) {
                udslice-=num;
            }
            else {
                inds[incr] = i;
                incr--;
            }
        }
        
        int piece = 8;
        int pieceIndex = 0;
        for (int i = 0; i < edges.length;i++) {
            int curr = edges[i].getPiece();
            if (pieceIndex>3 || inds[pieceIndex] !=i) {
                if (curr >=8)
                    edges[i].setPiece(0);
            }
            else {
                if (curr<8) 
                    edges[i].setPiece(piece);
                pieceIndex++;
            }
        }
//        System.out.println(Arrays.toString(inds));
//        System.out.print("[");
//        for (int i = 0; i < edges.length;i++) {
//            System.out.print(edges[i].getPiece());
//            if (i != edges.length-1) {
//                System.out.print(", ");
//            }
//        }
//        System.out.println("]");
    }
    

    public void setCP(int cp) {
        int [] order = factToDecimalCorner(cp);
        List<Integer> l = new ArrayList<Integer>();
        l.add(0);
        for (int i = corners.length-2; i >= 0; i--) {
            l.add(7-i-order[i],7-i);
        }

        for (int i = 0; i < corners.length;i++) {
            corners[l.get(i)].setPiece(i);
        }
    }
    
    public void setEP(int ep) {
        int [] order = factToDecimalEdge(ep);
        List<Integer> l = new ArrayList<Integer>();
        l.add(0);
        for (int i = edges.length-2; i >= 0; i--) {
            l.add(11-i-order[i],11-i);
        }
        for (int i = 0; i < edges.length;i++) {
            edges[l.get(i)].setPiece(i);
        }
    }
    
    public void setEPud(int ep) {
        int [] order = factToDecimalCorner(ep);
        List<Integer> l = new ArrayList<Integer>();
        l.add(0);
        for (int i = 6; i >= 0; i--) {
            l.add(7-i-order[i],7-i);
        }
        for (int i = 0; i < 8;i++) {
            edges[l.get(i)].setPiece(i);
        }
    }
    
    public void setEPe(int ep) {
        int [] order = factToDecimalE(ep);
        List<Integer> l = new ArrayList<Integer>();
        l.add(0);
        for (int i = 2; i >= 0; i--) {
            l.add(3-i-order[i],3-i);
        }
        for (int i = 0; i < 4;i++) {
            edges[l.get(i)+8].setPiece(i+8);
        }
    }
    
    public void setCO(int co) {
        int sum = 0;
        for (int i = 0; i < corners.length-1;i++) {
            int num = co%3;
            corners[corners.length-2-i].setOrientation(num);
            sum+=num;
            co/=3;
        }
        corners[corners.length-1].setOrientation((sum*2) % 3);
    }
    
    public void setEO(int eo) {
        int sum = 0;
        for (int i = 0; i < edges.length-1;i++) {
            int num = eo%2;
            edges[edges.length-2-i].setOrientation(num);
            sum+=num;
            eo/=2;
        }
        edges[edges.length-1].setOrientation(sum%2);
    }

    public int[] factToDecimalE(int num) {
        if (num == 0) {
            return new int[4];
        }
        int res = 0;
        int ind = 2;
        while (num >0) {
            int rem = num%ind;
            res = (res + rem)*10;
            num/=ind;
            ind++;
        }
        res/=10;
        int [] resArr = new int[4];
        for (int i = 4-ind+1; i < 4;i++) {
            int rem = res%10;
            res/=10;
            resArr[i] = rem;
        }
        return resArr;
    }
    
    public int[] factToDecimalCorner(int num) {
        if (num == 0) {
            return new int[corners.length];
        }
        int res = 0;
        int ind = 2;
        while (num >0) {
            int rem = num%ind;
            res = (res + rem)*10;
            num/=ind;
            ind++;
        }
        res/=10;
        int [] resArr = new int[corners.length];
        for (int i = corners.length-ind+1; i < corners.length;i++) {
            int rem = res%10;
            res/=10;
            resArr[i] = rem;
        }
        return resArr;
    }
    
    public int[] factToDecimalEdge(int num) {
        if (num == 0) {
            return new int[edges.length];
        }
        int res = 0;
        int ind = 2;
        while (num >0) {
            int rem = num%ind;
            res = (res + rem)*10;
            num/=ind;
            ind++;
        }
        res/=10;
        int [] resArr = new int[edges.length];
        for (int i = edges.length-ind+1; i < edges.length;i++) {
            int rem = res%10;
            res/=10;
            resArr[i] = rem;
        }
        return resArr;
    }

    // max number that needs to be considered is 11! so we can use int type
    public static int binomial(int n, int k) {
        return fact[n]/(fact[n-k] * fact[k]);
    }
    
    public static void fillBinomialTable() {
        for (int i = 1; i < 12;i++) {
            for (int j = 0; j < Math.min(i,4);j++) {
                binomialTable[i][j] = Cube.binomial(i,j);
            }
        }
    }
    
    public int getUDSlice() {
        int res = 0;
        int incr = 3;
        for (int i = edges.length-1; i >=0 ;i--) {
            if (edges[i].getPiece()>=8) {
                incr--;
                if (incr==-1)
                    return res;
            }
            else {
                res+=Cube.binomialTable[i][incr];
            }
        }
        return res;
    }
    
    public int getUDSliceSorted() {
        int udslice = 0;
        int incr = 3;
        int[] order = new int[4];
        
        for (int i = edges.length-1; i >=0 ;i--) {
            if (edges[i].getPiece()>=8) {
                order[incr] = edges[i].getPiece();
                incr--;
                if (incr==-1)
                    break;
            }
            else {
                udslice+=Cube.binomialTable[i][incr];
            }
        }
        
        int sort = 0;
        int ind = 0;
        for (int i = 0; i<edges.length;i++) {
            if (edges[i].getPiece()>=8) {
                int count = 0;
                Edge curr = edges[i];
                for (int j = 0;j<i;j++) {
                    if(edges[j].getPiece()>=8) {
                        if(curr.getPiece() < edges[j].getPiece()) {
                            count++;
                        }
                    }
                }
                sort += fact(ind) * count;
                ind++;
            }
        }

//        int res = 0;
//        for (int i = 1; i < corners.length;i++) {
//            int count = 0;
//            Corner curr = corners[i];
//            for (int j = 0; j < i; j++) {
//                if (curr.getPiece() < corners[j].getPiece())
//                    count++;
//            }
//            res += count * fact(i);
//        }
//        return res;
        
        return 24 * udslice + sort;
    }
    
    public void setUDSliceSorted(int udslicesort) {
        int udslice = udslicesort/24;
        int sort = udslicesort%24;
        setUDSlice(udslice);
        
        
        int [] order = factToDecimalE(sort);
        List<Integer> l = new ArrayList<Integer>();
        l.add(0);
        for (int i = order.length-2; i >= 0; i--) {
            l.add(3-i-order[i],3-i);
        }
        
        List<Integer> inds = new ArrayList<Integer>();
        
        for(int i = 0; i < 12;i++) {
            if(edges[i].getPiece()>=8)
                inds.add(i);
        }
        
        for (int i = 0; i < 4;i++) {
            int lInd = l.get(i);
            edges[inds.get(lInd)].setPiece(i+8);
        }

    }
    
    
    public static int getFlipUDSlice(int flip, int udslice) {
        return flip * 495 + udslice;
    }
    
    public int getFlipUDSlice() {
        int flip = getEO();
        int udslice = getUDSlice();
        return flip * 495 + udslice;
    }
    
    public void setFlipUDSlice(int num) {
        int flip = num/495;
        int udslice = num%495;
        setEO(flip);
        setUDSlice(udslice);
    }
    
    
    
    
    
    

    // handles the shift of a face when a move of that face is done (i.e. 
    // handles the U layer shift when a U move is done); also handles rotational
    // shifts
    private void twoshift(int gen, int iterations)
    {
        for (int i = 0; i < iterations; i++)
        {
            int topleftcorner = faces[gen] & 63;
            int shift = (faces[gen] >> 6) | (topleftcorner << 18);
            faces[gen] = shift;
        }
    }

    // for exmaple, turns R2' into R2
    // precondition: move is valid
    private String twoprime(String move)
    {
        if (move.length() == 3)
            move = move.substring(0,2);
        return move;
    }

    public boolean turn(String move, boolean firstCall)
    {
        char first = move.charAt(0);
        int gen = 0;
        switch(first)
        {
            case 'U':
                gen = WHITE;
                break;
            case 'D':
                gen = YELLOW;
                break;
            case 'B':
                gen = BLUE;
                break;
            case 'L':
                gen = ORANGE;
                break;
            case 'F':
                gen = GREEN;
                break;
            case 'R':
                gen = RED;
                break;
            default:
                System.out.println("Invalid move");
                return false;
        }    
        twoshift(gen, 1);

        int mask;
        int copy;

        if (gen == WHITE) 
        {
            mask = 0b111111111000000000000000;
            copy = mask ^ 0xFFFFFF;

            int fcols = faces[GREEN] & mask;
            int rcols = faces[RED] & mask;
            int bcols = faces[BLUE] & mask;
            int lcols = faces[ORANGE] & mask;

            faces[GREEN] = (faces[GREEN] & copy) | rcols;
            faces[RED] = (faces[RED] & copy) | bcols;
            faces[BLUE] = (faces[BLUE] & copy) | lcols;
            faces[ORANGE] = (faces[ORANGE] & copy) | fcols;
        }
        else if (gen == YELLOW)
        {

            mask = 0b000000000000111111111000;
            copy = mask ^ 0xFFFFFF;

            int fcols = faces[GREEN] & mask;
            int rcols = faces[RED] & mask;
            int bcols = faces[BLUE] & mask;
            int lcols = faces[ORANGE] & mask;

            faces[GREEN] = (faces[GREEN] & copy) | lcols;
            faces[RED] = (faces[RED] & copy) | fcols;
            faces[BLUE] = (faces[BLUE] & copy) | rcols;
            faces[ORANGE] = (faces[ORANGE] & copy) | bcols;
        }
        else if (gen == BLUE)
        {
            int maskr = 0b000000111111111000000000;
            int rcols = (faces[RED] & maskr) << 6;
            int copyr = 0b000000000111111111111111;

            int maskw = 0b111111111000000000000000;
            int ucols = (faces[WHITE] & maskw) >> 15;
            int ubr = (ucols & 7) << 21;
            int ub = (ucols & 56) >> 3;
            int ubl = (ucols & 448) >> 3;
            ucols = ubr | ub | ubl; 
            int copyw = 0b000111111111111111000000;

            int masko = copyw ^ 0xFFFFFF;
            int lcols = faces[ORANGE] & masko;
            int lub = lcols >> 21;
            lub = lub << 3;
            int lb = (lcols & 7) << 6; 
            int lbd = (lcols & 56) << 6;
            lcols = lub | lb | lbd;
            int copyo = 0b111111111111000000000111;

            int masky = copyo ^ 0xFFFFFF;
            int dcols = (faces[YELLOW] & masky) << 6;
            int copyy =  0b111111000000000111111111;


            faces[WHITE] = (faces[WHITE] & copyr) | rcols;
            faces[ORANGE] = (faces[ORANGE] & copyw) | ucols;
            faces[YELLOW] = (faces[YELLOW] & copyo) | lcols;
            faces[RED] = (faces[RED] & copyy) | dcols;
        }
        else if (gen == GREEN)
        {
            int maskw = 0b000000000000111111111000;
            int ucols = faces[WHITE] & maskw;
            int ufl = (ucols & 0b111000) << 18; 
            int uf = (ucols & 0b111000000) >> 6;
            int ufr = (ucols & 0b111000000000) >> 6;
            ucols = ufl | uf | ufr;
            int copyw = 0b000111111111111111000000;


            int maskr = copyw ^ 0xFFFFFF;
            int rcols = faces[RED] & maskr;
            int ruf = (rcols & 0b111000000000000000000000) >> 6;
            int rf = (rcols & 7) << 18;
            int rud = (rcols & 0b111000) << 18;
            rcols = ruf | rf | rud;
            int copyr = 0b000000000111111111111111;

            int masky = copyr ^ 0xFFFFFF;
            int dcols = faces[YELLOW] & masky;
            dcols = dcols >> 6;
            int copyy = 0b111111000000000111111111;

            int masko = copyy ^ 0xFFFFFF;
            int lcols = (faces[ORANGE] & masko) >> 6;
            int copyo = 0b111111111111000000000111;


            faces[RED] = (faces[RED] & copyw) | ucols;
            faces[YELLOW] = (faces[YELLOW] & copyr) | rcols;
            faces[ORANGE] = (faces[ORANGE] & copyy) | dcols;
            faces[WHITE] = (faces[WHITE] & copyo) | lcols;
        }
        else if (gen == RED)
        {
            mask = 0b000000111111111000000000;
            copy = mask ^ 0xFFFFFF;

            int fcols = faces[GREEN] & mask;

            int ucols = faces[WHITE] & mask;
            int ufr = (ucols & 0b111000000000) << 12;
            int ur = (ucols & 0b111000000000000) >> 12;
            int ubr = (ucols & 0b111000000000000000) >> 12;
            ucols = ufr | ur | ubr;
            int copyw = 0b000111111111111111000000;

            int bcols = faces[BLUE] & (copyw ^ 0xFFFFFF);
            int bdr = (bcols & 0b111000) << 12;
            int br = (bcols & 7) << 12;
            int bur = (bcols & 0b111000000000000000000000) >> 12;
            bcols = bdr | br | bur;
            int copyb = 0b000000111111111000000000 ^ 0xFFFFFF;

            int dcols = faces[YELLOW] & mask;

            faces[GREEN] = (faces[GREEN] & copy) | dcols;
            faces[WHITE] = (faces[WHITE] & copy) | fcols;
            faces[BLUE] = (faces[BLUE] & copyw) | ucols;
            faces[YELLOW] = (faces[YELLOW] & copyb) | bcols;
        }
        else if (gen == ORANGE)
        {
            mask = 0b111000000000000000111111;
            copy = mask ^ 0xFFFFFF;

            int dcols = faces[YELLOW] & mask;
            int dfl = (dcols >> 21) << 9;
            int dl = (dcols & 7) << 12;
            int dbl = (dcols & 0b111000) << 12;
            dcols = dfl | dl | dbl;
            int copyy = 0b111111000000000111111111;

            int bcols = faces[BLUE] & (copyy ^ 0xFFFFFF);
            int bdl = (bcols & 0b111000000000) << 12;
            int bl = (bcols & 0b111000000000000) >> 12;
            int bul = (bcols & 0b111000000000000000) >> 12;
            bcols = bdl | bl | bul;
            int copyb = 0b000111111111111111000000;

            int fcols = faces[GREEN] & mask;
            int ucols = faces[WHITE] & mask;

            faces[GREEN] = (faces[GREEN] & copy) | ucols;
            faces[WHITE] = (faces[WHITE] & copyb) | bcols;
            faces[BLUE] = (faces[BLUE] & copyy) | dcols;
            faces[YELLOW] = (faces[YELLOW] & copy) | fcols;
        }

        if(firstCall && move.length() == 2)
        {
            if(move.charAt(1) == 39) //prime
                turn(move, false);
            turn(move, false);
        }
        return true;
    }

    public boolean rotate(String move, boolean firstCall)
    {
        char gen = move.charAt(0);
        if (gen == 'y')
        {
            int storedFace = faces[GREEN];
            faces[GREEN] = faces[RED];
            faces[RED] = faces[BLUE];
            faces[BLUE] = faces[ORANGE];
            faces[ORANGE] = storedFace;

            twoshift(WHITE, 1);
            twoshift(YELLOW, 3);

            int storedCenter = centers[GREEN];
            centers[GREEN] = centers[RED];
            centers[RED] = centers[BLUE];
            centers[BLUE] = centers[ORANGE];
            centers[ORANGE] = storedCenter;     
        }
        else if (gen == 'x')
        {
            int storedFace = faces[GREEN];
            faces[GREEN] = faces[YELLOW];
            faces[YELLOW] = faces[BLUE];
            faces[BLUE] = faces[WHITE];
            faces[WHITE] = storedFace;

            twoshift(RED, 1);
            twoshift(ORANGE, 3);
            twoshift(YELLOW, 2);
            twoshift(BLUE, 2);

            int storedCenter = centers[GREEN];
            centers[GREEN] = centers[YELLOW];
            centers[YELLOW] = centers[BLUE];
            centers[BLUE] = centers[WHITE];
            centers[WHITE] = storedCenter; 
        }
        else if (gen == 'z')
        {
            int store = faces[WHITE];
            faces[WHITE] = faces[ORANGE];
            faces[ORANGE] = faces[YELLOW];
            faces[YELLOW] = faces[RED];
            faces[RED] = store;

            twoshift(WHITE, 1);
            twoshift(RED, 1);
            twoshift(YELLOW, 1);
            twoshift(ORANGE, 1);
            twoshift(GREEN, 1);
            twoshift(BLUE, 3);

            int storedCenter = centers[WHITE];
            centers[WHITE] = centers[ORANGE];
            centers[ORANGE] = centers[YELLOW];
            centers[YELLOW] = centers[RED];
            centers[RED] = storedCenter;


        }
        else
            return false;

        if(firstCall && move.length() == 2)
        {
            if(move.charAt(1) == 39) //prime
                rotate(move, false);
            rotate(move, false);
        }
        return true;
    }


    public boolean wide(String move, boolean firstCall)
    {
        char first = move.charAt(0);
        int gen = 0;
        switch(first)
        {
            case 'u':
                gen = WHITE;
                break;
            case 'd':
                gen = YELLOW;
                break;
            case 'b':
                gen = BLUE;
                break;
            case 'l':
                gen = ORANGE;
                break;
            case 'f':
                gen = GREEN;
                break;
            case 'r':
                gen = RED;
                break;
        }    
        if (gen == WHITE)
        {
            turn("D", true);
            rotate("y", true);
        }
        else if (gen == YELLOW)
        {
            turn("U", true);
            rotate("y'", true);
        }
        else if (gen == BLUE)
        {
            turn("F", true);
            rotate("z'", true);
        }
        else if (gen == GREEN)
        {
            turn("B", true);
            rotate("z", true);
        }
        else if (gen == RED)
        {
            turn("L", true);
            rotate("x", true);
        }
        else if (gen == ORANGE)
        {
            turn("R", true);
            rotate("x'", true);
        }
        else
            return false;

        if(firstCall && move.length() == 2)
        {
            if(move.charAt(1) == 39) //prime
                wide(move, false);
            wide(move, false);
        }
        return true;
    }

    private boolean slice(String move, boolean firstCall)
    {
        char gen = move.charAt(0);
        if (gen == 'M')
        {
            wide("r'", true);
            turn("R", true);
        }
        else if (gen == 'S')
        {
            wide("f", true);
            turn("F'", true);
        }
        else if (gen == 'E')
        {
            wide("d", true);
            turn("D'", true);
        }
        else
            return false;
        if(firstCall && move.length() == 2)
        {
            if(move.charAt(1) == 39) //prime
                slice(move, false);
            slice(move, false);
        }
        return true;
    }

    public void processFacesInt(boolean print) {
        for (int i = 0; i < 6; i++) 
        {   
            if (print)
            {
                switch(i)
                {
                    case 0:
                        System.out.print("U");
                        break;
                    case 1:
                        System.out.print("D");
                        break;
                    case 2:
                        System.out.print("B");
                        break;
                    case 3:
                        System.out.print("L");
                        break;
                    case 4:
                        System.out.print("F");
                        break;
                    case 5:
                        System.out.print("R");
                        break;
                }
                System.out.print(": ");
            }
            String res = "";
            int face = faces[i];
            for (int j = 0; j < 8; j++) {
                int color = face & 7;
                if (print)
                    res = color + ", " + res;
                faces2D[i][7-j] = color;
                face >>= 3;
            }
            if (print) {
                res = res.substring(0,res.length()-2);
                System.out.println(res);
            }
        }
    }

    // prints faces if param == true
    public void processFaces(boolean print)
    {
        String [] binFaces = new String[6];
        for (int i = 0; i < 6; i++) 
        {   
            if (print)
            {
                switch(i)
                {
                    case 0:
                        System.out.print("U");
                        break;
                    case 1:
                        System.out.print("D");
                        break;
                    case 2:
                        System.out.print("B");
                        break;
                    case 3:
                        System.out.print("L");
                        break;
                    case 4:
                        System.out.print("F");
                        break;
                    case 5:
                        System.out.print("R");
                        break;
                }
                System.out.print(": ");
            }
            String res = "";
            binFaces[i] = Integer.toBinaryString(faces[i]);
            while (binFaces[i].length() < 24)
                binFaces[i] = "0" + binFaces[i];
            for (int j = 0; j < 24; j += 3)
            {
                String color = binFaces[i].substring(j, j + 3);
                switch(color)
                {
                    case "000":
                        res += "white   ";
                        facesString[i][j/3] = "white";
                        break;
                    case "001":
                        res += "yellow  ";
                        facesString[i][j/3] = "yellow";
                        break;
                    case "010":
                        res += "blue    ";
                        facesString[i][j/3] = "blue";
                        break;
                    case "011":
                        res += "orange  ";
                        facesString[i][j/3] = "orange";
                        break;
                    case "100":
                        res += "green   ";
                        facesString[i][j/3] = "green";
                        break;
                    case "101":
                        res += "red     ";
                        facesString[i][j/3] = "red";
                        break;
                }
            }
            if (print)
                System.out.println(res);

        }
    }

    public void printCenters()
    {
        String str = "\nC: {";
        for (int i = 0; i < centers.length; i++)
        {
            switch(centers[i])
            {
                case 0:
                    str += "white, ";
                    break;
                case 1:
                    str += "yellow, ";
                    break;
                case 2:
                    str += "blue, ";
                    break;
                case 3:
                    str += "orange, ";
                    break;
                case 4:
                    str += "green, ";
                    break;
                case 5:
                    str += "red, ";
                    break;
            }
        }
        System.out.println(str.substring(0, str.length() - 2) + "}");
    }

    public boolean processMove(String move) {
        if (move == null)
            return false;
        if(move.length()!=1 && move.length()!=2) {
            System.out.println("Invalid move: " + move);
            return false;             
        }
        char c = n.checkMove(move);
        move = twoprime(move);
        switch(c)
        {
            case 'i':
                System.out.println("Invalid move: " + move);
                return false;               
            case 'g':
                turn(move, true);
                break;
            case 'r':
                rotate(move, true);
                break;
            case 'w':
                wide(move, true);
                break;
            case 's':
                slice(move, true);
                break;

        }
        move(move);
        return true;
    }
    
    public void move(String move) {
        processCorner(move);
        processEdge(move);
    }
    
    public void move(String[] moves) {
        for (String turn: moves) {
            if (turn==null)
                return;
            move(turn);
        }
    }

    public boolean processMoves(String[] moves)
    {
        for (int i = 0; i < moves.length; i++)
        {
            String move = moves[i];
            if(!processMove(move))
                return false;
        }
        return true;
    }

    public String[] readSequence()
    {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter a sequence of moves: ");
        String input = sc.nextLine();
        String[] moves = input.split(" ");
        // System.out.println(Arrays.toString(moves));
        processMoves(moves);
        processFacesInt(false);
        sc.close();
        return moves;
    }

    public String[][] getFacesString() 
    {
        return facesString;
    }

    public static void main (String [] args) 
    {
        Cube c = new Cube();



        for(int i = 0; i < 11880;i++) {
            c=new Cube();
            c.setUDSliceSorted(i);
            int udslice = c.getUDSliceSorted();
            if(i!= udslice) {
                c.setUDSliceSorted(i);
                c.getUDSliceSorted();
                System.out.println(i + " " + udslice);
            }


        }
//        JFrame myJFrame = new JFrame();
//
//        myJFrame.addKeyListener(new KeyAdapter() {
//          public void keyPressed(KeyEvent e) {
//            int keyCode = e.getKeyCode();
//            if (keyCode == KeyEvent.VK_UP) {
//              System.out.println("Up Arrrow-Key is pressed!");
//            }
//            else if (keyCode == KeyEvent.VK_DOWN) {
//              System.out.println("Down Arrrow-Key is pressed!");
//            }
//            else if (keyCode == KeyEvent.VK_LEFT) {
//              System.out.println("Left Arrrow-Key is pressed!");
//            }
//            else if (keyCode == KeyEvent.VK_RIGHT) {
//            System.out.println("Right Arrrow-Key is pressed!");
//            }
//          }
//        });
//
//        myJFrame.setVisible(true);



    }
}
