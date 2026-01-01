package transport.domain.bootstrap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import transport.domain.companies.Company;
import transport.domain.companies.Maker;
import transport.domain.infrastructure.Gauge;
import transport.domain.infrastructure.GaugeType;
import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.infrastructure.Siding;
import transport.domain.infrastructure.Station;
import transport.domain.infrastructure.StationType;
import transport.domain.infrastructure.TrackType;
import transport.domain.operations.Freight;
import transport.domain.operations.Route;
import transport.domain.operations.RouteSegment;
import transport.domain.operations.RouteStop;
import transport.domain.operations.RouteStopKind;
import transport.domain.operations.Train;
import transport.domain.operations.TrainStatus;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.LocomotiveGaugeCompatibility;
import transport.domain.rollingstock.LocomotiveModel;
import transport.domain.rollingstock.LocomotiveType;
import transport.domain.rollingstock.Wagon;
import transport.domain.rollingstock.WagonGaugeCompatibility;
import transport.domain.rollingstock.WagonModel;
import transport.domain.rollingstock.WagonType;

/**
 * Auto-generated bootstrap: builds full domain object graph from the SQL data in USBD02S2.sql and
 * USBD22.sql.
 */
public class DomainModelBootstrap {

  private final Map<Long, Company> companies = new HashMap<>();
  private final Map<Long, Maker> makers = new HashMap<>();
  private final Map<Long, GaugeType> gaugeTypes = new HashMap<>();
  private final Map<Long, Gauge> gauges = new HashMap<>();
  private final Map<Long, StationType> stationTypes = new HashMap<>();
  private final Map<Long, Station> stations = new HashMap<>();
  private final Map<Long, TrackType> trackTypes = new HashMap<>();
  private final Map<Long, RailLine> railLines = new HashMap<>();
  private final Map<Long, LineSegment> lineSegments = new HashMap<>();
  private final Map<Long, Siding> sidings = new HashMap<>();
  private final Map<Long, WagonType> wagonTypes = new HashMap<>();
  private final Map<Long, WagonModel> wagonModels = new HashMap<>();
  private final Map<Long, Wagon> wagons = new HashMap<>();
  private final Map<Long, LocomotiveType> locoTypes = new HashMap<>();
  private final Map<Long, LocomotiveModel> locoModels = new HashMap<>();
  private final Map<Long, Locomotive> locomotives = new HashMap<>();
  private final Map<Long, Route> routes = new HashMap<>();
  private final List<RouteSegment> routeSegments = new ArrayList<>();
  private final List<RouteStop> scheduledStops = new ArrayList<>();
  private final List<RouteStop> executedStops = new ArrayList<>();
  private final Map<Long, Train> trains = new HashMap<>();
  private final Map<Long, Freight> freights = new HashMap<>();
  private final List<WagonGaugeCompatibility> wagonGaugeCompat = new ArrayList<>();
  private final List<LocomotiveGaugeCompatibility> locoGaugeCompat = new ArrayList<>();

  private final Map<Long, List<Locomotive>> locosByTrain = new HashMap<>();
  private final Map<Long, List<Wagon>> wagonsByFreight = new HashMap<>();

  private static final DateTimeFormatter TRAIN_TS =
      DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
  private static final DateTimeFormatter STOP_TS =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final DateTimeFormatter FREIGHT_DATE =
      DateTimeFormatter.ofPattern("dd-MM-yyyy");

  public DomainModelBootstrap() {
    loadCompaniesAndRoles();
    loadMakers();
    loadGaugeTypes();
    loadGauges();
    loadStationTypes();
    loadStations();
    loadTrackTypes();
    loadRailLines();
    loadLineSegments();
    loadSidings();
    loadWagonTypes();
    loadWagonModels();
    loadWagonGaugeCompat();
    loadLocomotiveTypes();
    loadLocomotiveModels();
    loadLocoGaugeCompat();
    loadLocomotives();
    loadRoutes();
    loadRouteSegments();
    loadTrainsAndTrainLocos();
    loadWagons();
    loadFreightsAndWagonFreights();
    loadScheduledStops();
    loadExecutedStops();
    rebuildTrainsWithConsist();
  }

  private void loadCompaniesAndRoles() {
    companies.put(1L,
        new Company(1L, "PT503933813", "Infraestruturas de Portugal, SA", "IP", true, false));
    companies.put(2L,
        new Company(2L, "PT509017800", "Medway - Operador Ferroviário de Mercadorias, S.A",
            "Medway", false, true));
    companies.put(9L,
        new Company(9L, "PT507832388", "Captrain Portugal S.A.", "Captrain", false, true));
  }

  private void loadMakers() {
    makers.put(1L, new Maker(1L, "Siemens", "SS"));
    makers.put(2L, new Maker(2L, "Sorefame - Alsthom", "SO"));
    makers.put(3L, new Maker(3L, "Stadler", "ST"));
    makers.put(4L, new Maker(4L, "MetalSines", "MS"));
    makers.put(5L, new Maker(5L, "EquiMetal", "EM"));
    makers.put(6L, new Maker(6L, "Sepsa Cometna", "SC"));
    makers.put(7L, new Maker(7L, "Emef", "EF"));
    makers.put(8L, new Maker(8L, "Simmering", "SM"));
  }

  private void loadGaugeTypes() {
    gaugeTypes.put(1L, new GaugeType(1L, "standard", "worldwide common"));
    gaugeTypes.put(2L, new GaugeType(2L, "broad", "narrower gauge"));
  }

  private void loadGauges() {
    gauges.put(1L, new Gauge(1L, gaugeTypes.get(1L), 10L, 1668L));
    gauges.put(2L, new Gauge(2L, gaugeTypes.get(2L), 10L, 1435L));
  }

  private void loadStationTypes() {
    stationTypes.put(1L, new StationType(1L, "Station"));
    stationTypes.put(2L, new StationType(2L, "Terminal"));
    stationTypes.put(3L, new StationType(3L, "Freight yard"));
  }

