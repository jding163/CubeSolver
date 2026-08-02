//import java.io.*;
//import java.util.*;
//
public class ScrambleTester {}
//{
//    
//    
//    public static void main (String [] args)
//    {
//        Cube c = new Cube();
//        File f = new File("testscramble");
//        Scanner sc;
//        try
//        {
//            while (true)
//            {
//                sc = new Scanner(f);
//                String input = c.readSequence();
//                String line;
//                while (sc.hasNextLine())
//                {
//                    line = sc.nextLine();
//                    if (!line.equals(input))
//                    {
//                        for (int i = 0; i < 12; i++)
//                        {
//                            if (!sc.hasNextLine())
//                                break;
//                            sc.nextLine();
//                        }
//                    }
//                    else
//                        break;
//                }
//                if (!sc.hasNextLine())
//                {
//                    System.out.println("Scramble not found. Try again? (y)");
//                    sc.close();
//                    sc = new Scanner(System.in);
//                    if (sc.nextLine().equals("y"))
//                        continue;
//                    else
//                    {
//                        sc.close();
//                        return;
//                    }
//                }
//                else
//                {
//                    PrintStream console = System.out;
//
//                    PrintStream o1 = new PrintStream(new File("testsol.txt"));
//                    System.setOut(o1);
//                    line = sc.nextLine();
//                    for (int i = 0; i < 8; i++)
//                    {
//                        line = sc.nextLine();
//                        System.out.println(line);
//                    }
//                    
//                    PrintStream o2 = new PrintStream(new File("testout.txt"));
//                    System.setOut(o2);
//                    //c.printFaces();
//                    c.printCenters();
//                    System.setOut(console);
//                    
//                    BufferedReader r1 = new BufferedReader(
//                            new FileReader("testsol.txt"));
//                    BufferedReader r2 = new BufferedReader(
//                            new FileReader("testout.txt"));
//                    ArrayList<String> l1 = new ArrayList<String>();
//                    ArrayList<String> l2 = new ArrayList<String>();
//                    
//                    String r1line;
//                    String r2line;
//                    for (int i = 0; i < 8; i++)
//                    {
//                        r1line = r1.readLine().trim();
//                        r2line = r2.readLine().trim();
//                        if (!r1line.equals(r2line))
//                        {
//                            l1.add(r1line);
//                            l2.add(r2line);
//                        }
//                    }
//                    if (l1.size() == 0)
//                        System.out.println("Test passed!");
//                    else
//                    {
//                        System.out.println("Test failed: \n");
//                        System.out.println("sol: ");
//                        for (int i = 0; i < l1.size(); i++)
//                            System.out.println(l1.get(i));
//                        System.out.println("\nout: ");
//                        for (int i = 0; i < l2.size(); i++)
//                            System.out.println(l2.get(i));
//                    }
//                    r1.close();
//                    r2.close();
//                    return;
//                }
//            }
//        } catch (FileNotFoundException e)
//        {
//            e.printStackTrace();
//        } catch (IOException e)
//        {
//            e.printStackTrace();
//        }
//        
//        
//        
//    }
//}
