import java.util.*;

// states always assumed to be in normal orientation
public class StateCheckerDomino {
     HashSet<Integer> block231 = new HashSet<Integer>(Arrays.asList(0b11000111, 
            0b1111100, 0b11110001, 0b11111));
     HashSet<Integer> block221and112 = new HashSet<Integer>(Arrays.asList(
            0b10011101, 0b1100111, 0b11011001, 0b1110110));
     HashSet<Integer> line0c = new HashSet<Integer>(Arrays.asList(
            0b1000100, 0b10001));
     HashSet<Integer> block221 = new HashSet<Integer>(Arrays.asList(
            0b11000001, 0b1110000, 0b11100, 0b111));
    

    public StateCheckerDomino() {
        
    }
    
    
    // faces = 0 for UD, 1 for FB, 2 for RL
    // move is should be length 1 and hold null
    private boolean OMDLHelper(int f1, int f2, int faces, String [] move) {
        if (!block231.contains(f1) || !block231.contains(f2))
            return false;
        switch (faces) {
            case 0: 
                if (f1 == 0b11000111) {
                    move[0] = "R";
                    return f2 == 0b11000111;
                }
                if (f1 == 0b1111100) {
                    move[0] = "L";
                    return f2 == 0b1111100;
                }
                if (f1 == 0b11110001) {
                    move[0] = "F";
                    return f2 == 0b11111;
                }
                if (f1 == 0b11111) {
                    move[0] = "B";
                    return f2 == 0b11110001;
                }
                else
                    return false;
            case 1:
                if (f1 == 0b11000111) {
                    move[0] = "R";
                    return f2 == 0b1111100;
                }
                if (f1 == 0b1111100) {
                    move[0] = "L";
                    return f2 == 0b11000111;
                }
                if (f1 == 0b11110001) {
                    move[0] = "D";
                    return f2 == 0b11110001;
                }
                if (f1 == 0b11111) {
                    move[0] = "U";
                    return f2 == 0b11111;
                }
                else {
                    return false;
                }   
            case 2:
                if (f1 == 0b11000111) {
                    move[0] = "F";
                    return f2 == 0b1111100;
                }
                if (f1 == 0b1111100) {
                    move[0] = "B";
                    return f2 == 0b11000111;
                }
                if (f1 == 0b11110001) {
                    move[0] = "D";
                    return f2 == 0b11110001;
                }
                if (f1 == 0b11111) {
                    move[0] = "U";
                    return f2 == 0b11111;
                }
                else {
                    return false;
                }                
            default:
                return false;
            
        }
    }
    