  private void loadStations() {
    stations.put(1L,
        new Station(1L, stationTypes.get(1L), "São Romão", "Rua D. Afonso Henriques", 41.27896,
            -8.55266, true, true, true));
    stations.put(2L,
        new Station(2L, stationTypes.get(1L), "Tamel", "Rua de São Martinho", 41.60895, -8.63475,
            true, false, true));
    stations.put(3L,
        new Station(3L, stationTypes.get(1L), "Senhora das Dores", "Mosteirô", 41.33599, -8.55771,
            true, true, false));
    stations.put(4L,
        new Station(4L, stationTypes.get(1L), "Lousado", "Largo da Estação", 41.35095, -8.52649,
            false, false, true));
    stations.put(5L,
        new Station(5L, stationTypes.get(2L), "Porto Campanhã", "Rua da Estação", 41.15083,
            -8.58556, false, true, false));
    stations.put(6L,
        new Station(6L, stationTypes.get(1L), "Leandro", "Apeadeiro de Leandro", 41.24375, -8.55671,
            true, false, true));
    stations.put(7L,
        new Station(7L, stationTypes.get(2L), "Porto São Bento", "Praça de Almeida Garrett",
            41.1449, -8.61083, true, true, false));
    stations.put(8L,
        new Station(8L, stationTypes.get(1L), "Barcelos", "Largo Marechal Gomes da Costa", 41.545,
            -8.615, false, false, false));
    stations.put(9L,
        new Station(9L, stationTypes.get(1L), "Vila Nova da Cerveira", "Rua da estação", 41.93611,
            -8.74833, false, true, false));
    stations.put(10L,
        new Station(10L, stationTypes.get(1L), "Midões", "Travessa da estação Midoes", 41.46477,
            -8.54605, false, false, true));
    stations.put(11L,
        new Station(11L, stationTypes.get(2L), "Valença", "Avenida do Colégio Português", 41.382,
            -8.726, true, true, true));
    stations.put(12L,
        new Station(12L, stationTypes.get(1L), "Darque", "Rua da Estação", 41.680195, -8.781742,
            true, true, false));
    stations.put(13L,
        new Station(13L, stationTypes.get(1L), "Contumil", "Rua das Linhas de Torres", 41.16583,
            -8.57861, false, true, false));
    stations.put(14L,
        new Station(14L, stationTypes.get(3L), "Ermesinde", "Rua Rodrigues de Freitas", 41.219,
            -8.531, false, false, true));
    stations.put(15L, new Station(15L, stationTypes.get(1L), "São Frutuoso",
        "Avenida Augusto Ferreira Moutinho Ramos", 41.25905, -8.55815, true, true, true));
    stations.put(16L,
        new Station(16L, stationTypes.get(1L), "São Pedro da Torre", "Rua de Tras da Estação",
            41.99, -8667.0, true, false, true));
    stations.put(17L,
        new Station(17L, stationTypes.get(1L), "Viana do Castelo", "Rua Gen. Humberto Delgado",
            41.69519, -8.83133, true, true, false));
    stations.put(18L,
        new Station(18L, stationTypes.get(1L), "Famalicão", "Rua da Estação", 41.416, -8.51, false,
            false, false));
    stations.put(19L,
        new Station(19L, stationTypes.get(1L), "Barroselas", "Tv. da Esquina", 41.64627, -8.70109,
            true, true, false));
    stations.put(20L,
        new Station(20L, stationTypes.get(1L), "Nine", "Rua Francisco Lima Novais", 41.45543,
            -8.54605, true, true, true));
    stations.put(21L,
        new Station(21L, stationTypes.get(1L), "Caminha", "Av. Saraiva de Carvalho", 41.87401,
            -8.83453, true, false, true));
    stations.put(22L,
        new Station(22L, stationTypes.get(3L), "Carvalha", "Rua das Carreiras", 41.97984, -8.70251,
            false, false, true));
    stations.put(23L,
        new Station(23L, stationTypes.get(1L), "Carreço", "Rua da Estação", 41.750408, -8.863376,
            false, true, false));
    stations.put(50L,
        new Station(50L, stationTypes.get(1L), "Leixões", "Avenida Dr. Antunes Guimarães", 41.19205,
            -8.68494, false, true, false));
    stations.put(45L,
        new Station(45L, stationTypes.get(1L), "São Mamede de Infesta", "Rua da Estação", 41.19031,
            -8.61331, false, true, false));
    stations.put(48L,
        new Station(48L, stationTypes.get(1L), "Leça do Balio", "Rua da Estação", 41.21224, -8.6339,
            false, true, false));
    stations.put(43L,
        new Station(43L, stationTypes.get(1L), "São Gemil", "Rua Dr. António dos Santos", 41.19723,
            -8.57907, false, true, false));
  }

  private void loadTrackTypes() {
    trackTypes.put(1L, new TrackType(1L, "single", 1));
    trackTypes.put(2L, new TrackType(2L, "double", 2));
    trackTypes.put(3L, new TrackType(3L, "quadruple", 4));
  }

