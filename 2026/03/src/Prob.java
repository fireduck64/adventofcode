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
    Map2D<Character> map = new Map2D<Character>('.');
    MapLoad.loadMap(map, scan);
    int count=0;

    for(Point p : map.getAllPoints())
    {
      if (map.get(p) == '#')
      {
        int n=0;
        while(true)
        {
          n++;
          if(p.x + n > map.high_x) break;
          if(p.y +n > map.high_y) break;

          List<Point> lst = new LinkedList<>();
          lst.add(p);
          lst.add(p.add(new Point(n,0)));
          lst.add(p.add(new Point(0,n)));
          lst.add(p.add(new Point(n,n)));

          int f =0;
          for(Point b : lst)
          {
            if (map.get(b) == '#') f++;

          }
          if (f == 4) count++;
          
        }


      }

    }

		return "" + count;
  }

  public String Part2(Scanner scan)
    throws Exception
  {

    Map2D<Character> map = new Map2D<Character>('.');
    MapLoad.loadMap(map, scan);
    int count=0;

    HashSet<String> squares=new HashSet<>();

    for(Point p : map.getAllPoints())
    {
      if (map.get(p) == '#')
      {
        int top = (int) Math.max(map.high_x, map.high_y);


        for(int n=0; n<=top; n++)
        for(int m=0; m<=top; m++)
        {
          if (n + m > 0)
          {
            // This is our knight jump leg
            Point rot = new Point(n,m);

            TreeSet<Point> lst = new TreeSet<>();
            lst.add(p);
            Point cur = p;

            for(int i=0; i<3; i++)
            {
              // For each corner, jump to the next stop
              cur = cur.add(rot);
              lst.add(cur);

              // Then rotate
              rot = Nav.turnLeft(rot);
            }

            int f =0;
            for(Point b : lst)
            {
              if (map.get(b) == '#') f++;

            }
            if (f == 4)
            {
              squares.add(lst.toString());
              count++;
            }
          }
          
        }


      }

    }

		return "" + squares.size();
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
