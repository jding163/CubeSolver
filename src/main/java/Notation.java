import java.util.*;

public class Notation
{
    static boolean nDebug = false;
    char[] validGen = {'U', 'D', 'F', 'R', 'B', 'L'};
    char[] validWide = {'u', 'd', 'f', 'r', 'b', 'l'};
    char[] validSlice = {'M', 'E', 'S'};
    char[] validRotation = {'x', 'y', 'z'};
    char[] validDirection = {'\'', '2'};
    String[] validEO = {"U","U'","U2","D","D'","D2","R","R'","R2","L","L'",
            "L2","F2","B2"};
    static HashMap<Character, Integer> comp = new HashMap<Character, Integer>();
    static HashMap<Integer, Character> compRev = new HashMap<Integer, Character>();

    public Notation() {
        comp.put('R', 0);
        comp.put('L', 1);
        comp.put('U', 2);
        comp.put('D', 3);
        comp.put('F', 4);
        comp.put('B', 5);
        comp.put('\'', 1);
        comp.put('2', 2);
        for (Map.Entry<Character,Integer> elem : comp.entrySet()) {
            char key = elem.getKey();
            if (key=='2' || key=='\'')
                continue;
            int val = elem.getValue();
            compRev.put(val,key);
        }
    }
    
    public char isValid(String move, char c)
    {
        char x = move.charAt(0);
        char[] arr;
        switch(c)
        {
            case 'g':
                arr = validGen;
                break;
            case 'w':
                arr = validWide;
                break;
            case 's':
                arr = validSlice;
                break;
            case 'r':
                arr = validRotation;
                break;
            case 'd':
                arr = validDirection;
                x = move.charAt(1);
                break;
            default:
                System.out.println("Invalid paramter for isValid()");
                return 'i';
        }
        for (int i = 0; i < arr.length; i++)
        {
            if (x == arr[i])
                return c;
        }
        return 'i';
    }

    // a and b are chars to be checked, c and d are gens
    private boolean complementHelper(char a, char b, char c, char d)
    {
        if (a == c && b == d)
            return true;
        if (a == d && b == c)
            return true;
        return false;
    }

    // checks if wide move and turn are the same gen
    public boolean isComplement(char a, char b)
    {
        if (complementHelper(a, b, 'r', 'L'))
            return true;
        if (complementHelper(a, b, 'R', 'l'))
            return true;

        if (complementHelper(a, b, 'u', 'D'))
            return true;
        if (complementHelper(a, b, 'U', 'd'))
            return true;

        if (complementHelper(a, b, 'f', 'B'))
            return true;
        if (complementHelper(a, b, 'F', 'b'))
            return true;
        return false;
    }

    public boolean isOpposite(char a, char b)
    {
        boolean res = false;
        if (complementHelper(a, b, 'R', 'L'))
            res = true;
        if (complementHelper(a, b, 'r', 'l'))
            res = true;
        if (complementHelper(a, b, 'U', 'D'))
            res = true;
        if (complementHelper(a, b, 'u', 'd'))
            res = true;
        if (complementHelper(a, b, 'F', 'B'))
            res = true;
        if (complementHelper(a, b, 'f', 'b'))
            res = true;
        return res;
    }

    // checks opposite redundancy (R L R)
    public boolean isOR(char a, char b, char c)
    {
        return isOpposite(a, b) && isOpposite(b, c);
    }

    public char checkMove(String move)
    {
        if (move.length() > 2)
        {
            if (move.length() == 3) // for example, R2'
            {
                if (!move.substring(1,3).equals("2'"))
                    return 'i';
            }
            else
                return 'i';
        }
        char ret;
        if (move.length() == 2)
        {
            ret = isValid(move, 'd');
            if(ret == 'i')
                return 'i';
        }
        ret = isValid(move, 'g');
        if (ret == 'g')
            return ret;
        ret = isValid(move, 'w');
        if (ret == 'w')
            return ret;
        ret = isValid(move, 's');
        if (ret == 's')
            return ret;
        ret = isValid(move, 'r');
        return ret;


    }

