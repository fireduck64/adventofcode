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
    CountMap<Integer> cm = new CountMap<>();
    for(String line : In.lines(scan))
    {
      int n = Integer.parseInt(line);

      cm.add(n, 1L);

    }
    List<Integer> desc = cm.getKeysDescending();

    int n=1;
    for(int i=0; i<3; i++)
    {
      n = n*desc.get(i);
    }
    
		return "" + n;
  }

  public String Part2(Scanner scan)
    throws Exception
  {
    CountMap<Integer> cm = new CountMap<>();
    for(String line : In.lines(scan))
    {
      int n = Integer.parseInt(line);

      cm.add(n, 1L);

    }
    List<Integer> desc = cm.getKeysAscending();

    int n=1;
    for(int i=0; i<3; i++)
    {
      n = n*desc.get(i);
    }
    
		return "" + n;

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
