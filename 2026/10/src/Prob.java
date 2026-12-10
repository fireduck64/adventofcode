import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  public String Part1(Scanner scan)
    throws Exception
  {
    long p = 1L;
    while(scan.hasNextLine())
    {
      Map2D<Character> map = new Map2D<>('#');
      MapLoad.loadMap(map, scan);

      p = p * solveP1(map);

    }
		return "" + p;
  }

  public long solveP1(Map2D<Character> map)
  {
    long sum =0;
    for(Point p : map.getAllPoints())
    {
      if (map.get(p) =='@')
      {
        P1State sol = (P1State) Search.search(new P1State(p, map, 0));

        sum += sol.cost;
      }

    }
    
    return sum;
  }

  public class P1State extends State
  {
    Point cur;
    Map2D<Character> map;
    int cost;

    public P1State(Point cur, Map2D<Character> map, int cost)
    {
      this.cur = cur;
      this.map = map;
      this.cost =cost;

    }

    public double getCost(){return cost; }

    public boolean isTerm()
    {
      return (map.get(cur) == 'S');

    }
    public String toString()
    {
      return "" + cur;
    }

    public List<State> next()
    {

      List<State> lst = new LinkedList<>();

      for(Point n : map.getAdj(cur, false))
      {
        if (map.get(n) != '#')
        {
          lst.add(new P1State(n, map, cost+1));
        }
      }

      return lst;

    }


  }

  Map2D<Integer> flood_map;

  public class FloodC extends Flood
  {
    int cost;
    Point cur;
    Map2D<Character> map;
    public FloodC(int cost, Point cur, Map2D<Character> map)
    {
      this.cost = cost;
      this.cur = cur;
      this.map = map;

    }
    @Override
    public double getCost()
    {
      return cost;
    }
    public String toString()
    {
      return cur.toString();
    }
    public List<State> next()
    {
      flood_map.set(cur, cost);
      List<State> lst = new LinkedList<>();

      for(Point dir : Nav.allDirs())
      {
        if (map.get(cur.add(dir)) != '#')
        {
          lst.add(new FloodC(cost+1, cur.add(dir), map));
        }
      }

      return lst;

    }

  }

  public long solveP2(Map2D<Character> map)
    throws Exception
  {
    flood_map = new Map2D<Integer>(8000);

    // Maps robots to shelters
    TreeMap<Point, Point> shelt_map=new TreeMap<>();
    ArrayList<Point> robots =new ArrayList<>();
    ArrayList<Point> shelters=new ArrayList<>();
    for(Point p : map.getAllPoints())
    {
      if (map.get(p) =='@')
      {
        P1State sol = (P1State) Search.search(new P1State(p, map, 0));

        shelt_map.put(p, sol.cur);

        robots.add(p);
        shelters.add(sol.cur);
      }
    }

    // Since we know where the shelters are, we can make a map of the exact
    // min cost for each square to the shelter
    {
      LinkedList<State> fs = new LinkedList<>();
      for(Point s : shelters)
      {
        fs.add(new FloodC(0, s, map));
      }
      Search.searchM(fs);
    }
    //flood_map.print();

    P2State sol = (P2State) Search.searchPara(new P2State(map, robots, shelters,0));
    System.out.println("Solution: " + sol.cost);

    return sol.cost;
    
  }

  public class P2State extends State
  {
    Map2D<Character> map;

    ArrayList<Point> robots;
    ArrayList<Point> shelters;
    int cost;

    public P2State(Map2D<Character> map, ArrayList<Point> robots, ArrayList<Point> shelters, int cost)
    {
      this.map = map;
      this.robots = robots;
      this.shelters = shelters;
      this.cost = cost;

    }

    public String toString()
    {
      return robots.toString();

    }
    public double getCost(){return cost;}


    @Override
    public double getEstimate()
    {
      double max = 0.0;

      // Using that flood_map we have very accurate estimates for the the A-star
      for(int i=0; i<robots.size(); i++)
      {
        //int dist = robots.get(i).getDistM(shelters.get(i));
        int dist = flood_map.get(robots.get(i));

        max = Math.max(max, dist);

      }
      return max;
    }

    public boolean isTerm()
    {
      for(int i=0; i<robots.size(); i++)
      {
        if (map.get(robots.get(i)) != 'S') return false;
      }
      return true;

    }

    public List<State> next()
    {
      List<State> lst = new LinkedList<>();

      for(Point dir : Nav.allDirs())
      {
        ArrayList<Point> nrob = new ArrayList<>();

        for(int i=0; i<robots.size(); i++)
        {
          Point np = robots.get(i);
          if (map.get(np.add(dir))!='#') np = np.add(dir);

          nrob.add(np);

          lst.add(new P2State(map, nrob, shelters, cost+1));

        }
      }
      return lst;
    }




  }


  public String Part2(Scanner scan)
    throws Exception
  {
    long p = 1L;
    while(scan.hasNextLine())
    {
      Map2D<Character> map = new Map2D<>('#');
      MapLoad.loadMap(map, scan);

      p = p * solveP2(map);

    }
		return "" + p;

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
