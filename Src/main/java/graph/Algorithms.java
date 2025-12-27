package graph;

import graph.matrix.MatrixGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.function.BinaryOperator;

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

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vOrig vertex of graph g that will be the source of the search
     * @param visited set of previously visited vertices
     * @param qdfs return LinkedList with vertices of depth-first search
     */
    private static <V, E> void DepthFirstSearch(Graph<V, E> g, V vOrig, boolean[] visited, LinkedList<V> qdfs) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex of graph g that will be the source of the search

     * @return a LinkedList with the vertices of depth-first search
     */
    public static <V, E> LinkedList<V> DepthFirstSearch(Graph<V, E> g, V vert) {

        throw new UnsupportedOperationException("Not supported yet.");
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

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g     Graph instance
     * @param vOrig information of the Vertex origin
     * @param vDest information of the Vertex destination
     * @return paths ArrayList with all paths from vOrig to vDest
     */
    public static <V, E> ArrayList<LinkedList<V>> allPaths(Graph<V, E> g, V vOrig, V vDest) {

        throw new UnsupportedOperationException("Not supported yet.");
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

        @SuppressWarnings("unchecked")
        V[] pathKeys = (V[]) new Object[n];

        @SuppressWarnings("unchecked")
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

        if (paths == null || dists == null) throw new IllegalArgumentException("paths and dists must not be null");
        paths.clear();
        dists.clear();

        if (g == null || vOrig == null) return false;
        if (!g.validVertex(vOrig)) return false;

        int n = g.numVertices();
        boolean[] visited = new boolean[n];

        @SuppressWarnings("unchecked")
        V[] pathKeys = (V[]) new Object[n];

        @SuppressWarnings("unchecked")
        E[] dist = (E[]) new Object[n];

        shortestPathDijkstra(g, vOrig, ce, sum, zero, visited, pathKeys, dist);

        for (V vDest : g.vertices()) {
            int vKey = g.key(vDest);

            if (vKey != -1 && dist[vKey] != null) {
                LinkedList<V> path = new LinkedList<>();
                getPath(g, vOrig, vDest, pathKeys, path);

                if (!path.isEmpty()) {
                    paths.add(path);
                    dists.add(dist[vKey]);
                }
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
    public static <V,E> MatrixGraph <V,E> minDistGraph(Graph <V,E> g, Comparator<E> ce, BinaryOperator<E> sum) {
        
        throw new UnsupportedOperationException("Not supported yet.");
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

}