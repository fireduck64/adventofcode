import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

import com.microsoft.z3.*;

public class Prob
{
  Random rnd=new Random();

  TreeMap<String, List<List<String> > > inst=new TreeMap<>();
  List<List<String> > all_inst=new LinkedList<>();
  TreeSet<String> term=new TreeSet<>();


  public Point resolve(String sym, TreeSet<String> queue)
  {
    if (!inst.containsKey(sym)) E.er("Missing " + sym);
    if (queue.contains(sym)) E.er("NESTING on "+sym);
    queue.add(sym);

    for(List<String> lst : inst.get(sym))
    {
      try
      {

        if (lst.get(2).equals("at"))
        {
          String coord = lst.get(3);
          List<Long> nlst = Tok.enl(coord, ",");

          return new Point(nlst.get(0), nlst.get(1));
        }
        if (lst.get(2).equals("between"))
        {
          String a = lst.get(3);
          String b = lst.get(5);

          Point p_a = resolve(a, new TreeSet<String>(queue));
          Point p_b = resolve(b, new TreeSet<String>(queue));

          return new Point( (p_a.x + p_b.x) / 2, (p_a.y + p_b.y) / 2);

        }
        if (lst.get(3).equals("from"))
        {
          String a = lst.get(4);
          Point p_a = resolve(a, new TreeSet<String>(queue));

          String coord = lst.get(2);
          //coord = coord.replaceAll("+","");
          List<Long> nlst = Tok.enl(coord, ",");
          Point add = new Point(nlst.get(0), nlst.get(1));

          return p_a.add(add);

        }
        if (lst.get(1).equals("step"))
        {
          //System.exit(1);
          String end = lst.get(2);
          String mid = lst.get(3);
          
          Point p_end = resolve(end, new TreeSet<String>(queue));
          Point p_mid = resolve(mid, new TreeSet<String>(queue));

          Point step_dist = p_end.sub(p_mid);

          return p_mid.sub(step_dist);

        }
        System.out.println("Thing: " + lst);

        E.er("Bad string: " + lst.toString());
        return null;
      }
      catch(Throwable t)
      {
        System.out.println(t);

      }
    }

    E.er("Cant resolve " + sym);
    return null;
  }

  public String Part1(Scanner scan)
    throws Exception
  {
    inst.clear();
    all_inst.clear();
    term.clear();
    diag1_memo.clear();
    diag2_memo.clear();

    for(String line : In.lines(scan))
    {
      String obj = Tok.en(line, " ").get(0);
      List<String> lst = Tok.en(line, " ");
      all_inst.add(lst);

      if (inst.get(obj) == null)
      {
        inst.put(obj, new LinkedList<List<String> > ());
      }
      inst.get(obj).add(lst);

    }
    TreeSet<String> sym_grp =new TreeSet<>();
    Point sol = resolve("SHOVEL", new TreeSet<String>());

		return "" + sol.x + "," + sol.y;
  }

  public void saveBtw(List<String> lst)
  {
    // BHJJRJ is between SJQ and MHQMDT

    String a = lst.get(0);
    String b = lst.get(3);
    String c = lst.get(5);

    if (inst.get(b) == null)
    {
      inst.put(b, new LinkedList<List<String> > ());
    }
    if (inst.get(c) == null)
    {
      inst.put(c, new LinkedList<List<String> > ());
    }
  
    if (b != null)
    {
      ArrayList<String> new_lst = new ArrayList<>();
      new_lst.add(b);
      new_lst.add("step");
      new_lst.add(c);
      new_lst.add(a);
      inst.get(b).add(new_lst);
    }
    {
      ArrayList<String> new_lst = new ArrayList<>();
      new_lst.add(c);
      new_lst.add("step");
      new_lst.add(b);
      new_lst.add(a);
      inst.get(c).add(new_lst);
    }
   
   

  }

  public void saveRev(List<String> lst)
  {
    //CSC is -152,+99 from NRGS
    ArrayList<String> new_lst = new ArrayList<>(lst);

    new_lst.set(0, lst.get(4));
    new_lst.set(4, lst.get(0));

    String coord = lst.get(2);
    coord = coord.replace('+','*');
    coord = coord.replace('-','+');
    coord = coord.replace('*','-');

    new_lst.set(2, coord);

    String obj = new_lst.get(0);

    if (inst.get(obj) == null)
    {
      inst.put(obj, new LinkedList<List<String> > ());
    }
    inst.get(obj).add(new_lst);

  }

