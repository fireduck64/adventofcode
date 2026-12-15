import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  TreeMap<Character, Map2D<Character> > rec_map=new TreeMap<>();
  TreeMap<Character, Map2D<Character> > mun_map = new TreeMap<>();
  int grid_sz;
  long fin_target;

  public String Part1(Scanner scan)
    throws Exception
  {
    rec_map.clear();
    mun_map.clear();
    memo_cache.clear();
    grid_sz=-1;
    while(scan.hasNextLine())
    {
      String label = scan.nextLine();
      String room = Tok.en(label, " ").get(1);
      char room_id = room.charAt(1);
      scan.nextLine();
      Map2D<Character> rec = new Map2D<Character>(' ');
      Map2D<Character> mun = new Map2D<Character>(' ');

      MapLoad.loadMap(rec, scan);
      MapLoad.loadMap(mun, scan);

      grid_sz = (int)rec.high_x + 1;

      if (scan.hasNextLine())
        scan.nextLine();

      rec_map.put(room_id, rec);
      mun_map.put(room_id, mun);

      for(Point dir : Nav.allDirs())
      {
        Map<Point, Long> cm = getCostMundane(room_id, dir);

        // Heading East, going West is cost zero
        if (cm.get(Nav.rev(dir)) != 1L) E.er();

      }

    }

    System.out.println("West: " + getFromDir(Nav.W));
    System.out.println("East: " + getFromDir(Nav.E));
    System.out.println("North: " + getFromDir(Nav.N));
    System.out.println("South: " + getFromDir(Nav.S));

    for(int depth=0; depth<=9; depth++)
    {
      System.out.println("Depth: " + depth);

      long my = grid_sz;
      for(int i=0; i<depth; i++) my *= grid_sz;
      //for(long y=grid_sz/2; y<my; y+=grid_sz)
      long y = my / 2;
      {
        Map<Point, Long> cm = getCostRec('T', depth, Nav.E);

        long cost = cm.get(Nav.E);
        cost--;
        System.out.println("Solution depth: " + depth + " " + cost + " " + cm);
      }
    }

		return "";
  }

  HashMap<String, Map<Point, Long> > memo_cache=new HashMap<>();

  public Map<Point, Long> getCostRec(char id, int rec_rem, Point start_dir)
    throws Exception
  {

    if(rec_rem == 0)
    {
      return getCostMundane(id, start_dir);
    }

    String key = "r/rm_" + id + "/" + rec_rem + "/" + start_dir;
    synchronized(memo_cache)
    {
      if (memo_cache.containsKey(key)) return memo_cache.get(key);
    }
    //System.out.println(key);

    Map2D<Character> rec = rec_map.get(id);
    
    Map2D<Long> cost_map = new Map2D<Long>(10000000000000000L);

    Point start_point = getFromDir(Nav.rev(start_dir));
    
    
    //System.out.println("Search: " + key);
    Search.search(new RecFlood(0,start_point, start_dir, id, cost_map, rec_rem));

    TreeMap<Point, Long> out = new TreeMap<>();

    for(Point p : cost_map.getAllPoints())
    {
      if (rec.get(p) == ' ')
      if (getDir(p) != null)
      {
        out.put(getDir(p), cost_map.get(p));
      }
      else
      {
        System.out.println("Other exit: " + key + " - " + p);

      }
    }

    synchronized(memo_cache)
    {
      memo_cache.put(key, out);
    }

    //System.out.println("  " + key + " -- " + out.size());

    return out;

  }

  public class RecFlood extends Flood
  {
    long cost;
    Point curr;
    Point dir;
    char map_id;
    Map2D<Long> cost_map;
    int rec_rem;

    //We are entering point curr heading dir
    public RecFlood(long cost, Point curr, Point dir, char map_id, Map2D<Long> cost_map, int rec_rem)
    {
      this.cost = cost;
      this.curr = curr;
      this.dir = dir;
      this.map_id = map_id;
      this.cost_map = cost_map;
      this.rec_rem = rec_rem;
    }

    @Override
    public double getCost()
    {
      return cost;
    }
    public String toString(){return "" +rec_rem +"/" + curr +"/" + dir;}

    @Override
    public boolean isTerm()
    {
      return false;
    }
    @Override
    public double getEstimate()
    {
      return 0.0;
    }

    public List<State> next()
    {

      cost_map.set( curr, Math.min(cost_map.get(curr), cost));

      List<State> lst = new LinkedList<State>();

      char z= rec_map.get(map_id).get(curr);
      if (z != ' ')
      {
        try
        {
          Map<Point, Long> out = getCostRec(z, rec_rem-1, dir);

          for(Point out_dir : out.keySet())
          {
            Point n = curr.add(out_dir);
            long n_cost = out.get(out_dir) + cost;
            lst.add(new RecFlood(n_cost, n, out_dir, map_id, cost_map, rec_rem));
          }
        }
        catch(Exception e)
        {
          E.er(e.toString());

        }
      }

      return lst;
    }

  }


  public Point getDir(Point p)
  {
    if ((p.x <= 0) &&         (p.y == grid_sz/2)) return Nav.W;
    if ((p.x >= grid_sz-1) && (p.y == grid_sz/2)) return Nav.E;
    if ((p.x == grid_sz/2) && (p.y <= 0)) return Nav.N;
    if ((p.x == grid_sz/2) && (p.y >= grid_sz-1)) return Nav.S;
    return null;
  }

  public Point getFromDir(Point dir)
  {
    Point st = new Point(grid_sz/2, grid_sz/2).add(dir.mult(grid_sz/2));
    if (!dir.equals(getDir(st))) E.er("dir: " + dir + " " + st + " " + getDir(st));
    return st;
  }


  public Map<Point, Long> getCostMundane(char id, Point start_from)
  {

    Point start_point = getFromDir(Nav.rev(start_from));

    String key = "m/" + id + "/" + start_point;
    if (memo_cache.containsKey(key)) return memo_cache.get(key);

    Map2D<Long> cost_map = new Map2D<Long>(1000000000000L);
    Map2D<Character> map = mun_map.get(id);

    //System.out.println("Search: " + key);
    Search.search(new MundaneFlood(0, start_point, id, cost_map));

    TreeMap<Point, Long> out = new TreeMap<>();

    for(Point p : cost_map.getAllPoints())
    {
      if (map.get(p) == ' ')
      if (getDir(p) != null)
      {
        out.put(getDir(p), cost_map.get(p));
      }

    }

    memo_cache.put(key, out);
    //System.out.println("  Mud: " + key + " -- " + out);

    return out;

  }

  public class MundaneFlood extends Flood
  {
    long cost;
    Point cur;
    char room_id;
    Map2D<Long> cost_map;

    public MundaneFlood(long cost, Point cur, char room_id, Map2D<Long> cost_map )
    {
      this.cost = cost;
      this.cur = cur;
      this.room_id = room_id;
      this.cost_map = cost_map;
    }

    @Override
    public double getCost()
    {
      return cost;
    }

    public String toString() {return "" + cur; }

    public List<State> next()
    {
      cost_map.set(cur, cost);
      List<State> lst = new LinkedList<>();

      //only expand '.'
      if (mun_map.get(room_id).get(cur) != '.') return lst;

      for(Point d : mun_map.get(room_id).getAdj(cur, false))
      {
        lst.add(new MundaneFlood(cost+1, d, room_id, cost_map));
      }
      return lst;
    }
  }

  

  public String Part2(Scanner scan)
    throws Exception
  {
		return "";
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
