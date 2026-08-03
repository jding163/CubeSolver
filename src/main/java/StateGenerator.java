import java.io.IOException;

public class StateGenerator {
    

    
    public static void swap3 (int[] nums) {
        int first = (int) (nums.length * Math.random());
        int second = first;
        while(first == second) {
            second = (int) (nums.length * Math.random());
        }
        int third = first;
        while(third == first || third == second) {
            third = (int) (nums.length * Math.random());
        }
        
        int tempFirst = nums[first];
        int tempSecond = nums[second];
        nums[first] = nums[third];
        nums[second] = tempFirst;
        nums[third] = tempSecond;
        
//        System.out.println(first + " " + second + " " + third); 
//        
//        for(int i = 0; i < nums.length;i++) {
//            System.out.println(nums[i]);
//        }
    }
    
    public static void main(String[] args) throws IOException {
        Cube c = new Cube();
        
        int[] eslice = {0,1,2,3};
        for(int i = 0;i<5;i++) {
            StateGenerator.swap3(eslice);
        }
        for (int i = 0; i < 4;i++) {
            c.edges[i+8].setPiece(eslice[i]+8);
            c.edges[i+8].setOrientation(0);
        }

        
        int[] ud = {0,1,2,3,4,5,6,7};
        for(int i = 0;i<10;i++) {
            StateGenerator.swap3(ud);
        }
        
        for (int i = 0; i < 8;i++) {
            c.edges[i].setPiece(ud[i]);
            c.edges[i].setOrientation(0);
        }
        

        
        int[] cp = {0,1,2,3,4,5,6,7};
        for(int i = 0;i<10;i++) {
            StateGenerator.swap3(cp);
        }
        for (int i = 0; i < 8;i++) {
            c.corners[i].setPiece(cp[i]);
            c.corners[i].setOrientation(0);
        }
        
        
        String[] g2 = {"U", "U'", "U2", "D", "D'", "D2", "R","R'","R2", "L","L'", "L2", "F2", "B2"};
        String[] last = {"R","R'", "L","L'"};
        String sequence = "";
        for(int i = 0; i < 8; i++) {
            if(i==7) {
                int rand = (int) (last.length * Math.random());
                c.move(last[rand]);
                sequence +=last[rand];
            }
            else {
                int rand = (int) (g2.length * Math.random());
                c.move(g2[rand]);
                sequence +=g2[rand] + " ";
            }
        }
        Cube c2 = new Cube();
        c2.copy(c);
//        c2.move("R'");
//        c2.move("U'");
//        c2.move("F");
//        c2.move("R'");
//        c2.move("U'");
//        c2.move("F");
        
        Solver s = new Solver(true);
        s.solve(c2, 19, true);
        System.out.println(sequence);
    }
}