  private void loadRailLines() {
    railLines.put(1L,
        new RailLine(1L, stations.get(7L), stations.get(5L), companies.get(1L), gauges.get(1L),
            "Ramal São Bento - Campanhã"));
    railLines.put(2L,
        new RailLine(2L, stations.get(5L), stations.get(13L), companies.get(1L), gauges.get(1L),
            "Ramal Campanhã - Contumil"));
    railLines.put(3L,
        new RailLine(3L, stations.get(13L), stations.get(20L), companies.get(1L), gauges.get(1L),
            "Ramal Contumil - Nine"));
    railLines.put(4L,
        new RailLine(4L, stations.get(20L), stations.get(8L), companies.get(1L), gauges.get(1L),
            "Ramal Nine - Barcelos"));
    railLines.put(5L,
        new RailLine(5L, stations.get(8L), stations.get(12L), companies.get(1L), gauges.get(1L),
            "Ramal Barcelos - Darque"));
    railLines.put(6L,
        new RailLine(6L, stations.get(12L), stations.get(17L), companies.get(1L), gauges.get(1L),
            "Ramal Darque - Viana"));
    railLines.put(7L,
        new RailLine(7L, stations.get(17L), stations.get(21L), companies.get(1L), gauges.get(1L),
            "Ramal Viana - Caminha"));
    railLines.put(8L,
        new RailLine(8L, stations.get(21L), stations.get(16L), companies.get(1L), gauges.get(1L),
            "Ramal Caminha - Torre"));
    railLines.put(9L,
        new RailLine(9L, stations.get(16L), stations.get(11L), companies.get(1L), gauges.get(1L),
            "Ramal Torre - Valença"));
    railLines.put(21L,
        new RailLine(21L, stations.get(13L), stations.get(43L), companies.get(1L), gauges.get(1L),
            "Ramal Contumil - São Gemil"));
    railLines.put(22L,
        new RailLine(22L, stations.get(43L), stations.get(45L), companies.get(1L), gauges.get(1L),
            "Ramal São Gemil - São Mamede de Infesta"));
    railLines.put(23L,
        new RailLine(23L, stations.get(45L), stations.get(48L), companies.get(1L), gauges.get(1L),
            "Ramal São Mamede de Infesta - Leça do Balio"));
    railLines.put(24L,
        new RailLine(24L, stations.get(48L), stations.get(50L), companies.get(1L), gauges.get(1L),
            "Ramal Leça do Balio - Leixões"));
  }

  private void loadLineSegments() {
    lineSegments.put(1L,
        new LineSegment(1L, companies.get(1L), trackTypes.get(3L), railLines.get(1L), true, 8000.0,
            100.0, 2618.0, 1));
    lineSegments.put(3L,
        new LineSegment(3L, companies.get(1L), trackTypes.get(3L), railLines.get(2L), true, 8000.0,
            100.0, 2443.0, 1));
    lineSegments.put(10L,
        new LineSegment(10L, companies.get(1L), trackTypes.get(2L), railLines.get(3L), true, 8000.0,
            100.0, 29003.0, 1));
    lineSegments.put(11L,
        new LineSegment(11L, companies.get(1L), trackTypes.get(2L), railLines.get(3L), true, 8000.0,
            100.0, 10000.0, 2));
    lineSegments.put(15L,
        new LineSegment(15L, companies.get(1L), trackTypes.get(2L), railLines.get(4L), true, 8000.0,
            100.0, 5286.0, 1));
    lineSegments.put(16L,
        new LineSegment(16L, companies.get(1L), trackTypes.get(2L), railLines.get(4L), true, 8000.0,
            100.0, 0.0, 2));
    lineSegments.put(14L,
        new LineSegment(14L, companies.get(1L), trackTypes.get(2L), railLines.get(5L), true, 8000.0,
            100.0, 10387.0, 1));
    lineSegments.put(12L,
        new LineSegment(12L, companies.get(1L), trackTypes.get(2L), railLines.get(5L), true, 8000.0,
            100.0, 12000.0, 2));
    lineSegments.put(13L,
        new LineSegment(13L, companies.get(1L), trackTypes.get(2L), railLines.get(5L), true, 8000.0,
            100.0, 8000.0, 3));
    lineSegments.put(20L,
        new LineSegment(20L, companies.get(1L), trackTypes.get(2L), railLines.get(6L), true, 8000.0,
            100.0, 6000.0, 1));
    lineSegments.put(18L,
        new LineSegment(18L, companies.get(1L), trackTypes.get(1L), railLines.get(7L), true, 8000.0,
            100.0, 6000.0, 1));
    lineSegments.put(21L,
        new LineSegment(21L, companies.get(1L), trackTypes.get(1L), railLines.get(7L), true, 8000.0,
            100.0, 3000.0, 2));
    lineSegments.put(22L,
        new LineSegment(22L, companies.get(1L), trackTypes.get(1L), railLines.get(7L), true, 8000.0,
            100.0, 15000.0, 3));
    lineSegments.put(25L,
        new LineSegment(25L, companies.get(1L), trackTypes.get(1L), railLines.get(8L), true, 8000.0,
            100.0, 20829.0, 1));
    lineSegments.put(26L,
        new LineSegment(26L, companies.get(1L), trackTypes.get(1L), railLines.get(9L), true, 8000.0,
            100.0, 4264.0, 1));
    lineSegments.put(30L,
        new LineSegment(30L, companies.get(1L), trackTypes.get(2L), railLines.get(21L), true,
            8000.0, 100.0, 3883.0, 1));
    lineSegments.put(31L,
        new LineSegment(31L, companies.get(1L), trackTypes.get(2L), railLines.get(22L), true,
            8000.0, 100.0, 1174.0, 1));
    lineSegments.put(32L,
        new LineSegment(32L, companies.get(1L), trackTypes.get(2L), railLines.get(22L), true,
            8000.0, 100.0, 2534.0, 2));
    lineSegments.put(33L,
        new LineSegment(33L, companies.get(1L), trackTypes.get(2L), railLines.get(23L), true,
            8000.0, 100.0, 1566.0, 1));
    lineSegments.put(34L,
        new LineSegment(34L, companies.get(1L), trackTypes.get(2L), railLines.get(23L), true,
            8000.0, 100.0, 1453.0, 2));
    lineSegments.put(35L,
        new LineSegment(35L, companies.get(1L), trackTypes.get(2L), railLines.get(24L), true,
            8100.0, 100.0, 3597.0, 1));
    lineSegments.put(36L,
        new LineSegment(36L, companies.get(1L), trackTypes.get(2L), railLines.get(24L), true,
            8000.0, 100.0, 4334.0, 2));
  }

  private void loadSidings() {
    sidings.put(18L, new Siding(lineSegments.get(18L), 2000.0, 20000.0));
    sidings.put(21L, new Siding(lineSegments.get(21L), 2000.0, 864.0));
    sidings.put(25L, new Siding(lineSegments.get(25L), 11000.0, 266.0));
  }

