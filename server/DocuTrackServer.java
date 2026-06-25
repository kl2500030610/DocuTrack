package server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.text.*;
import models.*;
import trees.*;
import graphs.*;
import sorting.*;
import dp.*;
import analytics.*;

public class DocuTrackServer {
    private int port;
    private ServerSocket serverSocket;
    private boolean running;
    private List<Document> docs;
    private int nextId;

    public DocuTrackServer(int port) {
        this.port = port;
        docs = new ArrayList<>();
        nextId = 1;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("================================================");
        System.out.println("  DocuTrack running at: http://localhost:" + port);
        System.out.println("  Press Ctrl+C to stop");
        System.out.println("================================================");
        try {
            String os = System.getProperty("os.name").toLowerCase();
            Runtime rt = Runtime.getRuntime();
            if (os.contains("win")) {
                rt.exec("rundll32 url.dll,FileProtocolHandler http://localhost:" + port);
            } else if (os.contains("mac")) {
                rt.exec("open http://localhost:" + port);
            } else {
                rt.exec("xdg-open http://localhost:" + port);
            }
        } catch (Exception ignored) {}

        while (running) {
            try {
                Socket client = serverSocket.accept();
                new Thread(() -> {
                    try { handleClient(client); } catch (Exception ignored) {}
                }).start();
            } catch (SocketException e) {
                if (!running) break;
            }
        }
    }

    public void stop() {
        running = false;
        try { serverSocket.close(); } catch (Exception ignored) {}
    }

    private void handleClient(Socket client) throws IOException {
        InputStream in = client.getInputStream();
        OutputStream out = client.getOutputStream();
        String request = readRequest(in);
        if (request.isEmpty()) { client.close(); return; }

        String[] lines = request.split("\r\n");
        String[] reqLine = lines[0].split(" ");
        if (reqLine.length < 2) { client.close(); return; }
        String method = reqLine[0];
        String path = reqLine[1].contains("?") ? reqLine[1].substring(0, reqLine[1].indexOf('?')) : reqLine[1];

        String body = "";
        if (method.equals("POST")) {
            int idx = request.indexOf("\r\n\r\n");
            if (idx >= 0) body = request.substring(idx + 4);
        }

        String response;
        if (method.equals("GET") && path.equals("/")) {
            response = mainPage();
        } else if (method.equals("GET") && path.equals("/style.css")) {
            response = "HTTP/1.1 200 OK\r\nContent-Type: text/css\r\n\r\n" + css();
            out.write(response.getBytes("UTF-8"));
            client.close(); return;
        } else if (method.equals("POST") && path.equals("/add")) {
            response = handleAdd(body);
        } else if (method.equals("POST") && path.equals("/display-bst")) {
            response = handleDisplayBST();
        } else if (method.equals("POST") && path.equals("/display-avl")) {
            response = handleDisplayAVL();
        } else if (method.equals("POST") && path.equals("/display-btree")) {
            response = handleDisplayBTree();
        } else if (method.equals("POST") && path.equals("/search-bst")) {
            response = handleSearchBST(body);
        } else if (method.equals("POST") && path.equals("/date-range")) {
            response = handleDateRange(body);
        } else if (method.equals("POST") && path.equals("/bfs")) {
            response = handleBFS(body);
        } else if (method.equals("POST") && path.equals("/dfs")) {
            response = handleDFS(body);
        } else if (method.equals("POST") && path.equals("/cycle")) {
            response = handleCycle();
        } else if (path.equals("/exit") || path.equals("/shutdown")) {
            response = "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\nServer shutting down.";
            out.write(response.getBytes("UTF-8"));
            out.flush();
            client.close();
            new Thread(this::stop).start();
            return;
        } else {
            response = errorPage("Not Found");
        }

        byte[] data = response.getBytes("UTF-8");
        String header = "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=UTF-8\r\nContent-Length: " + data.length + "\r\nConnection: close\r\n\r\n";
        out.write(header.getBytes());
        out.write(data);
        out.flush();
        client.close();
    }