    public String genScrambleEO(int length) {
        String [] scramble = new String[length];
        int[] scrambleInt = new int[length];
        int first = (int) (Math.random() * validEO.length);
        scrambleInt[0] = first;
        scramble[0] = validEO[first];
        for(int i = 1; i < scramble.length;i++) {
            int curr = (int) (Math.random() * validEO.length);
            int prev = scrambleInt[i-1];
            while(true) {
                boolean cont = false;
                if (curr <=11) {
                    if (prev/3==curr/3) {
                        cont = true;
                    }
                    else if ((prev/3)%2==1 && curr/3==(prev/3)-1) {
                        cont = true;
                    }
                }
                else {
                    if(prev==curr) {
                        cont = true;
                    }
                    else if (prev%2==1 && curr == prev-1) {
                        cont = true;
                    }
                }
                if(cont) {
                    curr = (int) (Math.random() * validEO.length);
                }
                else {
                    break;
                }
            }
            scrambleInt[i] = curr;
            scramble[i] = validEO[curr];
        }
        String res = String.join(" ", scramble);
        //res=res.substring(0,res.length()-1);
        return res; 
    }
    
    // will only address the following inefficiencies:
    //      two moves from same gen back-to-back (U U)
    //      wide move complements (r L)
    //      opposite redundancy (R L R)
    public String genScramble(boolean gen, boolean wide, boolean slice, 
            boolean rotate, int length, boolean useAll)
    {
        String [] scramble = new String[length];
        if (!useAll)
        {
            ArrayList<char[]> movegroups = new ArrayList<char[]>();
            if (gen)
                movegroups.add(validGen);
            if (wide)
                movegroups.add(validWide);
            if (slice)
                movegroups.add(validSlice);
            if (rotate)
                movegroups.add(validRotation);
            for (int i = 0; i < length; i++)
            {
                char [] movegroup = movegroups.get((int) (Math.random() 
                        * movegroups.size()));

                char move;
                char prev = ' ';
                if (i > 0)
                    prev = scramble[i-1].charAt(0);
                do // avoid redundancies
                {
                    move = movegroup[(int) (Math.random() * movegroup.length)];

                    if (move == prev)
                    {
                        if (nDebug)
                            System.out.println("Case 1: " + prev + " " +  move 
                                    + " at " + i);
                        continue;
                    }

                    if (isComplement(move, prev))
                    {
                        if (nDebug)
                            System.out.println("Case 2: " + prev + " " +  move
                                    + " at " + i);
                        continue;
                    }

                    if(i >= 2)
                    {
                        char prev2 = scramble[i-2].charAt(0);
                        if (isOR(move, prev, prev2))
                        {
                            if (nDebug)
                                System.out.println("Case 3: " + prev2 + " " +  
                                        prev + " " + move + " at " + (i - 1));
                            continue;
                        }
                    }
                    break;

                } while (true);

                int directionIndex = (int) ((Math.random() * 3)) - 1;
                String direction = "";
                if (directionIndex != -1)
                    direction = String.valueOf(validDirection[directionIndex]);
                direction += " ";
                scramble[i] = move + direction;
            }
        }
        if (gen)
        {
            // String [] genprime = {"U'", "D'", "F'", "R'", "B'", "L'"};
            // String [] gentwo = {"U2", "D2", "F2", "R2", "B2", "L2"};



        }
        String res = String.join("", scramble);
        res=res.substring(0,res.length()-1);
        return res;
    }

    public String genWCAScramble()
    {
        int length = (int) (Math.random() * 4) + 17; // 17-20
        return genScramble(true, false, false, false, length, false);
    }

    public boolean isPrime(String move) {
        return (move.length() == 2 && move.charAt(1) == '\'');
    }

    public String rotateDimension(String seq, String[] rotationArr) {
        
        String ret = seq;
        if (rotationArr != null) {
            for (int i = 0; i < rotationArr.length; i++ ) {
                String rotation = rotationArr[i];
                char dimension = rotation.charAt(0);
                ret = rotateDimension(ret,dimension);
                if (rotation.length()==2) {
                    ret = rotateDimension(ret,dimension);
                    if (isPrime(rotation)) {
                        ret = rotateDimension(ret,dimension);
                    }
                }
            }
        }
        return ret;
    }
    
    public String rotateDimension(String seq, char dimension) {
        String [] moves = seq.split(" ");
        return rotateDimension(moves,dimension);
    }
    
