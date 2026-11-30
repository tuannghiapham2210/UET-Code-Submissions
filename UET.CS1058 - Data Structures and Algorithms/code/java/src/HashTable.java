//coded by Pham Tuan Nghia (25021912)
//QH-2025-I/CQ-I-CS2 (UET - VNU)

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Data Structures and Algorithms - Chapter 3.4: Hash Tables
 * Reference: Algorithms, 4th Edition by Robert Sedgewick and Kevin Wayne.
 *
 * This file provides two fundamental hash table implementations:
 *
 * 1. SeparateChainingHashST<Key, Value> (Slides 17 - 23):
 *    - Collision resolution by maintaining an array of M linked lists (chains).
 *    - Hash function maps key to an index i in [0, M - 1].
 *    - Dynamic resizing maintains average chain length N / M between 2 and 8.
 *
 * 2. LinearProbingHashST<Key, Value> (Slides 24 - 36):
 *    - Collision resolution by open addressing (linear probing).
 *    - Maintains parallel arrays keys[] and vals[] of capacity M > N.
 *    - Upon collision at index i, probes i + 1, i + 2, ... (modulo M).
 *    - Dynamic resizing maintains load factor N / M between 1/8 and 1/2.
 */
public class HashTable {

    // =========================================================================
    // 1. SEPARATE CHAINING HASH TABLE (Slides 17 - 23)
    // =========================================================================

    /**
     * Symbol Table implementation with a separate-chaining hash table.
     *
     * Performance (under uniform hashing assumption):
     * - Search hit / miss : ~ N / M probes (O(1) when N / M is kept constant)
     * - Insert            : ~ N / M probes (amortized O(1) with resizing)
     * - Delete            : ~ N / M probes (amortized O(1) with resizing)
     * Key interface: equals() and hashCode()
     *
     * @param <Key>   the generic key type
     * @param <Value> the generic value type
     */
    public static class SeparateChainingHashST<Key, Value> implements Iterable<Key> {
        private static final int INIT_CAPACITY = 4;

        private int n;       // number of key-value pairs
        private int m;       // hash table size (number of chains)
        private Node[] st;   // array of linked-list symbol tables

        /**
         * Linked-list node representation for a chain (Slide 18).
         * Note: key and val are declared as Object because Java prohibits generic array creation.
         */
        private static class Node {
            private Object key;
            private Object val;
            private Node next;

            public Node(Object key, Object val, Node next) {
                this.key = key;
                this.val = val;
                this.next = next;
            }
        }

        /**
         * Initializes an empty separate-chaining hash table with default initial capacity.
         */
        public SeparateChainingHashST() {
            this(INIT_CAPACITY);
        }

        /**
         * Initializes an empty separate-chaining hash table with {@code m} chains.
         *
         * @param m the initial number of chains
         */
        public SeparateChainingHashST(int m) {
            this.m = m;
            this.n = 0;
            this.st = new Node[m];
        }

        /**
         * Modular hash function: maps a key to an integer index between 0 and m - 1 (Slide 12 & 18).
         * Formula: (key.hashCode() & 0x7fffffff) % m
         * Masks off the sign bit to avoid negative indices (including the -2^31 bug).
         *
         * @param key the key to hash
         * @return array index between 0 and m - 1
         */
        private int hash(Key key) {
            return (key.hashCode() & 0x7fffffff) % m;
        }

        /**
         * Resizes the hash table to have the given number of chains by rehashing all keys (Slide 21).
         * Note: x.hashCode() does not change, but hash(x) can change when m changes.
         *
         * @param chains the new number of chains
         */
        @SuppressWarnings("unchecked")
        private void resize(int chains) {
            SeparateChainingHashST<Key, Value> temp = new SeparateChainingHashST<>(chains);
            for (int i = 0; i < m; i++) {
                for (Node x = st[i]; x != null; x = x.next) {
                    temp.put((Key) x.key, (Value) x.val);
                }
            }
            this.m  = temp.m;
            this.n  = temp.n;
            this.st = temp.st;
        }

        /**
         * Returns the number of key-value pairs in this symbol table.
         *
         * @return the number of key-value pairs
         */
        public int size() {
            return n;
        }

