//
//package transport.data;
//
//import transport.model.*;
//import warehouse.Domain.Station;
//
//import java.util.*;
//
///**
// * Synthetic-but-plausible Northern Portugal rail data for USLP03.
// * - Stations use well-known northern names (Campanhã, São Bento, Nine, Braga, Barcelos, Viana do Castelo, Valença, etc.).
// * - Connections are mostly bidirectional (explicit reverse entries).
// * - Segment distances (km) and line speed limits (km/h) are approximate / invented for the exercise.
// */
//@SuppressWarnings("ClassWithTooManyFields")
//public class SampleRailData {
//
//    // ===== Stations =====
//    public static final Station CAMPANHA   = new Station("PT-CMP", "Porto-Campanhã");
//    public static final Station SAO_BENTO  = new Station("PT-PSB", "Porto-São Bento");
//    public static final Station CONTUMIL   = new Station("PT-CNT", "Contumil");
//    public static final Station DEVESAS    = new Station("PT-DVS", "Vila Nova de Gaia-Devesas");
//    public static final Station ESPINHO    = new Station("PT-ESP", "Espinho");
//    public static final Station GRNJA      = new Station("PT-GRA", "Granja");
//    public static final Station ERMESINDE  = new Station("PT-ERM", "Ermesinde");
//    public static final Station TROFA      = new Station("PT-TRF", "Trofa");
//    public static final Station VN_FAMAL   = new Station("PT-VNF", "Vila Nova de Famalicão");
//    public static final Station NINE       = new Station("PT-NIN", "Nine");
//    public static final Station BARCELOS   = new Station("PT-BCL", "Barcelos");
//    public static final Station BRAGA      = new Station("PT-BRG", "Braga");
//    public static final Station GUIMARAES  = new Station("PT-GMR", "Guimarães");
//    public static final Station FAFE       = new Station("PT-FAF", "Fafe");
//    public static final Station VIANA      = new Station("PT-VCT", "Viana do Castelo");
//    public static final Station CAMINHA    = new Station("PT-CMH", "Caminha");
//    public static final Station VALENCA    = new Station("PT-VLC", "Valença");
//    public static final Station PONTE_LIMA = new Station("PT-PLM", "Ponte de Lima");     // synthetic branch
//    public static final Station FELGUEIRAS = new Station("PT-FLG", "Felgueiras");        // synthetic branch
//    public static final Station AMARANTE   = new Station("PT-AMR", "Amarante");          // synthetic connection
//
//    // Quick index (id -> station)
//    private static final Map<String, Station> INDEX = Map.ofEntries(
//            Map.entry(CAMPANHA.code(), CAMPANHA),
//            Map.entry(SAO_BENTO.code(), SAO_BENTO),
//            Map.entry(CONTUMIL.code(), CONTUMIL),
//            Map.entry(DEVESAS.code(), DEVESAS),
//            Map.entry(ESPINHO.code(), ESPINHO),
//            Map.entry(GRNJA.code(), GRNJA),
//            Map.entry(ERMESINDE.code(), ERMESINDE),
//            Map.entry(TROFA.code(), TROFA),
//            Map.entry(VN_FAMAL.code(), VN_FAMAL),
//            Map.entry(NINE.code(), NINE),
//            Map.entry(BARCELOS.code(), BARCELOS),
//            Map.entry(BRAGA.code(), BRAGA),
//            Map.entry(GUIMARAES.code(), GUIMARAES),
//            Map.entry(FAFE.code(), FAFE),
//            Map.entry(VIANA.code(), VIANA),
//            Map.entry(CAMINHA.code(), CAMINHA),
//            Map.entry(VALENCA.code(), VALENCA),
//            Map.entry(PONTE_LIMA.code(), PONTE_LIMA),
//            Map.entry(FELGUEIRAS.code(), FELGUEIRAS),
//            Map.entry(AMARANTE.code(), AMARANTE)
//    );
//
//    public static Map<String, Station> stationIndex() { return INDEX; }
//
//    // ===== Locomotives =====
//    public static final Locomotive CP2240 = new Locomotive("CP Class 2240 (EMU)", "2240-08", 120.0);
//    public static final Locomotive CP2600 = new Locomotive("CP Class 2600 (Electric)", "2620", 140.0);
//    public static final Locomotive CP3400 = new Locomotive("CP Class 3400 (EMU)", "3421", 160.0);
//    public static final Locomotive CP5600 = new Locomotive("CP Class 5600 (Electric)", "5607", 200.0);
//
//    public static List<Locomotive> locomotives() {
//        return List.of(CP2240, CP2600, CP3400, CP5600);
//    }
//
//    // ===== Connections (mostly bidirectional) =====
//    private static final List<DirectConnection> CONN;
//
//    static {
//        List<DirectConnection> c = new ArrayList<>();
//
//        // Porto core
//        addTwoWay(c, SAO_BENTO, CAMPANHA, List.of(
//                new TrackSegment("São Bento–Campanhã", 4.2, 80)
//        ));
//        addTwoWay(c, CAMPANHA, CONTUMIL, List.of(
//                new TrackSegment("Campanhã–Contumil", 3.0, 120)
//        ));
//        addTwoWay(c, CAMPANHA, DEVESAS, List.of(
//                new TrackSegment("Campanhã–Devesas", 3.5, 120)
//        ));
//        addTwoWay(c, DEVESAS, GRNJA, List.of(
//                new TrackSegment("Devesas–Granja", 9.8, 140)
//        ));
//        addTwoWay(c, GRNJA, ESPINHO, List.of(
//                new TrackSegment("Granja–Espinho", 5.5, 140)
//        ));
//
//        // Minho / Braga axis
//        addTwoWay(c, CAMPANHA, ERMESINDE, List.of(
//                new TrackSegment("Campanhã–Ermesinde", 13.6, 120)
//        ));
//        addTwoWay(c, ERMESINDE, TROFA, List.of(
//                new TrackSegment("Ermesinde–Trofa", 11.3, 140)
//        ));
//        addTwoWay(c, TROFA, VN_FAMAL, List.of(
//                new TrackSegment("Trofa–V.N. Famalicão", 12.9, 160)
//        ));
//        addTwoWay(c, VN_FAMAL, NINE, List.of(
//                new TrackSegment("V.N. Famalicão–Nine", 6.5, 160)
//        ));
//        addTwoWay(c, NINE, BRAGA, List.of(
//                new TrackSegment("Nine–Braga", 7.7, 120)
//        ));
//        addTwoWay(c, NINE, BARCELOS, List.of(
//                new TrackSegment("Nine–Barcelos", 13.8, 140)
//        ));
//        addTwoWay(c, BARCELOS, VIANA, List.of(
//                new TrackSegment("Barcelos–Viana do Castelo", 23.4, 120)
//        ));
//        addTwoWay(c, VIANA, CAMINHA, List.of(
//                new TrackSegment("Viana do Castelo–Caminha", 27.1, 110)
//        ));
//        addTwoWay(c, CAMINHA, VALENCA, List.of(
//                new TrackSegment("Caminha–Valença", 30.0, 110)
//        ));
//
//        // Guimarães branch (+ synthetic extension)
//        addTwoWay(c, ERMESINDE, GUIMARAES, List.of(
//                new TrackSegment("Ermesinde–Guimarães", 31.4, 120)
//        ));
//        addTwoWay(c, GUIMARAES, FAFE, List.of(
//                new TrackSegment("Guimarães–Fafe (synthetic)", 18.2, 100)
//        ));
//        addTwoWay(c, GUIMARAES, FELGUEIRAS, List.of(
//                new TrackSegment("Guimarães–Felgueiras (synthetic)", 22.5, 100)
//        ));
//
//        // Lima branch (synthetic)
//        addTwoWay(c, BARCELOS, PONTE_LIMA, List.of(
//                new TrackSegment("Barcelos–Ponte de Lima (synthetic)", 25.8, 110)
//        ));
//        addTwoWay(c, PONTE_LIMA, VIANA, List.of(
//                new TrackSegment("Ponte de Lima–Viana do Castelo (synthetic)", 30.2, 110)
//        ));
//
//        // Tâmega tie (synthetic)
//        addTwoWay(c, ERMESINDE, AMARANTE, List.of(
//                new TrackSegment("Ermesinde–Amarante (synthetic)", 49.0, 110)
//        ));
//
//        CONN = Collections.unmodifiableList(c);
//    }
//
//    public static List<DirectConnection> connections() {
//        return CONN;
//    }
//
//    // ===== Convenience lookups for UI =====
//
//    /** Returns the list of stations directly reachable from 'from'. */
//    public static List<Station> directDestinationsFrom(Station from) {
//        Set<Station> out = new LinkedHashSet<>();
//        for (DirectConnection dc : CONN) {
//            if (dc.from().equals(from)) out.add(dc.to());
//        }
//        return List.copyOf(out);
//    }
//
//    /** Returns the set of locomotives that can legally run the full direct route (respecting each segment’s speed limit). */
//    public static List<Locomotive> compatibleLocomotives(Station from, Station to) {
//        Optional<DirectConnection> opt = CONN.stream()
//                .filter(dc -> dc.from().equals(from) && dc.to().equals(to))
//                .findFirst();
//        if (opt.isEmpty()) return List.of();
//
//        // In this simple model all locomotives are compatible; we just limit speed during calculation.
//        // If you later add electrification/diesel constraints, filter here.
//        return locomotives();
//    }
//
//    // ===== Helpers =====
//
//    private static void addTwoWay(List<DirectConnection> list,
//                                  Station a, Station b,
//                                  List<TrackSegment> forward) {
//        // Build a readable line name automatically, matching the required ctor
//        String lineNameAB = a.name() + " – " + b.name();
//        String lineNameBA = b.name() + " – " + a.name();
//
//        // Forward (A -> B)
//        list.add(new DirectConnection(a, b, lineNameAB, forward));
//
//        // Reverse (B -> A) — reuse same segments reversed (same limits/distances)
//        List<TrackSegment> rev = new ArrayList<>(forward.size());
//        for (int i = forward.size() - 1; i >= 0; i--) {
//            TrackSegment seg = forward.get(i);
//            rev.add(new TrackSegment(seg.name(), seg.lengthKm(), seg.speedLimitKph()));
//        }
//        list.add(new DirectConnection(b, a, lineNameBA, rev));
//    }
//
//
//    private SampleRailData() { }
//}
