package graphs;

import java.util.*;

public class Dijkstra {
    private DocumentGraph graph;

    public Dijkstra(DocumentGraph graph) {
        this.graph = graph;
    }

    // O((V + E) log V) – Dijkstra's shortest path
    public void dijkstra(int src) {
        System.out.println("Dijkstra from " + src + ":");
        Map<Integer, List<int[]>> adj = graph.getAdjList();
        Map<Integer, String> titles = graph.getDocTitles();
        if (!adj.containsKey(src)) { System.out.println("  Source not found."); return; }

        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        for (int id : adj.keySet()) dist.put(id, Integer.MAX_VALUE);
        dist.put(src, 0);

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]);
        pq.add(new int[]{src, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0];
            if (cur[1] > dist.get(u)) continue;
            for (int[] edge : adj.getOrDefault(u, new ArrayList<>())) {
                int v = edge[0], w = edge[1];
                if (dist.get(u) != Integer.MAX_VALUE && dist.get(u) + w < dist.get(v)) {
                    dist.put(v, dist.get(u) + w);
                    prev.put(v, u);
                    pq.add(new int[]{v, dist.get(v)});
                }
            }
        }

        for (int id : adj.keySet()) {
            if (id == src) continue;
            System.out.print("  To [" + id + "] " + titles.getOrDefault(id, "") + ": ");
            if (dist.get(id) == Integer.MAX_VALUE) {
                System.out.println("unreachable");
            } else {
                System.out.print("dist=" + dist.get(id) + " path=");
                List<Integer> path = new ArrayList<>();
                for (int at = id; at != src; at = prev.getOrDefault(at, src))
                    path.add(at);
                path.add(src);
                Collections.reverse(path);
                System.out.println(path);
            }
        }
    }

    // O(VE) – Bellman-Ford with negative cycle detection
    public void bellmanFord(int src) {
        System.out.println("Bellman-Ford from " + src + ":");
        Map<Integer, List<int[]>> adj = graph.getAdjList();
        Map<Integer, String> titles = graph.getDocTitles();
        if (!adj.containsKey(src)) { System.out.println("  Source not found."); return; }

        Map<Integer, Integer> dist = new HashMap<>();
        for (int id : adj.keySet()) dist.put(id, Integer.MAX_VALUE);
        dist.put(src, 0);

        int V = adj.size();
        for (int i = 0; i < V - 1; i++) {
            for (int u : adj.keySet()) {
                for (int[] edge : adj.getOrDefault(u, new ArrayList<>())) {
                    int v = edge[0], w = edge[1];
                    if (dist.get(u) != Integer.MAX_VALUE && dist.get(u) + w < dist.get(v)) {
                        dist.put(v, dist.get(u) + w);
                    }
                }
            }
        }

        for (int u : adj.keySet()) {
            for (int[] edge : adj.getOrDefault(u, new ArrayList<>())) {
                int v = edge[0], w = edge[1];
                if (dist.get(u) != Integer.MAX_VALUE && dist.get(u) + w < dist.get(v)) {
                    System.out.println("Negative cycle detected");
                    return;
                }
            }
        }

        for (int id : adj.keySet()) {
            if (id == src) continue;
            String t = titles.getOrDefault(id, "");
            System.out.println("  To [" + id + "] " + t + " -> dist=" +
                    (dist.get(id) == Integer.MAX_VALUE ? "INF" : dist.get(id)));
        }
    }

    // O(V^3) – Floyd-Warshall all-pairs shortest paths
    public void floydWarshall() {
        System.out.println("Floyd-Warshall all-pairs shortest paths:");
        Map<Integer, List<int[]>> adj = graph.getAdjList();
        Map<Integer, String> titles = graph.getDocTitles();
        List<Integer> nodes = new ArrayList<>(adj.keySet());
        Collections.sort(nodes);
        int n = nodes.size();
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], 1000000);
            dist[i][i] = 0;
        }
        Map<Integer, Integer> idxMap = new HashMap<>();
        for (int i = 0; i < n; i++) idxMap.put(nodes.get(i), i);
        for (int u : adj.keySet()) {
            for (int[] e : adj.get(u)) {
                int v = e[0], w = e[1];
                dist[idxMap.get(u)][idxMap.get(v)] = w;
            }
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dist[i][k] + dist[k][j] < dist[i][j])
                        dist[i][j] = dist[i][k] + dist[k][j];

        System.out.print("      ");
        for (int id : nodes) System.out.printf("%-6d", id);
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf("%-6d", nodes.get(i));
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= 1000000) System.out.printf("%-6s", "INF");
                else System.out.printf("%-6d", dist[i][j]);
            }
            System.out.println();
        }
    }

    // O(V + E) – Kahn's BFS-based topological sort
    public void topologicalSort() {
        System.out.println("Topological Sort (Kahn's algorithm):");
        Map<Integer, List<int[]>> adj = graph.getAdjList();
        Map<Integer, Integer> inDeg = new HashMap<>();
        for (int id : adj.keySet()) inDeg.put(id, 0);
        for (int u : adj.keySet())
            for (int[] e : adj.get(u))
                inDeg.put(e[0], inDeg.getOrDefault(e[0], 0) + 1);

        Queue<Integer> q = new LinkedList<>();
        for (int id : inDeg.keySet())
            if (inDeg.get(id) == 0) q.add(id);

        if (q.isEmpty()) { System.out.println("  Graph has a cycle, cannot topologically sort."); return; }

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int[] e : adj.getOrDefault(u, new ArrayList<>())) {
                int v = e[0];
                inDeg.put(v, inDeg.get(v) - 1);
                if (inDeg.get(v) == 0) q.add(v);
            }
        }

        if (order.size() != adj.size()) {
            System.out.println("  Graph has a cycle, cannot topologically sort.");
            return;
        }

        System.out.print("  Topological order: ");
        for (int id : order) {
            System.out.print("[" + id + " " + graph.getDocTitles().getOrDefault(id, "") + "] ");
        }
        System.out.println();
    }

    public static void runDemo() {
        System.out.println("----- CO4: Shortest Paths Demo -----");
        DocumentGraph g = new DocumentGraph();
        int[] ids = {101,102,103,104,105,106};
        String[] titles = {
            "Network Security Handbook", "Database Design Manual", "AI Research Paper",
            "Cloud Architecture Guide", "Cyber Threat Intelligence Report",
            "Operating Systems Deep Dive"
        };
        for (int i = 0; i < ids.length; i++) g.addDocument(ids[i], titles[i]);
        g.addReference(101, 102, 4);
        g.addReference(101, 103, 2);
        g.addReference(102, 104, 5);
        g.addReference(103, 104, 1);
        g.addReference(103, 105, 3);
        g.addReference(104, 106, 2);
        g.addReference(105, 106, 1);

        Dijkstra d = new Dijkstra(g);
        d.dijkstra(101);
        System.out.println();
        d.bellmanFord(101);
        System.out.println();
        d.floydWarshall();
        System.out.println();
        d.topologicalSort();
        System.out.println("--------------------------");
    }
}
