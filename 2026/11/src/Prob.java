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
    long acc = 2026;
    for(String line : In.lines(scan))
    {
      acc = exec(line, acc);

    }
		return "" + acc;
  }

  public long parse(String val, long acc_in)
  {
    if (val.equals("acc")) return acc_in;

    return Long.parseLong(val);

  }

  public TreeSet<Range> rev2(String line, Range out)
  {
    TreeSet<Range> inputs = new TreeSet<>();

    List<String> tok = Tok.en(line, " ");
    String op = tok.get(3);
    String left = tok.get(2);
    String right = tok.get(4);

    long int_left = parse(left, 0L);
    long int_right = parse(right, 0L);

    Range input_op=null;
    if (op.equals("+"))
    {
      // out = left + right + input
      // out - left -right = input

      input_op = new Range(
        out.low - int_left - int_right,
        out.high - int_left - int_right
      );

    }
    else if (op.equals("-"))
    {
      if (left.equals("acc"))
      {
        // out = input - right
        // out + right = input

        input_op = new Range(
          out.low + int_right,
          out.high + int_right
        );
      }
      else if (right.equals("acc"))
      {
        // out = left - input
        // (out - left) = -input
        // -(out - left) = input
        input_op = new Range(
          -1L * (out.low - int_left),
          -1L * (out.high - int_left)
        );
      }
      else
      {
        E.er();
      }
    }
    else
    {
      E.er(op);
    }
    

    if (tok.size() > 5)
    {
      String str_if = tok.get(5);
      if (!str_if.equals("if")) E.er();
      String if_op = tok.get(7);
      long if_val = parse(tok.get(8), 0L);
      if (if_op.equals("<"))
      {
        if (input_op.low < if_val)
        {
          inputs.add(new Range(input_op.low, Math.min(input_op.high, if_val-1)));
        }
        if (out.high >= if_val)
        {
          inputs.add(new Range(Math.max(if_val, out.low), out.high));
        }
      }
      else if (if_op.equals(">"))
      {
        if (input_op.high > if_val)
        {
          inputs.add(new Range(Math.max(if_val+1, input_op.low), input_op.high));
        }
        if (out.low <= if_val)
        {
          inputs.add(new Range(out.low, Math.min(if_val, out.high)));
        }
      }
      else
      {
        E.er(if_op);
      }
    

    }
    else
    {
      inputs.add(input_op);
    }

    return inputs;

  }

  public TreeSet<Long> rev(String line, long out)
  {
    TreeSet<Long> inputs = new TreeSet<>();

    List<String> tok = Tok.en(line, " ");
    String op = tok.get(3);
    String left = tok.get(2);
    String right = tok.get(4);

    long int_left = parse(left, 0L);
    long int_right = parse(right, 0L);

    long input_op=0;
    if (op.equals("+"))
    {
      // out = left + right + input
      // out - left -right = input
      input_op = out - int_left - int_right;

    }
    else if (op.equals("-"))
    {
      if (left.equals("acc"))
      {
        // out = input - right
        // out + right = input
        input_op = out + int_right;
      }
      else if (right.equals("acc"))
      {
        // out = left - input
        // (out - left) = -input
        // -(out - left) = input
        input_op = -1L * (out - int_left);
      }
      else
      {
        E.er();
      }
    }
    else
    {
      E.er(op);
    }
    

    if (tok.size() > 5)
    {
      String str_if = tok.get(5);
      if (!str_if.equals("if")) E.er();
      String if_op = tok.get(7);
      long if_val = parse(tok.get(8), 0L);
      if (if_op.equals("<"))
      {
        if (input_op < if_val)
        {
          inputs.add(input_op);
        }
        if (out >= if_val)
        {
          inputs.add(out);
        }
      }
      else if (if_op.equals(">"))
      {
        if (input_op > if_val)
        {
          inputs.add(input_op);
        }
        if (out <= if_val)
        {
          inputs.add(out);
        }
      }
      else
      {
        E.er(if_op);
      }
    

    }
    else
    {
      inputs.add(input_op);
    }
 


    return inputs;

  }

  public long exec(String line, long acc_in)
  {
    List<String> tok = Tok.en(line, " ");
    String op = tok.get(3);
    String left = tok.get(2);
    String right = tok.get(4);

    long int_left = parse(left, acc_in);
    long int_right = parse(right, acc_in);

    long res = 0;
    if (op.equals("+"))
    {
      res = int_left + int_right;
    }
    else if (op.equals("-"))
    {
      res = int_left - int_right;
    }
    else
    {
      E.er(op);
    }
    if (tok.size() > 5)
    {
      String str_if = tok.get(5);
      if (!str_if.equals("if")) E.er();
      String if_op = tok.get(7);
      long if_val = parse(tok.get(8), acc_in);
      if (if_op.equals("<"))
      {
        if (acc_in < if_val) return res;
        return acc_in;
      }
      else if (if_op.equals(">"))
      {
        if (acc_in > if_val) return res;
        return acc_in;
      }
      else
      {
        E.er(if_op);
      }
    
    }
    else
    {
      return res;
    }
    E.er();
    return 0L;
  }

  public class Range implements Comparable<Range>
  {
    long low;
    long high;

    public Range(long n)
    {
      low = n;
      high = n;
    }
    public Range(long low, long high)
    {
      this.low = Math.min(low, high);
      this.high = Math.max(low, high);
    }

    public boolean isTouching(Range r)
    {

      if (high+1L == r.low) return true;
      if (r.high+1L == low) return true;

      if (high > r.low) return true;

      return false;

      
    }
    public Range combine(Range r)
    {
      return new Range(Math.min(low, r.low), Math.max(high, r.high));

    }
    public long getSize()
    {
      return high - low + 1L;
    }
    public int compareTo(Range o)
    {
      if (low < o.low) return -1;
      if (low > o.low) return 1;
      if (high < o.high) return -1;
      if (high > o.high) return 1;
      
      return 0;
    }
    public String toString()
    {
      return "[" + low + "," + high + "]";
    }

  }

  public TreeSet<Range> merge(TreeSet<Range> in)
  {
    ArrayList<Range> lst = new ArrayList<>(in);

    boolean work=true;
    while(work)
    {
      work=false;

      for(int i=0; i<lst.size() -1; i++)
      {
        if (lst.get(i).isTouching(lst.get(i+1)))
        {
          Range r = lst.get(i).combine(lst.get(i+1));
          lst.set(i, r);
          lst.remove(i+1);
          work=true;
          break;
        }

      }


    }
    TreeSet<Range> out = new TreeSet<Range>();
    out.addAll(lst);
    return out;

  }

  List<String> inst_set;
  public String Part2(Scanner scan)
    throws Exception
  {
    List<String> inst = In.lines(scan);
    inst_set = inst;

    TreeSet<Range> meow = new TreeSet<>();
    meow.add(new Range(2026L));

    for(int i=inst.size()-1; i>=0; i--)
    {
      TreeSet<Range> next = new TreeSet<>();

      for(Range n : meow)
      {
        next.addAll( rev2( inst.get(i), n));
      }

      //System.out.println("Line: " + i + " " + meow + " -> " + next + " --- " + inst.get(i));
      meow = merge(next);
      System.out.println("" + i + " - " + meow.size());

    }
    long v = 0;
    for(Range r : meow)
    {
      v+=r.getSize();
    }

    return "" + v;
  }

  public long getCount(long start, long end)
  {
    long sz = end-start;
    System.out.println("getCount(" + start +"," + end +") - "+ sz);
    if (start > end) E.er();
    if (end - start < 10000)
    {
      long cnt = 0;
      for(long x = start; x<end; x++)
      {
        long v = execList(inst_set, x);
        if (v == 2026L) cnt++;
      }
      return cnt;
    }

    long step= (end - start) / 1000L;
    TreeSet<Long> checks = new TreeSet<>();
    checks.add(start);
    checks.add(end);

    for(long x = start; x<=end; x+=step)
    {
      checks.add(x);
    }
     
    ArrayList<Long> check_lst = new ArrayList<>(checks);
    ArrayList<Boolean> check_res = new ArrayList<>();


    long c_true=0;
    long c_false=0;
    
    for(long x : check_lst)
    {
      long v = execList(inst_set, x);
      boolean c = (v == 2026L);
      if (c)
      {
        c_true++;
      }
      else
      {
        c_false++;
      }
      check_res.add(c);

    }
    if (check_lst.size() != check_res.size()) E.er();
    
    //System.out.println(check_res);

    long total = 0;
    for(int i=0; i<check_lst.size() -1; i++)
    {
      // If they match, just assume this chunk is good
      boolean a = check_res.get(i);
      boolean b = check_res.get(i+1);
      if (a == b)
      {
        if (a)
        {
          total += check_lst.get(i+1) - check_lst.get(i);
        }

      }
      else
      { // They don't match, go deeper
        total+= getCount(check_lst.get(i), check_lst.get(i+1));
      }
    }

    return total;
    

  }

  public long execList(List<String> inst, long acc_in)
  {
    long acc = acc_in;
    for(String line : inst)
    {
      
      acc = exec(line, acc);

    }
    return acc;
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
