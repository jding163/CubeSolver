//import java.util.ArrayList;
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
//public class DuplicateGenerator {
//    private DuplicateHandler dh;
//    private Notation n = new Notation();
//    private BufferedWriter writer; 
//    private ArrayList<HashSet<String>> currDupes = 
//            new ArrayList<HashSet<String>>(); 
//    private HashSet<String> idk = new HashSet<String>();
//    private Solver s;
//    private int count = 0;
//
//    public DuplicateGenerator () throws IOException {
//        s = new Solver();
//        dh = new DuplicateHandler();
//    }
//
//    public void genAllRotationsAndMirrors(String seq, HashSet<String> hs) {
//        hs.add(seq);
//        String a = n.rotateAlg(seq, "x");
//        String b = n.rotateAlg(seq, "y");
//        String c = n.mirror(seq, "UD");
//
//        String [] alph = {a,b,c};
//
//
//        String fuck = "U2 D2 F2 B2";
//        if (seq.equals(fuck) || a.equals(fuck) || b.equals(fuck) || 
//                c.equals(fuck)) {
//            int x = 0;
//        }
//
//        for (String str : alph) {
//            str = n.comm(str);
//            if (!hs.contains(str)) {
//                genAllRotationsAndMirrors(str, hs);
//            }
//            if (hs.contains(str))
//                count++;
//            // hs.add(str);
//        }
//    }
//    
//    public void genAllRotationsAndMirrorsForExtraction(String seq, 
//            HashSet<String> hs) {
//        hs.add(seq);
//        String a = n.rotateAlg(seq, "x");
//        String b = n.rotateAlg(seq, "y");
//        String c = n.mirror(seq, "UD");
//
//        String [] alph = {a,b,c};
//
//
//        String fuck = "R2 L2 F2 B2";
//        if (seq.equals(fuck) || a.equals(fuck) || b.equals(fuck) || 
//                c.equals(fuck)) {
//            int x = 0;
//        }
//
//        for (String str : alph) {
//            str = n.comm(str);
//            if (!hs.contains(str)) {
//                genAllRotationsAndMirrors(str, hs);
//            }
//            if (hs.contains(str))
//                count++;
//            // hs.add(str);
//        }
//    }
//
//    public ArrayList<String> extractDupes(String dupe, String original, int 
//            [] parity) {
//        ArrayList<String> dupes = new ArrayList<String>();
//        String str1,str2,str3,str4; 
//        if (original != ""){
//            str1 = n.cancel(dupe + " " + n.inverse(original));
//            str2 = n.cancel(n.inverse(str1));
//            str3 = n.cancel(n.inverse(dupe) + " " + original);
//            str4 = n.cancel(n.inverse(str3));
//        }
//        else {
//            str1 = n.cancel(dupe);
//            str2 = n.cancel(n.inverse(str1));
//            str3 = n.cancel(n.inverse(dupe));
//            str4 = n.cancel(n.inverse(str3));
//        }
//
//        String [] a = str1.split(" ");
//        String [] b = str2.split(" ");
//        int mid12 = (a.length + 1)/2 - 1;
//        StringBuilder a1 = new StringBuilder();
//        StringBuilder a2 = new StringBuilder();
//        for (int i = 0; i <= mid12; i++) {
//            a1.append(a[i]);
//            a2.append(b[i]);
//            if (i != mid12) {
//                a1.append(" ");
//                a2.append(" ");
//            }
//        }
//        if (a.length % 2 == 0) {
//            String toAdd = n.compareMoves(n.comm(a1.toString()), 
//                    n.comm(a2.toString()));
//            dupes.add(n.cancel(toAdd));
//        }
//        else {
//            String toAdd = n.cancel(a1.toString());
//            dupes.add(n.cancel(toAdd));
//            toAdd = n.cancel(a2.toString());
//            dupes.add(n.cancel(toAdd));
//        }
//
//        String [] c = str3.split(" ");
//        String [] d = str4.split(" ");
//        int mid34 = (c.length + 1)/2 - 1;
//        StringBuilder c1 = new StringBuilder();
//        StringBuilder c2 = new StringBuilder();
//        for (int i = 0; i <= mid34; i++) {
//            c1.append(c[i]);
//            c2.append(d[i]);
//            if (i != mid34) {
//                c1.append(" ");
//                c2.append(" ");
//            }
//        }
//        if (c.length % 2 == 0) {
//            String toAdd = n.compareMoves(n.comm(c1.toString()), 
//                    n.comm(c2.toString()));
//            dupes.add(n.cancel(toAdd));
//        }
//        else {
//            String toAdd = n.cancel(n.comm(c1.toString()));
//            dupes.add(n.cancel(toAdd));
//            toAdd = n.cancel(n.comm(c2.toString()));
//            dupes.add(n.cancel(toAdd));;
//        }
//        
//        parity[0] = a.length % 2;
//        parity[1] = c.length % 2;
//        return dupes;
//    }
//    
//    public HashSet<String> genAll(String move, String orig) {
////        int [] parity = new int[2];
////
////        ArrayList<String> lol = extractDupes(move, orig, parity);
////        HashSet<String> hs = new HashSet<String>();
////        int ind = 0;
////        if (!idk.contains(lol.get(0)))
////            hs.add(lol.get(0));
////        if (parity[0] == 0) {
////            ind = 1;
////        }
////        else {
////            if (!idk.contains(lol.get(0)))
////                genAllRotationsAndMirrors(lol.get(0), hs);
////            if (!idk.contains(lol.get(1))) {
////                hs.add(lol.get(1));
////                genAllRotationsAndMirrors(lol.get(1), hs);
////            }
////            ind = 2;
////        }
////        
////            
////        if (parity[1] == 1) {
////            if (!idk.contains(lol.get(ind))) {
////                hs.add(lol.get(ind));
////                genAllRotationsAndMirrors(lol.get(ind), hs);
////            }
////            if (!idk.contains(lol.get(ind+1))) {
////                hs.add(lol.get(ind+1));
////                genAllRotationsAndMirrors(lol.get(ind+1), hs);
////            }
////        }
//        HashSet<String> hs = new HashSet<String>();
//       
//        return hs;
//            
//    }
//    
//    // assuming dupe already has the inverse concatenated
//    public ArrayList<String> extractDupes(String dupe) {
//        int [] parity = new int[2];
//        ArrayList<String> aList = extractDupes(dupe, "", parity);
//        return aList;
//    }
//
//
//    // no method in place R L R comm type stuff
//    public static void main(String [] args) throws IOException {
//        DuplicateGenerator dg = new DuplicateGenerator();
//
////                String [] it1 = {"R U", "R U2", "R U'", "R2 U", "R2 U2", "R2 U'",
////                        "R L", "R L2", "R L'", "R2 L2"
////                };
////        
////                
////                HashSet<String> hs = new HashSet<String>();
////                for (String seq : it1) {
////                    dg.genAllRotationsAndMirrors(seq, hs);
////                }
////                dg.idk.addAll(hs);
////                
////                System.out.println(hs.size());
////                System.out.println(dg.idk.size());
////                
////                dg.count=0;
////                hs = new HashSet<String>();
////                dg.idk = new HashSet<String>();
////                dg.genAllRotationsAndMirrors("R U F' B D L", hs);
////                System.out.println(hs.size());
////                System.out.println(dg.count);
//        try {
//            String path = "/Users/jeremyding/Desktop/eclipse-workspace (old)/CubeSolver";
//            File myObj = new File(path+"/dupesSet3.txt");
//            Scanner myReader = new Scanner(myObj);
//            
//            HashSet<String> toAdd = new HashSet<String>();
//            while (myReader.hasNextLine()) {
//                String data = myReader.nextLine();
//                toAdd.add(data);
//            }
//            myReader.close();
//            
//            myObj = new File(path+"/dupesSet1.txt");
//            myReader = new Scanner(myObj);
//
//
//            while (myReader.hasNextLine()) {
//                String data = myReader.nextLine();
//                toAdd.add(data);
//            }
//            
//            myReader.close();
//            
//            myObj = new File(path+"/dupesSet2.txt");
//            myReader = new Scanner(myObj);
//
//
//            while (myReader.hasNextLine()) {
//                String data = myReader.nextLine();
//                toAdd.add(data);
//            }
//            
//            myReader.close();
//            
//            myObj = new File(path+"/dupe_test1.txt");
//            myReader = new Scanner(myObj);
//
//
//            while (myReader.hasNextLine()) {
//                String data = myReader.nextLine();
//                toAdd.add(data);
//            }
//            
//            myReader.close();
//
//            
//            BufferedWriter writer = new 
//                    BufferedWriter(new FileWriter(path + "/dupesAll.txt", false));
//            for (String move : toAdd) {
//                writer.write(move + "\n");
//            }
//            writer.close();
////            HashSet<String> h = new HashSet<String>();
////            for (String move : toAdd) {
////                dg.genAllRotationsAndMirrors(dg.n.cancel(move), h);
////            }
////            
////            HashSet<String> hs = new HashSet<String>();
////            for (String move : h) {
////                ArrayList<String> blah = dg.extractDupes(move);
////                for (String extr : blah) {
////                    hs.add(extr);
////                }
////            }
////
////            
////
////            System.out.println(hs.size());
////            
////
////            for (String move : hs) {
////                move = dg.n.comm(move);
////                String temp = dg.n.cancel(move);
////                if (temp.equals(move)) {
////                    writer.append(move + "\n");
////                }
////            }
////            writer.close();
////            myReader.close();
//        } catch (IOException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }
//    }
//}