    // receive 2d array state
    // idea: if there is a one move solution to the domino, there must be 2 
    // opposite layers with 6 solved pieces (centers, 2 corners, 3 edges) which
    // form a 2x3x1 block, and the blocks must be aligned with each other
    // previous solution had 4/5 possibilities on last move of solution; with
    // this check, we go down to 0 on most cases and 4/5 when the conditions are
    // right; could also guarantee last move with further checks; so overall
    // search space reduced by a factor of 4 to 5
    // output: solving move group if it exists; otherwise null
    public String oneMoveLeftDomino(int [][] faces2D, int[] centers) {
//        for (int i = 0; i < Cube.pairs.length; i++) {
//            int c1 = centers[Cube.pairs[i][0]];
//            int c2 = centers[Cube.pairs[i][1]];
//            int l1Other = 0;
//            int l2Other = 0;
//            int l1Locs = 0;
//            int l2Locs = 0;
//            boolean stop = false;
//            int edgeCount = 0;
//            for (int j = 0; j < 8; j++) {
//                if (faces2D[Cube.pairs[i][0]][j] != c1 && faces2D[Cube.pairs[i][0]][j] != c2) {
//                    if (j % 2 == 1)
//                        edgeCount++;
//                    l1Other++;
//                    if (edgeCount ==3 || l1Other > 3) {
//                        stop = true;
//                        break;
//                    }
//                    
//                }
//                else {
//                    l1Locs |= 1;
//                }
//                
//                l1Locs <<= 1;
//                if (faces2D[Cube.pairs[i][1]][j] != c1 && faces2D[Cube.pairs[i][1]][j] != c2) {
//                    l2Other++;
//                    if (j % 2 == 1)
//                        edgeCount++;
//                    if (edgeCount == 3 || l2Other > 3) {
//                        stop = true;
//                        break;
//                    }
//                    
//                }
//                else {
//                    l2Locs |= 1;
//                }
//                
//                l2Locs <<= 1;
//            }
//            if (stop) {
//                continue;
//            }
//            if (l1Other !=3 || l2Other != 3) {
//                continue;
//            }
//            l1Locs >>= 1;
//            l2Locs >>= 1;
//            String [] move = {""};
//            boolean valid = OMDLHelper(l1Locs, l2Locs, i, move);
//            if (valid)
//                return move[0];
//        }
//        return null;
        
        int c1 = centers[0];
        int c2 = centers[1];
        int l1Other = 0;
        int l2Other = 0;
        int l1Locs = 0;
        int l2Locs = 0;
        int edgeCount = 0;
        for (int j = 0; j < 8; j++) {
            if (faces2D[c1][j] != c1 && faces2D[c1][j] != c2) {
                if (j % 2 == 1)
                    edgeCount++;
                l1Other++;
                if (edgeCount ==3 || l1Other > 3) {
                    return null;
                }
                
            }
            else {
                l1Locs |= 1;
            }
            
            l1Locs <<= 1;
            if (faces2D[c2][j] != c1 && faces2D[c2][j] != c2) {
                l2Other++;
                if (j % 2 == 1)
                    edgeCount++;
                if (edgeCount == 3 || l2Other > 3) {
                    return null;
                }
                
            }
            else {
                l2Locs |= 1;
            }
            
            l2Locs <<= 1;
        }
        if (l1Other !=3 || l2Other != 3) {
            return null;
        }
        l1Locs >>= 1;
        l2Locs >>= 1;
        String [] move = {""};
        boolean valid = OMDLHelper(l1Locs, l2Locs, 0, move);
        if (valid)
            return move[0];
        return null;
    }
    
    
    // 0: ud; 1: fb; 2: rl
    public HashSet<String> twoMove231(int scheme) {
        HashSet<String> hs = new HashSet<String>();
        switch (scheme) {
            case 0: 
                hs = new HashSet<String>(Arrays.asList("U", 
                        "U'", "U2", "D", "D'", "D2"));
                return hs;
            case 1:
                hs = new HashSet<String>(Arrays.asList("F", 
                        "F'", "F2", "B", "B'", "B2"));
                return hs;
            case 2:
                hs = new HashSet<String>(Arrays.asList("R", 
                        "R'", "R2", "L", "L'", "L2"));
                return hs;
            default:
                return hs;
        }
    }
    
    // 0: ud; 1: fb; 2: rl
    public HashSet<String> twoMoveLine(int scheme) {
        HashSet<String> hs = new HashSet<String>();
        switch (scheme) {
            case 0: 
                hs = new HashSet<String>(Arrays.asList("R", 
                        "L", "F", "B", "R'", 
                        "L'", "F'", "B'"));
                return hs;
            case 1:
                hs = new HashSet<String>(Arrays.asList("U", 
                        "D", "R", "L", "U'", 
                        "D'", "R'", "L'"));
                return hs;
            case 2:
                hs = new HashSet<String>(Arrays.asList("U", 
                        "D", "F", "B", "U'", 
                        "D'", "F'", "B'"));
                return hs;
            default:
                return hs;
        }
    }
    
    // 0: ud; 1: fb; 2: rl
    public HashSet<String> twoMove221(int scheme) {
        HashSet<String> hs = new HashSet<String>();
        switch (scheme) {
            case 0: 
                hs = new HashSet<String>(Arrays.asList("R", "R'",
                        "L", "L'","F","F'", "B","B'"));
                return hs;
            case 1:
                hs = new HashSet<String>(Arrays.asList("U", "U'",
                        "D", "D'","R", "R'", "L", "L'"));
                return hs;
            case 2:
                hs = new HashSet<String>(Arrays.asList("U", "U'",
                        "D", "D'", "F", "F'", "B", "B'"));
                return hs;
            default:
                return hs;
        }
    }
    
