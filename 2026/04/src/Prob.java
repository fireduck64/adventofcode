import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  long rec(String line, int idx, int ord_idx)
  {
    if (idx == line.length()) return 1L;

    char z = line.charAt(idx);
    if (z == '?')
    {
      long cnt = 0;
      for(int n = ord_idx; n<order.length(); n++)
      {
        cnt += rec(line, idx+1, n);
      }
      return cnt;
    }
    int found_ord_idx = ord_map.get(z);
    if (found_ord_idx < ord_idx) return 0L;

    return rec(line, idx+1, found_ord_idx);

  }

  public class P1State extends State
  {
    public String line;
    public String sub;

    public P1State(String line, String sub)
    {
      this.line = line;
      this.sub = sub;

    }

    public String toString()
    {
      return sub;
    }

    public double getCost()
    {
      return sub.length();
    }

    public List<State> next()
    {
      List<State> lst = new LinkedList<>();
      if (isPossible())
      {

      for(int i=0; i<order.length(); i++)
      {
        lst.add(new P1State(line, sub + order.charAt(i)));
      }
      }
      return lst;

    }

    public boolean isTerm()
    {
      if (sub.length() == 0) return false;
      for(int i=0; i<line.length(); i++)
      {
        char a = line.charAt(i);
        char b = sub.charAt(i % sub.length());

        if ((a != '?') && (a != b)) return false;
      }
      return true;
    }

    public boolean isPossible()
    {
      for(int i=0; i<sub.length(); i++)
      {
        char a = line.charAt(i);
        char b = sub.charAt(i);
        if (a != '?')
        {
          if (a != b) return false;

        }
        

      }
      return true;


    }

  }

  public String Part1(Scanner scan)
    throws Exception
  {
    long p=0;
    for(String line : In.lines(scan))
    {
      P1State sol = (P1State) Search.search(new P1State(line, ""));

      p+= sol.sub.length();
    }
		return "" + p;
  }

  public String Part2(Scanner scan)
    throws Exception
  {
    String fin = "";
    for(String line : In.lines(scan))
    {
      fin += line;
    }
    /*long p=0;
    P1State sol = (P1State) Search.search(new P1State(fin, ""));
    p+= sol.sub.length();
		return "" + p;*/

    int len=1;
    while(true)
    {
      if (tryLen(fin, len))
      {
        return "" + len;
      }
      len++;
    }
  }

  String order="roygbv";
  TreeMap<Character, Integer> ord_map;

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

  public boolean tryLen(String line, int len)
  {
    char sol[]=new char[len];

    for(int i=0; i<line.length(); i++)
    {
      char a = line.charAt(i);
      int sol_idx = (i % len);
      if (a != '?')
      {
        if (sol[sol_idx] == 0)
        {
          sol[sol_idx] = a;

        }
        else
        {
          if (sol[sol_idx] != a) return false;
        }

      }

    }
    return true;

  }

	public Prob(String input)
    throws Exception
	{
    ord_map = new TreeMap<>();
    for(int i=0; i<order.length(); i++)
    {
      ord_map.put(order.charAt(i), i);

    }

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
