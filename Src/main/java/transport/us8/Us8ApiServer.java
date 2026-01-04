package transport.us8;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class Us8ApiServer {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("API_PORT", "8080"));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // GET /api/us8/pending-freights
        server.createContext("/api/us8/pending-freights", ex -> {
            addCorsHeaders(ex);
            if (isPreFlight(ex)) { sendPreflight(ex); return; }

            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                writeJsonSafe(ex, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                int limit = 50;
                var repo = new PendingFreightRepository();
                var items = repo.findLatest(limit);
                writeJsonSafe(ex, 200, Map.of("items", items));
            } catch (Exception e) {
                errorJson(ex, e);
            }
        });

        // GET /api/us8/route-plan?freightId=XXXX
        server.createContext("/api/us8/route-plan", ex -> {
            addCorsHeaders(ex);
            if (isPreFlight(ex)) { sendPreflight(ex); return; }

            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                writeJsonSafe(ex, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                URI uri = ex.getRequestURI();
                String freightId = getQueryParam(uri, "freightId");
                if (freightId == null || freightId.isBlank()) {
                    writeJsonSafe(ex, 400, Map.of("error", "Missing query param: freightId"));
                    return;
                }

                var repo = new RoutePlanRepository();
                var steps = repo.findPlanForFreight(Long.parseLong(freightId));

                writeJsonSafe(ex, 200, Map.of("steps", steps));
            } catch (Exception e) {
                errorJson(ex, e);
            }
        });

        // POST/GET /api/us8/confirm-route?freightId=XXXX
        // (POST é o correto para a UI; GET é só para testar rápido no browser)
        server.createContext("/api/us8/confirm-route", ex -> {
            addCorsHeaders(ex);
            if (isPreFlight(ex)) { sendPreflight(ex); return; }

            String method = ex.getRequestMethod().toUpperCase();
            if (!("POST".equals(method) || "GET".equals(method))) {
                writeJsonSafe(ex, 405, Map.of("error", "Method not allowed"));
                return;
            }

            try {
                URI uri = ex.getRequestURI();
                String freightId = getQueryParam(uri, "freightId");
                if (freightId == null || freightId.isBlank()) {
                    writeJsonSafe(ex, 400, Map.of("error", "Missing query param: freightId"));
                    return;
                }

                long id = Long.parseLong(freightId);

                var repo = new ConfirmRouteRepository();
                var result = repo.confirmForFreight(id);

                writeJsonSafe(ex, 200, Map.of(
                        "ok", true,
                        "freightId", id,
                        "result", result
                ));
            } catch (NumberFormatException nfe) {
                writeJsonSafe(ex, 400, Map.of("error", "freightId must be a number"));
            } catch (Exception e) {
                errorJson(ex, e);
            }
        });

        server.start();
        System.out.println("US8 API running on http://127.0.0.1:" + port);
    }

    // ---------------- CORS ----------------

    private static void addCorsHeaders(HttpExchange ex) {
        var h = ex.getResponseHeaders();

        // não duplicar headers (para evitar o teu erro CORS anterior)
        if (!h.containsKey("Access-Control-Allow-Origin")) {
            h.set("Access-Control-Allow-Origin", "*");
        }
        if (!h.containsKey("Access-Control-Allow-Methods")) {
            h.set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        }
        if (!h.containsKey("Access-Control-Allow-Headers")) {
            h.set("Access-Control-Allow-Headers", "Content-Type");
        }
    }

    private static boolean isPreFlight(HttpExchange ex) {
        return "OPTIONS".equalsIgnoreCase(ex.getRequestMethod());
    }

    private static void sendPreflight(HttpExchange ex) {
        try {
            ex.sendResponseHeaders(204, -1);
        } catch (IOException ignored) {
        } finally {
            try { ex.close(); } catch (Exception ignored) {}
        }
    }

    // ---------------- JSON helpers (no throws) ----------------

    private static void writeJsonSafe(HttpExchange ex, int status, Object body) {
        try {
            ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            byte[] json = MAPPER.writeValueAsBytes(body);

            ex.sendResponseHeaders(status, json.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(json);
            }
        } catch (Exception ignored) {
            // se falhar a resposta, não há muito a fazer
        } finally {
            try { ex.close(); } catch (Exception ignored) {}
        }
    }

    private static void errorJson(HttpExchange ex, Exception e) {
        e.printStackTrace();
        writeJsonSafe(ex, 500, Map.of("error", String.valueOf(e.getMessage())));
    }

    // ---------------- query params ----------------

    private static String getQueryParam(URI uri, String key) {
        String q = uri.getRawQuery();
        if (q == null || q.isBlank()) return null;

        for (String part : q.split("&")) {
            int idx = part.indexOf('=');
            if (idx < 0) continue;

            String k = decode(part.substring(0, idx));
            String v = decode(part.substring(idx + 1));

            if (key.equals(k)) return v;
        }
        return null;
    }

    private static String decode(String s) {
        try {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }
}
