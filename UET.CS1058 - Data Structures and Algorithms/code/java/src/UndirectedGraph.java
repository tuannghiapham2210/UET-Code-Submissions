//coded by Pham Tuan Nghia (25021912)
//QH-2025-I/CQ-I-CS2 (UET - VNU)

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Data Structures and Algorithms - Chapter 4.1: Undirected Graphs
 * Reference: Algorithms, 4th Edition by Robert Sedgewick and Kevin Wayne.
 *
 * Design Pattern (Decoupling):
 * Separate the Graph data type from graph-processing algorithms.
 * - Create a Graph object.
 * - Pass the Graph to a graph-processing routine (e.g., DepthFirstPaths, BreadthFirstPaths, CC).
 * - Query the graph-processing routine for information.
 *
 * This file provides implementations for the core Chapter 4.1 classes:
 * 1. Graph              : Adjacency-list representation of an undirected graph
 * 2. DepthFirstPaths    : Depth-First Search (DFS) for single-source paths
 * 3. BreadthFirstPaths  : Breadth-First Search (BFS) for single-source shortest paths
 * 4. CC                 : Connected Components in O(V + E) preprocessing, O(1) query
 * 5. Bipartite          : Two-colorability (bipartiteness) check using DFS
 * 6. Cycle              : Cycle detection in an undirected graph using DFS
 */
public class UndirectedGraph {

    // =========================================================================
    // 1. UNDIRECTED GRAPH DATA TYPE (Adjacency-List Representation)
    // =========================================================================

    /**
     * Undirected graph of vertices named 0 through V - 1.
     * Supports parallel edges and self-loops.
     *
     * Performance (Adjacency-List Representation):
     * - Space              : O(E + V)
     * - addEdge(v, w)      : O(1)
     * - check edge v-w     : O(degree(v))
     * - iterate over adj(v): O(degree(v))
     */
    public static class Graph {
        private final int V;          // number of vertices
        private int E;                // number of edges
        private List<Integer>[] adj;  // adjacency lists

        /**
         * Initializes an empty undirected graph with V vertices and 0 edges.
         *
         * @param V number of vertices
         * @throws IllegalArgumentException if V < 0
         */
        @SuppressWarnings("unchecked")
        public Graph(int V) {
            if (V < 0) {
                throw new IllegalArgumentException("Number of vertices must be non-negative");
            }
            this.V = V;
            this.E = 0;
            this.adj = (List<Integer>[]) new List[V];
            for (int v = 0; v < V; v++) {
                adj[v] = new ArrayList<>();
            }
        }

        /**
         * Initializes a graph from a Scanner input stream.
         * Format:
         * - First integer: number of vertices V
         * - Second integer: number of edges E
         * - Followed by E pairs of integers (v, w) representing undirected edges
         *
         * @param in the input Scanner
         * @throws IllegalArgumentException if in is null or format/values are invalid
         */
        @SuppressWarnings("unchecked")
        public Graph(Scanner in) {
            if (in == null) {
                throw new IllegalArgumentException("argument is null");
            }
            this.V = in.nextInt();
            if (this.V < 0) {
                throw new IllegalArgumentException("Number of vertices must be non-negative");
            }
            this.adj = (List<Integer>[]) new List[this.V];
            for (int v = 0; v < this.V; v++) {
                adj[v] = new ArrayList<>();
            }
            int edges = in.nextInt();
            if (edges < 0) {
                throw new IllegalArgumentException("Number of edges must be non-negative");
            }
            this.E = 0;
            for (int i = 0; i < edges; i++) {
                int v = in.nextInt();
                int w = in.nextInt();
                addEdge(v, w);
            }
        }

        /**
         * Validates that vertex v is within [0, V - 1].
         *
         * @param v the vertex index
         * @throws IllegalArgumentException unless 0 <= v < V
         */
        private void validateVertex(int v) {
            if (v < 0 || v >= V) {
                throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
            }
        }

        /**
         * Returns the number of vertices in this graph.
         *
         * @return the number of vertices V
         */
        public int V() {
            return V;
        }

        /**
         * Returns the number of edges in this graph.
         *
         * @return the number of edges E
         */
        public int E() {
            return E;
        }