    // 0: ud; 1: fb; 2: rl
    public HashSet<String> twoMove221and112 (int scheme) {       
        HashSet<String> hs = new HashSet<String>();;
        switch (scheme) {
            case 0: 
                hs = new HashSet<String>(Arrays.asList("R2", 
                        "L2", "F2", "B2"));
                return hs;
            case 1:
                hs = new HashSet<String>(Arrays.asList("U2", 
                        "D2", "R2", "L2"));
                return hs;
            case 2:
                hs = new HashSet<String>(Arrays.asList("U", 
                        "D2", "F2", "B2"));
                return hs;
            default:
                return hs;
        }
    }
    
    
    
    // in[0]: 0: 2x3x1; 1: 2x2x1 and 1x1x2; 2: 2x2x1; 3: line;
    // in[1]: 0: ud; 1: fb; 2: rl
    public HashSet<String> twoMoveDominoCondition(int [] info) {
        switch (info[0]) {
            case 0:
                return twoMove231(info[1]);
            case 1:
                return twoMove221and112(info[1]);
            case 2:
                return twoMove221(info[1]);
            case 3: //line
                return twoMoveLine(info[1]);
            default:
                return new HashSet<String>();
        }
//        if (info[0] == -1)
//            return null;
//        return new HashSet<String>(Arrays.asList("U", "D", "R", "L", "F", "B"));
    }
    
    // out[0]: 0: 2x3x1; 1: 2x2x1 and 1x1x2; 2: 2x2x1; 3: line;
    // out[1]: 0: ud; 1: fb; 2: rl
    // {-1,-1} means skip
    public int [] twoMoveLeftDomino(int [][] faces2D, int[] centers) {
        boolean stop = false;
        for (int i = 0; i < Cube.pairs.length; i++) {
            int c1 = centers[Cube.pairs[i][0]];
            int c2 = centers[Cube.pairs[i][1]];
            int l1Other = 0;
            int l2Other = 0;
            int l1Locs = 0;
            int l2Locs = 0;
            stop = false;
            for (int j = 0; j < 8; j++) {
                if (faces2D[Cube.pairs[i][0]][j] != c1 && faces2D[Cube.pairs[i][0]][j] != c2) {
                    l1Other++;
                    if (l1Other > 6) {
                        stop = true;
                        break;
                    }
                    
                }
                else {
                    l1Locs |= 1;
                }
                l1Locs <<= 1;
                if (faces2D[Cube.pairs[i][1]][j] != c1 && faces2D[Cube.pairs[i][1]][j] != c2) {
                    l2Other++;
                    if (l2Other > 6) {
                        stop = true;
                        break;
                    }
                    
                }
                else {
                    l2Locs |= 1;
                }
                l2Locs <<= 1;
            }
            if (stop) {
                continue;
            }
            l1Locs >>= 1;
            l2Locs >>= 1;
            if (block231.contains(l1Locs) && block231.contains(l2Locs)) {
                return new int[] {0,i};
            }
            if (block221and112.contains(l1Locs) && block221and112.contains(l2Locs)) {
                return new int[] {1,i};
            }
            if (block221.contains(l1Locs) && block221.contains(l2Locs)) {
                return new int[] {2,i};
            }
            if (line0c.contains(l1Locs) && line0c.contains(l2Locs) 
                    && l1Locs == l2Locs) {
                return new int[] {3,i};
            }
        }
        return new int[]{-1,-1};
    }
    
    public boolean oneMoveLeftESlice(int [][] faces2D, int[] centers, int scheme)  {
        int c1 = centers[Cube.pairs[scheme][0]];
        int c2 = centers[Cube.pairs[scheme][1]];
        int count = 0;
        for (int i = 0; i < 6; i++) {
            for (int j = 1; j < 8; j+=2) {
                if (i == c1 || i == c2)
                    continue;
                if (faces2D[i][j] == c1 || faces2D[i][j] == c2)
                    count++;
                if (count > 2)
                    return false;
            }
        }
        return count == 2;
    }
    
    
    public static void main(String [] args) {
        Cube c = new Cube("U F2 R U B2 L2 R2 D B2 F2 U R2 U2 F U2 B R D B2 U' L' F'");
        StateCheckerDomino st = new StateCheckerDomino();
        c.processFacesInt(false);
        c.processFaces(true);
        c.printCenters();
        int [] a = st.twoMoveLeftDomino(c.faces2D, c.centers);
        System.out.println(a[0] + " " + a[1]);
    }
}
