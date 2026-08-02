import java.util.HashMap;
import java.util.Map;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;

public class Transition {
    String [] UDEdgeList = new String[] {"01", "03", "05", "07", "11", "13",
            "15", "17", "21", "23", "25", "27","31","33","35", "37",
            "41","43","45","47", "51", "53", "55", "57"};

    public Transition() {

    }

    // "01", "03", "05", "07": 23,22,21,20
    // "11", "13", "15", "17": 19,18,17,16
    // "21", "23", "25", "27": 15,14,13,12
    // "31", "33", "35", "37": 11,10, 9, 8
    // "41", "43", "45", "47": 7 ,6  ,5 ,4
    // "51", "53", "55", "57": 3 ,2  ,1 ,0
    // the color at start[i] goes to the location at end[i]
    // scheme: 1:UD;2:FB;3:RL
    // prune will call this off of 'x' and 'z', so we match those rotations
    public int UDEdgeTransition(int config, char gen, int scheme) {
        int [] start;
        int [] end;
        switch(scheme) {
            case 0:
                switch (gen) {
                    case 'U':
                        start = new int[] {23,22,21,20,15,11,7,3};
                        end = new int[]   {22,21,20,23,3,15,11,7};
                        break;
                    case 'D':
                        start = new int[]{19,18,17,16,13,9,5,1};
                        end = new int[] {18,17,16,19,9,5,1,13};
                        break;
                    case 'R':
                        start = new int[] {3,2,1,0,22,12,18,6};
                        end = new int[] {2,1,0,3,12,18,6,22};
                        break;
                    case 'L':
                        start = new int[] {11,10,9,8,20,4,16,14};
                        end = new int[] {10,9,8,11,4,16,14,20};
                        break;
                    case 'F':
                        start = new int[] {7,6,5,4,21,0,19,10};
                        end = new int[] {6,5,4,7,0,19,10,21};
                        break;
                    case 'B':
                        start = new int[] {15,14,13,12,23,2,17,8};
                        end = new int[] {14,13,12,15,8,23,2,17};
                        break;
                    default:
                        return -1;
                }
                break;
            case 1:
                switch (gen) {
                    case 'F':
                        start = new int[] {23,22,21,20,15,11,7,3};
                        end = new int[]   {22,21,20,23,3,15,11,7};
                        break;
                    case 'B':
                        start = new int[]{19,18,17,16,13,9,5,1};
                        end = new int[] {18,17,16,19,9,5,1,13};
                        break;
                    case 'R':
                        start = new int[] {3,2,1,0,22,12,18,6};
                        end = new int[] {2,1,0,3,12,18,6,22};
                        break;
                    case 'L':
                        start = new int[] {11,10,9,8,20,4,16,14};
                        end = new int[] {10,9,8,11,4,16,14,20};
                        break;
                    case 'D':
                        start = new int[] {7,6,5,4,21,0,19,10};
                        end = new int[] {6,5,4,7,0,19,10,21};
                        break;
                    case 'U':
                        start = new int[] {15,14,13,12,23,2,17,8};
                        end = new int[] {14,13,12,15,8,23,2,17};
                        break;
                    default:
                        return -1;
                }
                break;
            case 2:
                switch (gen) {
                    case 'L':
                        start = new int[] {23,22,21,20,15,11,7,3};
                        end = new int[]   {22,21,20,23,3,15,11,7};
                        break;
                    case 'R':
                        start = new int[]{19,18,17,16,13,9,5,1};
                        end = new int[] {18,17,16,19,9,5,1,13};
                        break;
                    case 'U':
                        start = new int[] {3,2,1,0,22,12,18,6};
                        end = new int[] {2,1,0,3,12,18,6,22};
                        break;
                    case 'D':
                        start = new int[] {11,10,9,8,20,4,16,14};
                        end = new int[] {10,9,8,11,4,16,14,20};
                        break;
                    case 'F':
                        start = new int[] {7,6,5,4,21,0,19,10};
                        end = new int[] {6,5,4,7,0,19,10,21};
                        break;
                    case 'B':
                        start = new int[] {15,14,13,12,23,2,17,8};
                        end = new int[] {14,13,12,15,8,23,2,17};
                        break;
                    default:
                        return -1;
                }
                break;
            default:
                return -1;
        }

        int newConfig = config;
        for (int i = 0; i < start.length; i++) {

            int startBit = (config & (1 << start[i])) >> start[i];
            int mask = ~(1 << end[i]);
            newConfig &= mask;
            newConfig |= (startBit << end[i]);
        }
        return newConfig;
    }
    
    public int UDEdgeTransition(int config, String move, int scheme) {
        char gen = move.charAt(0);
        config = UDEdgeTransition(config, gen, scheme);
        if (move.length() == 2) {
            config = UDEdgeTransition(config, gen, scheme);
            if (move.charAt(1) == '\'') {
                config = UDEdgeTransition(config, gen, scheme);
            }
        }
        return config;
    }
    
    public int UDEdgeTransition(int config, String [] seq, int scheme) {
        for (int i = 0; i < seq.length; i++) {
            if (seq[i] == null)
                break;
            config = UDEdgeTransition(config, seq[i], scheme);
        }
        return config;
    }
    
    public int UDEdgeTransitionSequence(int config, String seq, int scheme) {
        Iterable<String> split = Splitter.on(' ').split(seq);
        String[] info = Iterables.toArray(split, String.class);
        return UDEdgeTransition(config, info, scheme);
    }
    


    public static void main(String[] args) {



    }
}
