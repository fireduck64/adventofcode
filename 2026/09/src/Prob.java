import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  public class DoorReport
  {
    TreeSet<Point> open_dirs = new TreeSet<>();
    TreeSet<Point> blocked_dirs = new TreeSet<>();
    TreeSet<Point> demand_dirs = new TreeSet<>();
    TreeSet<Point> conn_dirs = new TreeSet<>();

  }


  public DoorReport getConnDirs(Point p, Map2D<Character> map)
  {
    DoorReport dr = new DoorReport();
    // Dirs that could take a connection
    TreeSet<Point> open_dirs = dr.open_dirs;

    // Dirs that can't take a connection from us
    TreeSet<Point> blocked_dirs = dr.blocked_dirs;

    // Dirs that require a connection from us
    TreeSet<Point> demand_dirs = dr.demand_dirs;
    { // up
      char n = map.get(p.add(Nav.N));
      if (n == 'F') demand_dirs.add(Nav.N);
      if (n == '7') demand_dirs.add(Nav.N);
      if (n == 'L') blocked_dirs.add(Nav.N);
      if (n == 'J') blocked_dirs.add(Nav.N);
      if (n == '#') blocked_dirs.add(Nav.N);
      if (n == '.') open_dirs.add(Nav.N);
      if (n == '|') demand_dirs.add(Nav.N);
      if (n == '-') blocked_dirs.add(Nav.N);
    }
    { // down
      char n = map.get(p.add(Nav.S));
      if (n == 'F') blocked_dirs.add(Nav.S);
      if (n == '7') blocked_dirs.add(Nav.S);
      if (n == 'L') demand_dirs.add(Nav.S);
      if (n == 'J') demand_dirs.add(Nav.S);
      if (n == '#') blocked_dirs.add(Nav.S);
      if (n == '.') open_dirs.add(Nav.S);
      if (n == '|') demand_dirs.add(Nav.S);
      if (n == '-') blocked_dirs.add(Nav.S);
    }
    { // left
      char n = map.get(p.add(Nav.W));
      if (n == 'F') demand_dirs.add(Nav.W);
      if (n == '7') blocked_dirs.add(Nav.W);
      if (n == 'L') demand_dirs.add(Nav.W);
      if (n == 'J') blocked_dirs.add(Nav.W);
      if (n == '#') blocked_dirs.add(Nav.W);
      if (n == '.') open_dirs.add(Nav.W);
      if (n == '|') blocked_dirs.add(Nav.W);
      if (n == '-') demand_dirs.add(Nav.W);
    }
    { // right
      char n = map.get(p.add(Nav.E));
      if (n == 'F') blocked_dirs.add(Nav.E);
      if (n == '7') demand_dirs.add(Nav.E);
      if (n == 'L') blocked_dirs.add(Nav.E);
      if (n == 'J') demand_dirs.add(Nav.E);
      if (n == '#') blocked_dirs.add(Nav.E);
      if (n == '.') open_dirs.add(Nav.E);
      if (n == '|') blocked_dirs.add(Nav.E);
      if (n == '-') demand_dirs.add(Nav.E);
    }

    int cnt = blocked_dirs.size() + demand_dirs.size() + open_dirs.size();
    if (cnt != 4) E.er();

    dr.conn_dirs.addAll(demand_dirs);

    if (dr.conn_dirs.size() < 2)
    {
      dr.conn_dirs.addAll(open_dirs);
    }
    return dr;

  }
  public boolean addQ(Map2D<Character> map)
  {
    boolean found=false;
    for(Point p : map.getAllPoints())
    {
      if (map.get(p) == '.')
      {
        DoorReport dr = getConnDirs(p, map);
        //if (dr.demand_dirs.size() > 0)
        //if (dr.open_dirs.size() == 2)
        {
          TreeSet<Character> opts = new TreeSet<>();
          for(char t : cm.keySet())
          {
            boolean ok=true;
            Set<Point> needed = cm.get(t);

            // for every demanded dir, make sure we have it
            for(Point n : dr.demand_dirs)
            {
              if (!needed.contains(n)) ok=false;
            }

            // For each direction, make sure it is availible
            for(Point n : needed)
            {
              if (!dr.conn_dirs.contains(n)) ok=false;
            }
            if (ok)
            {
              Map2D<Character> m2 = map.copy();
              m2.set(p, t);
              if (isPossible(m2))
              {
                opts.add(t);
              }
            }
          }
          if (opts.size() == 1)
          {
          
            map.set(p, opts.first());
            System.out.print("#" + p.x );
            found=true;

          }

        }
      }
    }


    return found;
 

  }

  public boolean addThings(Map2D<Character> map)
  {
    for(Point p : map.getAllPoints())
    {
      char z = map.get(p);

      if (z == '.')
      {
        // Dirs that could take a connection
        TreeSet<Point> open_dirs = new TreeSet<>();

        // Dirs that can't take a connection from us
        TreeSet<Point> blocked_dirs = new TreeSet<>();

        // Dirs that require a connection from us
        TreeSet<Point> demand_dirs = new TreeSet<>();
        { // up
          char n = map.get(p.add(Nav.N));
          if (n == 'F') demand_dirs.add(Nav.N);
          if (n == '7') demand_dirs.add(Nav.N);
          if (n == 'L') blocked_dirs.add(Nav.N);
          if (n == 'J') blocked_dirs.add(Nav.N);
          if (n == '#') blocked_dirs.add(Nav.N);
          if (n == '.') open_dirs.add(Nav.N);
          if (n == '|') demand_dirs.add(Nav.N);
          if (n == '-') blocked_dirs.add(Nav.N);
        }
        { // down
          char n = map.get(p.add(Nav.S));
          if (n == 'F') blocked_dirs.add(Nav.S);
          if (n == '7') blocked_dirs.add(Nav.S);
          if (n == 'L') demand_dirs.add(Nav.S);
          if (n == 'J') demand_dirs.add(Nav.S);
          if (n == '#') blocked_dirs.add(Nav.S);
          if (n == '.') open_dirs.add(Nav.S);
          if (n == '|') demand_dirs.add(Nav.S);
          if (n == '-') blocked_dirs.add(Nav.S);
        }
        { // left
          char n = map.get(p.add(Nav.W));
          if (n == 'F') demand_dirs.add(Nav.W);
          if (n == '7') blocked_dirs.add(Nav.W);
          if (n == 'L') demand_dirs.add(Nav.W);
          if (n == 'J') blocked_dirs.add(Nav.W);
          if (n == '#') blocked_dirs.add(Nav.W);
          if (n == '.') open_dirs.add(Nav.W);
          if (n == '|') blocked_dirs.add(Nav.W);
          if (n == '-') demand_dirs.add(Nav.W);
        }
        { // right
          char n = map.get(p.add(Nav.E));
          if (n == 'F') blocked_dirs.add(Nav.E);
          if (n == '7') demand_dirs.add(Nav.E);
          if (n == 'L') blocked_dirs.add(Nav.E);
          if (n == 'J') demand_dirs.add(Nav.E);
          if (n == '#') blocked_dirs.add(Nav.E);
          if (n == '.') open_dirs.add(Nav.E);
          if (n == '|') blocked_dirs.add(Nav.E);
          if (n == '-') demand_dirs.add(Nav.E);
        }

        int cnt = blocked_dirs.size() + demand_dirs.size() + open_dirs.size();
        if (cnt != 4) E.er();

        TreeSet<Point> conn_dirs = new TreeSet<>();
        conn_dirs.addAll(demand_dirs);

        if (conn_dirs.size() < 2)
        {
          conn_dirs.addAll(open_dirs);
        }

        if (conn_dirs.size() == 2)
        {
          if (conn_dirs.contains(Nav.E))
          if (conn_dirs.contains(Nav.W))
          {
            map.set(p, '-');
            return true;
          }
          if (conn_dirs.contains(Nav.N))
          if (conn_dirs.contains(Nav.S))
          {
            map.set(p, '|');
            return true;
          }
          if (conn_dirs.contains(Nav.E))
          if (conn_dirs.contains(Nav.S))
          {
            map.set(p, 'F');
            return true;
          }
          if (conn_dirs.contains(Nav.W))
          if (conn_dirs.contains(Nav.S))
          {
            map.set(p, '7');
            return true;
          }
          if (conn_dirs.contains(Nav.N))
          if (conn_dirs.contains(Nav.E))
          {
            map.set(p, 'L');
            return true;
          }
          if (conn_dirs.contains(Nav.N))
          if (conn_dirs.contains(Nav.W))
          {
            map.set(p, 'J');
            return true;
          }
        }
      }

    }
    return false;

  }

  long getScore(Map2D<Character> map)
  {
    long s = 0;
    for(Point p : map.getAllPoints())
    {
      char z = map.get(p);
      long v = 0;
      if (z == '|') v = 2;
      if (z == '-') v = 3;
      if (z == 'F') v = 5;
      if (z == '7') v = 7;
      if (z == 'L') v = 11;
      if (z == 'J') v = 13;

      s += v * (1L + p.y + p.x*1000);

    }
    return s;

  }

  TreeMap<Character, Set<Point> > cm;

  public void initCM()
  {
    cm = new TreeMap<>();

    cm.put('-', ImmutableSet.of(Nav.E, Nav.W));
    cm.put('|', ImmutableSet.of(Nav.N, Nav.S));
    cm.put('F', ImmutableSet.of(Nav.S, Nav.E));
    cm.put('7', ImmutableSet.of(Nav.S, Nav.W));
    cm.put('L', ImmutableSet.of(Nav.N, Nav.E));
    cm.put('J', ImmutableSet.of(Nav.N, Nav.W));

  }

  public String Part1(Scanner scan)
    throws Exception
  {
    Map2D<Character> input = new Map2D<Character>('#');
    MapLoad.loadMap(input, scan);

    //input.print();
    while(addThings(input))
    {
      //input.print();
    }

    long s = getScore(input);

		return "" + s;
  }

  public String Part2(Scanner scan)
    throws Exception
  { 
    initCM();
    Map2D<Character> input = new Map2D<Character>('#');
    MapLoad.loadMap(input, scan);

    // Do the part 1 regular
    while(addThings(input))
    {
      //input.print();
    }
    input.print();

    // See how many places we can use our isPossible() check to isolate down to one thing
    while(addQ(input))
    {
      System.out.print("#");

      // When we find some, redo our part1 to see what can be tidied
      while(addThings(input))
      {
        System.out.print(".");
      }
    }
    System.out.println();


    ArrayList<Point> starts = new ArrayList<>();
    for(Point p : input.getAllPoints())
    {
      char z = input.get(p);
      if (z != '.')
      if (z != '#')
      {
        starts.add(p);
      }

    }
    Point start = starts.get(rnd.nextInt(starts.size()));

    if (!isPossible(input)) E.er("Not possible");

    // Find spots where demand == 1, open == 2
    // put things in it and check ispossible.
    // if only one thing is possible, save that

    // Find out blocks of open space ('.') that need to be filled,
    // Determine the set of all options for each space
    popZones(input);


    // Taking those spaces above, see if for any of the zones all the possible
    // options all agree on any cells
    while (convergeZones(input) > 0)
    {
      // If so, we redo our above stuff to determine any new things
      while(addQ(input))
      {
        System.out.print("#");
        while(addThings(input))
        {
          System.out.print(".");
        }
      }
      //repeat
      popZones(input);
   
    }

    // Now for the actual search
    P2State sol = (P2State) Search.search(new P2State(start, start, null, 0, input));

    long p = getScore(sol.map);

    sol.map.print();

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

  public class P2State extends State
  {
    Point start;
    Point cur;
    Point prev;
    int path_len;
    Map2D<Character> map;

    public P2State(Point start, Point cur, Point prev, int path_len, Map2D<Character> map)
    {
      this.start = start;
      //System.out.println(cur);
      this.cur = cur;
      this.prev = prev;
      this.path_len = path_len;
      this.map = map;

    }
    @Override
    public double getCost()
    {
      return 1000000 - path_len;
    }

    @Override
    public boolean isTerm()
    {
      if (cur.equals(start))
      if (!map.getCounts().containsKey('.'))
      {
        long cnt = 0;
        for(long n : map.getCounts().values()) cnt+=n;
        cnt-=map.getCounts().get('#');
        System.out.println("Count: " + cnt + " path: " + path_len);
        if (cnt == path_len) return true;

      }

      return false;
    }

    public String toString()
    {
      return "" + cur + "/" + prev + "/" + map.getHashState();
    }

    public List<State> next()
    {
      List<State> lst = new LinkedList<State>();

      // If we are looping on this corner, no expanding
      if (path_len > 0)
      if (cur.equals(start)) return lst;

      char z = map.get(cur);
      if (z == '.')
      {
        ZoneReport zr = zone_cache.get(cur);

        if (zr == null) E.er();

        for(Map2D<Character> zone_map : zr.output_list)
        {
          Map2D<Character> m2 = map.copy();
          for(Point s : zr.open_cluster)
          {
            m2.set(s, zone_map.get(s));
          }
          if (isPossible(m2))
          {
            lst.add(new P2State(start, cur, prev, path_len, m2));
          }
        }
      }
      else
      {
        Set<Point> needed = cm.get(z);
        Point next = null;
        for(Point n : needed)
        {
          if (!cur.add(n).equals(prev))
          {
            next = cur.add(n);
          }
        }
        if (next == null) E.er();
        lst.add(new P2State(start, next, cur, path_len+1, map));

      }

      return lst;

    }

  }
  public boolean popZones(Map2D<Character> map)
  {
    HashSet<Point> covered = new HashSet<>();
    zone_cache.clear();
    all_zones.clear();

    for(Point p : map.getAllPoints())
    {
      if (map.get(p) == '.')
      if (!covered.contains(p))
      {

        TreeSet<Point> open_zone=new TreeSet<>();
        TreeSet<Point> queue=new TreeSet<>();
        queue.add(p);

        while(queue.size() > 0)
        {
          Point a = queue.pollFirst();
          if (map.get(a) == '.')
          {
            if (!open_zone.contains(a))
            {
              open_zone.add(a);
              for(Point b : map.getAdj(a, false)) queue.add(b);
            }
          }
        }
        covered.addAll(open_zone);

        int count_open = 0;
        for(Point a : open_zone)
        {
          for(Point b : map.getAdj(a, false))
          {
            char z = map.get(b);
            if (z != '.')
            if (z != '#')
            {
              Set<Point> dirs = cm.get(z);

              for(Point c : dirs)
              {
                if (b.add(c).equals(a)) count_open++;


              }

            }

          }
        }

        System.out.print("Zone: " + open_zone.size() + "/" + count_open + " - " + open_zone.first() + " - ");

        ZoneReport zr = new ZoneReport();
        zr.open_cluster.addAll(open_zone);

        findPoss(open_zone, map, zr.output_list, open_zone.size());

        System.out.println("" + zr.output_list.size() + " options" );
        if (count_open == 0) return false;
        if (count_open % 2 == 1) return false;
        if (zr.output_list.size() ==0) E.er();

        all_zones.add(zr);

        for(Point k : open_zone)
        {
          zone_cache.put(k, zr);


        }
      }

    }

    return true;


  }


  public boolean isPossible(Map2D<Character> map)
  {
    // Do a flood fill to make sure everything is reachable
    // We follow pipes as they run, from open ('.') we go flood in all directions 
    // (except crossing against existing pipes)
    if (!floodCheck(map)) return false;

    HashSet<Point> covered = new HashSet<>();
    long total_cost = 1;

    // Basically for any blob of open space ('.')
    // We count the ins and outs.  They must be EVEN
    // or the maze is unsolvable at this point

    for(Point p : map.getAllPoints())
    {
      if (map.get(p) == '.')
      if (!covered.contains(p))
      {

        TreeSet<Point> open_zone=new TreeSet<>();
        TreeSet<Point> queue=new TreeSet<>();
        queue.add(p);

        while(queue.size() > 0)
        {
          Point a = queue.pollFirst();
          if (map.get(a) == '.')
          {
            if (!open_zone.contains(a))
            {
              open_zone.add(a);
              for(Point b : map.getAdj(a, false)) queue.add(b);
            }
          }
        }
        covered.addAll(open_zone);

        int count_open = 0;
        for(Point a : open_zone)
        {
          for(Point b : map.getAdj(a, false))
          {
            char z = map.get(b);
            if (z != '.')
            if (z != '#')
            {
              Set<Point> dirs = cm.get(z);

              for(Point c : dirs)
              {
                if (b.add(c).equals(a)) count_open++;


              }

            }

          }
        }

        if (count_open == 0) return false;
        if (count_open % 2 == 1) return false;
      }

    }

    return true;


  }

  public class ZoneReport
  {
    TreeSet<Point> open_cluster=new TreeSet<>();
    List<Map2D<Character> > output_list = new ArrayList<>();;

  }

  int convergeZones(Map2D<Character> map)
  {
    int update_cnt = 0;


    for(ZoneReport zr : all_zones)
    {
      for(Point p : zr.open_cluster)
      {
        CountMap<Character> cm = new CountMap<>();
        for(Map2D<Character> m : zr.output_list)
        {
          cm.add(m.get(p), 1L);
        }
        if (cm.size() == 1)
        {
          ArrayList<Character> lst = new ArrayList<>(cm.keySet());
          map.set(p, lst.get(0));
          update_cnt++;
        }
      }
    }

    System.out.println("Zone convergence: " + update_cnt);



    return update_cnt;

  }

  HashMap<Point, ZoneReport> zone_cache=new HashMap<>();
  List<ZoneReport> all_zones=new ArrayList<>();

  void findPoss(TreeSet<Point> open_cluster, Map2D<Character> map, List<Map2D<Character> > output_list, int rem)
  {

    // Base case, we are done
    if (rem ==0)
    {
      output_list.add(map);
      return;
    }

    // Get the first point that isn't filled
    // and must connect to something
    Point first_point = null;
    for(Point a : open_cluster)
    {
      if (map.get(a) == '.')
      {
        DoorReport dr = getConnDirs(a, map);
        if (dr.demand_dirs.size() > 0)
        {
          first_point=a;
          break;
        }
      }
    }
    if (first_point == null)
    { //We have trapped ourselves with no connections
      return;
    }
    DoorReport dr = getConnDirs(first_point, map);
    for(char t : cm.keySet())
    {
      boolean ok=true;
      Set<Point> needed = cm.get(t);

      // for every demanded dir, make sure we have it
      for(Point n : dr.demand_dirs)
      {
        if (!needed.contains(n)) ok=false;
      }

      // For each direction, make sure it is availible
      for(Point n : needed)
      {
        if (!dr.conn_dirs.contains(n)) ok=false;
      }
      if (ok)
      {
        Map2D<Character> m2 = map.copy();
        m2.set(first_point, t);
        findPoss(open_cluster, m2, output_list, rem-1);
      }
    }

  }

  public boolean floodCheck(Map2D<Character> map)
  {
    long expected = 0;
    Map<Character, Long> count_map = map.getCounts();
    for(char z : count_map.keySet())
    {
      if (z !='#') expected += count_map.get(z);
    }

    Point start = null;
    for(Point p : map.getAllPoints())
    {
      if (map.get(p) != '#')
      {
        start =p;
        break;
      }
    }
    if (start == null) E.er();
    TreeSet<Point> queue=new TreeSet<>();
    HashSet<Point> found=new HashSet<>();
    queue.add(start);

    while(queue.size() > 0)
    {
      Point a = queue.pollFirst();

      char z = map.get(a);
      if (z != '#')
      if (!found.contains(a))
      {
        found.add(a);
        if (z == '.')
        {
          DoorReport dr = getConnDirs(a, map);
          for(Point dir : dr.conn_dirs)
          {
            queue.add(a.add(dir));
          }

        }
        else
        {
          Set<Point> dirs = cm.get(z);
          for(Point dir : dirs)
          {
            queue.add(a.add(dir));

          }

        }

      }

    }


    return (found.size() == expected);


  }


}
