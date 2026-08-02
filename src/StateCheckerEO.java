//import java.util.Collections;
//import java.util.HashSet;
//
//public class StateCheckerEO {
//    public HashSet<String> oneMoveLeftEO(Cube c) {
//        HashSet<String> hs = new HashSet<String>();
//        String [] a;
//        Cube temp = new Cube();
//        temp.copy(c);
//        for (int i = 0; i < 3; i++) {
//            int curr = c.checkEO(temp,i);
//            int currY = c.checkEO(temp, i+3);
//            if (curr % 4 != 0 || curr > 4 || currY % 4 != 0 || currY > 4)
//                continue;
//            if (curr == 0 && currY == 4) {
//                switch (i) {
//                    case 0:
//                    case 1:
//                        a = new String []{"R", "L"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 2:
//                        a = new String []{"U", "D"};
//                        Collections.addAll(hs, a);
//                        break;
//                }
//            }
//            if (curr == 4 && currY == 0) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"F", "B"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 1:
//                        a = new String []{"U", "D"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 2:
//                        a = new String []{"F", "B"};
//                        Collections.addAll(hs, a);
//                        break;
//                }
//            }
//        }
//        return hs;
//    }
//    
//    public HashSet<String> twoMoveLeftEO(Cube c) {
//        HashSet<String> hs = new HashSet<String>();
//        String [] a;
//        Cube temp = new Cube();
//        temp.copy(c);
//        for (int i = 0; i < 3; i++) {
//            int curr = c.checkEO(temp,i);
//            int currY = c.checkEO(temp, i+3);
//            if (curr % 4 != 0 || curr > 8 || currY % 4 != 0 || currY > 8)
//                continue;
//            if (curr == 0 && currY == 4) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"U", "U'", "U2", "D", "D'", "D2",
//                                "F2", "B2"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 1:
//                        a = new String []{"F", "F'", "F2", "B", "B'", "B2",
//                                "U2", "D2"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 2:
//                        a = new String []{"R", "R'", "R2", "L", "L'", "L2",
//                                "F2", "B2"};
//                        Collections.addAll(hs, a);
//                        break;
//                }
//            }
//            else if (curr == 4 && currY == 0) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"U", "U'", "U2", "D", "D'", "D2",
//                                "R2", "L2"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 1:
//                        a = new String []{"F", "F'", "F2", "B", "B'", "B2",
//                                "R2", "L2"};
//                        Collections.addAll(hs, a);
//                        break;
//                    case 2:
//                        a = new String []{"R", "R'", "R2", "L", "L'", "L2",
//                                "U2", "D2"};
//                        Collections.addAll(hs, a);
//                        break;
//                }
//            }
//            else if (curr == 4 && currY == 4) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"R", "R'", "L", "L'", "F", "F'",
//                                "B", "B'"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 1:
//                        a = new String []{"R", "R'", "L", "L'", "U", "U'",
//                                "D", "D'"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 2:
//                        a = new String []{"U", "U'", "D", "D'", "F", "F'",
//                                "B", "B'"};
//                            Collections.addAll(hs, a);
//                            break;
//                }
//            }
//            else if (curr == 0 && currY == 8) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"R"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 1:
//                        a = new String []{"R"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 2:
//                        a = new String []{"U"};
//                            Collections.addAll(hs, a);
//                            break;
//                }
//            }
//            else if (curr == 8 && currY == 0) {
//                switch (i) {
//                    case 0:
//                        a = new String []{"F"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 1:
//                        a = new String []{"U"};
//                            Collections.addAll(hs, a);
//                            break;
//                    case 2:
//                        a = new String []{"F"};
//                            Collections.addAll(hs, a);
//                            break;
//                }
//            }
//        }
//        return hs;
//    }
//}
