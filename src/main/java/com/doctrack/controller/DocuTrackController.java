package com.doctrack.controller;

import java.text.SimpleDateFormat;
import java.util.List;
import models.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.doctrack.service.DocumentService;

@Controller
public class DocuTrackController {
    @Autowired
    private DocumentService service;

    // ── Main Page ──

    @GetMapping("/")
    @ResponseBody
    public String mainPage() {
        List<Document> docs = service.getAllDocs();
        return page(
            "<div class='grid'>" +
            card("1. Add Document",
                "<form method='POST' action='/add'>" +
                "<input name='title' placeholder='Title' required><br>" +
                "<input name='author' placeholder='Author'><br>" +
                "<input name='category' placeholder='Category'><br>" +
                "<input type='number' name='freq' placeholder='Access Frequency'><br>" +
                "<input type='number' name='id' placeholder='Document ID (optional auto)'><br>" +
                "<input type='date' name='date'><br>" +
                "<button type='submit'>Add</button></form>") +

            card("2. Display (BST)",
                "<form method='POST' action='/display-bst'>" +
                "<p>Inorder, Preorder, Postorder</p>" +
                "<button type='submit'>Display BST</button></form>") +

            card("3. Display (AVL)",
                "<form method='POST' action='/display-avl'>" +
                "<p>Inorder with Balance Factors</p>" +
                "<button type='submit'>Display AVL</button></form>") +

            card("4. Display (B-Tree)",
                "<form method='POST' action='/display-btree'>" +
                "<p>Level-by-level structure</p>" +
                "<button type='submit'>Display B-Tree</button></form>") +

            card("5. Search (BST)",
                "<form method='POST' action='/search-bst'>" +
                "<input type='number' name='id' placeholder='Document ID'>" +
                "<button type='submit'>Search</button></form>") +

            card("6. Date Range Search",
                "<form method='POST' action='/date-range'>" +
                "<input type='date' name='start'><br>" +
                "<input type='date' name='end'><br>" +
                "<button type='submit'>Search</button></form>") +

            card("7. Graph (BFS)",
                "<form method='POST' action='/bfs'>" +
                "<input type='number' name='id' placeholder='Start node ID'>" +
                "<button type='submit'>Run BFS</button></form>") +

            card("8. Graph (DFS)",
                "<form method='POST' action='/dfs'>" +
                "<input type='number' name='id' placeholder='Start node ID'>" +
                "<button type='submit'>Run DFS</button></form>") +

            card("9. Cycle Detection",
                "<form method='POST' action='/cycle'>" +
                "<p>Detect cycles in document graph</p>" +
                "<button type='submit'>Check Cycles</button></form>") +

            card("0. Exit",
                "<p>Stop the server</p>" +
                "<button onclick=\"fetch('/shutdown').then(()=>window.close())\" style='background:#666'>Exit</button>") +
            "</div>",
            docs.size()
        );
    }

    // ── 1. Add Document ──

    @PostMapping("/add")
    @ResponseBody
    public String addDocument(@RequestParam String title,
                               @RequestParam(defaultValue = "") String author,
                               @RequestParam(defaultValue = "") String category,
                               @RequestParam(defaultValue = "0") int freq,
                               @RequestParam(defaultValue = "") String id,
                               @RequestParam(defaultValue = "") String date) {
        if (title.isEmpty()) return errorPage("Title is required.");
        int docId;
        if (!id.isEmpty()) {
            try { docId = Integer.parseInt(id); } catch (Exception e) { return errorPage("Invalid ID."); }
            if (service.idExists(docId)) return errorPage("Document ID " + docId + " already exists.");
        } else {
            docId = service.nextAvailableId();
        }
        long ts;
        if (!date.isEmpty()) {
            try { ts = new SimpleDateFormat("yyyy-MM-dd").parse(date).getTime(); }
            catch (Exception e) { return errorPage("Invalid date. Use yyyy-MM-dd."); }
        } else {
            ts = System.currentTimeMillis();
        }
        Document d = service.addDocument(docId, title, author.isEmpty() ? "Unknown" : author,
                                           category.isEmpty() ? "General" : category, ts, freq);
        return resultPage("Document Added", "Added: " + d.toString());
    }

