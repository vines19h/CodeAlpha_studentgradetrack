package com.gradetracker;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Simple built-in HTTP server – no external frameworks needed.
 * Run: javac -d out src/.../*.java && java -cp out com.gradetracker.Main
 * Server starts on http://localhost:8080
 */
public class Main {

    private static final GradeTracker tracker = new GradeTracker();
    private static final SimpleJson json = new SimpleJson();

    public static void main(String[] args) throws IOException {
        // Pre-populate with demo data
        seedDemoData();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Static files
        server.createContext("/", new StaticHandler());

        // API routes
        server.createContext("/api/students",       new StudentsHandler());
        server.createContext("/api/grades",         new GradesHandler());
        server.createContext("/api/summary",        new SummaryHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("✅ Grade Tracker running → http://localhost:8080");
    }

    // ─── Demo seed ───────────────────────────────────────────────────────────
    private static void seedDemoData() {
        String[][] seed = {
            {"Alice Johnson", "88,92,79,95,85"},
            {"Bob Smith",     "72,68,75,70,80"},
            {"Clara Lee",     "95,98,100,92,97"},
            {"David Brown",   "55,60,58,63,50"},
            {"Eva Martinez",  "83,77,89,91,86"}
        };
        for (String[] d : seed) {
            Student s = tracker.addStudent(d[0]);
            for (String g : d[1].split(",")) s.addGrade(Double.parseDouble(g.trim()));
        }
    }

    // ─── Static file handler ─────────────────────────────────────────────────
    static class StaticHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            File f = new File("webapp" + path);
            if (!f.exists() || f.isDirectory()) { respond(ex, 404, "text/plain", "Not Found"); return; }
            String mime = path.endsWith(".css") ? "text/css"
                        : path.endsWith(".js")  ? "application/javascript"
                        : "text/html";
            byte[] body = Files.readAllBytes(f.toPath());
            ex.getResponseHeaders().set("Content-Type", mime);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.getResponseBody().close();
        }
    }

    // ─── /api/students ────────────────────────────────────────────────────────
    static class StudentsHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            cors(ex);
            String method = ex.getRequestMethod();
            String path   = ex.getRequestURI().getPath();         // /api/students or /api/students/S001

            Pattern withId = Pattern.compile("/api/students/([^/]+)");
            Matcher m = withId.matcher(path);
            String id = m.matches() ? m.group(1) : null;

            if ("OPTIONS".equals(method)) { ex.sendResponseHeaders(204, -1); return; }

            if ("GET".equals(method) && id == null) {
                // list all
                StringBuilder sb = new StringBuilder("[");
                List<Student> list = tracker.getAllStudents();
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(studentJson(list.get(i)));
                }
                sb.append("]");
                respond(ex, 200, "application/json", sb.toString());

            } else if ("GET".equals(method) && id != null) {
                Student s = tracker.getStudent(id);
                if (s == null) { respond(ex, 404, "application/json", "{\"error\":\"Not found\"}"); return; }
                respond(ex, 200, "application/json", studentJson(s));

            } else if ("POST".equals(method) && id == null) {
                String body = readBody(ex);
                String name = json.getString(body, "name");
                if (name == null || name.isBlank()) { respond(ex, 400, "application/json", "{\"error\":\"name required\"}"); return; }
                Student s = tracker.addStudent(name.trim());
                respond(ex, 201, "application/json", studentJson(s));

            } else if ("PUT".equals(method) && id != null) {
                Student s = tracker.getStudent(id);
                if (s == null) { respond(ex, 404, "application/json", "{\"error\":\"Not found\"}"); return; }
                String body = readBody(ex);
                String name = json.getString(body, "name");
                if (name != null && !name.isBlank()) s.setName(name.trim());
                respond(ex, 200, "application/json", studentJson(s));

            } else if ("DELETE".equals(method) && id != null) {
                boolean ok = tracker.removeStudent(id);
                respond(ex, ok ? 200 : 404, "application/json", ok ? "{\"deleted\":true}" : "{\"error\":\"Not found\"}");

            } else {
                respond(ex, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    // ─── /api/grades ──────────────────────────────────────────────────────────
    static class GradesHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            cors(ex);
            if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
            if (!"POST".equals(ex.getRequestMethod())) { respond(ex, 405, "application/json", "{\"error\":\"POST only\"}"); return; }

            String body = readBody(ex);
            String studentId = json.getString(body, "studentId");
            String gradeStr  = json.getString(body, "grade");

            if (studentId == null || gradeStr == null) {
                respond(ex, 400, "application/json", "{\"error\":\"studentId and grade required\"}"); return;
            }
            try {
                double grade = Double.parseDouble(gradeStr);
                boolean ok = tracker.addGrade(studentId, grade);
                if (!ok) { respond(ex, 404, "application/json", "{\"error\":\"Student not found\"}"); return; }
                respond(ex, 200, "application/json", studentJson(tracker.getStudent(studentId)));
            } catch (NumberFormatException | IllegalArgumentException e) {
                respond(ex, 400, "application/json", "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    // ─── /api/summary ─────────────────────────────────────────────────────────
    static class SummaryHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            cors(ex);
            if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204, -1); return; }
            Map<String, Object> s = tracker.getSummary();
            @SuppressWarnings("unchecked")
            Map<String, Long> dist = (Map<String, Long>) s.get("gradeDistribution");
            StringBuilder distJson = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Long> e : dist.entrySet()) {
                if (!first) distJson.append(","); first = false;
                distJson.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            }
            distJson.append("}");

            String topStudent = s.get("topStudent") == null ? "null" : "\"" + s.get("topStudent") + "\"";
            String out = String.format(
                "{\"totalStudents\":%s,\"classAverage\":%.2f,\"classHighest\":%.1f,\"classLowest\":%.1f,\"topStudent\":%s,\"gradeDistribution\":%s}",
                s.get("totalStudents"), s.get("classAverage"), s.get("classHighest"), s.get("classLowest"),
                topStudent, distJson
            );
            respond(ex, 200, "application/json", out);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    private static String studentJson(Student s) {
        StringBuilder grades = new StringBuilder("[");
        List<Double> g = s.getGrades();
        for (int i = 0; i < g.size(); i++) { if (i > 0) grades.append(","); grades.append(g.get(i)); }
        grades.append("]");
        return String.format(
            "{\"id\":\"%s\",\"name\":\"%s\",\"grades\":%s,\"average\":%.2f,\"highest\":%.1f,\"lowest\":%.1f,\"letterGrade\":\"%s\"}",
            s.getId(), escape(s.getName()), grades, s.getAverage(), s.getHighest(), s.getLowest(), s.getLetterGrade()
        );
    }

    private static String escape(String s) { return s.replace("\\","\\\\").replace("\"","\\\""); }

    private static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void respond(HttpExchange ex, int code, String mime, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", mime + "; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static void cors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
}