  private void loadWagonTypes() {
    wagonTypes.put(1L, new WagonType(1L, "Cereal wagon"));
    wagonTypes.put(2L, new WagonType(2L, "Covered wagon with sliding door"));
    wagonTypes.put(3L, new WagonType(3L, "Container wagon (max 40'' HC)"));
    wagonTypes.put(4L, new WagonType(4L, "Biodiesel wagon"));
    wagonTypes.put(5L, new WagonType(5L, "Wood wagon"));
  }

  private void loadWagonModels() {
    wagonModels.put(1245L,
        new WagonModel(1245L, wagonTypes.get(1L), null, "Tadgs 32 94 082 3", 56.0, 75.0, 24.0,
            3072.0, 17240.0, 4270.0, 120.0, 2, "Duplo"));
    wagonModels.put(1278L,
        new WagonModel(1278L, wagonTypes.get(1L), null, "Tdgs 41 94 074 1", 26.2, 38.0, 13.8,
            3120.0, 9640.0, 4165.5, 100.0, 2, "Duplo"));
    wagonModels.put(1325L,
        new WagonModel(1325L, wagonTypes.get(2L), null, "Gabs 81 94 181 1", 50.2, 110.0, 29.8,
            3180.0, 21700.0, 4170.0, 100.0, 2, "Duplo"));
    wagonModels.put(1104L,
        new WagonModel(1104L, wagonTypes.get(3L), null, "Regmms 32 94 356 3", 60.6, 76.3, 21.2,
            3104.0, 14040.0, 2535.0, 120.0, 2, "Duplo"));
    wagonModels.put(985L,
        new WagonModel(985L, wagonTypes.get(3L), null, "Lgs 22 94 441 6", 28.1, 76.3, 11.9, 2850.0,
            13860.0, 1060.0, 120.0, 1, "Simples"));
    wagonModels.put(987L,
        new WagonModel(987L, wagonTypes.get(3L), null, "Sgnss 12 94 455 2", 68.4, 76.3, 21.6,
            2950.0, 18116.0, 1030.0, 120.0, 2, "Duplo"));
    wagonModels.put(1523L,
        new WagonModel(1523L, wagonTypes.get(3L), null, "Zaes 81 94 788", 57.1, 64.6, 22.9, 2950.0,
            13800.0, 1030.0, 120.0, 2, "Duplo"));
    wagonModels.put(1212L,
        new WagonModel(1212L, wagonTypes.get(3L), null, "Kbs 41 94 333", 25.8, 62.7, 14.2, 2842.0,
            14020.0, 1030.0, 120.0, 2, "Simples"));
  }

  private void loadWagonGaugeCompat() {
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1245L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1278L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1325L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1104L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(985L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(987L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(987L), gauges.get(2L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1523L), gauges.get(1L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1523L), gauges.get(2L)));
    wagonGaugeCompat.add(new WagonGaugeCompatibility(wagonModels.get(1212L), gauges.get(1L)));
  }

  private void loadLocomotiveTypes() {
    locoTypes.put(1L, new LocomotiveType(1L, "eletric"));
    locoTypes.put(2L, new LocomotiveType(2L, "diesel"));
  }

  private void loadLocomotiveModels() {
    locoModels.put(1L,
        new LocomotiveModel(1L, null, locoTypes.get(1L), 2, "Bo-Bo", 5600.0, 19.2, 3.0, 4.375, 87.0,
            220.0, 70.0, 300.0));
    locoModels.put(2L,
        new LocomotiveModel(2L, null, locoTypes.get(2L), 2, "Co-Co", 1623.0, 19.084, 3.062, 4.31,
            117.0, 100.0, 42.5, 396.0));
    locoModels.put(3L,
        new LocomotiveModel(3L, null, locoTypes.get(2L), 3, "Co-Co", 3178.0, 23.02, 3000.0, 4.264,
            124.0, 120.0, 100.0, 400.0));
  }

  private void loadLocoGaugeCompat() {
    locoGaugeCompat.add(new LocomotiveGaugeCompatibility(locoModels.get(1L), gauges.get(1L)));
    locoGaugeCompat.add(new LocomotiveGaugeCompatibility(locoModels.get(2L), gauges.get(1L)));
    locoGaugeCompat.add(new LocomotiveGaugeCompatibility(locoModels.get(3L), gauges.get(1L)));
  }

  private void loadLocomotives() {
    locomotives.put(5621L,
        new Locomotive(5621L, companies.get(2L), locoModels.get(1L), "Inês", 1995));
    locomotives.put(5623L,
        new Locomotive(5623L, companies.get(2L), locoModels.get(1L), "Paz", 1995));
    locomotives.put(5630L,
        new Locomotive(5630L, companies.get(2L), locoModels.get(1L), "Helena", 1996));
    locomotives.put(1903L,
        new Locomotive(1903L, companies.get(2L), locoModels.get(2L), "Eva", 1981));
    locomotives.put(5034L,
        new Locomotive(5034L, companies.get(2L), locoModels.get(3L), "Adriana", 2017));
    locomotives.put(5036L,
        new Locomotive(5036L, companies.get(2L), locoModels.get(3L), "Marina", 2017));
    locomotives.put(335001L,
        new Locomotive(335001L, companies.get(9L), locoModels.get(3L), null, 2019));
    locomotives.put(335003L,
        new Locomotive(335003L, companies.get(9L), locoModels.get(3L), null, 2019));
  }

  private void loadRoutes() {
    routes.put(1L, new Route(1L, companies.get(2L), "Rota do Douro",new RouteSegment[]{}));
    routes.put(2L, new Route(2L, companies.get(2L), "Rota do Minho",new RouteSegment[]{}));
  }

