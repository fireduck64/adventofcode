import java.io.FileInputStream;
import java.util.*;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;
import java.io.File;

public class Prob
{
  Random rnd=new Random();

  String order = "roygbv";

  public String Part1(Scanner scan)
    throws Exception
  {
    while(scan.hasNextLine())
    {
      String line = scan.nextLine();

      int moves = 0;
      int pos = 0;

      for(int idx = 0; idx<line.length(); idx++)
      {
        char z = line.charAt(idx);
        moves++;
        pos = (pos + 1) % order.length();

        while( order.charAt(pos) != z)
        {
          moves++;
          pos = (pos + 1) % order.length();
        }

      }
      System.out.println("Moves: " + moves);
    }

		return "";
  }

  public String Part2(Scanner scan)
    throws Exception
  {
	  while(scan.hasNextLine())
    {
      String line = scan.nextLine();

      CountMap<Character> cm = new CountMap<>();
      for(int idx = 0; idx<line.length(); idx++)
      {
        char z = line.charAt(idx);
        cm.add(z, 1);
      }
      int len = line.length();

      line = "";

      while(line.length() < len)
      {
        int pos = 0;
        while(cm.get(order.charAt(pos)) == 0)
        {
          pos = (pos - 1);
          if (pos < 0) pos += order.length();
        }
        char z = order.charAt(pos);
        line = line + z;
        cm.add(z, -1);
      }
     
      

      int moves = 0;
      int pos = 0;

      for(int idx = 0; idx<line.length(); idx++)
      {
        char z = line.charAt(idx);
        moves++;
        pos = (pos + 1) % order.length();

        while( order.charAt(pos) != z)
        {
          moves++;
          pos = (pos + 1) % order.length();
        }

      }
      System.out.println("Moves: " + moves);
    }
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
