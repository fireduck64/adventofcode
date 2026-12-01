import java.util.*;

public class CountMap<K> extends HashMap<K, Long>
{
  public CountMap()
  {
    super();
  }

  public CountMap(int initialCapacity)
  {
    super(initialCapacity);
  }

  public CountMap(int initialCapacity, float loadFactor)
  {
    super(initialCapacity, loadFactor);
  }

  public CountMap(Map<? extends K, ? extends Long> m)
  {
    super(m);
  }

  @Override
  public Long get(Object key)
  {
    Long v = super.get(key);
    if (v == null) return 0L;
    return v;
  }

  @Override
  public Long getOrDefault(Object key, Long defaultValue)
  {
    Long v = super.get(key);
    if (v == null) return defaultValue;
    return v;
  }

  public void add(K key, long val)
  {
    put(key, get(key) + val);
  }

  public void inc(K key)
  {
    add(key, 1L);
  }

  public void addAll(Map<? extends K, ? extends Long> other)
  {
    for(Map.Entry<? extends K, ? extends Long> me : other.entrySet())
    {
      add(me.getKey(), me.getValue());
    }
  }

  public List<K> getKeysAscending()
  {
    List<K> list = new ArrayList<>(keySet());
    list.sort(Comparator.comparingLong(this::get));
    return list;
  }

  public List<K> getKeysDescending()
  {
    List<K> list = new ArrayList<>(keySet());
    list.sort(Comparator.comparingLong(this::get).reversed());
    return list;
  }

  public K getMaxKey()
  {
    K best = null;
    long max = Long.MIN_VALUE;
    for(Map.Entry<K, Long> me : entrySet())
    {
      if (best == null || me.getValue() > max)
      {
        best = me.getKey();
        max = me.getValue();
      }
    }
    return best;
  }

  public K getMinKey()
  {
    K best = null;
    long min = Long.MAX_VALUE;
    for(Map.Entry<K, Long> me : entrySet())
    {
      if (best == null || me.getValue() < min)
      {
        best = me.getKey();
        min = me.getValue();
      }
    }
    return best;
  }

  public long getMaxCount()
  {
    long max = 0L;
    boolean first = true;
    for(long v : values())
    {
      if (first || v > max)
      {
        max = v;
        first = false;
      }
    }
    return max;
  }

  public long getMinCount()
  {
    long min = 0L;
    boolean first = true;
    for(long v : values())
    {
      if (first || v < min)
      {
        min = v;
        first = false;
      }
    }
    return min;
  }
}
