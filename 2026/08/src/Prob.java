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
    String seed = Tok.en(scan.nextLine(), " ").get(1);
    int pass_start = Tok.ent(scan.nextLine(), " ").get(0);
    int pass_length = Tok.ent(scan.nextLine(), " ").get(0);

    BigList<Character> word = new BigList<>(Str.stolist(seed));
    int pass=1;
    while(word.size() < pass_start + pass_length)
    {
      doPass(word, pass);
      pass++;

    }

    System.out.println(Str.listtos(word));

    List<Character> p = word.subList(pass_start - 1, pass_start -1 + pass_length);
    


		return "" + Str.listtos(p);
  }

  public void doPass(List<Character> word, int pass)
  {
    
    List<Character> sub = new ArrayList<Character>(word.subList(pass-1, pass*2-1));
    if (sub.size() != pass) E.er();
    for(int i=sub.size()-1; i>=0; i--)
    {
      word.add(sub.get(i));
    }



  }

  public String Part2(Scanner scan)
    throws Exception
  {
    long p2_add = 100000000000000L;
    String seed = Tok.en(scan.nextLine(), " ").get(1);
    long pass_start = Tok.ent(scan.nextLine(), " ").get(0);
    long pass_length = Tok.ent(scan.nextLine(), " ").get(0);


    TreeMap<Long, Long> pass_map=new TreeMap<>();
    pass_map.put(0L,0L);
    long pass=1;
    long v = seed.length();
    while(v < p2_add + pass_start + pass_length)
    {
      pass_map.put(v, pass);
      v+=pass;
      pass++;
    }
    {
      pass_map.put(v, pass);
      v+=pass;
      pass++;
    }
    System.out.println("Passes: " + pass);

    String sol = "";
    for(long i=0; i<pass_length; i++)
    {
      sol += resolve(seed, pass_start + p2_add + i -1L, pass_map);
      System.out.println(sol);


    }
    


		return "";
  }

  public char resolve(String seed, long idx, TreeMap<Long, Long> pass_map)
  {
    while(idx >= seed.length())
    {
      long pass_start = -1L;
      if (pass_map.containsKey(idx)) pass_start = idx;
      else pass_start = pass_map.lowerKey(idx);

      long pass_size = pass_map.get(pass_start);
      long pass_offset = idx - pass_start;
      
      //idx = pass_start - 1L - pass_offset;

      idx = pass_size + pass_size - 2L - pass_offset;

    }

    return seed.charAt((int)idx);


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
