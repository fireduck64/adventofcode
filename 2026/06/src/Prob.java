import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  TreeMap<Integer, TreeSet<Integer> > conns=new TreeMap<>();
  CountMap<Integer> dist_map=new CountMap<>();

  void addConns(int a, int b)
  {
    addConn(a,b);
    addConn(b,a);
  }
  void addConn(int a, int b)
  {
    if (!conns.containsKey(a)) conns.put(a, new TreeSet<Integer>());
    conns.get(a).add(b);
  }

  public class P1Flood extends Flood
  {
    int cost;
    int cur;
    int start;

    public P1Flood(int start, int cur, int cost)
    {
      this.start =start;
      this.cur = cur;
      this.cost = cost;
    }

    public String toString()
    {
      return "" + cur;
    }
    @Override
    public double getCost()
    {
      return cost;
    }
    public List<State> next()
    {
      List<State> lst = new LinkedList<>();

      dist_map.add(start, cost);

      for(int n : conns.get(cur))
      {
        lst.add(new P1Flood(start, n, cost+1));
      }
      return lst;
    }

  }

  int [][] dist;
  int [][]  next;

  public void floyd()
  {
    int sz=0;

    for(int i : conns.keySet())
    {
      sz = Math.max(i, sz);

    }
    sz++;
    dist = new int[sz][sz];
    next = new int[sz][sz];
    for(int i : conns.keySet())
    for(int j : conns.keySet())
    {
      dist[i][j]=1000000;
    }
    for(int i : conns.keySet())
    {
      for(int j : conns.get(i))
      {
        dist[i][j]=1;
        next[i][j]=j;
      }

    }

    for(int k : conns.keySet())
    for(int i : conns.keySet())
    for(int j : conns.keySet())
    {
      if (dist[i][j] > dist[i][k] + dist[k][j])
      {
        dist[i][j] = dist[i][k] + dist[k][j];
        next[i][j] = next[i][k];
      }
    }


  }

  public String Part1(Scanner scan)
    throws Exception
  {
    conns.clear();
    dist_map.clear();

    for(String line : In.lines(scan))
    {
      int src = Tok.ent(line, "-").get(0);

      List<Integer> dsts = Tok.ent(Tok.en(line, "-").get(1), ",");

      for(int d : dsts)
      {
        addConns(src, d);
      }

    }
    //System.out.println(conns);
    for(int n : conns.keySet())
    {
      Search.search(new P1Flood(n, n, 0));
    }
    int mid = dist_map.getKeysAscending().get(0);

		return "" + mid;
  }

  public String Part2(Scanner scan)
    throws Exception
  {
    conns.clear();
    dist_map.clear();

    for(String line : In.lines(scan))
    {
      int src = Tok.ent(line, "-").get(0);

      List<Integer> dsts = Tok.ent(Tok.en(line, "-").get(1), ",");

      for(int d : dsts)
      {
        addConns(src, d);
      }

    }
    LinkedList<Integer> corners = new LinkedList<>();

    for(int n : conns.keySet())
    {
      if (conns.get(n).size() == 2)
      {
        corners.add(n);
        System.out.println("  Corner: " + n);
      }
    }
    System.out.println("  Start floyd");
    floyd();
    System.out.println("  Done floyd");

    for(int a=0; a<corners.size(); a++)
    for(int b=0; b<corners.size(); b++)
    for(int c=0; c<corners.size(); c++)
    for(int d=0; d<corners.size(); d++)
    {
      Map2D<Integer> map = 
      fill( 
        corners.get(a),
        corners.get(b),
        corners.get(c),
        corners.get(d));

      if (map != null)
      {
        Point p1 = new Point(47,30);
        Point p2 = new Point(29,59);
        Point p3 = new Point(56,35);

        TreeMap<Integer, Point> mapping = new TreeMap<>();
        for(Point p : map.getAllPoints())
        {
          mapping.put(map.get(p), p);
        }
        if (mapping.size() != conns.size())
        {
          E.er("Size mismatch: " + mapping.size() + " " + conns.size());
        }

        //Point offset = mapping.get(1).add(p1.mult(-1));
        Point offset = p1.add(mapping.get(1).mult(-1));
        //System.out.println("Offset: " + offset);

        Point found_p1 = mapping.get(1).add(offset);
        Point found_p2 = mapping.get(2).add(offset);
        Point found_p3 = mapping.get(3).add(offset);

        if (found_p1.equals(p1))
        if (found_p2.equals(p2))
        if (found_p3.equals(p3))
        {
          Point sol = mapping.get(2026).add(offset);
          return "" + sol.x +"," + sol.y;

          //System.out.println(mapping.get(2026).add(offset));
        }
      }

      
    }



		return "NO SOL";

  }

  Map2D<Integer> fill(int a, int b, int c, int d)
  {
    if (a == b) return null;
    if (a == c) return null;
    if (a == d) return null;
    if (b == c) return null;
    if (b == d) return null;
    if (c == d) return null;
    
    if (conns.size() < 41*41) return null;

    int box = 41;
    if (dist[a][b] != box-1) return null;
    if (dist[a][c] != box-1) return null;
    if (dist[b][d] != box-1) return null;
    if (dist[c][d] != box-1) return null;

    //System.out.println(String.format("Poss: %d %d %d %d", a,b,c,d));

    Map2D<Integer> map = new Map2D<Integer>(0);
    map.set(0,0, a);
    map.set(0,box-1, b);
    map.set(box-1,0, c);
    map.set(box-1, box-1, d);

    fill(new Point(0,0), new Point(0, box-1), map, new Point(0,1));
    fill(new Point(box-1,0), new Point(box-1, box-1), map, new Point(0,1));

    for(int y=0; y<box; y++)
    {
      fill(new Point(0,y), new Point(box-1, y), map, new Point(1,0));
    }
    //map.print();

    return map;


  }
  public void fill(Point top, Point bottom, Map2D<Integer> map, Point dir)
  {
    Point cur = top;
    int dst = map.get(bottom);
    while(!cur.equals(bottom))
    {
      int cur_n = map.get(cur);

      Point nt = cur.add(dir);
      map.set(nt, next[cur_n][dst]);
      cur = nt;
    }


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