  public String Part2(Scanner scan)
    throws Exception
  {
    inst.clear();
    all_inst.clear();
    term.clear();
    diag1_memo.clear();
    diag2_memo.clear();
    for(String line : In.lines(scan))
    {
      String obj = Tok.en(line, " ").get(0);
      List<String> lst = Tok.en(line, " ");

      all_inst.add(lst);

      //if (lst.get(3).equals("from")) saveRev(lst);
      //if (lst.get(2).equals("between")) saveBtw(lst);
      if (lst.get(2).equals("at")) term.add(obj);

      if (inst.get(obj) == null)
      {
        inst.put(obj, new LinkedList<List<String> > ());
      }
      inst.get(obj).add(lst);
    }

    /*try
    {
    Point sol = resolve("X", new TreeSet<String>());

    System.out.println("Sol: " + sol);
    }
    catch(Throwable t)
    {
      System.out.println(t);
    }*/


    return solveZ3();

    

   /*Map2D<Character> map = new Map2D<Character>('.');

    for(String a: inst.keySet())
    {
      try
      {
        Point p = resolve(a, new TreeSet<String>());
        map.set(p, '*');
      }
      catch(Throwable t)
      {
        System.out.println(t);
      }
    }
    //map.print();
    
    System.out.println(map.getCounts());
    int best_cnt =0;
    Point best = new Point(0,0);

    //for(long x = map.low_x; x<=map.high_x; x++)
    for(long x = map.low_x; x<=map.high_x; x++)
    {
      //System.out.println("X: " + x);
      for(long y = map.low_y; y<=map.high_y; y++)
      //for(Point p : map.getAllPoints())
      {
        //long x = p.x;
        //long y = p.y;
        int cnt = countX(new Point(x,y), map);
        if (cnt >= best_cnt)
        {
          best = new Point(x,y);
          best_cnt = cnt;
          System.out.println("New best: " + best + " " + cnt);
          System.out.println("  d1:" + getDiag1(new Point(x,y), map));
          System.out.println("  d2:" + getDiag2(new Point(x,y), map));

        }

      }
    }
    

		return "" + best.x +"," + best.y;
    */
  }

  TreeMap<String, RealExpr> sym_map=new TreeMap<>();
  Context ctx;
  public RealExpr getSym(String sym, String axis)
  {
    String key = sym +"_" + axis;
    if (sym_map.containsKey(key)) return sym_map.get(key);
    RealExpr re = ctx.mkRealConst(key);
    sym_map.put(key, re);
    return re;
  }

  public void getSymbolGroup(String sym, TreeSet<String> found)
  {
    if (found.contains(sym)) return;

    found.add(sym);
    if (term.contains(sym)) return;
    for(List<String> lst : all_inst)
    {
      if (lst.get(2).equals("at"))
      {

      }
      else if (lst.get(2).equals("between"))
      {
        String a = lst.get(0);
        String b = lst.get(3);
        String c = lst.get(5);
        if (sym.equals(a) || sym.equals(b) || sym.equals(c))
        {
          //System.out.println("  From " + sym + " to " + lst);
          getSymbolGroup(a, found);
          getSymbolGroup(b, found);
          getSymbolGroup(c, found);
        }

      }
      else if (lst.get(3).equals("from"))
      {
        String a = lst.get(0);
        String b = lst.get(4);
        if (sym.equals(a) || sym.equals(b))
        {
          //System.out.println("  From " + sym + " to " + lst);
          getSymbolGroup(a, found);
          getSymbolGroup(b, found);
        }
      }
    }

  }

