package graphs;

import java.util.*;

public class DocumentGraph {
    private Map<Integer, List<int[]>> adjList;
    private Map<Integer, String> docTitles;

    public DocumentGraph() {
        adjList = new HashMap<>();
        docTitles = new HashMap<>();
    }

    // O(1) – add document node
    public void addDocument(int id, String title) {
        docTitles.put(id, title);
        adjList.putIfAbsent(id, new ArrayList<>());
    }

    // O(1) – add directed reference edge
    public void addReference(int fromId, int toId, int weight) {
        adjList.putIfAbsent(fromId, new ArrayList<>());
        adjList.putIfAbsent(toId, new ArrayList<>());
        adjList.get(fromId).add(new int[]{toId, weight});
    }

    public Map<Integer, List<int[]>> getAdjList() { return adjList; }
    public Map<Integer, String> getDocTitles() { return docTitles; }

    // O(V + E) – BFS traversal
    public void bfs(int startId) {
        System.out.println("BFS from node " + startId + ":");
        if (!adjList.containsKey(startId)) { System.out.println("  Start node not found."); return; }
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> q = new LinkedList<>();
        visited.add(startId);
        q.add(startId);
        while (!q.isEmpty()) {
            int cur = q.poll();
            System.out.println("  [" + cur + "] " + docTitles.getOrDefault(cur, "Unknown"));
            for (int[] edge : adjList.getOrDefault(cur, new ArrayList<>())) {
                int nb = edge[0];
                if (!visited.contains(nb)) {
                    visited.add(nb);
                    q.add(nb);
                }
            }
        }
    }

    // O(V + E) – DFS traversal
    public void dfs(int startId) {
        System.out.println("DFS from node " + startId + ":");
        if (!adjList.containsKey(startId)) { System.out.println("  Start node not found."); return; }
        Set<Integer> visited = new HashSet<>();
        dfsRec(startId, visited);
    }

    private void dfsRec(int id, Set<Integer> visited) {
        visited.add(id);
        System.out.println("  [" + id + "] " + docTitles.getOrDefault(id, "Unknown"));
        for (int[] edge : adjList.getOrDefault(id, new ArrayList<>())) {
            if (!visited.contains(edge[0]))
                dfsRec(edge[0], visited);
        }
    }

    // O(V + E) – cycle detection with WHITE/GRAY/BLACK coloring
    public boolean detectCycle() {
        Map<Integer, Integer> color = new HashMap<>();
        for (int id : adjList.keySet()) color.put(id, 0);
        for (int id : adjList.keySet()) {
            if (color.get(id) == 0) {
                if (detectCycleDFS(id, color)) return true;
            }
        }
        System.out.println("No cycles found.");
        return false;
    }

    private boolean detectCycleDFS(int id, Map<Integer, Integer> color) {
        color.put(id, 1);
        for (int[] edge : adjList.getOrDefault(id, new ArrayList<>())) {
            int nb = edge[0];
            if (color.get(nb) == 1) {
                System.out.println("Cycle detected involving doc ID " + nb);
                return true;
            }
            if (color.get(nb) == 0) {
                if (detectCycleDFS(nb, color)) return true;
            }
        }
        color.put(id, 2);
        return false;
    }

    // O(E log V) – Prim's MST
    public void primMST() {
        System.out.println("Prim's MST (treating graph as undirected):");
        if (adjList.isEmpty()) { System.out.println("  Empty graph."); return; }
        Set<Integer> visited = new HashSet<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[2] - b[2]);
        int start = adjList.keySet().iterator().next();
        visited.add(start);
        for (int[] e : adjList.getOrDefault(start, new ArrayList<>()))
            pq.add(new int[]{start, e[0], e[1]});
        int total = 0;
        while (!pq.isEmpty()) {
            int[] edge = pq.poll();
            int to = edge[1];
            if (visited.contains(to)) continue;
            visited.add(to);
            total += edge[2];
            System.out.println("  " + docTitles.getOrDefault(edge[0], "Doc" + edge[0])
                    + " -- " + docTitles.getOrDefault(to, "Doc" + to)
                    + " (weight " + edge[2] + ")");
            for (int[] e : adjList.getOrDefault(to, new ArrayList<>())) {
                if (!visited.contains(e[0]))
                    pq.add(new int[]{to, e[0], e[1]});
            }
            for (Map.Entry<Integer, List<int[]>> entry : adjList.entrySet()) {
                int from = entry.getKey();
                if (from == to) continue;
                for (int[] e : entry.getValue()) {
                    if (e[0] == to && !visited.contains(from))
                        pq.add(new int[]{from, to, e[1]});
                }
            }
        }
        System.out.println("  Total MST cost: " + total);
    }

    public static void runDemo() {
        System.out.println("----- CO3: Document Graph Demo -----");
        DocumentGraph g = new DocumentGraph();
        int[] ids = {101,102,103,104,105,106,107,108};
        String[] titles = {
            "Network Security Handbook", "Database Design Manual", "AI Research Paper",
            "Cloud Architecture Guide", "Cyber Threat Intelligence Report",
            "Operating Systems Deep Dive", "Compiler Design Notes", "Linear Algebra for ML"
        };
        for (int i = 0; i < ids.length; i++) g.addDocument(ids[i], titles[i]);
        g.addReference(101, 102, 3);
        g.addReference(101, 103, 5);
        g.addReference(102, 104, 2);
        g.addReference(103, 105, 4);
        g.addReference(104, 106, 6);
        g.addReference(105, 106, 1);
        g.addReference(106, 107, 3);
        g.addReference(107, 108, 2);
        g.addReference(103, 108, 7);
        g.addReference(102, 105, 8);

        g.bfs(101);
        System.out.println();
        g.dfs(101);
        System.out.println();
        g.detectCycle();
        System.out.println();
        g.primMST();
        System.out.println("--------------------------");
    }
}