  private void loadRouteSegments() {
    // Rota 1 (id=1) – Leixões -> Valença
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(24L),1,0)); // Leça do Balio - Leixões
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(23L),2,0)); // São Mamede - Leça do Balio
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(22L),3,0)); // São Gemil - São Mamede
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(21L),4,0)); // Contumil - São Gemil
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(3L),5,0));  // Contumil - Nine
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(4L),6,0));  // Nine - Barcelos
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(5L),7,0));  // Barcelos - Darque
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(6L),8,0));  // Darque - Viana
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(7L),9,0));  // Viana - Caminha
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(8L),10,0));  // Caminha - Torre
    routeSegments.add(new RouteSegment(routes.get(1L), railLines.get(9L),11,0));  // Torre - Valença

    // Rota 2 (id=2) – Valença -> Leixões (inverso)
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(9L),12,0));  // Torre - Valença
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(8L),13,0));  // Caminha - Torre
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(7L),14,0));  // Viana - Caminha
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(6L),15,0));  // Darque - Viana
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(5L),16,0));  // Barcelos - Darque
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(4L),17,0));  // Nine - Barcelos
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(3L),18,0));  // Contumil - Nine
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(21L),19,0)); // Contumil - São Gemil
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(22L),20,0)); // São Gemil - São Mamede
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(23L),21,0)); // São Mamede - Leça do Balio
    routeSegments.add(new RouteSegment(routes.get(2L), railLines.get(24L),22,0)); // Leça do Balio - Leixões
  }


  private void loadTrainsAndTrainLocos() {
    trains.put(5421L,
        new Train(5421L, companies.get(2L), routes.get(1L), TrainStatus.fromString("ready"),
            LocalDateTime.parse("03-10-2025 09:45:00", TRAIN_TS), new ArrayList<>(),
            new ArrayList<>()));
    locosByTrain.computeIfAbsent(5421L, k -> new ArrayList<>()).add(locomotives.get(5621L));
    locosByTrain.computeIfAbsent(5421L, k -> new ArrayList<>()).add(locomotives.get(5623L));
    trains.put(5435L,
        new Train(5435L, companies.get(2L), routes.get(2L), TrainStatus.fromString("waiting"),
            LocalDateTime.parse("03-10-2025 18:00:00", TRAIN_TS), new ArrayList<>(),
            new ArrayList<>()));
    locosByTrain.computeIfAbsent(5435L, k -> new ArrayList<>()).add(locomotives.get(5623L));
    trains.put(5437L,
        new Train(5437L, companies.get(2L), routes.get(2L), TrainStatus.fromString("waiting"),
            LocalDateTime.parse("06-10-2025 10:00:00", TRAIN_TS), new ArrayList<>(),
            new ArrayList<>()));
    locosByTrain.computeIfAbsent(5437L, k -> new ArrayList<>()).add(locomotives.get(5621L));

    // Add parked trains (no route, status READY) with current station for assignment purposes
    trains.put(5440L,
        new Train(5440L, companies.get(2L), null, TrainStatus.fromString("ready"),
            LocalDateTime.parse("01-10-2025 08:00:00", TRAIN_TS), new ArrayList<>(),
            new ArrayList<>()));
    locosByTrain.computeIfAbsent(5440L, k -> new ArrayList<>()).add(locomotives.get(5621L));
    trains.get(5440L).setCurrentStation(stations.get(5L)); // Porto Campanhã

    trains.put(5441L,
        new Train(5441L, companies.get(2L), null, TrainStatus.fromString("ready"),
            LocalDateTime.parse("02-10-2025 09:00:00", TRAIN_TS), new ArrayList<>(),
            new ArrayList<>()));
    locosByTrain.computeIfAbsent(5441L, k -> new ArrayList<>()).add(locomotives.get(5623L));
    trains.get(5441L).setCurrentStation(stations.get(11L)); // Valença
  }

  private void loadWagons() {
    wagons.put(1L,
        new Wagon(1L, companies.get(2L), wagonModels.get(1104L), "3563077", 1987, "water", 327.0));
    wagons.put(2L,
        new Wagon(2L, companies.get(2L), wagonModels.get(1104L), "3563078", 1987, "milk", 350.0));
    wagons.put(3L,
        new Wagon(3L, companies.get(2L), wagonModels.get(1104L), "3563079", 1987, "cookie", 389.0));
    wagons.put(4L,
        new Wagon(4L, companies.get(2L), wagonModels.get(1104L), "3563080", 1987, "phone", 130.0));
    wagons.put(5L,
        new Wagon(5L, companies.get(2L), wagonModels.get(1104L), "3563081", 1987, "pen", 89.0));
    wagons.put(6L,
        new Wagon(6L, companies.get(2L), wagonModels.get(1104L), "3563082", 1987, "book", 101.0));
    wagons.put(7L,
        new Wagon(7L, companies.get(2L), wagonModels.get(1104L), "3563083", 1987, "wallet", 125.0));
    wagons.put(8L,
        new Wagon(8L, companies.get(2L), wagonModels.get(1104L), "3563084", 1987, "perfum", 200.0));
    wagons.put(9L,
        new Wagon(9L, companies.get(2L), wagonModels.get(1104L), "3563085", 1987, "shoes", 217.0));
    wagons.put(10L,
        new Wagon(10L, companies.get(2L), wagonModels.get(1104L), "3563086", 1987, "jeans", 34.0));
    wagons.put(11L,
        new Wagon(11L, companies.get(2L), wagonModels.get(1104L), "3563087", 1987, "meat", 600.0));
    wagons.put(12L,
        new Wagon(12L, companies.get(2L), wagonModels.get(1104L), "3563088", 1987, "lamps", 430.0));
    wagons.put(13L,
        new Wagon(13L, companies.get(2L), wagonModels.get(1104L), "3563089", 1987, "charger",
            276.0));
    wagons.put(14L,
        new Wagon(14L, companies.get(2L), wagonModels.get(1104L), "3563090", 1987, "rings", 90.0));
    wagons.put(15L,
        new Wagon(15L, companies.get(2L), wagonModels.get(1104L), "3563091", 1987, "fish", 560.0));
    wagons.put(16L,
        new Wagon(16L, companies.get(2L), wagonModels.get(1104L), "3563092", 1987, "potato",
            430.0));
    wagons.put(17L,
        new Wagon(17L, companies.get(2L), wagonModels.get(1245L), "0823045", 1990, "eletronics",
            401.0));
    wagons.put(18L,
        new Wagon(18L, companies.get(2L), wagonModels.get(1245L), "0823046", 1990, "windows",
            350.0));
    wagons.put(19L,
        new Wagon(19L, companies.get(2L), wagonModels.get(1245L), "0823047", 1990, "doors", 270.0));
    wagons.put(20L,
        new Wagon(20L, companies.get(2L), wagonModels.get(1245L), "0823048", 1990, "oranges",
            290.0));
    wagons.put(21L,
        new Wagon(21L, companies.get(2L), wagonModels.get(1278L), "0741001", 1977, "banana",
            305.0));
    wagons.put(22L,
        new Wagon(22L, companies.get(2L), wagonModels.get(1278L), "0741002", 1977, "vegetables",
            318.0));
    wagons.put(23L,
        new Wagon(23L, companies.get(2L), wagonModels.get(1278L), "0741003", 1977, "fridges",
            167.0));
    wagons.put(24L,
        new Wagon(24L, companies.get(2L), wagonModels.get(1278L), "0741004", 1977, "gold", 50.0));
    wagons.put(25L,
        new Wagon(25L, companies.get(2L), wagonModels.get(1278L), "0741005", 1977, "medicine",
            800.0));
    wagons.put(26L,
        new Wagon(26L, companies.get(2L), wagonModels.get(1278L), "0741006", 1977, "rockets",
            489.0));
    wagons.put(27L,
        new Wagon(27L, companies.get(2L), wagonModels.get(1325L), "1811010", 1977, "keys", 400.0));
    wagons.put(28L,
        new Wagon(28L, companies.get(2L), wagonModels.get(1325L), "1811011", 1977, "umbrellas",
            256.0));
    wagons.put(29L,
        new Wagon(29L, companies.get(2L), wagonModels.get(1325L), "1811012", 1977, "towel", 300.0));
    wagons.put(30L,
        new Wagon(30L, companies.get(2L), wagonModels.get(1325L), "1811013", 1977, "soap", 492.0));
    wagons.put(31L,
        new Wagon(31L, companies.get(2L), wagonModels.get(1325L), "1811014", 1977, "bags", 367.0));
    wagons.put(32L,
        new Wagon(32L, companies.get(2L), wagonModels.get(1325L), "3330001", 2005, "toys", 367.0));
    wagons.put(33L,
        new Wagon(33L, companies.get(2L), wagonModels.get(1325L), "3330002", 2005, "silver",
            367.0));
    wagons.put(34L,
        new Wagon(34L, companies.get(2L), wagonModels.get(1325L), "3330003", 2005, "work gloves",
            367.0));
    wagons.put(35L,
        new Wagon(35L, companies.get(2L), wagonModels.get(1325L), "3330004", 2005, "tarps", 367.0));
    wagons.put(36L,
        new Wagon(36L, companies.get(2L), wagonModels.get(1325L), "3330005", 2005, "wooden pallets",
            367.0));
    wagons.put(37L,
        new Wagon(37L, companies.get(2L), wagonModels.get(1325L), "3330006", 2005, "wooden pallets",
            367.0));
    wagons.put(38L,
        new Wagon(38L, companies.get(2L), wagonModels.get(1325L), "3330007", 2005, "metal hooks",
            367.0));
    wagons.put(39L,
        new Wagon(39L, companies.get(2L), wagonModels.get(1325L), "3330008", 2005, "flashlight",
            367.0));
    wagons.put(40L,
        new Wagon(40L, companies.get(2L), wagonModels.get(1325L), "3330009", 2005, "tool box",
            367.0));
    wagons.put(41L,
        new Wagon(41L, companies.get(2L), wagonModels.get(1325L), "3330010", 2005, "tool box",
            367.0));
  }

  private void loadFreightsAndWagonFreights() {
    wagonsByFreight.computeIfAbsent(2001L, k -> new ArrayList<>()).add(wagons.get(32L));
    wagonsByFreight.computeIfAbsent(2001L, k -> new ArrayList<>()).add(wagons.get(33L));
    wagonsByFreight.computeIfAbsent(2001L, k -> new ArrayList<>()).add(wagons.get(35L));
    wagonsByFreight.computeIfAbsent(2001L, k -> new ArrayList<>()).add(wagons.get(36L));
    wagonsByFreight.computeIfAbsent(2001L, k -> new ArrayList<>()).add(wagons.get(37L));
    wagonsByFreight.computeIfAbsent(2002L, k -> new ArrayList<>()).add(wagons.get(13L));
    wagonsByFreight.computeIfAbsent(2003L, k -> new ArrayList<>()).add(wagons.get(28L));
    wagonsByFreight.computeIfAbsent(2003L, k -> new ArrayList<>()).add(wagons.get(29L));
    wagonsByFreight.computeIfAbsent(2004L, k -> new ArrayList<>()).add(wagons.get(30L));
    wagonsByFreight.computeIfAbsent(2005L, k -> new ArrayList<>()).add(wagons.get(1L));
    wagonsByFreight.computeIfAbsent(2005L, k -> new ArrayList<>()).add(wagons.get(2L));
    wagonsByFreight.computeIfAbsent(2005L, k -> new ArrayList<>()).add(wagons.get(3L));
    wagonsByFreight.computeIfAbsent(2005L, k -> new ArrayList<>()).add(wagons.get(4L));
    wagonsByFreight.computeIfAbsent(2006L, k -> new ArrayList<>()).add(wagons.get(34L));
    wagonsByFreight.computeIfAbsent(2006L, k -> new ArrayList<>()).add(wagons.get(38L));
    wagonsByFreight.computeIfAbsent(2007L, k -> new ArrayList<>()).add(wagons.get(14L));
    wagonsByFreight.computeIfAbsent(2007L, k -> new ArrayList<>()).add(wagons.get(15L));
    wagonsByFreight.computeIfAbsent(2007L, k -> new ArrayList<>()).add(wagons.get(16L));
    wagonsByFreight.computeIfAbsent(2050L, k -> new ArrayList<>()).add(wagons.get(32L));
    wagonsByFreight.computeIfAbsent(2050L, k -> new ArrayList<>()).add(wagons.get(33L));
    wagonsByFreight.computeIfAbsent(2050L, k -> new ArrayList<>()).add(wagons.get(35L));
    wagonsByFreight.computeIfAbsent(2050L, k -> new ArrayList<>()).add(wagons.get(36L));
    wagonsByFreight.computeIfAbsent(2050L, k -> new ArrayList<>()).add(wagons.get(37L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(28L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(29L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(1L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(2L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(3L));
    wagonsByFreight.computeIfAbsent(2051L, k -> new ArrayList<>()).add(wagons.get(4L));
    freights.put(2001L, new Freight(2001L, trains.get(5421L), companies.get(2L), 527.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2001L, List.of())));
    freights.put(2002L, new Freight(2002L, trains.get(5421L), companies.get(2L), 400.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2002L, List.of())));
    freights.put(2003L, new Freight(2003L, trains.get(5435L), companies.get(2L), 450.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2003L, List.of())));
    freights.put(2004L, new Freight(2004L, trains.get(5435L), companies.get(2L), 470.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2004L, List.of())));
    freights.put(2005L, new Freight(2005L, trains.get(5435L), companies.get(2L), 200.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2005L, List.of())));
    freights.put(2006L, new Freight(2006L, trains.get(5435L), companies.get(2L), 300.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2006L, List.of())));
    freights.put(2007L, new Freight(2007L, trains.get(5435L), companies.get(2L), 390.0, "simple",
        LocalDate.parse("03-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2007L, List.of())));
    freights.put(2050L, new Freight(2050L, trains.get(5435L), companies.get(2L), 420.0, "simple",
        LocalDate.parse("06-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2050L, List.of())));
    freights.put(2051L, new Freight(2051L, trains.get(5435L), companies.get(2L), 500.0, "simple",
        LocalDate.parse("06-10-2025", FREIGHT_DATE),
        wagonsByFreight.getOrDefault(2051L, List.of())));
  }

  private void loadScheduledStops() {
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 1, stations.get(50L),
        LocalDateTime.parse("2025-11-21 08:00:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:02:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 2, stations.get(48L),
        LocalDateTime.parse("2025-11-21 08:17:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:19:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 1, stations.get(11L),
        LocalDateTime.parse("2025-11-21 08:00:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:02:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 2, stations.get(16L),
        LocalDateTime.parse("2025-11-21 08:17:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:19:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 3, stations.get(21L),
        LocalDateTime.parse("2025-11-21 08:34:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:36:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 4, stations.get(17L),
        LocalDateTime.parse("2025-11-21 08:51:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:53:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 5, stations.get(12L),
        LocalDateTime.parse("2025-11-21 09:08:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:10:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 6, stations.get(8L),
        LocalDateTime.parse("2025-11-21 09:25:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:27:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 7, stations.get(20L),
        LocalDateTime.parse("2025-11-21 09:42:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:44:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 8, stations.get(13L),
        LocalDateTime.parse("2025-11-21 09:59:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:01:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 9, stations.get(43L),
        LocalDateTime.parse("2025-11-21 10:16:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:18:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 10, stations.get(45L),
        LocalDateTime.parse("2025-11-21 10:33:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:35:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 11, stations.get(48L),
        LocalDateTime.parse("2025-11-21 10:50:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:52:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(2L), 12, stations.get(50L),
        LocalDateTime.parse("2025-11-21 11:07:00", STOP_TS), null));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 3, stations.get(45L),
        LocalDateTime.parse("2025-11-21 08:34:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:36:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 4, stations.get(43L),
        LocalDateTime.parse("2025-11-21 08:51:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:53:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 5, stations.get(13L),
        LocalDateTime.parse("2025-11-21 09:08:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:10:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 6, stations.get(20L),
        LocalDateTime.parse("2025-11-21 09:25:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:27:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 7, stations.get(8L),
        LocalDateTime.parse("2025-11-21 09:42:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:44:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 8, stations.get(12L),
        LocalDateTime.parse("2025-11-21 09:59:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:01:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 9, stations.get(17L),
        LocalDateTime.parse("2025-11-21 10:16:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:18:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 10, stations.get(21L),
        LocalDateTime.parse("2025-11-21 10:33:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:35:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 11, stations.get(16L),
        LocalDateTime.parse("2025-11-21 10:50:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:52:00", STOP_TS)));
    scheduledStops.add(new RouteStop(RouteStopKind.SCHEDULED, routes.get(1L), 12, stations.get(11L),
        LocalDateTime.parse("2025-11-21 11:07:00", STOP_TS), null));
  }

  private void loadExecutedStops() {
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 1, stations.get(50L),
        LocalDateTime.parse("2025-11-21 08:00:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:02:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 2, stations.get(48L),
        LocalDateTime.parse("2025-11-21 08:17:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:19:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 3, stations.get(45L),
        LocalDateTime.parse("2025-11-21 08:34:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:36:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 4, stations.get(43L),
        LocalDateTime.parse("2025-11-21 08:51:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:53:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 5, stations.get(13L),
        LocalDateTime.parse("2025-11-21 09:08:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:10:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 6, stations.get(20L),
        LocalDateTime.parse("2025-11-21 09:25:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:27:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 7, stations.get(8L),
        LocalDateTime.parse("2025-11-21 09:42:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:44:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 8, stations.get(12L),
        LocalDateTime.parse("2025-11-21 09:59:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:01:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 9, stations.get(17L),
        LocalDateTime.parse("2025-11-21 10:16:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:18:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 10, stations.get(21L),
        LocalDateTime.parse("2025-11-21 10:33:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:35:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 11, stations.get(16L),
        LocalDateTime.parse("2025-11-21 10:50:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:52:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(1L), 12, stations.get(11L),
        LocalDateTime.parse("2025-11-21 11:07:00", STOP_TS), null));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 1, stations.get(11L),
        LocalDateTime.parse("2025-11-21 08:00:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:02:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 2, stations.get(16L),
        LocalDateTime.parse("2025-11-21 08:17:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:19:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 3, stations.get(21L),
        LocalDateTime.parse("2025-11-21 08:34:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:36:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 4, stations.get(17L),
        LocalDateTime.parse("2025-11-21 08:51:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 08:53:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 5, stations.get(12L),
        LocalDateTime.parse("2025-11-21 09:08:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:10:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 6, stations.get(8L),
        LocalDateTime.parse("2025-11-21 09:25:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:27:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 7, stations.get(20L),
        LocalDateTime.parse("2025-11-21 09:42:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 09:44:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 8, stations.get(13L),
        LocalDateTime.parse("2025-11-21 09:59:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:01:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 9, stations.get(43L),
        LocalDateTime.parse("2025-11-21 10:16:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:18:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 10, stations.get(45L),
        LocalDateTime.parse("2025-11-21 10:33:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:35:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 11, stations.get(48L),
        LocalDateTime.parse("2025-11-21 10:50:00", STOP_TS),
        LocalDateTime.parse("2025-11-21 10:52:00", STOP_TS)));
    executedStops.add(new RouteStop(RouteStopKind.EXECUTED, routes.get(2L), 12, stations.get(50L),
        LocalDateTime.parse("2025-11-21 11:07:00", STOP_TS), null));
  }

  /**
   * Reconstrói os Train com as locomotivas e wagons correctos:
   * - locomotivas vêm de locosByTrain
   * - wagons são agregados a partir dos Freights (wagonsByFreight / freights)
   */
  private void rebuildTrainsWithConsist() {
    // Construir wagons por train a partir dos Freights
    Map<Long, List<Wagon>> wagonsByTrain = new HashMap<>();

    for (Freight f : freights.values()) {
      Train freightTrain = f.getTrain();
      if (freightTrain == null) {
        continue;
      }

      Long trainId = freightTrain.getId();
      List<Wagon> listForTrain = wagonsByTrain.get(trainId);
      if (listForTrain == null) {
        listForTrain = new ArrayList<>();
        wagonsByTrain.put(trainId, listForTrain);
      }

      for (Wagon w : f.getWagons()) {
        if (w != null && !listForTrain.contains(w)) {
          listForTrain.add(w);
        }
      }
    }

    // Agora reconstruímos o mapa de trains com listas completas
    Map<Long, Train> rebuilt = new HashMap<>();

    for (Train oldTrain : trains.values()) {
      Long id = oldTrain.getId();

      List<Locomotive> locos = locosByTrain.get(id);
      if (locos == null) {
        locos = new ArrayList<>();
      } else {
        locos = new ArrayList<>(locos); // cópia defensiva
      }

      List<Wagon> wagonsForTrain = wagonsByTrain.get(id);
      if (wagonsForTrain == null) {
        wagonsForTrain = new ArrayList<>();
      } else {
        wagonsForTrain = new ArrayList<>(wagonsForTrain);
      }

      Train rebuiltTrain = new Train(
          oldTrain.getId(),
          oldTrain.getOperator(),
          oldTrain.getRoute(),
          oldTrain.getStatus(),
          oldTrain.getCreatedAt(),
          locos,
          wagonsForTrain
      );

      rebuilt.put(id, rebuiltTrain);
    }

    trains.clear();
    trains.putAll(rebuilt);
  }

  public Collection<Company> getCompanies() {
    return Collections.unmodifiableCollection(companies.values());
  }

  public Collection<Station> getStations() {
    return Collections.unmodifiableCollection(stations.values());
  }

  public Collection<RailLine> getRailLines() {
    return Collections.unmodifiableCollection(railLines.values());
  }

  public Collection<Train> getTrains() {
    return Collections.unmodifiableCollection(trains.values());
  }

  public Collection<Freight> getFreights() {
    return Collections.unmodifiableCollection(freights.values());
  }

  public List<RouteStop> getScheduledStops() {
    return Collections.unmodifiableList(scheduledStops);
  }

  public List<RouteStop> getExecutedStops() {
    return Collections.unmodifiableList(executedStops);
  }

  public Collection<Maker> getMakers() {
    return Collections.unmodifiableCollection(makers.values());
  }

  public Collection<GaugeType> getGaugeTypes() {
    return Collections.unmodifiableCollection(gaugeTypes.values());
  }

  public Collection<Gauge> getGauges() {
    return Collections.unmodifiableCollection(gauges.values());
  }

  public Collection<StationType> getStationTypes() {
    return Collections.unmodifiableCollection(stationTypes.values());
  }

  public Collection<TrackType> getTrackTypes() {
    return Collections.unmodifiableCollection(trackTypes.values());
  }

  public Collection<LineSegment> getLineSegments() {
    return Collections.unmodifiableCollection(lineSegments.values());
  }

  public Collection<Siding> getSidings() {
    return Collections.unmodifiableCollection(sidings.values());
  }

  public Collection<WagonType> getWagonTypes() {
    return Collections.unmodifiableCollection(wagonTypes.values());
  }

  public Collection<WagonModel> getWagonModels() {
    return Collections.unmodifiableCollection(wagonModels.values());
  }

  public Collection<Wagon> getWagons() {
    return Collections.unmodifiableCollection(wagons.values());
  }

  public Collection<LocomotiveType> getLocomotiveTypes() {
    return Collections.unmodifiableCollection(locoTypes.values());
  }

  public Collection<LocomotiveModel> getLocomotiveModels() {
    return Collections.unmodifiableCollection(locoModels.values());
  }

  public Collection<Locomotive> getLocomotives() {
    return Collections.unmodifiableCollection(locomotives.values());
  }

  public Collection<Route> getRoutes() {
    return Collections.unmodifiableCollection(routes.values());
  }

  public List<RouteSegment> getRouteSegments() {
    return Collections.unmodifiableList(routeSegments);
  }

  public List<WagonGaugeCompatibility> getWagonGaugeCompat() {
    return Collections.unmodifiableList(wagonGaugeCompat);
  }

  public List<LocomotiveGaugeCompatibility> getLocomotiveGaugeCompat() {
    return Collections.unmodifiableList(locoGaugeCompat);
  }

}