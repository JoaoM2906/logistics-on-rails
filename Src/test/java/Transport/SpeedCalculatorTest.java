package Transport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import transport.domain.companies.Company;
import transport.domain.infrastructure.*;
import transport.domain.operations.Route;
import transport.calc.SegmentSpeedCalculator;
import transport.domain.operations.Train;
import transport.domain.operations.TrainStatus;
import transport.domain.rollingstock.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SegmentSpeedCalculatorTest {

    private SegmentSpeedCalculator calculator;
    private Company operator;
    private Gauge gauge;
    private Station station;
    private RailLine railLine;
    private LineSegment segment;

    @BeforeEach
    void setUp() {
        calculator = new SegmentSpeedCalculator();
        operator = new Company(1L, "VAT123", "Test Operator", "TO", false, true);
        gauge = new Gauge(1L, new GaugeType(1L, "Standard", "1435mm"), 1L, 1435);
        station = new Station(1L, new StationType(1L, "Freight"), "Station A", "Address", 0.0, 0.0, true, true, true);
        railLine = new RailLine(1L, station, station, operator, gauge, "Line 1");
        segment = new LineSegment(1L, operator, new TrackType(1L, "Single", 1), railLine, true, 1000.0, 120.0, 1000.0, 1);
    }

    @Test
    void testLightStrongTrain_SegmentLimited() {
        // Train: 2 powerful locomotives (5000 kW each), 2 light wagons (20 tons each)
        LocomotiveModel locoModel = new LocomotiveModel(1L, operator, new LocomotiveType(1L, "Electric"), 2, "Bo-Bo", 5000.0, 20.0, 3.0, 4.0, 80.0, 200.0, 150.0, 300.0);
        Locomotive loco1 = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
        Locomotive loco2 = new Locomotive(2L, operator, locoModel, "Loco2", 2020);
        WagonModel wagonModel = new WagonModel(1L, new WagonType(1L, "Flat"), operator, "Flat1", 20.0, 50.0, 10.0, 3000.0, 12000.0, 4000.0, 100.0, 2, "2-2");
        Wagon wagon1 = new Wagon(1L, operator, wagonModel, "W1", 2020, "Cargo", 10.0);
        Wagon wagon2 = new Wagon(2L, operator, wagonModel, "W2", 2020, "Cargo", 10.0);
        Train train = new Train(1L, operator, new Route(1L, operator, "Route1"), TrainStatus.READY, LocalDateTime.now(), List.of(loco1, loco2), List.of(wagon1, wagon2));

        // Total power: 10000 kW, Total weight: 80 (loco) + 20*2 (wagons) = 120 tons
        // Power-based speed: 1000 * (10000/120) = 83333 km/h (capped at 150 km/h)
        // Segment limit: 120 km/h
        double speed = calculator.calculateEffectiveSpeed(train, segment);
        assertEquals(120.0, speed, 0.001, "Speed should be limited by segment (120 km/h)");
    }

    @Test
    void testHeavyWeakTrain_PowerLimited() {
        // Train: 1 weak locomotive (1000 kW), 5 heavy wagons (100 tons each)
        LocomotiveModel locoModel = new LocomotiveModel(1L, operator, new LocomotiveType(1L, "Diesel"), 2, "Bo-Bo", 1000.0, 20.0, 3.0, 4.0, 60.0, 100.0, 80.0, 200.0);
        Locomotive loco = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
        WagonModel wagonModel = new WagonModel(1L, new WagonType(1L, "Hopper"), operator, "Hopper1", 80.0, 100.0, 20.0, 3000.0, 12000.0, 4000.0, 80.0, 2, "2-2");
        Wagon wagon1 = new Wagon(1L, operator, wagonModel, "W1", 2020, "Coal", 80.0);
        Wagon wagon2 = new Wagon(2L, operator, wagonModel, "W2", 2020, "Coal", 80.0);
        Wagon wagon3 = new Wagon(3L, operator, wagonModel, "W3", 2020, "Coal", 80.0);
        Wagon wagon4 = new Wagon(4L, operator, wagonModel, "W4", 2020, "Coal", 80.0);
        Wagon wagon5 = new Wagon(5L, operator, wagonModel, "W5", 2020, "Coal", 80.0);
        Train train = new Train(1L, operator, new Route(1L, operator, "Route1"), TrainStatus.READY, LocalDateTime.now(), List.of(loco), List.of(wagon1, wagon2, wagon3, wagon4, wagon5));

        // Total power: 1000 kW, Total weight: 60 (loco) + 100*5 (wagons) = 560 tons
        // Power-based speed: 1000 * (1000/560) = 1785.71 km/h (capped at 80 km/h)
        // Segment limit: 120 km/h
        double speed = calculator.calculateEffectiveSpeed(train, segment);
        assertEquals(80.0, speed, 0.001, "Speed should be limited by locomotive operational speed (80 km/h)");
    }

    @Test
    void testMixedTrain_PowerBased() {
        // Train: 2 locomotives (3000 kW each), 3 wagons (50 tons each)
        LocomotiveModel locoModel = new LocomotiveModel(1L, operator, new LocomotiveType(1L, "Electric"), 2, "Bo-Bo", 3000.0, 20.0, 3.0, 4.0, 70.0, 150.0, 120.0, 250.0);
        Locomotive loco1 = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
        Locomotive loco2 = new Locomotive(2L, operator, locoModel, "Loco2", 2020);
        WagonModel wagonModel = new WagonModel(1L, new WagonType(1L, "Box"), operator, "Box1", 40.0, 60.0, 10.0, 3000.0, 12000.0, 4000.0, 100.0, 2, "2-2");
        Wagon wagon1 = new Wagon(1L, operator, wagonModel, "W1", 2020, "Goods", 40.0);
        Wagon wagon2 = new Wagon(2L, operator, wagonModel, "W2", 2020, "Goods", 40.0);
        Wagon wagon3 = new Wagon(3L, operator, wagonModel, "W3", 2020, "Goods", 40.0);
        Train train = new Train(1L, operator, new Route(1L, operator, "Route1"), TrainStatus.READY, LocalDateTime.now(), List.of(loco1, loco2), List.of(wagon1, wagon2, wagon3));

        // Total power: 6000 kW, Total weight: 70*2 (loco) + 50*3 (wagons) = 290 tons
        // Power-based speed: 1000 * (6000/290) = 20689.65 km/h (capped at 120 km/h)
        // Segment limit: 120 km/h
        double speed = calculator.calculateEffectiveSpeed(train, segment);
        assertEquals(120.0, speed, 0.001, "Speed should be limited by segment (120 km/h)");
    }

    @Test
    void testSingleLocomotiveNoWagons() {
        // Train: 1 locomotive (2000 kW), no wagons
        LocomotiveModel locoModel = new LocomotiveModel(1L, operator, new LocomotiveType(1L, "Electric"), 2, "Bo-Bo", 2000.0, 20.0, 3.0, 4.0, 50.0, 140.0, 100.0, 200.0);
        Locomotive loco = new Locomotive(1L, operator, locoModel, "Loco1", 2020);
        Train train = new Train(1L, operator, new Route(1L, operator, "Route1"), TrainStatus.READY, LocalDateTime.now(), List.of(loco), List.of());

        // Total power: 2000 kW, Total weight: 50 tons
        // Power-based speed: 1000 * (2000/50) = 40000 km/h (capped at 100 km/h)
        // Segment limit: 120 km/h
        double speed = calculator.calculateEffectiveSpeed(train, segment);
        assertEquals(100.0, speed, 0.001, "Speed should be limited by locomotive operational speed (100 km/h)");
    }

    @Test
    void testNullInputs() {
        Train train = new Train(1L, operator, new Route(1L, operator, "Route1"), TrainStatus.READY, LocalDateTime.now(), List.of(), List.of());
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateEffectiveSpeed(null, segment), "Should throw exception for null train");
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateEffectiveSpeed(train, null), "Should throw exception for null segment");
    }
}