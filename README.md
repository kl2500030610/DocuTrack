<p align="center">
  <img src="docutrack_img.png" alt="DocuTrack" width="600"/>
</p>

# DocuTrack — Document Management System

A pure-Java document management platform with interactive CLI and web UI, built for the **Design and Analysis of Algorithms** course. Integrates **BST, AVL, B-Tree, B+Tree, Graph algorithms, Sorting, Dynamic Programming, and Analytics** — all backed by **Spring Boot** and **PostgreSQL**.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Language** | Java 17+ |
| **Framework** | Spring Boot 3.2 (Web, Data JPA) |
| **Database** | PostgreSQL |
| **Build Tool** | Maven |
| **Frontend** | HTML + CSS (server-rendered) |
| **Algorithms** | BST, AVL, B-Tree, B+Tree, BFS/DFS, Dijkstra, Merge/Quick/Heap/Radix Sort, Knapsack, LIS, Segment/Fenwick Tree |

---

## Features

### Document Management
- **Add Document** — create documents with title, author, category, date, and custom/auto ID
- **Import Files** — scan local directories recursively
- **Persist to PostgreSQL** — all data survives restarts

### Tree Algorithms
| Feature | Data Structure | Traversal |
|---------|---------------|-----------|
| Display BST | Binary Search Tree | Inorder, Preorder, Postorder |
| Display AVL | AVL Tree | Inorder with Balance Factors |
| Display B-Tree | B-Tree | Level-by-level |
| Date Range Search | B+Tree | Range query by timestamp |

### Graph Algorithms
- **BFS** — Breadth-First Search from a node
- **DFS** — Depth-First Search from a node
- **Cycle Detection** — detect cycles in directed document graph
- **Dijkstra** — shortest path between documents

### Sorting & Ranking
- Merge Sort, Quick Sort, Heap Sort, Radix Sort on documents

### Dynamic Programming
- **0/1 Knapsack** — select documents by weight/value
- **Longest Increasing Subsequence** — by access frequency
- **Activity Selection** — greedy scheduling

### Analytics
- **Segment Tree** — range sum/frequency queries
- **Fenwick Tree** — prefix sum queries

---

## Project Structure

```
src/main/java/
├── com/doctrack/
│   ├── Main.java                  # Spring Boot entry point
│   ├── controller/
│   │   └── DocuTrackController.java   # All 10 web endpoints
│   ├── repository/
│   │   └── DocumentRepository.java    # JPA data access
│   └── service/
│       └── DocumentService.java       # Business logic + algorithm orchestration
├── models/
│   └── Document.java                  # JPA entity
├── trees/
│   ├── BST.java, AVLTree.java, BTree.java, BPlusTree.java
├── graphs/
│   ├── DocumentGraph.java, Dijkstra.java
├── sorting/
│   ├── MergeSort.java, QuickSort.java, HeapSort.java, RadixSort.java
├── dp/
│   ├── Knapsack.java, LIS.java, ActivitySelection.java
├── analytics/
│   ├── SegmentTree.java, FenwickTree.java
└── util/
    └── FileScanner.java
```

---

## Getting Started

### Prerequisites
- **Java 17+**
- **Maven**
- **PostgreSQL** (with a database named `docutrack`)

### Run

```bash
# 1. Create the database in pgAdmin
CREATE DATABASE docutrack;

# 2. Update credentials in application.properties if needed
#    src/main/resources/application.properties

# 3. Run
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) to use the web UI.

### Verify Data in pgAdmin

```sql
SELECT * FROM documents;
```

Every document added through the web UI persists instantly in PostgreSQL.

---

## License

MIT — free to use and modify.
