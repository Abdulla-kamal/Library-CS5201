package library.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * A tiny generic in-memory cache (the "Associative Database" requirement).
 *
 * It is parameterised over a key and a value (Generics) and is backed by a
 * ConcurrentHashMap, so it is safe to read/write from multiple threads
 * (Concurrency Utilities).
 *
 * Usage in this project:
 *   - The BookRepository keeps a Cache&lt;Integer, Book&gt; keyed by book id.
 *   - The LoginFrame keeps a Cache&lt;String, String&gt; for the last-username.
 */
public class Cache<K, V> {

    private final Map<K, V> map = new ConcurrentHashMap<>();

    /** Compute-if-absent: load a value only when the key is missing. */
    public V getOrLoad(K key, Function<K, V> loader) {
        return map.computeIfAbsent(key, loader);
    }

    public V get(K key)              { return map.get(key); }
    public void put(K key, V value)  { map.put(key, value); }
    public V remove(K key)           { return map.remove(key); }
    public void clear()              { map.clear(); }
    public boolean contains(K key)   { return map.containsKey(key); }
    public int size()                { return map.size(); }

    /** Returns a defensive snapshot of all values currently cached. */
    public java.util.Collection<V> values() { return java.util.List.copyOf(map.values()); }
}