  public String solveZ3()
  {
    sym_map.clear();
    ctx = new Context();

    Solver s = ctx.mkSolver();
    //Optimize s = ctx.mkOptimize();

    TreeSet<String> sym_grp =new TreeSet<>();
    getSymbolGroup("X", sym_grp);
    //System.out.println(sym_grp);
    //System.out.println(sym_grp.size());

    System.out.println("Term: " + term.size());
    int rules =0;

      for(List<String> lst : all_inst)
      {
        String sym = lst.get(0);
        if (lst.get(2).equals("at"))
        {
          String coord = lst.get(3);
          List<Long> nlst = Tok.enl(coord, ",");
          long x=nlst.get(0);
          long y=nlst.get(1);

          //if (sym_grp.contains(sym))
          {
            //s.AssertSoft(ctx.mkEq( getSym(sym, "x"), ctx.mkReal(x)), 10, "meow");
            //s.AssertSoft(ctx.mkEq( getSym(sym, "y"), ctx.mkReal(y)), 10, "meow");
            s.add(ctx.mkEq( getSym(sym, "x"), ctx.mkReal(x)));
            s.add(ctx.mkEq( getSym(sym, "y"), ctx.mkReal(y)));
            rules++;
            //System.out.println(lst + " " + x +"/" + y);
          }

        }
        else if (lst.get(2).equals("between"))
        {
          String a = lst.get(3);
          String b = lst.get(5);

          //if (sym_grp.contains(sym))
          //if (sym_grp.contains(a))
          //if (sym_grp.contains(b))
          {

            // sym_x * 2 = a_x + b_x
            //s.AssertSoft(ctx.mkEq( ctx.mkMul(getSym(sym, "x"), ctx.mkReal(2)), ctx.mkAdd(getSym(a,"x"),getSym(b,"x"))), 10, "meow");
            // sym_y * 2 = a_y + b_y
            //s.AssertSoft(ctx.mkEq( ctx.mkMul(getSym(sym, "y"), ctx.mkReal(2)), ctx.mkAdd(getSym(a,"y"),getSym(b,"y"))), 10, "meow");
            // sym_x * 2 = a_x + b_x
            s.add(ctx.mkEq( ctx.mkMul(getSym(sym, "x"), ctx.mkReal(2)), ctx.mkAdd(getSym(a,"x"),getSym(b,"x"))));
            // sym_y * 2 = a_y + b_y
            s.add(ctx.mkEq( ctx.mkMul(getSym(sym, "y"), ctx.mkReal(2)), ctx.mkAdd(getSym(a,"y"),getSym(b,"y"))));

            rules++;
            //System.out.println(lst + " " + a + " " + b);
          }

          //return new Point( (p_a.x + p_b.x) / 2, (p_a.y + p_b.y) / 2);

        }
        else if (lst.get(3).equals("from"))
        {
          String a = lst.get(4);
          //Point p_a = resolve(a, new TreeSet<String>(queue));

          String coord = lst.get(2);
          List<Long> nlst = Tok.enl(coord, ",");
          long x = nlst.get(0);
          long y = nlst.get(1);

          //if (sym_grp.contains(sym))
          //if (sym_grp.contains(a))
          {
            // sym_x = a_x + x
            //s.AssertSoft(ctx.mkEq( getSym(sym, "x"), ctx.mkAdd(getSym(a,"x"), ctx.mkReal(x) )), 10, "meow");
            //s.AssertSoft(ctx.mkEq( getSym(sym, "y"), ctx.mkAdd(getSym(a,"y"), ctx.mkReal(y) )), 10, "meow");
            s.add(ctx.mkEq( getSym(sym, "x"), ctx.mkAdd(getSym(a,"x"), ctx.mkReal(x) )));
            s.add(ctx.mkEq( getSym(sym, "y"), ctx.mkAdd(getSym(a,"y"), ctx.mkReal(y) )));
            //Point add = new Point(nlst.get(0), nlst.get(1));

            //return p_a.add(add);
            rules++;
            //System.out.println(lst + " " + x + "/" + y + " " + a);
          }

        }
        else
        {
          E.er("" + lst);
        }
    


      }

    System.out.println("Rule lines added: " + rules);

    if (s.check() != Status.SATISFIABLE)
    {
      E.er("unsolve");
    }

    Model model = s.getModel();
    String ans = "" + model.evaluate(getSym("X","x"), false) + "," + model.evaluate(getSym("X","y"), false);

    return ans;

  }

  public int countX(Point center, Map2D<Character> map)
  {

    return getDiag1(center, map).size() + getDiag2(center,map).size();

    /*long max = Math.max(map.high_x - map.low_x, map.high_y - map.low_y);

    max = Math.max(max, 100);

    int cnt = 0;
    for(long i = 0; i<max; i++)
    {
      if (map.get( center.add(new Point(i,i))) == '*') cnt++;
      if (map.get( center.add(new Point(-i,i))) == '*') cnt++;
      if (map.get( center.add(new Point(i,-i))) == '*') cnt++;
      if (map.get( center.add(new Point(-i,-i))) == '*') cnt++;

    }
    return cnt;*/

  }

  TreeMap<Point, TreeSet<Point> > diag1_memo = new TreeMap<>();
  public TreeSet<Point> getDiag1(Point center, Map2D<Character> map)
  {
    long sub = Math.min(center.x, center.y);

    Point base = new Point( center.x - sub, center.y - sub);

    if (diag1_memo.containsKey(base)) return diag1_memo.get(base);

    TreeSet<Point> set = new TreeSet<>();

    long dist = 0;
    Point cur = base;
    while(true)
    {
      if (cur.x > map.high_x) break;
      if (cur.y > map.high_y) break;

      if (map.get(cur) == '*')
      {
        set.add(cur);
      }

      cur = cur.add(new Point(1,1));

    }
    diag1_memo.put(base, set);

    return set;

  }

  TreeMap<Point, TreeSet<Point> > diag2_memo = new TreeMap<>();
  public TreeSet<Point> getDiag2(Point center, Map2D<Character> map)
  {
    long sub = center.x;

    Point base = new Point( 0, center.y + sub);

    if (diag2_memo.containsKey(base)) return diag2_memo.get(base);

    TreeSet<Point> set = new TreeSet<>();

    long dist = 0;
    Point cur = base;
    while(true)
    {
      if (cur.y < 0) break;

      if (map.get(cur) == '*') set.add(cur);

      cur = cur.add(new Point(1,-1));

    }
    diag2_memo.put(base, set);

    return set;

  }


  public static void main(String args[]) throws Exception
  {
    for(String fn : args)
    {
		  new Prob(fn);
    }
    if (args.length == 0)
    {
      new Prob("sample");
      new Prob("input");
    }
  }

	public Prob(String input)
    throws Exception
	{
    if (new File(input).exists())
    {
      System.out.println("Part 1: " + input);
      System.out.println(Part1(new Scanner(new FileInputStream(input))));
    }
    if (new File(input).exists())
    {
      System.out.println("Part 2: " + input);
      System.out.println(Part2(new Scanner(new FileInputStream(input))));
    }    
  }

}