        /**
         * Returns true if this symbol table is empty.
         *
         * @return {@code true} if empty, {@code false} otherwise
         */
        public boolean isEmpty() {
            return size() == 0;
        }

        /**
         * Returns true if this symbol table contains the specified key.
         *
         * @param key the key to check
         * @return {@code true} if key is present, {@code false} otherwise
         * @throws IllegalArgumentException if key is null
         */
        public boolean contains(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to contains() is null");
            }
            return get(key) != null;
        }

        /**
         * Returns the value associated with the specified key (Slide 18).
         *
         * @param key the search key
         * @return the value associated with key, or null if not found
         * @throws IllegalArgumentException if key is null
         */
        @SuppressWarnings("unchecked")
        public Value get(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to get() is null");
            }
            int i = hash(key);
            for (Node x = st[i]; x != null; x = x.next) {
                if (key.equals(x.key)) {
                    return (Value) x.val;
                }
            }
            return null;
        }

        /**
         * Inserts the specified key-value pair into the symbol table (Slide 19 & 21).
         * Overwrites the old value if the key is already present.
         * Deletes the key if the specified value is null.
         *
         * @param key the key
         * @param val the value
         * @throws IllegalArgumentException if key is null
         */
        public void put(Key key, Value val) {
            if (key == null) {
                throw new IllegalArgumentException("first argument to put() is null");
            }
            if (val == null) {
                delete(key);
                return;
            }

            // Double table size if average length of list >= 8 (Slide 21)
            if (n >= 8 * m) {
                resize(2 * m);
            }

            int i = hash(key);
            for (Node x = st[i]; x != null; x = x.next) {
                if (key.equals(x.key)) {
                    x.val = val;
                    return;
                }
            }
            st[i] = new Node(key, val, st[i]);
            n++;
        }

        /**
         * Removes the specified key and its associated value from this symbol table (Slide 21 & 22).
         *
         * @param key the key to remove
         * @throws IllegalArgumentException if key is null
         */
        public void delete(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to delete() is null");
            }

            int i = hash(key);
            st[i] = delete(st[i], key);

            // Halve table size if average length of list <= 2 (Slide 21)
            if (m > INIT_CAPACITY && n <= 2 * m) {
                resize(m / 2);
            }
        }

        // Recursive helper to remove key from linked list starting at node x
        private Node delete(Node x, Key key) {
            if (x == null) {
                return null;
            }
            if (key.equals(x.key)) {
                n--;
                return x.next;
            }
            x.next = delete(x.next, key);
            return x;
        }

        /**
         * Returns all keys in the symbol table as an Iterable.
         *
         * @return all keys in the symbol table
         */
        @SuppressWarnings("unchecked")
        public Iterable<Key> keys() {
            List<Key> list = new ArrayList<>(n);
            for (int i = 0; i < m; i++) {
                for (Node x = st[i]; x != null; x = x.next) {
                    list.add((Key) x.key);
                }
            }
            return list;
        }

        @Override
        public Iterator<Key> iterator() {
            return keys().iterator();
        }
    }


    // =========================================================================
    // 2. LINEAR PROBING HASH TABLE (Slides 24 - 36)
    // =========================================================================

    /**
     * Symbol Table implementation with a linear-probing (open-addressing) hash table.
     *
     * Performance (under uniform hashing assumption with load factor alpha = N / M ~ 1/2):
     * - Search hit        : ~ 3 / 2 probes
     * - Search miss/insert: ~ 5 / 2 probes
     * Key interface: equals() and hashCode()
     *
     * @param <Key>   the generic key type
     * @param <Value> the generic value type
     */
    public static class LinearProbingHashST<Key, Value> implements Iterable<Key> {
        private static final int INIT_CAPACITY = 16;

        private int n;        // number of key-value pairs in the table
        private int m;        // size of linear-probing table (must satisfy m > n)
        private Key[] keys;   // the keys
        private Value[] vals; // the values

        /**
         * Initializes an empty linear-probing hash table with default initial capacity.
         */
        public LinearProbingHashST() {
            this(INIT_CAPACITY);
        }

        /**
         * Initializes an empty linear-probing hash table with the specified capacity.
         *
         * @param capacity the initial table capacity
         */
        @SuppressWarnings("unchecked")
        public LinearProbingHashST(int capacity) {
            this.m = capacity;
            this.n = 0;
            this.keys = (Key[]) new Object[m];
            this.vals = (Value[]) new Object[m];
        }

        /**
         * Modular hash function: maps a key to an integer index between 0 and m - 1 (Slide 12 & 29).
         * Formula: (key.hashCode() & 0x7fffffff) % m
         *
         * @param key the key to hash
         * @return array index between 0 and m - 1
         */
        private int hash(Key key) {
            return (key.hashCode() & 0x7fffffff) % m;
        }

        /**
         * Resizes the hash table to the given capacity by rehashing all keys (Slide 34).
         *
         * @param capacity the new table capacity
         */
        private void resize(int capacity) {
            LinearProbingHashST<Key, Value> temp = new LinearProbingHashST<>(capacity);
            for (int i = 0; i < m; i++) {
                if (keys[i] != null) {
                    temp.put(keys[i], vals[i]);
                }
            }
            keys = temp.keys;
            vals = temp.vals;
            m    = temp.m;
        }

        /**
         * Returns the number of key-value pairs in this symbol table.
         *
         * @return the number of key-value pairs
         */
        public int size() {
            return n;
        }

        /**
         * Returns true if this symbol table is empty.
         *
         * @return {@code true} if empty, {@code false} otherwise
         */
        public boolean isEmpty() {
            return size() == 0;
        }

        /**
         * Returns true if this symbol table contains the specified key.
         *
         * @param key the key to check
         * @return {@code true} if key is present, {@code false} otherwise
         * @throws IllegalArgumentException if key is null
         */
        public boolean contains(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to contains() is null");
            }
            return get(key) != null;
        }

        /**
         * Returns the value associated with the specified key (Slide 27 & 29).
         *
         * @param key the search key
         * @return the value associated with key, or null if not found
         * @throws IllegalArgumentException if key is null
         */
        public Value get(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to get() is null");
            }
            for (int i = hash(key); keys[i] != null; i = (i + 1) % m) {
                if (key.equals(keys[i])) {
                    return vals[i];
                }
            }
            return null;
        }

        /**
         * Inserts the specified key-value pair into the symbol table (Slide 26, 30, 34).
         * Overwrites the old value if the key is already present.
         * Deletes the key if the specified value is null.
         *
         * @param key the key
         * @param val the value
         * @throws IllegalArgumentException if key is null
         */
        public void put(Key key, Value val) {
            if (key == null) {
                throw new IllegalArgumentException("first argument to put() is null");
            }
            if (val == null) {
                delete(key);
                return;
            }

            // Double table size if 50% full (N / M >= 1/2) (Slide 34)
            if (n >= m / 2) {
                resize(2 * m);
            }

            int i;
            for (i = hash(key); keys[i] != null; i = (i + 1) % m) {
                if (keys[i].equals(key)) {
                    vals[i] = val;
                    return;
                }
            }
            keys[i] = key;
            vals[i] = val;
            n++;
        }

        /**
         * Removes the specified key and its associated value from this symbol table (Slide 34 & 35).
         * Note: Cannot simply set array entry to null because doing so would break search
         * for keys in the same cluster! Must rehash all subsequent keys in the cluster.
         *
         * @param key the key to remove
         * @throws IllegalArgumentException if key is null
         */
        public void delete(Key key) {
            if (key == null) {
                throw new IllegalArgumentException("argument to delete() is null");
            }
            if (!contains(key)) {
                return;
            }

            // Find position i of key
            int i = hash(key);
            while (!key.equals(keys[i])) {
                i = (i + 1) % m;
            }

            // Delete key and associated value
            keys[i] = null;
            vals[i] = null;

            // Rehash all keys in same cluster to the right
            i = (i + 1) % m;
            while (keys[i] != null) {
                Key   keyToRehash = keys[i];
                Value valToRehash = vals[i];
                keys[i] = null;
                vals[i] = null;
                n--;
                put(keyToRehash, valToRehash);
                i = (i + 1) % m;
            }

            n--;

            // Halve size of array if it's 12.5% full or less (N / M <= 1/8) (Slide 34)
            if (n > 0 && n <= m / 8) {
                resize(m / 2);
            }
        }

        /**
         * Returns all keys in the symbol table as an Iterable.
         *
         * @return all keys in the symbol table
         */
        public Iterable<Key> keys() {
            List<Key> list = new ArrayList<>(n);
            for (int i = 0; i < m; i++) {
                if (keys[i] != null) {
                    list.add(keys[i]);
                }
            }
            return list;
        }

        @Override
        public Iterator<Key> iterator() {
            return keys().iterator();
        }
    }


    // =========================================================================
    // 3. MAIN METHOD (Test harness for verifying the implementations)
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("   DEMO: HASH TABLE IMPLEMENTATIONS (CHAPTER 3.4)");
        System.out.println("===============================================================");

        // Standard trace sequence from Slide 17 & 42:
        // S E A R C H E X A M P L E
        String[] traceKeys = {"S", "E", "A", "R", "C", "H", "E", "X", "A", "M", "P", "L", "E"};
        int[] traceVals    = { 0 ,  1 ,  2 ,  3 ,  4 ,  5 ,  6 ,  7 ,  8 ,  9 , 10 , 11 , 12 };

        System.out.println("\n--- 1. Testing SeparateChainingHashST ---");
        SeparateChainingHashST<String, Integer> scST = new SeparateChainingHashST<>();
        for (int i = 0; i < traceKeys.length; i++) {
            scST.put(traceKeys[i], traceVals[i]);
        }
        System.out.println("Size: " + scST.size()); // expected: 10
        System.out.print("Keys and values: ");
        for (String s : scST.keys()) {
            System.out.print(s + ":" + scST.get(s) + " ");
        }
        System.out.println();
        System.out.println("get('E'): " + scST.get("E")); // expected: 12
        System.out.println("get('A'): " + scST.get("A")); // expected: 8
        System.out.println("contains('X'): " + scST.contains("X")); // expected: true
        System.out.println("contains('Z'): " + scST.contains("Z")); // expected: false
        scST.delete("E");
        System.out.println("Size after deleting 'E': " + scST.size()); // expected: 9
        System.out.println("contains('E'): " + scST.contains("E")); // expected: false

        System.out.println("\n--- 2. Testing LinearProbingHashST ---");
        LinearProbingHashST<String, Integer> lpST = new LinearProbingHashST<>();
        for (int i = 0; i < traceKeys.length; i++) {
            lpST.put(traceKeys[i], traceVals[i]);
        }
        System.out.println("Size: " + lpST.size()); // expected: 10
        System.out.print("Keys and values: ");
        for (String s : lpST.keys()) {
            System.out.print(s + ":" + lpST.get(s) + " ");
        }
        System.out.println();
        System.out.println("get('E'): " + lpST.get("E")); // expected: 12
        System.out.println("get('A'): " + lpST.get("A")); // expected: 8
        System.out.println("contains('H'): " + lpST.contains("H")); // expected: true
        System.out.println("contains('Z'): " + lpST.contains("Z")); // expected: false
        lpST.delete("S");
        System.out.println("Size after deleting 'S': " + lpST.size()); // expected: 9
        System.out.println("contains('S'): " + lpST.contains("S")); // expected: false
        System.out.println("get('H') after deleting 'S': " + lpST.get("H")); // expected: 5
    }
}

// Package-private convenience classes for direct instantiation within the package
class SeparateChainingHashST<Key, Value> extends HashTable.SeparateChainingHashST<Key, Value> {
    public SeparateChainingHashST() {
        super();
    }

    public SeparateChainingHashST(int m) {
        super(m);
    }
}

class LinearProbingHashST<Key, Value> extends HashTable.LinearProbingHashST<Key, Value> {
    public LinearProbingHashST() {
        super();
    }

    public LinearProbingHashST(int capacity) {
        super(capacity);
    }
}
