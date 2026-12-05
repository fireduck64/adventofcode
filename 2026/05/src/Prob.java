import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  TreeSet<Integer> getVals(TreeSet<String> buttons, int input, int rem_buttons)
  {
    TreeSet<Integer> options = new TreeSet<>();
    options.add(input);

    if (rem_buttons == 0)
    {
      return options;
    }

    for(String b : buttons)
    {
      options.addAll( getVals(buttons, press(b, input), rem_buttons-1));
    }

    return options;
  }


  int press2(String b, int input)
  {
    int p = press(b, input);
    if (p >= 10000) return input;
    return p;

  }

  int press(String b, int input)
  {
    if (b.equals("[oct]"))
    {
      String s = Integer.toOctalString(input);
      return Integer.parseInt(s);

    }
    if (b.equals("[bksp]"))
    {
      String s = "" + input;
      s = s.substring(0, s.length() -1);
      if (s.length() == 0) return 0;
      return Integer.parseInt(s);

    }
    if (b.equals("[*8]"))
    {
      return input*8;
    }
    if (b.equals("[*9]"))
    {
      return input*9;
    }
    if (b.equals("[/2]"))
    {
      return input/2;
    }
    if (b.equals("[0->9]"))
    {
      String s ="" + input;
      s = s.replace('0','9');
      return Integer.parseInt(s);

    }
    if (b.equals("[1->9]"))
    {
      String s ="" + input;
      s = s.replace('1','9');
      return Integer.parseInt(s);
    }
    if (b.equals("[3]"))
    {
      return input * 10 + 3;
    }
    if (b.equals("[7]"))
    {
      return input * 10 + 7;
    }
    if (b.equals("[9]"))
    {
      return input * 10 + 9;
    }
   
    E.er(b);

    E.er();
    return 0;
    
  }

  public String Part1(Scanner scan)
    throws Exception
  {
    TreeSet<String> buttons = new TreeSet<>(Tok.en(scan.nextLine(), " "));
    System.out.println(buttons);

    TreeSet<Integer> vals = getVals(buttons, 0, 3);

    System.out.println(vals);

    long p = 0;
    for(int n : vals) p+=n;

		return "" + p;
  }

  public String Part2(Scanner scan)
    throws Exception
  {
    TreeSet<String> buttons = new TreeSet<>(Tok.en(scan.nextLine(), " "));
    glob_buttons = buttons;

    floody.clear();
    Search.search(new P2Flood(0));

    long p = 0;
    for(int n : floody) p+=n;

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

  HashSet<Integer> floody=new HashSet<>();
  Set<String> glob_buttons;

  public class P2Flood extends Flood
  {
    int val;
    public P2Flood(int v)
    {
      this.val = v;
      floody.add(val);
    }
    public String toString(){return "" + val; }


    public List<State> next()
    {
      List<State> lst = new LinkedList<>();
      for(String b : glob_buttons)
      {
        int p = press2(b, val);
        lst.add(new P2Flood(p));

      }
      return lst;

    }


  }
}