        /**
         * Adds the undirected edge v-w to this graph.
         * Adds w to v's adjacency list and v to w's adjacency list, then increments E.
         *
         * @param v one vertex in the edge
         * @param w the other vertex in the edge
         * @throws IllegalArgumentException unless both 0 <= v < V and 0 <= w < V
         */
        public void addEdge(int v, int w) {
            validateVertex(v);
            validateVertex(w);
            E++;
            adj[v].add(w);
            adj[w].add(v);
        }

        /**
         * Returns the vertices adjacent to vertex v.
         *
         * @param v the vertex
         * @return an Iterable of vertices adjacent to v
         * @throws IllegalArgumentException unless 0 <= v < V
         */
        public Iterable<Integer> adj(int v) {
            validateVertex(v);
            return adj[v];
        }

        /**
         * Returns the degree of vertex v.
         *
         * @param v the vertex
         * @return the degree of vertex v
         * @throws IllegalArgumentException unless 0 <= v < V
         */
        public int degree(int v) {
            validateVertex(v);
            return adj[v].size();
        }

        /**
         * Returns a string representation of this graph (V vertices, E edges, and each adjacency list).
         *
         * @return string representation of the graph
         */
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(V).append(" vertices, ").append(E).append(" edges\n");
            for (int v = 0; v < V; v++) {
                sb.append(v).append(": ");
                for (int w : adj[v]) {
                    sb.append(w).append(" ");
                }
                sb.append("\n");
            }
            return sb.toString();
        }

        // ---------------------------------------------------------------------
        // Typical Graph-Processing Static Utility Methods (Chapter 4.1)
        // ---------------------------------------------------------------------

        /**
         * Computes the degree of vertex v in graph G.
         *
         * @param G the graph
         * @param v the vertex
         * @return the degree of v
         */
        public static int degree(Graph G, int v) {
            int degree = 0;
            for (int w : G.adj(v)) {
                degree++;
            }
            return degree;
        }

        /**
         * Computes the maximum degree among all vertices in graph G.
         *
         * @param G the graph
         * @return maximum degree in G
         */
        public static int maxDegree(Graph G) {
            int max = 0;
            for (int v = 0; v < G.V(); v++) {
                if (degree(G, v) > max) {
                    max = degree(G, v);
                }
            }
            return max;
        }

        /**
         * Computes the average degree of graph G (2.0 * E / V).
         *
         * @param G the graph
         * @return average degree of G
         */
        public static double avgDegree(Graph G) {
            if (G.V() == 0) {
                return 0.0;
            }
            return 2.0 * G.E() / G.V();
        }