    // only for normal moves rn
    public String rotateDimension(String [] moves, char dimension) {
        StringBuilder sb = new StringBuilder("");
        switch(dimension) {
            case 'x':
                for (int i = 0; i < moves.length; i++) {
                    String move = moves[i];
                    if(checkMove(move) == 'i')
                        continue;
                    switch(move.charAt(0)) {
                        case 'F':
                            sb.append("U");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'U':
                            sb.append("B");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'B':
                            sb.append("D");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'D':
                            sb.append("F");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        default:
                            sb.append(move);
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                    }
                }
                break;
            case 'y':
                for (int i = 0; i < moves.length; i++) {
                    String move = moves[i];
                    switch(move.charAt(0)) {
                        case 'R':
                            sb.append("F");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'F':
                            sb.append("L");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'L':
                            sb.append("B");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'B':
                            sb.append("R");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        default:
                            sb.append(move);
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                    }
                }
                break;
            case 'z':
                for (int i = 0; i < moves.length; i++) {
                    String move = moves[i];
                    switch(move.charAt(0)) {
                        case 'R':
                            sb.append("D");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'D':
                            sb.append("L");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'L':
                            sb.append("U");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        case 'U':
                            sb.append("R");
                            if (move.length() == 2)
                                sb.append(move.charAt(1));
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                        default:
                            sb.append(move);
                            if (i != moves.length - 1)
                                sb.append(" ");
                            break;
                    }
                }
                break;
        }
        return sb.toString();
    }
    
    public String rotateAlg(String seq, String rotation) {
        String str = rotateDimension(seq, rotation.charAt(0));
        if (rotation.length() == 2) {
            str = rotateDimension(str, rotation.charAt(0));
            if (rotation.charAt(1) == '\'')
                str = rotateDimension(str, rotation.charAt(0));
        }
        return str;
    }
    
    public String mirror(String seq, String scheme) {
        StringBuilder sb = new StringBuilder("");
        String [] moves = seq.split(" ");
        char c1;
        char c2;
        switch(scheme) {
            case "UD":
                c1 = 'U';
                c2 = 'D';
                break;
            case "RL":
                c1 = 'R';
                c2 = 'L';
                break;
            case "FB":
                c1 = 'F';
                c2 = 'B';
                break;     
            default:
                return null;
        }
        for (int i = 0; i < moves.length; i++) {
            String move = moves[i];
            if (move.charAt(0) == c1) {
                sb.append(c2);
            }
            else if (move.charAt(0) == c2) {
                sb.append(c1);
            }
            else {
                sb.append(move.charAt(0));
            }
            if (move.length() == 1) 
                sb.append('\'');
            else if (move.charAt(1) == '2')
                sb.append('2');
            if (i != moves.length - 1)
                sb.append(" ");
        }
        return sb.toString();
    }
    
    // dont put r l r in this
    public String comm(String seq) {
        StringBuilder sb = new StringBuilder("");
        String [] moves = seq.split(" ");
        for (int i = 0; i < moves.length - 1; i++) {
            char curr = moves[i].charAt(0);
            char next = moves[i+1].charAt(0);
            if (curr == 'D' && next == 'U') {
                String temp = moves[i+1];
                moves[i+1] = moves[i];
                moves[i] = temp;
            }
            else if (curr == 'B' && next == 'F') {
                String temp = moves[i+1];
                moves[i+1] = moves[i];
                moves[i] = temp;
            }
            if (curr == 'L' && next == 'R') {
                String temp = moves[i+1];
                moves[i+1] = moves[i];
                moves[i] = temp;
            }
            sb.append(moves[i]);
            sb.append(" ");
        }
        sb.append(moves[moves.length-1]);
        return sb.toString();
    }
    
    public String inverse(String seq) {
        StringBuilder sb = new StringBuilder("");
        String [] moves = seq.split(" ");
        for (int i = moves.length-1; i >= 0; i--) {
            String move = moves[i];
            sb.append(move.charAt(0));
            if (move.length() == 1)
                sb.append('\'');
            else if (move.charAt(1) == '2')
                sb.append('2');
            if (i != 0)
                sb.append(" ");
        }
        return sb.toString();
    }

    // returns the "larger string," or the string that comes later in the search
    public String compareMoves(String s1, String s2) {
        s1 = comm(s1);
        s2 = comm(s2);
        String []moves1 = s1.split(" ");
        String []moves2 = s2.split(" ");
        if (moves1.length != moves2.length) {
            if (moves1.length > moves2.length)
                return s1;
            return s2;
        }
        for (int i = 0; i < moves1.length; i++) {
            if (moves1[i].equals(moves2[i]))
                continue;
            int s1val = comp.get(moves1[i].charAt(0));
            int s2val = comp.get(moves2[i].charAt(0));
            if (s1val == s2val) {
                if (moves1[i].length() == 1)
                    return s2;
                if (moves2[i].length() == 1)
                    return s1;
                int val1 = comp.get(moves1[i].charAt(1));
                int val2 = comp.get(moves2[i].charAt(1));
                if (val1 < val2)
                    return s2;
                return s1;

            }
            if (s1val < s2val)
                return s2;
            return s1;
        }
        return s1; //they are equal
    }
    
