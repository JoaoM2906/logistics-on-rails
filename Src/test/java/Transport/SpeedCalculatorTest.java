//package Transport;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import transport.calc.SegmentSpeedCalculator;
//import transport.domain.companies.Company;
//import transport.domain.infrastructure.*;
//import transport.domain.operations.Route;
//import transport.domain.operations.Train;
//import transport.domain.operations.TrainStatus;
//import transport.domain.rollingstock.*;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class SegmentSpeedCalculatorTest {
//
//    private SegmentSpeedCalculator calculator;
//    private Company operator;
//    private Gauge gauge;
//    private Station station;
//    private RailLine railLine;
//    private LineSegment segment;
//
//    @BeforeEach
//    void setUp() {
//        calculator = new SegmentSpeedCalculator();
//        operator = new Company(1L, "VAT123", "Test Operator", "TO", false, true);
//        gauge = new Gauge(1L, new GaugeType(1L, "Standard", "1435mm"), 1L, 1435);
//        station = new Station(1L,
//            new StationType(1L, "Freight"),
//            "Station A",
//            "Address",
//            0.0,
//            0.0,
//            true,
//            true,
//            true);
//        railLine = new RailLine(1L, station, station, operator, gauge, "Line 1");
//        // length = 1000 m, speed limit = 120 km/h
//        segment = new LineSegment(
//            1L,
//            operator,
//            new TrackType(1L, "Single", 1),
//            railLine,
//            true,
//            1000.0,
//            120.0,
//            1000.0,
//            1
//        );
//    }
//
//    @Test
//    void testLightStrongTrain_SegmentLimited() {
//        // Train: 2 powerful locomotives (5000 kW each), 2 light wagons
//        LocomotiveModel locoModel = new LocomotiveModel(
//            1L,
//            operator,
//            new LocomotiveType(1L, "Electric"),
//            2,
//            "Bo-Bo",
//            5000.0,  // power kW
//            20.0,    // weight tons
//            3.0,
//            4.0,
//            80.0,
//            200.0,
//            150.0,   // operational speed km/h
//            300.0
//        );
//        Locomotive loco1 = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
//        Locomotive loco2 = new Locomotive(2L, operator, locoModel, "Loco2", 2020);
//
//        WagonModel wagonModel = new WagonModel(
//            1L,
//            new WagonType(1L, "Flat"),
//            operator,
//            "Flat1",
//            20.0,   // tare tons
//            50.0,
//            10.0,
//            3000.0,
//            12000.0,
//            4000.0,
//            100.0,
//            2,
//            "2-2"
//        );
//        Wagon wagon1 = new Wagon(1L, operator, wagonModel, "W1", 2020, "Cargo", 10.0);
//        Wagon wagon2 = new Wagon(2L, operator, wagonModel, "W2", 2020, "Cargo", 10.0);
//
//        Train train = new Train(
//            1L,
//            operator,
//            new Route(1L, operator, "Route1"),
//            TrainStatus.READY,
//            LocalDateTime.now(),
//            List.of(loco1, loco2),
//            List.of(wagon1, wagon2)
//        );
//
//        double speed = calculator.calculateEffectiveSpeed(train, segment);
//
//        // Deve ser > 0 e não pode ultrapassar o limite da via
//        assertTrue(speed > 0.0, "Speed must be positive");
//        assertTrue(speed <= segment.getMaxSpeedKmH() + 1e-6,
//            "Speed must not exceed segment speed limit");
//
//        // Comboio leve e muito potente num segmento curto:
//        // esperamos uma velocidade média alta, próxima do limite (mas ligeiramente abaixo
//        // por causa da fase de aceleração desde 0 km/h).
//        assertTrue(speed > segment.getMaxSpeedKmH() * 0.7,
//            "Light, powerful train should get reasonably close to segment limit");
//    }
//
//
//    @Test
//    void testMixedTrain_SegmentStillUpperBound() {
//        // Train: 2 locomotives (3000 kW each), 3 wagons
//        LocomotiveModel locoModel = new LocomotiveModel(
//            1L,
//            operator,
//            new LocomotiveType(1L, "Electric"),
//            2,
//            "Bo-Bo",
//            3000.0,
//            20.0,
//            3.0,
//            4.0,
//            70.0,
//            150.0,
//            120.0, // operational speed km/h
//            250.0
//        );
//        Locomotive loco1 = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
//        Locomotive loco2 = new Locomotive(2L, operator, locoModel, "Loco2", 2020);
//
//        WagonModel wagonModel = new WagonModel(
//            1L,
//            new WagonType(1L, "Box"),
//            operator,
//            "Box1",
//            40.0,
//            60.0,
//            10.0,
//            3000.0,
//            12000.0,
//            4000.0,
//            100.0,
//            2,
//            "2-2"
//        );
//        Wagon wagon1 = new Wagon(1L, operator, wagonModel, "W1", 2020, "Goods", 40.0);
//        Wagon wagon2 = new Wagon(2L, operator, wagonModel, "W2", 2020, "Goods", 40.0);
//        Wagon wagon3 = new Wagon(3L, operator, wagonModel, "W3", 2020, "Goods", 40.0);
//
//        Train train = new Train(
//            1L,
//            operator,
//            new Route(1L, operator, "Route1"),
//            TrainStatus.READY,
//            LocalDateTime.now(),
//            List.of(loco1, loco2),
//            List.of(wagon1, wagon2, wagon3)
//        );
//
//        double speed = calculator.calculateEffectiveSpeed(train, segment);
//
//        assertTrue(speed > 0.0, "Speed must be positive");
//        assertTrue(speed <= segment.getMaxSpeedKmH() + 1e-6,
//            "Speed must not exceed segment speed limit");
//
//        // Potência alta e comboio médio → deve andar relativamente rápido
//        assertTrue(speed > segment.getMaxSpeedKmH() * 0.6,
//            "Mixed train with good power should run at a decent fraction of segment limit");
//    }
//
//    @Test
//    void testSingleLocomotiveNoWagons() {
//        // Train: 1 locomotive (2000 kW), no wagons
//        LocomotiveModel locoModel = new LocomotiveModel(
//            1L,
//            operator,
//            new LocomotiveType(1L, "Electric"),
//            2,
//            "Bo-Bo",
//            2000.0,
//            20.0,
//            3.0,
//            4.0,
//            50.0,
//            140.0,
//            100.0, // operational speed km/h
//            200.0
//        );
//        Locomotive loco = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
//
//        Train train = new Train(
//            1L,
//            operator,
//            new Route(1L, operator, "Route1"),
//            TrainStatus.READY,
//            LocalDateTime.now(),
//            List.of(loco),
//            List.of()
//        );
//
//        double speed = calculator.calculateEffectiveSpeed(train, segment);
//
//        double locoMax = locoModel.getOperationalSpeedKmH();
//
//        assertTrue(speed > 0.0, "Speed must be positive");
//        assertTrue(speed <= locoMax + 1e-6,
//            "Speed must not exceed locomotive operational speed");
//        assertTrue(speed <= segment.getMaxSpeedKmH() + 1e-6,
//            "Speed must not exceed segment speed limit");
//
//        // Comboio ultraleve → média muito perto da velocidade máxima da loco
//        assertTrue(speed > locoMax * 0.8,
//            "Light locomotive-only train should reach a large fraction of its max speed");
//    }
//
//    @Test
//    void testNullInputs() {
//        Train train = new Train(
//            1L,
//            operator,
//            new Route(1L, operator, "Route1"),
//            TrainStatus.READY,
//            LocalDateTime.now(),
//            List.of(),
//            List.of()
//        );
//
//        assertThrows(IllegalArgumentException.class,
//            () -> calculator.calculateEffectiveSpeed(null, segment),
//            "Should throw exception for null train");
//
//        assertThrows(IllegalArgumentException.class,
//            () -> calculator.calculateEffectiveSpeed(train, null),
//            "Should throw exception for null segment");
//    }
//}