        /**
         * Counts the number of self-loops in graph G.
         * Note: Each self-loop v-v appears twice in adj(v) when added via addEdge(v, v).
         *
         * @param G the graph
         * @return number of self-loops
         */
        public static int numberOfSelfLoops(Graph G) {
            int count = 0;
            for (int v = 0; v < G.V(); v++) {
                for (int w : G.adj(v)) {
                    if (v == w) {
                        count++;
                    }
                }
            }
            return count / 2;
        }
    }


    // =========================================================================
    // 2. DEPTH-FIRST SEARCH (DepthFirstPaths)
    // =========================================================================

    /**
     * Depth-First Search (DFS) to find paths from a source vertex s to every other
     * vertex in an undirected graph G.
     *
     * Goal: Systematically traverse a graph (Tremaux maze exploration).
     * Performance:
     * - Constructor (preprocessing): O(V + E) in the worst case
     * - hasPathTo(v)               : O(1)
     * - pathTo(v)                  : O(length of path)
     */
    public static class DepthFirstPaths {
        private boolean[] marked;  // marked[v] = is there an s-v path?
        private int[] edgeTo;      // edgeTo[v] = last vertex on known path from s to v
        private final int s;       // source vertex

        /**
         * Computes a path between source vertex s and every other vertex in graph G.
         *
         * @param G the graph
         * @param s the source vertex
         */
        public DepthFirstPaths(Graph G, int s) {
            this.s = s;
            edgeTo = new int[G.V()];
            marked = new boolean[G.V()];
            validateVertex(s);
            dfs(G, s);
        }

        private void validateVertex(int v) {
            int V = marked.length;
            if (v < 0 || v >= V) {
                throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
            }
        }

        /**
         * Recursive DFS starting from vertex v.
         *
         * @param G the graph
         * @param v the current vertex
         */
        private void dfs(Graph G, int v) {
            marked[v] = true;
            for (int w : G.adj(v)) {
                if (!marked[w]) {
                    edgeTo[w] = v;
                    dfs(G, w);
                }
            }
        }

        /**
         * Is there a path between the source vertex s and vertex v?
         *
         * @param v the target vertex
         * @return {@code true} if there is a path, {@code false} otherwise
         */
        public boolean hasPathTo(int v) {
            validateVertex(v);
            return marked[v];
        }

        /**
         * Returns a path between the source vertex s and vertex v, or null if no such path.
         *
         * @param v the target vertex
         * @return the sequence of vertices on an s-v path as an Iterable, or null if unreachable
         */
        public Iterable<Integer> pathTo(int v) {
            validateVertex(v);
            if (!hasPathTo(v)) {
                return null;
            }
            Deque<Integer> path = new ArrayDeque<>();
            for (int x = v; x != s; x = edgeTo[x]) {
                path.push(x);
            }
            path.push(s);
            return path;
        }
    }


    // =========================================================================
    // 3. BREADTH-FIRST SEARCH (BreadthFirstPaths)
    // =========================================================================

    /**
     * Breadth-First Search (BFS) to find shortest paths (fewest number of edges)
     * from a source vertex s to every other vertex in an undirected graph G.
     *
     * Performance:
     * - Constructor (preprocessing): O(V + E) in the worst case
     * - hasPathTo(v), distTo(v)    : O(1)
     * - pathTo(v)                  : O(length of shortest path)
     */
    public static class BreadthFirstPaths {
        private static final int INFINITY = Integer.MAX_VALUE;

        private boolean[] marked;  // marked[v] = is there an s-v path?
        private int[] edgeTo;      // edgeTo[v] = previous vertex on shortest s-v path
        private int[] distTo;      // distTo[v] = number of edges on shortest s-v path
        private final int s;       // source vertex

        /**
         * Computes the shortest path between source vertex s and every other vertex in graph G.
         *
         * @param G the graph
         * @param s the source vertex
         */
        public BreadthFirstPaths(Graph G, int s) {
            this.s = s;
            marked = new boolean[G.V()];
            distTo = new int[G.V()];
            edgeTo = new int[G.V()];
            Arrays.fill(distTo, INFINITY);
            validateVertex(s);
            bfs(G, s);
        }

        private void validateVertex(int v) {
            int V = marked.length;
            if (v < 0 || v >= V) {
                throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
            }
        }

        /**
         * Iterative BFS starting from source vertex s using a FIFO queue.
         *
         * @param G the graph
         * @param s the source vertex
         */
        private void bfs(Graph G, int s) {
            Queue<Integer> q = new ArrayDeque<>();
            distTo[s] = 0;
            marked[s] = true;
            q.offer(s);

            while (!q.isEmpty()) {
                int v = q.poll();
                for (int w : G.adj(v)) {
                    if (!marked[w]) {
                        edgeTo[w] = v;
                        distTo[w] = distTo[v] + 1;
                        marked[w] = true;
                        q.offer(w);
                    }
                }
            }
        }

        /**
         * Is there a path between the source vertex s and vertex v?
         *
         * @param v the target vertex
         * @return {@code true} if there is a path, {@code false} otherwise
         */
        public boolean hasPathTo(int v) {
            validateVertex(v);
            return marked[v];
        }

        /**
         * Returns the number of edges in a shortest path between source vertex s and vertex v.
         *
         * @param v the target vertex
         * @return the shortest distance from s to v, or Integer.MAX_VALUE if unreachable
         */
        public int distTo(int v) {
            validateVertex(v);
            return distTo[v];
        }

        /**
         * Returns a shortest path between source vertex s and vertex v, or null if no such path.
         *
         * @param v the target vertex
         * @return the sequence of vertices on a shortest s-v path as an Iterable, or null if unreachable
         */
        public Iterable<Integer> pathTo(int v) {
            validateVertex(v);
            if (!hasPathTo(v)) {
                return null;
            }
            Deque<Integer> path = new ArrayDeque<>();
            for (int x = v; distTo[x] != 0; x = edgeTo[x]) {
                path.push(x);
            }
            path.push(s);
            return path;
        }
    }


    // =========================================================================
    // 4. CONNECTED COMPONENTS (CC)
    // =========================================================================

    /**
     * Computes connected components of an undirected graph G using DFS.
     *
     * Relation "is connected to" is an equivalence relation:
     * - Reflexive  : v is connected to v.
     * - Symmetric  : if v is connected to w, then w is connected to v.
     * - Transitive : if v is connected to w and w is connected to x, then v is connected to x.
     *
     * Performance:
     * - Constructor (preprocessing): O(V + E)
     * - connected(v, w), id(v), count(), size(v): O(1)
     */
    public static class CC {
        private boolean[] marked;  // marked[v] = has vertex v been marked?
        private int[] id;          // id[v] = id of connected component containing v
        private int[] size;        // size[id] = number of vertices in component id
        private int count;         // number of connected components

        /**
         * Computes the connected components of the undirected graph G.
         *
         * @param G the undirected graph
         */
        public CC(Graph G) {
            marked = new boolean[G.V()];
            id = new int[G.V()];
            size = new int[G.V()];
            count = 0;
            for (int v = 0; v < G.V(); v++) {
                if (!marked[v]) {
                    dfs(G, v);
                    count++;
                }
            }
        }

        private void validateVertex(int v) {
            int V = marked.length;
            if (v < 0 || v >= V) {
                throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
            }
        }

        /**
         * Marks all vertices in the same connected component as v and assigns them id = count.
         *
         * @param G the graph
         * @param v the current vertex
         */
        private void dfs(Graph G, int v) {
            marked[v] = true;
            id[v] = count;
            size[count]++;
            for (int w : G.adj(v)) {
                if (!marked[w]) {
                    dfs(G, w);
                }
            }
        }

        /**
         * Returns the component identifier of the connected component containing vertex v.
         *
         * @param v the vertex
         * @return component id (between 0 and count() - 1)
         */
        public int id(int v) {
            validateVertex(v);
            return id[v];
        }

        /**
         * Returns the number of vertices in the connected component containing vertex v.
         *
         * @param v the vertex
         * @return size of the component containing v
         */
        public int size(int v) {
            validateVertex(v);
            return size[id[v]];
        }

        /**
         * Returns the total number of connected components in the graph.
         *
         * @return number of connected components
         */
        public int count() {
            return count;
        }

        /**
         * Returns true if vertices v and w are in the same connected component.
         *
         * @param v one vertex
         * @param w the other vertex
         * @return {@code true} if v and w are connected, {@code false} otherwise
         */
        public boolean connected(int v, int w) {
            validateVertex(v);
            validateVertex(w);
            return id[v] == id[w];
        }
    }


    // =========================================================================
    // 5. BIPARTITE CHECK (Two-Colorability via DFS)
    // =========================================================================

    /**
     * Determines whether an undirected graph G is bipartite (2-colorable).
     * A graph is bipartite iff its vertices can be partitioned into two sets such that
     * every edge connects a vertex in one set to a vertex in the other set (no odd-length cycles).
     *
     * Performance: O(V + E)
     */
    public static class Bipartite {
        private boolean isBipartite; // is the graph bipartite?
        private boolean[] color;     // color[v] gives vertices on one side of bipartition
        private boolean[] marked;    // marked[v] = true iff v has been visited in DFS

        /**
         * Determines whether the undirected graph G is bipartite.
         *
         * @param G the graph
         */
        public Bipartite(Graph G) {
            isBipartite = true;
            color = new boolean[G.V()];
            marked = new boolean[G.V()];
            for (int v = 0; v < G.V(); v++) {
                if (!marked[v]) {
                    dfs(G, v);
                }
            }
        }

        private void validateVertex(int v) {
            int V = marked.length;
            if (v < 0 || v >= V) {
                throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
            }
        }

        /**
         * Recursive DFS to 2-color the component containing vertex v.
         * If an already-marked neighbor w has the same color as v, set isBipartite = false.
         *
         * @param G the graph
         * @param v the current vertex
         */
        private void dfs(Graph G, int v) {
            marked[v] = true;
            for (int w : G.adj(v)) {
                if (!isBipartite) {
                    return;
                }
                if (!marked[w]) {
                    color[w] = !color[v];
                    dfs(G, w);
                } else if (color[w] == color[v]) {
                    isBipartite = false;
                }
            }
        }

        /**
         * Returns true if the graph is bipartite.
         *
         * @return {@code true} if bipartite, {@code false} otherwise
         */
        public boolean isBipartite() {
            return isBipartite;
        }

        /**
         * Returns the side of the bipartition that vertex v is on.
         *
         * @param v the vertex
         * @return the color (true/false) of vertex v
         * @throws UnsupportedOperationException if this graph is not bipartite
         */
        public boolean color(int v) {
            validateVertex(v);
            if (!isBipartite) {
                throw new UnsupportedOperationException("graph is not bipartite");
            }
            return color[v];
        }
    }


    // =========================================================================
    // 6. CYCLE DETECTION (Cycle via DFS)
    // =========================================================================

    /**
     * Determines whether an undirected graph G has a cycle using DFS.
     * Handles self-loops, parallel edges, and general cycles.
     *
     * Performance: O(V + E)
     */
    public static class Cycle {
        private boolean[] marked;
        private int[] edgeTo;
        private Deque<Integer> cycle; // stores vertices on a detected cycle (null if acyclic)

        /**
         * Determines whether the undirected graph G has a cycle and, if so, finds such a cycle.
         *
         * @param G the undirected graph
         */
        public Cycle(Graph G) {
            if (hasSelfLoop(G)) {
                return;
            }
            if (hasParallelEdges(G)) {
                return;
            }
            marked = new boolean[G.V()];
            edgeTo = new int[G.V()];
            for (int v = 0; v < G.V(); v++) {
                if (!marked[v]) {
                    dfs(G, -1, v);
                }
            }
        }

        // Checks if graph has a self-loop v-v
        private boolean hasSelfLoop(Graph G) {
            for (int v = 0; v < G.V(); v++) {
                for (int w : G.adj(v)) {
                    if (v == w) {
                        cycle = new ArrayDeque<>();
                        cycle.push(v);
                        cycle.push(v);
                        return true;
                    }
                }
            }
            return false;
        }

        // Checks if graph has two parallel edges between the same pair of vertices
        private boolean hasParallelEdges(Graph G) {
            marked = new boolean[G.V()];
            for (int v = 0; v < G.V(); v++) {
                for (int w : G.adj(v)) {
                    if (marked[w]) {
                        cycle = new ArrayDeque<>();
                        cycle.push(v);
                        cycle.push(w);
                        cycle.push(v);
                        return true;
                    }
                    marked[w] = true;
                }
                for (int w : G.adj(v)) {
                    marked[w] = false;
                }
            }
            return false;
        }

        /**
         * Recursive DFS to detect a cycle.
         *
         * @param G the graph
         * @param u the parent vertex from which DFS arrived at v (-1 for root)
         * @param v the current vertex
         */
        private void dfs(Graph G, int u, int v) {
            marked[v] = true;
            for (int w : G.adj(v)) {
                if (cycle != null) {
                    return;
                }
                if (!marked[w]) {
                    edgeTo[w] = v;
                    dfs(G, v, w);
                } else if (w != u) {
                    cycle = new ArrayDeque<>();
                    for (int x = v; x != w; x = edgeTo[x]) {
                        cycle.push(x);
                    }
                    cycle.push(w);
                    cycle.push(v);
                }
            }
        }

        /**
         * Returns true if the graph G has a cycle.
         *
         * @return {@code true} if the graph has a cycle, {@code false} otherwise
         */
        public boolean hasCycle() {
            return cycle != null;
        }

        /**
         * Returns a cycle in the graph G, or null if the graph is acyclic.
         *
         * @return a cycle as an Iterable of vertices, or null if no cycle exists
         */
        public Iterable<Integer> cycle() {
            return cycle;
        }
    }


    // =========================================================================
    // 7. MAIN METHOD (Test harness using tinyG.txt from Sedgewick & Wayne)
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("   DEMO: UNDIRECTED GRAPHS IMPLEMENTATION (CHAPTER 4.1)");
        System.out.println("===============================================================");

        // Classic tinyG.txt from Algorithms, 4th Edition (13 vertices, 13 edges, 3 components):
        // Component 0: {0, 1, 2, 3, 4, 5, 6}
        // Component 1: {7, 8}
        // Component 2: {9, 10, 11, 12}
        Graph G = new Graph(13);
        int[][] edges = {
            {0, 5}, {4, 3}, {0, 1}, {9, 12}, {6, 4}, {5, 4},
            {0, 2}, {11, 12}, {9, 10}, {0, 6}, {7, 8}, {9, 11}, {5, 3}
        };
        for (int[] e : edges) {
            G.addEdge(e[0], e[1]);
        }

        System.out.println("\n--- 1. Graph Representation & Utilities ---");
        System.out.print(G);
        System.out.println("degree(0): " + Graph.degree(G, 0));         // expected: 4
        System.out.println("maxDegree: " + Graph.maxDegree(G));         // expected: 4
        System.out.printf("avgDegree: %.2f%n", Graph.avgDegree(G));     // expected: 2.00
        System.out.println("selfLoops: " + Graph.numberOfSelfLoops(G)); // expected: 0

        System.out.println("\n--- 2. DepthFirstPaths (source = 0) ---");
        DepthFirstPaths dfs = new DepthFirstPaths(G, 0);
        for (int v = 0; v < G.V(); v++) {
            if (dfs.hasPathTo(v)) {
                System.out.print("0 to " + v + ": ");
                for (int x : dfs.pathTo(v)) {
                    System.out.print(x == 0 ? x : "-" + x);
                }
                System.out.println();
            } else {
                System.out.println("0 to " + v + ": not connected");
            }
        }

        System.out.println("\n--- 3. BreadthFirstPaths (source = 0) ---");
        BreadthFirstPaths bfs = new BreadthFirstPaths(G, 0);
        for (int v = 0; v < G.V(); v++) {
            if (bfs.hasPathTo(v)) {
                System.out.print("0 to " + v + " (dist=" + bfs.distTo(v) + "): ");
                for (int x : bfs.pathTo(v)) {
                    System.out.print(x == 0 ? x : "-" + x);
                }
                System.out.println();
            } else {
                System.out.println("0 to " + v + ": not connected");
            }
        }

        System.out.println("\n--- 4. Connected Components (CC) ---");
        CC cc = new CC(G);
        System.out.println("Number of components: " + cc.count());            // expected: 3
        System.out.println("connected(0, 4): " + cc.connected(0, 4));         // expected: true
        System.out.println("connected(0, 7): " + cc.connected(0, 7));         // expected: false
        System.out.println("size of component containing 9: " + cc.size(9));  // expected: 4

        System.out.println("\n--- 5. Bipartite Check ---");
        Bipartite bp = new Bipartite(G);
        System.out.println("isBipartite(tinyG): " + bp.isBipartite());        // expected: false

        // Test a bipartite graph (square cycle 0-1-2-3-0)
        Graph bipG = new Graph(4);
        bipG.addEdge(0, 1);
        bipG.addEdge(1, 2);
        bipG.addEdge(2, 3);
        bipG.addEdge(3, 0);
        Bipartite bp2 = new Bipartite(bipG);
        System.out.println("isBipartite(C4): " + bp2.isBipartite());          // expected: true

        System.out.println("\n--- 6. Cycle Detection ---");
        Cycle finder = new Cycle(G);
        System.out.println("hasCycle(tinyG): " + finder.hasCycle());          // expected: true
        if (finder.hasCycle()) {
            System.out.print("Cycle found: ");
            for (int v : finder.cycle()) {
                System.out.print(v + " ");
            }
            System.out.println();
        }
    }
}

// Package-private convenience classes for direct instantiation within the package
class Graph extends UndirectedGraph.Graph {
    public Graph(int V) {
        super(V);
    }

    public Graph(Scanner in) {
        super(in);
    }
}

class DepthFirstPaths extends UndirectedGraph.DepthFirstPaths {
    public DepthFirstPaths(UndirectedGraph.Graph G, int s) {
        super(G, s);
    }
}

class BreadthFirstPaths extends UndirectedGraph.BreadthFirstPaths {
    public BreadthFirstPaths(UndirectedGraph.Graph G, int s) {
        super(G, s);
    }
}

class CC extends UndirectedGraph.CC {
    public CC(UndirectedGraph.Graph G) {
        super(G);
    }
}

class Bipartite extends UndirectedGraph.Bipartite {
    public Bipartite(UndirectedGraph.Graph G) {
        super(G);
    }
}

class Cycle extends UndirectedGraph.Cycle {
    public Cycle(UndirectedGraph.Graph G) {
        super(G);
    }
}
