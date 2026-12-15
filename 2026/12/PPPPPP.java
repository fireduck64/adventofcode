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

      for(Point p : mun.getAllPoints())
      {
        if (mun.get(p) == '.')
        {
          //getCostMundane(room_id, p); 
        }
      }
    }

    for(int depth=0; depth<=4; depth++)
    {
      System.out.println("Depth: " + depth);

      long my = grid_sz;
      for(int i=0; i<depth; i++) my *= grid_sz;
      //for(long y=grid_sz/2; y<my; y+=grid_sz)
      long y = my / 2;
      {
        Map<Point, Long> cm = getCostRec('T', depth, new Point(0, y));
        for(Point p : cm.keySet())
        {
          if (p.x == my)
          {
            System.out.println("Solution depth: " + depth + " " + cm.get(p));
            y=my;
          }
        }
      }
    }

    /*long most = 0;
    int depth = 8;
    long my = grid_sz;
    for(int i=0; i<depth; i++) my *= grid_sz;
    fin_target = my;
    long high = my;
    long cost = 0;
    for(long y=grid_sz/2; y<my; y+=grid_sz)
    {
      Map<Point, Long> out = getCostRec('T', depth, new Point(my-1,y));
      if (out.size() > most)
      {
        System.out.println("Output size: " + out.size());
        most = out.size();
      }
      for(Point p : out.keySet())
      {
        if (p.x <= high)
        {
          System.out.println("New high: " + p.x + " " + out.get(p));
          high = p.x;
          cost = out.get(p) - 1L;
        }
      }
    }

    System.out.println("High: " + high + " cost: " + cost);*/


		return "";
  }

  HashMap<String, Map<Point, Long> > memo_cache=new HashMap<>();



  // on a map of 'id', with 'rec_rem' recursive steps remianing and starting at
  // 'start_point' (relative to the local map) get the possible points we can reach and thier costs
  // Maps an input onto a recursive map tile ('id') to costs to leave it at various points
  public Map<Point, Long> getCostRec(char id, int rec_rem, Point start_point)
    throws Exception
  {

    //if (start_point.x >= grid_sz) E.er();
    //if (start_point.y >= grid_sz) E.er();
    if(rec_rem == 0)
    {
      return getCostMundane(id, start_point);
    }
    if (!start_point.equals(modLayer(start_point, rec_rem))) E.er();
    if (!isMiddle(start_point, rec_rem))
    {
      return new TreeMap<Point, Long>();

    }


    String key = "r/rm_" + id + "/" + rec_rem + "/" + start_point;
    synchronized(memo_cache)
    {
      if (memo_cache.containsKey(key)) return memo_cache.get(key);
    }
    System.out.println(key);

    Map2D<Character> rec = rec_map.get(id);
    
    Map2D<Long> cost_map = new Map2D<Long>(1000000000000L);
    
    //System.out.println("Search: " + key);
    Search.search(new RecFlood(0,start_point, id, cost_map, rec_rem));

    TreeMap<Point, Long> out = new TreeMap<>();
    for(Point p : cost_map.getAllPoints())
    {
      //if ((p.x == grid_sz/2) || (p.y == grid_sz/2))
      if (rec.get(p) == ' ')
      //if (isMiddleOr(p, rec_rem+1))
      {
        //System.out.println(p + " " + rec_rem);
        out.put(p, cost_map.get(p));
      }
    }

    synchronized(memo_cache)
    {
      memo_cache.put(key, out);
    }

    System.out.println("  " + key + " -- " + out.size());

    return out;

  }

  public class RecFlood extends Flood
  {
    long cost;
    Point curr;
    char map_id;
    Map2D<Long> cost_map;
    int rec_rem;

    public RecFlood(long cost, Point curr, char map_id, Map2D<Long> cost_map, int rec_rem)
    {
      this.cost = cost;
      this.curr = curr;
      this.map_id = map_id;
      this.cost_map = cost_map;
      this.rec_rem = rec_rem;
    }

    @Override
    public double getCost()
    {
      return cost;
    }
    public String toString(){return "" +rec_rem +"/" + curr;}

    @Override
    public boolean isTerm()
    {
      /*if (curr.x == fin_target)
      {
        cost_map.set(curr, cost);
        return true;
      }*/
      return false;
    }
    @Override
    public double getEstimate()
    {
      //return curr.x;

      //if (rec_rem == depth)
      //{
      //  return fin_target - curr.x;
      //}
      return 0.0;
    }

    public List<State> next()
    {
      //System.out.println(curr);
      cost_map.set(curr, cost);
      //downConvert(curr, 1);
      Point over = extractLayer(curr, rec_rem+1);
      Point cell = extractCell(curr, rec_rem);
      Point sub = modLayer(curr, rec_rem-1);
      Point layer = extractLayer(curr, rec_rem);

      if (!upConvert(sub, layer).equals(curr))
      {
        E.er("Curr:" + curr + " layer:" + layer + " sub:"+sub );
      }


      if (!layer.add(sub).equals(curr))
      {
        E.er();
      }
      List<State> lst = new LinkedList<State>();

      //Point sub_start = downConvert(curr, 2);

      //System.out.println("Curr: " + curr + " " + sub + " " + cell);

      char z= rec_map.get(map_id).get(cell);
      if ((z != ' ') && (over.equals(new Point(0,0))))
      {

        if (cell.x < 0) E.er("x " + cell);
        if (cell.y < 0) E.er("y " + cell);
        if (cell.x >= grid_sz) E.er("x large " + cell);
        if (cell.y >= grid_sz) E.er("y large " + cell);
        try
        {
          Map<Point, Long> out = getCostRec(z, rec_rem-1, sub);

          for(Point p : out.keySet())
          {
            Point a= upConvert(p, layer);
            lst.add(new RecFlood(out.get(p) + cost, a, map_id, cost_map, rec_rem));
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

  public Point upConvert(Point sub, Point layer)
  {
    return layer.add(sub);
  }

  public Point extractCell(Point p, int layer)
  {
    for(int i=0; i<layer; i++)
    {
      p = p.div(grid_sz);
    } 
    return p.mod(grid_sz);
  }

  public Point extractLayer(Point p, int layer)
  {
    for(int i=0; i<layer; i++)
    {
      p = p.div(grid_sz);
    } 
    for(int i=0; i<layer; i++)
    {
      p = p.mult(grid_sz);
    }
    return p;
  }

  public Point modLayer(Point p, int layer)
  {
    long z = grid_sz;
    for(int i=0; i<layer; i++) z = z * grid_sz;

    return p.mod(z);
  }
  public boolean isMiddle(Point p, int layer)
  {
    long z = grid_sz;
    for(int i=0; i<layer; i++) z = z * grid_sz;
    z = z / 2;
    if (p.x % z == 0)
    if (p.y % z == 0)
    {
      return true;
    }
    return false;


  }
  public boolean isMiddleOr(Point p, int layer)
  {
    long z = grid_sz;
    for(int i=0; i<layer; i++) z = z * grid_sz;
    z = z / 2;

    if (p.x == z) return true;
    if (p.y == z) return true;

    //if ((p.x % z) + (p.y % z) == 0) return true;

   // if (p.x % z == 0) return true;
   // if (p.y % z == 0) return true;
    return false;


  }

  /*public Point addLayer(Point p, Point cell, int layer)
  {
    long z = 1;
    for(int i=0; i<layer; i++) z = z * grid_sz;

    return p.add(
    

  }*/


  public Map<Point, Long> getCostMundane(char id, Point start_point)
  {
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
      {
        out.put(p, cost_map.get(p));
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
      // Write slightly past the edge
      if (mun_map.get(room_id).get(cur) != '#')
      {
        cost_map.set(cur, cost);
      }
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