    private String readRequest(InputStream in) throws IOException {
        StringBuilder req = new StringBuilder();
        int prev = -1, c;
        while ((c = in.read()) != -1) {
            req.append((char) c);
            if (prev == '\r' && c == '\n') {
                String s = req.toString();
                if (s.endsWith("\r\n\r\n")) {
                    int cl = 0;
                    for (String line : s.split("\r\n")) {
                        if (line.toLowerCase().startsWith("content-length:")) {
                            cl = Integer.parseInt(line.substring(15).trim());
                        }
                    }
                    if (cl > 0) {
                        char[] buf = new char[cl];
                        int read = 0;
                        while (read < cl) {
                            int r = in.read();
                            if (r == -1) break;
                            buf[read++] = (char) r;
                        }
                        req.append(buf);
                    }
                    break;
                }
            }
            prev = c;
        }
        return req.toString();
    }

    private String getParam(String body, String name) {
        String key = name + "=";
        for (String pair : body.split("&")) {
            if (pair.startsWith(key)) {
                try {
                    return URLDecoder.decode(pair.substring(key.length()), "UTF-8");
                } catch (Exception e) {
                    return pair.substring(key.length());
                }
            }
        }
        return "";
    }

    // ── HTML ──

    private String page(String content) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>DocuTrack</title>" +
               "<link rel='stylesheet' href='/style.css'></head><body>" +
               "<div class='nav'><div class='nav-inner'>" +
               "<span class='logo'>DocuTrack</span>" +
               "<span class='nav-count'>" + docs.size() + " docs loaded</span></div></div>" +
               "<div class='container'>" + content + "</div></body></html>";
    }

    private String mainPage() {
        return page(
            "<div class='grid'>" +
            card("1. Add Document", "" +
                "<form method='POST' action='/add'>" +
                "<input name='title' placeholder='Title' required><br>" +
                "<input name='author' placeholder='Author'><br>" +
                "<input name='category' placeholder='Category'><br>" +
                "<input type='number' name='freq' placeholder='Access Frequency'><br>" +
                "<input type='number' name='id' placeholder='Document ID (optional auto)'><br>" +
                "<input type='date' name='date'><br>" +
                "<button type='submit'>Add</button></form>") +

            card("2. Display (BST)", "" +
                "<form method='POST' action='/display-bst'>" +
                "<p>Inorder, Preorder, Postorder</p>" +
                "<button type='submit'>Display BST</button></form>") +

            card("3. Display (AVL)", "" +
                "<form method='POST' action='/display-avl'>" +
                "<p>Inorder with Balance Factors</p>" +
                "<button type='submit'>Display AVL</button></form>") +

            card("4. Display (B-Tree)", "" +
                "<form method='POST' action='/display-btree'>" +
                "<p>Level-by-level structure</p>" +
                "<button type='submit'>Display B-Tree</button></form>") +

            card("5. Search (BST)", "" +
                "<form method='POST' action='/search-bst'>" +
                "<input type='number' name='id' placeholder='Document ID'>" +
                "<button type='submit'>Search</button></form>") +

            card("6. Date Range Search", "" +
                "<form method='POST' action='/date-range'>" +
                "<input type='date' name='start' placeholder='From date'><br>" +
                "<input type='date' name='end' placeholder='To date'><br>" +
                "<button type='submit'>Search</button></form>") +

            card("7. Graph (BFS)", "" +
                "<form method='POST' action='/bfs'>" +
                "<input type='number' name='id' placeholder='Start node ID'>" +
                "<button type='submit'>Run BFS</button></form>") +

            card("8. Graph (DFS)", "" +
                "<form method='POST' action='/dfs'>" +
                "<input type='number' name='id' placeholder='Start node ID'>" +
                "<button type='submit'>Run DFS</button></form>") +

            card("9. Cycle Detection", "" +
                "<form method='POST' action='/cycle'>" +
                "<p>Detect cycles in document graph</p>" +
                "<button type='submit'>Check Cycles</button></form>") +

            card("0. Exit", "" +
                "<p>Stop the server</p>" +
                "<button onclick='fetch(\"/exit\").then(()=>window.close())' " +
                "style='background:#666'>Exit</button></form>") +
            "</div>"
        );
    }

    private String card(String title, String inner) {
        return "<div class='card'><h2>" + title + "</h2>" + inner + "</div>";
    }

    private String resultPage(String title, String result) {
        return page("<a href='/' class='back'>&larr; Back</a><h1>" + title + "</h1><pre>" + escape(result) + "</pre>");
    }

    private String errorPage(String msg) {
        return page("<h1>Error</h1><p>" + msg + "</p>");
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String css() {
        return "*{box-sizing:border-box;margin:0;padding:0}" +
               "body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;background:#f0f2f5;color:#333}" +
               ".nav{background:#1a1a2e;color:white;padding:12px 0}" +
               ".nav-inner{max-width:960px;margin:0 auto;padding:0 20px;display:flex;align-items:center}" +
               ".logo{color:#e94560;font-size:22px;font-weight:bold}" +
               ".nav-count{margin-left:auto;font-size:13px;color:#ccc}" +
               ".container{max-width:960px;margin:20px auto;padding:0 20px}" +
               ".grid{display:grid;grid-template-columns:1fr 1fr;gap:12px}" +
               "@media(max-width:640px){.grid{grid-template-columns:1fr}}" +
               ".card{background:white;border-radius:10px;padding:18px;box-shadow:0 2px 8px rgba(0,0,0,0.08)}" +
               ".card h2{font-size:15px;color:#1a1a2e;margin-bottom:10px}" +
               ".card p{font-size:12px;color:#888;margin-bottom:8px}" +
               "input{padding:8px 10px;border:1px solid #ddd;border-radius:6px;font-size:13px;margin:3px 0;width:100%}" +
               "button{padding:8px 14px;background:#e94560;color:white;border:none;border-radius:6px;cursor:pointer;font-size:13px}" +
               "button:hover{background:#c23152}" +
               "pre{background:#1a1a2e;color:#e0e0e0;padding:18px;border-radius:8px;overflow-x:auto;font-size:13px;line-height:1.5}" +
               ".back{display:inline-block;margin-bottom:15px;color:#e94560;font-weight:bold}" +
               "hr{border:none;border-top:1px solid #ddd;margin:15px 0}";
    }

    // ── 1. Add Document ──

    private String handleAdd(String body) {
        String title = getParam(body, "title");
        String author = getParam(body, "author");
        String category = getParam(body, "category");
        String freqStr = getParam(body, "freq");
        String idStr = getParam(body, "id");
        String dateStr = getParam(body, "date");
        if (title.isEmpty()) return errorPage("Title is required.");
        int freq = 0;
        try { freq = Integer.parseInt(freqStr); } catch (Exception ignored) {}
        int docId;
        if (!idStr.isEmpty()) {
            try { docId = Integer.parseInt(idStr); } catch (Exception e) { return errorPage("Invalid ID."); }
            boolean dup = false;
            for (Document d : docs) { if (d.documentId == docId) { dup = true; break; } }
            if (dup) return errorPage("Document ID " + docId + " already exists.");
        } else {
            docId = nextId++;
        }
        long ts;
        if (!dateStr.isEmpty()) {
            try { ts = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr).getTime(); }
            catch (Exception e) { return errorPage("Invalid date. Use yyyy-MM-dd."); }
        } else {
            ts = System.currentTimeMillis();
        }
        Document d = new Document(docId, title, author.isEmpty() ? "Unknown" : author,
                category.isEmpty() ? "General" : category, ts, freq, 100);
        docs.add(d);
        if (docId >= nextId) nextId = docId + 1;
        return resultPage("Document Added", "Added: " + d.toString());
    }

    // ── 2. Display BST ──

    private String handleDisplayBST() {
        if (docs.isEmpty()) return errorPage("No documents.");
        BST bst = new BST();
        for (Document d : docs) bst.insert(d);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        bst.inorder();
        ps.println();
        bst.preorder();
        ps.println();
        bst.postorder();
        System.setOut(old);
        return resultPage("BST Traversals", baos.toString());
    }

    // ── 3. Display AVL ──

    private String handleDisplayAVL() {
        if (docs.isEmpty()) return errorPage("No documents.");
        AVLTree avl = new AVLTree();
        for (Document d : docs) avl.insert(d);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        avl.inorder();
        System.setOut(old);
        return resultPage("AVL Tree (with Balance Factors)", baos.toString());
    }

    // ── 4. Display B-Tree ──

    private String handleDisplayBTree() {
        if (docs.isEmpty()) return errorPage("No documents.");
        BTree bt = new BTree();
        for (Document d : docs) bt.insert(d.documentId, d.title);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        bt.printTree();
        System.setOut(old);
        return resultPage("B-Tree Structure", baos.toString());
    }

    // ── 5. Search BST ──

    private String handleSearchBST(String body) {
        if (docs.isEmpty()) return errorPage("No documents.");
        String idStr = getParam(body, "id");
        int id;
        try { id = Integer.parseInt(idStr); } catch (Exception e) { return errorPage("Invalid ID."); }
        BST bst = new BST();
        for (Document d : docs) bst.insert(d);
        Document found = bst.search(id);
        if (found != null) return resultPage("BST Search Result", "Found: " + found.toString());
        return resultPage("BST Search Result", "Document with ID " + id + " not found.");
    }

    // ── 6. Date Range Search ──

    private String handleDateRange(String body) {
        if (docs.isEmpty()) return errorPage("No documents.");
        String startStr = getParam(body, "start");
        String endStr = getParam(body, "end");
        long start, end;
        try {
            start = new SimpleDateFormat("yyyy-MM-dd").parse(startStr).getTime();
            end = new SimpleDateFormat("yyyy-MM-dd").parse(endStr).getTime() + 86399999L;
        } catch (Exception e) { return errorPage("Invalid dates. Use yyyy-MM-dd."); }
        BPlusTree bpt = new BPlusTree();
        for (Document d : docs) bpt.insert(d.creationTimestamp, d.documentId);
        List<Integer> ids = bpt.rangeQuery(start, end);
        StringBuilder sb = new StringBuilder("Documents with timestamps between " + start + " and " + end + ":\n");
        if (ids.isEmpty()) {
            sb.append("None found.");
        } else {
            for (int docId : ids) {
                for (Document d : docs) {
                    if (d.documentId == docId) {
                        sb.append("  [").append(docId).append("] ").append(d.title)
                          .append(" | ts=").append(d.creationTimestamp).append("\n");
                    }
                }
            }
        }
        return resultPage("Date Range Results", sb.toString());
    }

    // ── 7. BFS ──

    private String handleBFS(String body) {
        if (docs.isEmpty()) return errorPage("No documents.");
        String idStr = getParam(body, "id");
        int startId;
        try { startId = Integer.parseInt(idStr); } catch (Exception e) { return errorPage("Invalid ID."); }
        DocumentGraph g = buildGraph();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        g.bfs(startId);
        System.setOut(old);
        return resultPage("BFS from " + startId, baos.toString());
    }

    // ── 8. DFS ──

    private String handleDFS(String body) {
        if (docs.isEmpty()) return errorPage("No documents.");
        String idStr = getParam(body, "id");
        int startId;
        try { startId = Integer.parseInt(idStr); } catch (Exception e) { return errorPage("Invalid ID."); }
        DocumentGraph g = buildGraph();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        g.dfs(startId);
        System.setOut(old);
        return resultPage("DFS from " + startId, baos.toString());
    }

    // ── 9. Cycle Detection ──

    private String handleCycle() {
        if (docs.isEmpty()) return errorPage("No documents.");
        DocumentGraph g = buildGraph();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        boolean hasCycle = g.detectCycle();
        if (!hasCycle) ps.println("No cycles detected.");
        System.setOut(old);
        return resultPage("Cycle Detection", baos.toString());
    }

    // ── Helpers ──

    private DocumentGraph buildGraph() {
        DocumentGraph g = new DocumentGraph();
        for (Document d : docs) g.addDocument(d.documentId, d.title);
        if (docs.size() > 1) {
            for (int i = 0; i < docs.size() - 1; i++) {
                g.addReference(docs.get(i).documentId, docs.get(i + 1).documentId, 1 + (i % 5));
            }
        }
        return g;
    }
}