    public boolean isCommutative(String a, String b) {
        char a1 = a.charAt(0);
        char b1 = b.charAt(0);
        if (a1 == b1)
            return false;
        if ((a1 == 'R' && b1 == 'L') ||  (a1 == 'L' && b1 == 'R'))
            return true;
        if ((a1 == 'F' && b1 == 'B') ||  (a1 == 'B' && b1 == 'F'))
            return true;
        if ((a1 == 'U' && b1 == 'D') ||  (a1 == 'D' && b1 == 'U'))
            return true;
        return false;
    }
    
    public String cancel(String seq) {
        String []moves = seq.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < moves.length-1; i++) {
            if (moves[i] == null) 
                continue;
            //System.out.println(seq);
            char curr = moves[i].charAt(0);
            char next = moves[i+1].charAt(0);
            if (curr == next) {
                char currSym = ' ';
                char nextSym = ' ';
                if (moves[i].length() > 1) {
                    currSym = moves[i].charAt(1);
                }
                if (moves[i+1].length() > 1) {
                    nextSym = moves[i+1].charAt(1);
                }
                if (currSym == ' ') {
                    if (nextSym == ' ')
                        sb.append("" + curr + '2');
                    else if (nextSym == '2')
                        sb.append("" + curr + '\'');
                    else
                        moves[i] = null;
                }
                else if (currSym == '2') {
                    if (nextSym == ' ')
                        sb.append(""+curr + '\'');
                    else if (nextSym == '\'')
                        sb.append(""+curr);
                    else
                        moves[i] = null;
                }
                else {
                    if (nextSym == '2')
                        sb.append("" + curr);
                    else if (nextSym == '\'')
                        sb.append("" + curr + '2');
                    else
                        moves[i] = null;
                }
                moves[i+1] = null;
            }
            else {
                sb.append(moves[i]);
            }
            if (moves[i] != null && (i != moves.length - 2 
                    || moves[i+1] != null))
                sb.append(" ");
        }
        if (moves[moves.length-1] != null)
            sb.append(moves[moves.length-1]);
        return sb.toString();
    }
    
    
    // only for standard moves
    public static int[] movesStringToInt(String []moves) {
        int[] movesInt = new int[moves.length];
        for (int i = 0; i < moves.length;i++) {
            String move = moves[i];
            if(move==null)
                movesInt[i]=-1;
            else {
                int moveInt = comp.get(move.charAt(0)) * 3;
                if (move.length()==2)
                    moveInt+=comp.get(move.charAt(1));
                movesInt[i] = moveInt;
            }
        }
        return movesInt;
    }
    
    // only for standard moves
    public static String[] movesIntToString(int []movesInt) {
        String[] moves = new  String[movesInt.length];
        for (int i = 0; i < moves.length;i++) {
            String move = "";
            int moveInt = movesInt[i];
            move+=compRev.get(moveInt/3);
            if(moveInt % 3==1)
                move+='\'';
            else if(moveInt%3==2)
                move+='2';
            moves[i] = move;
        }
        return moves;
    }
    
    public static int[] reverseMoves(int[] moves) {
        int[] rev = new int[moves.length]; 
        for (int i = moves.length-1; i >=0;i--) {
            int move = moves[i];
            if(moves[i]%3==0) {
                move+=1;
            }
            else if(moves[i]%3==1) {
                move-=1;
            }
            rev[moves.length-1-i] =move;
        }
        return rev;
    }
    
    public static void main(String [] args)
    {
        Notation n = new Notation();
        Notation.nDebug = false;
        String seq = "B2 R2 F2 D B2 D' U F' D' R'";
        String [] moves = seq.split(" ");
        int[] movesInt = {17, 2, 14, 9, 17, 10, 6, 13, 10, 1};
        for(int i = 0;i<10;i++) {
            System.out.println(n.genScramble(true, false, false, false, 25, false));
            //System.out.println(n.genScrambleEO(20));
        }
        //        for(int i = 0;i < 20; i++)
        //            System.out.println(n.genScramble(false, true, true, true, 20, false));
        //System.out.println(n.rotateDimension("B2 R2 F2 D B2 D' U F' D' R'", 'z'));
        //System.out.println(Arrays.toString(Notation.movesStringToInt(moves)));
//        System.out.println(Arrays.toString(Notation.movesIntToString(movesInt)));
//        System.out.println(Arrays.toString(Notation.movesIntToString
//                (Notation.reverseMoves(movesInt))));
        
//        String seqNoSpace = "DULDULDDLFUBDRFBBRRRDDFBURLFUURDLRBUFLBLLFBBLDFRRBFFUU";
//        System.out.println(seqNoSpace.replace("", " ").trim());
        
        

    }
}