    // ── 2. Display BST ──

    @PostMapping("/display-bst")
    @ResponseBody
    public String displayBST() {
        String result = service.displayBST();
        return resultPage("BST Traversals", result);
    }

    // ── 3. Display AVL ──

    @PostMapping("/display-avl")
    @ResponseBody
    public String displayAVL() {
        String result = service.displayAVL();
        return resultPage("AVL Tree (with Balance Factors)", result);
    }

    // ── 4. Display B-Tree ──

    @PostMapping("/display-btree")
    @ResponseBody
    public String displayBTree() {
        String result = service.displayBTree();
        return resultPage("B-Tree Structure", result);
    }

    // ── 5. Search BST ──

    @PostMapping("/search-bst")
    @ResponseBody
    public String searchBST(@RequestParam int id) {
        Document d = service.searchBST(id);
        if (d != null) return resultPage("BST Search Result", "Found: " + d.toString());
        return resultPage("BST Search Result", "Document with ID " + id + " not found.");
    }

    // ── 6. Date Range Search ──

    @PostMapping("/date-range")
    @ResponseBody
    public String dateRange(@RequestParam String start, @RequestParam String end) {
        long startTs, endTs;
        try {
            startTs = new SimpleDateFormat("yyyy-MM-dd").parse(start).getTime();
            endTs = new SimpleDateFormat("yyyy-MM-dd").parse(end).getTime() + 86399999L;
        } catch (Exception e) {
            return errorPage("Invalid dates. Use yyyy-MM-dd.");
        }
        String result = service.dateRangeQuery(startTs, endTs);
        return resultPage("Date Range Results", result);
    }

    // ── 7. BFS ──

    @PostMapping("/bfs")
    @ResponseBody
    public String bfs(@RequestParam int id) {
        String result = service.bfs(id);
        return resultPage("BFS from " + id, result);
    }

    // ── 8. DFS ──

    @PostMapping("/dfs")
    @ResponseBody
    public String dfs(@RequestParam int id) {
        String result = service.dfs(id);
        return resultPage("DFS from " + id, result);
    }

    // ── 9. Cycle Detection ──

    @PostMapping("/cycle")
    @ResponseBody
    public String cycle() {
        String result = service.detectCycle();
        return resultPage("Cycle Detection", result);
    }

    // ── Shutdown ──

    @GetMapping("/shutdown")
    @ResponseBody
    public String shutdown() {
        new Thread(() -> {
            try { Thread.sleep(500); } catch (Exception ignored) {}
            System.exit(0);
        }).start();
        return "Server shutting down.";
    }

    // ── Static resources ──

    @GetMapping(value = "/style.css", produces = "text/css")
    @ResponseBody
    public String css() {
        return cssContent();
    }

    // ── HTML helpers ──

    private String page(String content, int docCount) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>DocuTrack</title>" +
               "<link rel='stylesheet' href='/style.css'></head><body>" +
               "<div class='nav'><div class='nav-inner'>" +
               "<span class='logo'>DocuTrack</span>" +
               "<span class='nav-count'>" + docCount + " docs loaded</span></div></div>" +
               "<div class='container'>" + content + "</div></body></html>";
    }

    private String card(String title, String inner) {
        return "<div class='card'><h2>" + title + "</h2>" + inner + "</div>";
    }

    private String resultPage(String title, String result) {
        List<Document> docs = service.getAllDocs();
        return page("<a href='/' class='back'>&larr; Back</a><h1>" + title + "</h1><pre>" + escape(result) + "</pre>", docs.size());
    }

    private String errorPage(String msg) {
        List<Document> docs = service.getAllDocs();
        return page("<h1>Error</h1><p>" + msg + "</p>", docs.size());
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String cssContent() {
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
               ".back{display:inline-block;margin-bottom:15px;color:#e94560;font-weight:bold}";
    }
}
