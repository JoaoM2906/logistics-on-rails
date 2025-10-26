package warehouse.transport.data;

import warehouse.transport.model.*;

import java.util.List;
import java.util.Map;

/**
 * In-memory sample rail network with northern Portuguese station names.
 * Direct connections are modeled with ordered segments (speed limits realistic-ish).
 */
public  class SampleRailData {

    public static final Station CAMPANHA = new Station("CAMP", "Porto-Campanhã");
    public static final Station SAO_BENTO = new Station("SBEN", "Porto-São Bento");
    public static final Station DEVESAS = new Station("DEVE", "Vila Nova de Gaia-Devesas");
    public static final Station ERMESINDE = new Station("ERME", "Ermesinde");
    public static final Station NINE = new Station("NINE", "Nine");
    public static final Station BRAGA = new Station("BRAG", "Braga");
    public static final Station BARCELOS = new Station("BARC", "Barcelos");
    public static final Station VIANA = new Station("VIAN", "Viana do Castelo");
    public static final Station VALENCA = new Station("VALC", "Valença");
    public static final Station GUIMARAES = new Station("GUIM", "Guimarães");

    /** Typical electric loco for intercity/regional. */
    public static final Locomotive CP5600 = new Locomotive("5607", "CP Class 5600", 200.0);
    public static final Locomotive CP2600 = new Locomotive("2620", "CP Class 2600", 140.0);

    /** Map-like quick access if you want by code. */
    public static Map<String, Station> stationIndex() {
        return Map.of(
                CAMPANHA.code(), CAMPANHA,
                SAO_BENTO.code(), SAO_BENTO,
                DEVESAS.code(), DEVESAS,
                ERMESINDE.code(), ERMESINDE,
                NINE.code(), NINE,
                BRAGA.code(), BRAGA,
                BARCELOS.code(), BARCELOS,
                VIANA.code(), VIANA,
                VALENCA.code(), VALENCA,
                GUIMARAES.code(), GUIMARAES
        );
    }

    /**
     * Direct connections with ordered segments.
     * Examples:
     *  - Campanhã ↔ Braga (via Linha do Minho core) split into 3 segments
     *  - Campanhã ↔ Ermesinde
     *  - Nine ↔ Viana do Castelo (two segments: Nine–Barcelos, Barcelos–Viana)
     */
    public static List<DirectConnection> connections() {
        return List.of(
                new DirectConnection(
                        CAMPANHA, BRAGA, "Linha do Minho (Campanhã–Braga)",
                        List.of(
                                new TrackSegment("Campanhã–Ermesinde", 13.6, 120),
                                new TrackSegment("Ermesinde–Nine",     35.2, 160),
                                new TrackSegment("Nine–Braga",           7.7, 120)
                        )
                ),
                new DirectConnection(
                        CAMPANHA, ERMESINDE, "Linha do Minho (suburban)",
                        List.of(
                                new TrackSegment("Campanhã–Ermesinde", 13.6, 120)
                        )
                ),
                new DirectConnection(
                        NINE, VIANA, "Linha do Minho (Nine–Viana)",
                        List.of(
                                new TrackSegment("Nine–Barcelos",      11.7, 140),
                                new TrackSegment("Barcelos–Viana",     27.9, 120)
                        )
                ),
                new DirectConnection(
                        NINE, GUIMARAES, "Ramal de Guimarães",
                        List.of(
                                new TrackSegment("Nine–Guimarães",     30.3, 120)
                        )
                ),
                new DirectConnection(
                        SAO_BENTO, DEVESAS, "Ponte D. Luís I (historic link)",
                        List.of(
                                new TrackSegment("São Bento–Devesas",   3.2, 60)
                        )
                )
        );
    }
}
