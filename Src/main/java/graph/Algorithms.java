package graph;

import graph.matrix.MatrixGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.function.BinaryOperator;
import java.util.*;

/**
 *
 * @author DEI-ISEP
 *
 */
public class Algorithms {

    /** Performs breadth-first search of a Graph starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex that will be the source of the search
     * @return a LinkedList with the vertices of breadth-first search
     */
    public static <V, E> LinkedList<V> BreadthFirstSearch(Graph<V, E> g, V vert) {
        if (!g.validVertex(vert)) return null;

        LinkedList<V> qbfs = new LinkedList<>(); // Stores the visit order (result)
        LinkedList<V> aux = new LinkedList<>();  // Queue for the algorithm
        boolean[] visited = new boolean[g.numVertices()];

        qbfs.add(vert);
        aux.add(vert);

        int vKey = g.key(vert);
        if (vKey != -1) visited[vKey] = true;

        while (!aux.isEmpty()) {
            V v = aux.removeFirst(); // Dequeue

            for (V adj : g.adjVertices(v)) {
                vKey = g.key(adj);
                if (vKey != -1 && !visited[vKey]) {
                    qbfs.add(adj);
                    aux.add(adj); // Enqueue
                    visited[vKey] = true;
                }
            }
        }
        return qbfs;
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vOrig vertex of graph g that will be the source of the search
     * @param visited set of previously visited vertices
     * @param qdfs return LinkedList with vertices of depth-first search
     */
    private static <V, E> void DepthFirstSearch(Graph<V, E> g, V vOrig, boolean[] visited, LinkedList<V> qdfs) {
        int vKey = g.key(vOrig);

        if (vKey != -1) {
            visited[vKey] = true;
            qdfs.add(vOrig);

            for (V vAdj : g.adjVertices(vOrig)) {
                vKey = g.key(vAdj);
                if (vKey != -1 && !visited[vKey]) {
                    DepthFirstSearch(g, vAdj, visited, qdfs);
                }
            }
        }
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex of graph g that will be the source of the search

     * @return a LinkedList with the vertices of depth-first search
     */
    public static <V, E> LinkedList<V> DepthFirstSearch(Graph<V, E> g, V vert) {
        if (!g.validVertex(vert)) return null;

        LinkedList<V> qdfs = new LinkedList<>();
        boolean[] visited = new boolean[g.numVertices()];

        DepthFirstSearch(g, vert, visited, qdfs);

        return qdfs;
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g       Graph instance
     * @param vOrig   Vertex that will be the source of the path
     * @param vDest   Vertex that will be the end of the path
     * @param visited set of discovered vertices
     * @param path    stack with vertices of the current path (the path is in reverse order)
     * @param paths   ArrayList with all the paths (in correct order)
     */
    private static <V, E> void allPaths(Graph<V, E> g, V vOrig, V vDest, boolean[] visited,
                                        LinkedList<V> path, ArrayList<LinkedList<V>> paths) {

        int vKey = g.key(vOrig);
        if (vKey != -1) visited[vKey] = true; // Mark as visited on the way down
        path.add(vOrig);

        if (vOrig.equals(vDest)) {
            // Path found, store a copy
            paths.add(new LinkedList<>(path));
        } else {
            for (V vAdj : g.adjVertices(vOrig)) {
                int adjKey = g.key(vAdj);
                if (adjKey != -1 && !visited[adjKey]) {
                    allPaths(g, vAdj, vDest, visited, path, paths);
                }
            }
        }

        // Backtracking: Unmark as visited on the way up to allow other paths to pass here
        if (vKey != -1) visited[vKey] = false;
        path.removeLast();
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g     Graph instance
     * @param vOrig information of the Vertex origin
     * @param vDest information of the Vertex destination
     * @return paths ArrayList with all paths from vOrig to vDest
     */
    public static <V, E> ArrayList<LinkedList<V>> allPaths(Graph<V, E> g, V vOrig, V vDest) {
        if (!g.validVertex(vOrig) || !g.validVertex(vDest)) return null;

        ArrayList<LinkedList<V>> paths = new ArrayList<>();
        LinkedList<V> path = new LinkedList<>();
        boolean[] visited = new boolean[g.numVertices()];

        allPaths(g, vOrig, vDest, visited, path, paths);

        return paths;
    }

    /**
     * Computes shortest-path distance from a source vertex to all reachable
     * vertices of a graph g with non-negative edge weights
     * This implementation uses Dijkstra's algorithm
     *
     * @param g        Graph instance
     * @param vOrig    Vertex that will be the source of the path
     * @param visited  set of previously visited vertices
     * @param pathKeys minimum path vertices keys
     * @param dist     minimum distances
     */
    private static <V, E> void shortestPathDijkstra(Graph<V, E> g, V vOrig,
                                                    Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                                    boolean[] visited, V [] pathKeys, E [] dist) {

            int n = g.numVertices();

            for (int i = 0; i < n; i++) {
                visited[i] = false;
                dist[i] = null;      // null means "infinite / unreachable"
                pathKeys[i] = null;
            }

            int vOrigKey = g.key(vOrig);
            if (vOrigKey == -1) return;

            dist[vOrigKey] = zero;

            while (true) {
                // pick the unvisited vertex with the smallest distance
                int vKey = -1;
                E minDist = null;

                for (int i = 0; i < n; i++) {
                    if (!visited[i] && dist[i] != null) {
                        if (minDist == null || ce.compare(dist[i], minDist) < 0) {
                            minDist = dist[i];
                            vKey = i;
                        }
                    }
                }

                if (vKey == -1) break; // no more reachable vertices

                visited[vKey] = true;
                V v = g.vertex(vKey);

                // relax outgoing edges
                for (Edge<V, E> e : g.outgoingEdges(v)) {
                    V w = e.getVDest();
                    int wKey = g.key(w);

                    if (wKey == -1 || visited[wKey]) continue;

                    E cand = sum.apply(dist[vKey], e.getWeight());

                    if (dist[wKey] == null || ce.compare(cand, dist[wKey]) < 0) {
                        dist[wKey] = cand;
                        pathKeys[wKey] = v;
                    }
                }
            }
        }





    /** Shortest-path between two vertices
     *
     * @param g graph
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param shortPath returns the vertices which make the shortest path
     * @return if vertices exist in the graph and are connected, true, false otherwise
     */
    public static <V, E> E shortestPath(Graph<V, E> g, V vOrig, V vDest,
        Comparator<E> ce, BinaryOperator<E> sum, E zero,
        LinkedList<V> shortPath) {

        if (shortPath == null) throw new IllegalArgumentException("shortPath list must not be null");
        shortPath.clear();

        if (g == null || vOrig == null || vDest == null) return null;
        if (!g.validVertex(vOrig) || !g.validVertex(vDest)) return null;

        int n = g.numVertices();
        boolean[] visited = new boolean[n];

        V[] pathKeys = (V[]) new Object[n];


        E[] dist = (E[]) new Object[n];

        shortestPathDijkstra(g, vOrig, ce, sum, zero, visited, pathKeys, dist);

        int vDestKey = g.key(vDest);
        if (vDestKey == -1 || dist[vDestKey] == null) return null;

        getPath(g, vOrig, vDest, pathKeys, shortPath);
        return dist[vDestKey];
    }


    /** Shortest-path between a vertex and all other vertices
     *
     * @param g graph
     * @param vOrig start vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param paths returns all the minimum paths
     * @param dists returns the corresponding minimum distances
     * @return if vOrig exists in the graph true, false otherwise
     */
    public static <V, E> boolean shortestPaths(Graph<V, E> g, V vOrig,
        Comparator<E> ce, BinaryOperator<E> sum, E zero,
        ArrayList<LinkedList<V>> paths, ArrayList<E> dists) {

        if (paths == null || dists == null)
            throw new IllegalArgumentException("paths and dists must not be null");

        paths.clear();
        dists.clear();

        if (g == null || vOrig == null) return false;
        if (!g.validVertex(vOrig)) return false;

        int n = g.numVertices();
        boolean[] visited = new boolean[n];

        V[] pathKeys = (V[]) new Object[n];

        E[] dist = (E[]) new Object[n];

        // Run Dijkstra from vOrig
        shortestPathDijkstra(g, vOrig, ce, sum, zero, visited, pathKeys, dist);

        // Ensure paths/dists are aligned with vertex keys [0..n-1]
        for (int i = 0; i < n; i++) {
            paths.add(new LinkedList<>()); // empty path by default
            dists.add(null);               // null distance = unreachable
        }

        // Fill results by vertex key
        for (V vDest : g.vertices()) {
            int vKey = g.key(vDest);
            if (vKey < 0) continue;

            if (dist[vKey] != null) {
                LinkedList<V> path = new LinkedList<>();
                getPath(g, vOrig, vDest, pathKeys, path); // builds in correct order
                paths.set(vKey, path);
                dists.set(vKey, dist[vKey]);
            }
        }

        return true;
    }



    /**
     * Extracts from pathKeys the minimum path between voInf and vdInf
     * The path is constructed from the end to the beginning
     *
     * @param g        Graph instance
     * @param vOrig    information of the Vertex origin
     * @param vDest    information of the Vertex destination
     * @param pathKeys minimum path vertices keys
     * @param path     stack with the minimum path (correct order)
     */
    private static <V, E> void getPath(Graph<V, E> g, V vOrig, V vDest,
        V[] pathKeys, LinkedList<V> path) {

        path.clear();

        if (vOrig == null || vDest == null) return;
        if (!g.validVertex(vOrig) || !g.validVertex(vDest)) return;

        V current = vDest;
        path.addFirst(current);

        while (!current.equals(vOrig)) {
            int key = g.key(current);
            V prev = pathKeys[key];

            if (prev == null) {          // no path
                path.clear();
                return;
            }

            current = prev;
            path.addFirst(current);
        }
    }


    /** Calculates the minimum distance graph using Floyd-Warshall
     * 
     * @param g initial graph
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @return the minimum distance graph
     */
    public static <V,E> MatrixGraph<V,E> minDistGraph(Graph <V,E> g, Comparator<E> ce, BinaryOperator<E> sum) {
        int n = g.numVertices();
        if (n == 0) return null;

        // 1. Create new graph (Matrix) which will contain the Transitive Closure / Min Distances
        MatrixGraph<V, E> newGraph = new MatrixGraph<>(g.isDirected(), n);

        // Copy vertices
        for (V v : g.vertices()) {
            newGraph.addVertex(v);
        }

        // 2. Initialize matrix with existing direct edges
        for (V i : g.vertices()) {
            for (V j : g.vertices()) {
                if (i.equals(j)) continue;

                Edge<V, E> e = g.edge(i, j);
                if (e != null) {
                    newGraph.addEdge(i, j, e.getWeight());
                }
            }
        }

        // 3. Floyd-Warshall Algorithm (3 Nested Loops)
        // k = intermediate vertex
        for (V k : g.vertices()) {
            // i = source vertex
            for (V i : g.vertices()) {
                if (i.equals(k)) continue;

                // j = destination vertex
                for (V j : g.vertices()) {
                    if (j.equals(i) || j.equals(k)) continue;

                    Edge<V, E> edgeIK = newGraph.edge(i, k);
                    Edge<V, E> edgeKJ = newGraph.edge(k, j);
                    Edge<V, E> edgeIJ = newGraph.edge(i, j);

                    // If path i->k AND path k->j exist
                    if (edgeIK != null && edgeKJ != null) {
                        E distViaK = sum.apply(edgeIK.getWeight(), edgeKJ.getWeight());

                        // If no direct path i->j exists OR path via K is shorter
                        if (edgeIJ == null || ce.compare(distViaK, edgeIJ.getWeight()) < 0) {
                            newGraph.addEdge(i, j, distViaK);
                        }
                    }
                }
            }
        }

        return newGraph;
    }

    /**
     * Computes the Minimum Spanning Tree (MST) of a graph using Kruskal's algorithm.
     * <p>
     * This method creates a minimal backbone network that connects all vertices
     * with the minimum total edge weight, without forming cycles.
     * </p>
     * <b>Time Complexity:</b> O(E log E), where E is the number of edges.
     *
     * @param <V> the type of the vertices
     * @param <E> the type of the edge weights
     * @param g   the original graph (e.g., the rail network)
     * @param ce  the comparator for edge weights (to sort edges by distance/cost)
     * @return a new Graph representing the Minimum Spanning Tree (MST)
     */
    public static <V, E> Graph<V, E> kruskal(Graph<V, E> g, Comparator<E> ce) {

        if (g == null) {
            return null;
        }
        // 1. Create a new empty undirected graph for the MST
        MatrixGraph<V, E> mst = new MatrixGraph<>(false, g.numVertices());

        // Add all vertices from the original graph to the MST
        for (V v : g.vertices()) {
            mst.addVertex(v);
        }

        // 2. Retrieve all edges and sort them by weight in ascending order
        ArrayList<Edge<V, E>> edges = new ArrayList<>(g.edges());
        edges.sort((e1, e2) -> ce.compare(e1.getWeight(), e2.getWeight()));

        // 3. Initialize Union-Find structure to detect cycles
        // The 'parent' array stores the representative (root) of the set for each vertex index
        int[] parent = new int[g.numVertices()];
        for (int i = 0; i < parent.length; i++) {
            parent[i] = i; // Initially, every vertex is its own parent
        }

        // 4. Iterate through the sorted edges
        for (Edge<V, E> edge : edges) {
            // Get the integer keys (indices) of the source and destination vertices
            int vOrigKey = g.key(edge.getVOrig());
            int vDestKey = g.key(edge.getVDest());

            // Find the root of the sets to which the vertices belong
            int rootOrig = find(parent, vOrigKey);
            int rootDest = find(parent, vDestKey);

            // If roots are different, the vertices are in different sets (no cycle)
            if (rootOrig != rootDest) {
                // Add the edge to the MST
                mst.addEdge(edge.getVOrig(), edge.getVDest(), edge.getWeight());
                // Union the two sets
                parent[rootOrig] = rootDest;
            }
        }

        return mst;
    }

    /**
     * Helper method for the Union-Find algorithm.
     * Finds the representative (root) of the set that element 'i' belongs to.
     *
     * @param parent the array representing the disjoint sets
     * @param i      the element index to find
     * @return the index of the root element
     */
    private static int find(int[] parent, int i) {
        if (parent[i] == i)
            return i;
        return find(parent, parent[i]);
    }

    public static <V> BellmanFordResult<V> shortestPathBellmanFord(Graph<V, Double> g, V orig, V dest) {
        if (g == null || orig == null || dest == null) return BellmanFordResult.invalid();
        if (!g.validVertex(orig) || !g.validVertex(dest)) return BellmanFordResult.invalid();

        int n = g.numVertices();

        Double[] dist = new Double[n];
        @SuppressWarnings("unchecked")
        V[] pred = (V[]) new Object[n];

        Arrays.fill(dist, null); // null = infinity
        Arrays.fill(pred, null);

        dist[g.key(orig)] = 0.0;

        // Relax all edges V-1 times
        for (int i = 1; i <= n - 1; i++) {
            boolean changed = false;

            for (Edge<V, Double> e : g.edges()) {
                int u = g.key(e.getVOrig());
                int v = g.key(e.getVDest());
                if (u < 0 || v < 0) continue;

                if (dist[u] != null) {
                    double cand = dist[u] + e.getWeight();
                    if (dist[v] == null || cand < dist[v]) {
                        dist[v] = cand;
                        pred[v] = e.getVOrig();
                        changed = true;
                    }
                }
            }

            if (!changed) break; // early stop
        }

        // Detect negative cycle (one more pass)
        V updatedVertex = null;
        for (Edge<V, Double> e : g.edges()) {
            int u = g.key(e.getVOrig());
            int v = g.key(e.getVDest());
            if (u < 0 || v < 0) continue;

            if (dist[u] != null) {
                double cand = dist[u] + e.getWeight();
                if (dist[v] == null || cand < dist[v]) {
                    pred[v] = e.getVOrig();
                    updatedVertex = e.getVDest();
                    break;
                }
            }
        }

        if (updatedVertex != null) {
            List<V> cycleVertices = extractNegativeCycleVertices(g, pred, updatedVertex);
            List<Edge<V, Double>> cycleEdges = buildCycleEdgesFromPred(g, pred, cycleVertices);
            return BellmanFordResult.negativeCycle(cycleVertices, cycleEdges);
        }

        int dk = g.key(dest);
        if (dk < 0 || dist[dk] == null) return BellmanFordResult.unreachable();

        LinkedList<V> path = new LinkedList<>();
        buildPathFromPred(g, orig, dest, pred, path);

        return BellmanFordResult.ok(path, dist[dk]);
    }

    private static <V> void buildPathFromPred(Graph<V, ?> g, V orig, V dest, V[] pred, LinkedList<V> path) {
        path.clear();
        V cur = dest;
        path.addFirst(cur);

        while (!cur.equals(orig)) {
            V p = pred[g.key(cur)];
            if (p == null) { // safety
                path.clear();
                return;
            }
            cur = p;
            path.addFirst(cur);
        }
    }

    private static <V> List<V> extractNegativeCycleVertices(Graph<V, ?> g, V[] pred, V start) {
        int n = g.numVertices();
        V x = start;

        // move n steps to ensure x is inside the cycle
        for (int i = 0; i < n; i++) {
            V p = pred[g.key(x)];
            if (p == null) break;
            x = p;
        }

        // collect the cycle by walking predecessors until it repeats
        List<V> cycle = new ArrayList<>();
        V cur = x;

        do {
            cycle.add(cur);
            cur = pred[g.key(cur)];
        } while (cur != null && !cur.equals(x) && cycle.size() <= n + 1);

        // close it explicitly (optional)
        // cycle.add(x);

        return cycle;
    }


    private static <V> List<Edge<V, Double>> buildCycleEdgesFromPred(Graph<V, Double> g, V[] pred, List<V> cycleVertices) {
        List<Edge<V, Double>> edges = new ArrayList<>();
        if (cycleVertices.size() < 2) return edges;

        // The cycle vertices list is in the order: v, pred[v], pred[pred[v]], ...
        // So edges are: pred[v] -> v
        for (int i = 0; i < cycleVertices.size(); i++) {
            V v = cycleVertices.get(i);
            V p = pred[g.key(v)];
            if (p == null) continue;

            Edge<V, Double> e = g.edge(p, v);
            if (e != null) edges.add(e);
        }
        return edges;
    }

}