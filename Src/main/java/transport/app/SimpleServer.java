package transport.app;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.google.gson.TypeAdapter;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

import transport.calc.DefaultRoutePlannerService;
import transport.calc.DispatchOrchestrator;
import transport.calc.PhysicsEngine;
import transport.calc.TrafficScheduler;
import transport.calc.model.PhysicalSegment;
import transport.calc.SmartDispatcher.ServicePriority;
import transport.domain.OracleSchedulerReadRepository;
import transport.domain.TrainRepository;
import transport.domain.TrainSchedule;
import transport.domain.TrainPhysicsData;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SimpleServer {

  // Serviços Globais
  private static DispatchOrchestrator orchestrator;
  private static TrainRepository trainRepo;
  private static DefaultRoutePlannerService routePlanner;
  private static Connection dbConnection; // shared DB connection reference for health checks

  // GSON para JSON bonito
  private static final Gson gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
  .create();

  public static void main(String[] args) throws Exception {
    System.out.println(">>> A iniciar Conexão Oracle...");

    // Ler credenciais da environment (recomendado) com fallback para os valores anteriores (somente para desenvolvimento)
    String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s");
    String user = System.getenv().getOrDefault("DB_USER", "SQL_1241343_SCHEMA_O7UWA");
    String pass = System.getenv().getOrDefault("DB_PASS", "NBABIA61R3!Y1Dv559A9EGUJHT6BPG");

    try {
      dbConnection = DriverManager.getConnection(url, user, pass);
      System.out.println(">>> Conexão Oracle estabelecida com sucesso (não exponha credenciais em produção)");
    } catch (SQLException e) {
      System.err.println(">>> Falha ao conectar à Oracle: " + e.getMessage());
      e.printStackTrace();
      throw e; // abortar startup, o sistema depende da BD
    }

    // Inicializar Camadas
    var readRepo = new OracleSchedulerReadRepository(dbConnection);
    trainRepo = new TrainRepository(dbConnection);
    routePlanner = new DefaultRoutePlannerService(readRepo);
    var physics = new PhysicsEngine(trainRepo);
    var scheduler = new TrafficScheduler(physics);

    orchestrator = new DispatchOrchestrator(routePlanner, scheduler, trainRepo, true);

    // Criar Servidor
    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
    System.out.println(">>> Servidor Java ONLINE em http://localhost:8080");

    // --- DEFINIR ROTAS REAIS ---

    // 0. Health (verifica ligação à BD)
    server.createContext("/api/health", new HealthHandler());

    // 1. Lista de Comboios (GET)
    server.createContext("/api/scheduler/trains", new TrainsHandler());

    // 2. Detalhes/Contexto do Comboio (GET)
    server.createContext("/api/scheduler/trains/context", new ContextHandler());

    // 3. Calcular Caminho Auto (POST)
    server.createContext("/api/scheduler/trains/path-auto", new AutoPathHandler());

    // 4. Calcular Horário/Simulação (POST)
    server.createContext("/api/scheduler/trains/schedule", new ScheduleHandler());

    // 5. Commit (POST)
    server.createContext("/api/scheduler/trains/commit", new CommitHandler());

    // USLP09: stock (GET) and assemble (POST)
    server.createContext("/api/us9/stock", new Us9StockHandler());
    server.createContext("/api/us9/assemble", new Us9AssembleHandler());

    server.setExecutor(null);
    server.start();
  }

  // =================================================================================
  // HANDLERS (A Lógica de cada endpoint)
  // =================================================================================

  // 1. GET /api/scheduler/trains
  static class TrainsHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      // NOTA: Num cenário real, irias ler a tabela de "Pending Dispatches".
      // Como essa tabela não existe no teu esquema atual, usamos a lista de teste definida no Java.
      // Isto garante que o Frontend vê exatamente o que o Backend espera processar.

      List<PendingTrainDTO> list = new ArrayList<>();
      list.add(new PendingTrainDTO("5421", "TR-5421", "Lisboa", "Porto", LocalDateTime.now().plusHours(1).toString(), "PENDING", "AUTO", 0));
      list.add(new PendingTrainDTO("5435", "TR-5435", "Coimbra", "Faro", LocalDateTime.now().plusHours(2).toString(), "CONFLICT", "AUTO", 1));

      sendJson(t, gson.toJson(list));
    }
  }

  // 2. GET /api/scheduler/trains/context?id=5421
  static class ContextHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      String idStr = getQueryParam(t, "id");
      int trainId = Integer.parseInt(idStr);

      // Ler dados REAIS da BD via TrainRepository
      TrainPhysicsData data = trainRepo.getTrainPhysicsData(trainId);

      if (data == null) {
        sendError(t, 404, "Train physics data not found for ID " + trainId);
        return;
      }

      // Construir o DTO para o Frontend
      // Nota: O teu repositorio atual dá totais. O frontend pede listas.
      // Vamos enviar os totais corretos e listas vazias/simbólicas para não partir a UI.
      TrainContextDTO dto = new TrainContextDTO();
      dto.id = String.valueOf(trainId);
      dto.code = "TR-" + trainId;
      dto.origin = "Origin St."; // Viria da tabela de rotas
      dto.destination = "Dest St.";
      dto.status = "PENDING";
      dto.plannedDeparture = LocalDateTime.now().plusHours(1).toString();

      // DADOS FÍSICOS REAIS DA ORACLE:
      dto.totalPowerKw = data.getTotalPowerKw();
      dto.totalWeightTons = data.getTotalMassTons();
      //dto.totalLengthMeters = data.getTotalLengthMeters();

      // Listas simbólicas baseadas nos totais (para a UI não dar crash)
      dto.locomotives.add(new LocoDTO("L1", "Generic", data.getTotalPowerKw()));
      dto.wagons.add(new WagonDTO("W-Group", data.getTotalMassTons(), true));

      sendJson(t, gson.toJson(dto));
    }
  }

  // 3. POST /api/scheduler/trains/path-auto?id=5421
  static class AutoPathHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      String idStr = getQueryParam(t, "id");
      // Num sistema real, farias: long routeId = trainRepo.getRouteId(trainId);
      // Aqui simulamos a rota 1 para o comboio 5421
      long routeId = idStr.equals("5421") ? 1 : 2;

      try {
        // LÓGICA REAL: Calcular caminho físico via PL/SQL
        List<PhysicalSegment> path = routePlanner.buildPhysicalPath(routeId);

        PathResultDTO result = new PathResultDTO();
        result.isValid = !path.isEmpty();

        // Converter Segmentos Físicos para DTO simples
        for (PhysicalSegment seg : path) {
          SegmentDTO s = new SegmentDTO();
          s.sequence = seg.getSequenceOrder();
          s.fromNode = "Fac-" + seg.getFromFacilityId();
          s.toNode = "Fac-" + seg.getToFacilityId();
          s.distanceKm = seg.getLengthMeters() / 1000.0;
          s.lineType = seg.isSingleTrack() ? "SINGLE" : "DOUBLE";
          result.segments.add(s);
        }

        sendJson(t, gson.toJson(result));

      } catch (Exception e) {
        e.printStackTrace();
        sendError(t, 500, e.getMessage());
      }
    }
  }

  // 4. POST /api/scheduler/trains/schedule?id=5421
  static class ScheduleHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      String idStr = getQueryParam(t, "id");
      int trainId = Integer.parseInt(idStr);

      try {
        // INPUT REAL para o Dispatcher
        long routeId = idStr.equals("5421") ? 1 : 2;
        var input = new DispatchOrchestrator.TrainDispatchInput(
            trainId, routeId, LocalDateTime.now().plusHours(1), ServicePriority.PASSENGER, null
        );

        // EXECUTAR SIMULAÇÃO REAL
        List<TrainSchedule> results = orchestrator.dispatchTrains(List.of(input));

        sendJson(t, gson.toJson(results.get(0)));

      } catch (Exception e) {
        e.printStackTrace();
        sendError(t, 500, e.getMessage());
      }
    }
  }

  // 5. POST /api/scheduler/trains/commit
  static class CommitHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      // Aqui gravarias na BD. Como é read-only por agora:
      System.out.println(">>> SCHEDULE COMMITTED para ID " + getQueryParam(t, "id"));
      sendJson(t, "{}");
    }
  }

  // 0b. GET /api/health -> verifica a ligação à BD
  static class HealthHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      try {
        if (dbConnection != null && !dbConnection.isClosed() && dbConnection.isValid(2)) {
          sendJson(t, "{\"status\": \"ok\"}");
        } else {
          sendError(t, 503, "DB connection not available");
        }
      } catch (Exception e) {
        e.printStackTrace();
        sendError(t, 500, e.getMessage());
      }
      }
  }

  // ================== USLP09 Handlers ==================
  // GET /api/us9/stock?routeId=XXXX
  static class Us9StockHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      if (!"GET".equalsIgnoreCase(t.getRequestMethod())) {
        sendError(t, 405, "Method not allowed");
        return;
      }

      try {
        String routeIdStr = getQueryParam(t, "routeId");
        if (routeIdStr == null || routeIdStr.isBlank()) {
          sendError(t, 400, "Missing query param: routeId");
          return;
        }

        int routeId = Integer.parseInt(routeIdStr);
        var repo = new transport.us9.Us9Repository(dbConnection);
        var items = repo.getStockForRoute(routeId);

        // Convert to a simple map-friendly structure
        var out = new java.util.ArrayList<java.util.Map<String, Object>>();
        for (var it : items) {
          var m = new java.util.HashMap<String, Object>();
          m.put("id", String.valueOf(it.unitId));
          m.put("name", it.unitName);
          m.put("kind", it.kind);
          m.put("status", it.status);
          m.put("finalDestination", it.finalDestination);
          m.put("station", it.station);
          m.put("distance", it.distance);
          out.add(m);
        }

        sendJson(t, gson.toJson(java.util.Map.of("items", out)));

      } catch (NumberFormatException nfe) {
        sendError(t, 400, "routeId must be a number");
      } catch (Exception e) {
        e.printStackTrace();
        sendError(t, 500, e.getMessage());
      }
    }
  }

  // POST /api/us9/assemble  Body: { routeId, locoIds, wagonIds }
  static class Us9AssembleHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange t) throws IOException {
      addCors(t);
      if ("OPTIONS".equals(t.getRequestMethod())) { t.sendResponseHeaders(204, -1); return; }

      if (!"POST".equalsIgnoreCase(t.getRequestMethod())) {
        sendError(t, 405, "Method not allowed");
        return;
      }

      try {
        // parse body as JSON
        java.io.InputStream is = t.getRequestBody();
        java.util.Map<String, Object> body = gson.fromJson(new java.io.InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8), java.util.Map.class);

        Double r = (Double) body.get("routeId");
        if (r == null) { sendError(t, 400, "Missing routeId"); return; }
        int routeId = r.intValue();

        java.util.List<Double> locoDs = (java.util.List<Double>) body.getOrDefault("locoIds", java.util.List.of());
        java.util.List<Double> wagonDs = (java.util.List<Double>) body.getOrDefault("wagonIds", java.util.List.of());

        var locoIds = new java.util.ArrayList<Integer>();
        for (Double d : locoDs) locoIds.add(d.intValue());
        var wagonIds = new java.util.ArrayList<Integer>();
        for (Double d : wagonDs) wagonIds.add(d.intValue());

        var repo = new transport.us9.Us9Repository(dbConnection);
        int newTrainId = repo.assembleTrain(routeId, locoIds, wagonIds);

        sendJson(t, gson.toJson(java.util.Map.of("ok", true, "trainId", newTrainId)));
      } catch (ClassCastException cce) {
        sendError(t, 400, "Invalid request body");
      } catch (Exception e) {
        e.printStackTrace();
        sendError(t, 500, e.getMessage());
      }
    }
  }

  // =================================================================================
  // DTOs (Data Transfer Objects) - Estruturas para o JSON
  // =================================================================================
  static class PendingTrainDTO {
    String id, code, origin, destination, plannedDeparture, status, pathMode;
    int conflictCount;
    public PendingTrainDTO(String i, String c, String o, String d, String pd, String s, String pm, int cc) {
      id=i; code=c; origin=o; destination=d; plannedDeparture=pd; status=s; pathMode=pm; conflictCount=cc;
    }
  }
  static class TrainContextDTO {
    String id, code, origin, destination, plannedDeparture, status;
    double totalPowerKw, totalWeightTons, totalLengthMeters;
    List<LocoDTO> locomotives = new ArrayList<>();
    List<WagonDTO> wagons = new ArrayList<>();
  }
  static class LocoDTO { String id, model; double powerKw; LocoDTO(String i, String m, double p){id=i;model=m;powerKw=p;} }
  static class WagonDTO { String id; double tareWeight; boolean isLoaded; WagonDTO(String i, double t, boolean l){id=i;tareWeight=t;isLoaded=l;} }

  static class PathResultDTO {
    boolean isValid;
    List<SegmentDTO> segments = new ArrayList<>();
  }
  static class SegmentDTO { int sequence; String fromNode, toNode, lineType; double distanceKm; }

  // =================================================================================
  // HELPERS
  // =================================================================================
  private static void addCors(HttpExchange t) {
    t.getResponseHeaders().add("Access-Control-Allow-Origin", "http://localhost:5173");
    t.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    t.getResponseHeaders().add("Content-Type", "application/json");
  }

  private static void sendJson(HttpExchange t, String json) throws IOException {
    byte[] bytes = json.getBytes("UTF-8");
    t.sendResponseHeaders(200, bytes.length);
    OutputStream os = t.getResponseBody();
    os.write(bytes);
    os.close();
  }

  private static void sendError(HttpExchange t, int code, String msg) throws IOException {
    String json = "{\"error\": \"" + msg + "\"}";
    t.sendResponseHeaders(code, json.length());
    t.getResponseBody().write(json.getBytes());
    t.getResponseBody().close();
  }

  private static String getQueryParam(HttpExchange t, String key) {
    String query = t.getRequestURI().getQuery(); // id=5421
    if (query != null && query.contains(key + "=")) {
      return query.split("=")[1];
    }
    // Fallback para o path /api/trains/5421/...
    String[] parts = t.getRequestURI().getPath().split("/");
    for(String p : parts) {
      if (p.matches("\\d+")) return p;
    }
    return "0";
  }
  // ... (resto do código do SimpleServer) ...

  // =================================================================================
  // ADAPTERS GSON
  // =================================================================================
  static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
    @Override
    public JsonElement serialize(LocalDateTime localDateTime, Type srcType, JsonSerializationContext context) {
      return new JsonPrimitive(localDateTime.toString());
    }

    @Override
    public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
        throws JsonParseException {
      return LocalDateTime.parse(json.getAsString());
    }
  }

} // Fim da classe SimpleServer
