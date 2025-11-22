package transport.demos;

import transport.calc.SegmentSpeedCalculator;
import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Route;
import transport.domain.operations.RouteSegment;
import transport.domain.operations.Train;

import java.util.List;

public class SpeedDemo {

  public static void main(String[] args) {
    MemoryDb db = MemoryDb.getInstance();
    SegmentSpeedCalculator calculator = new SegmentSpeedCalculator();

    // 1) Buscar um train real (ex: 5421L)
    Train train = db.findTrainById(5421L);
    if (train == null) {
      System.out.println("Train 5421 não encontrado");
      return;
    }

    // 2) Descobrir a rota desse train
    Route route = train.getRoute();
    if (route == null) {
      System.out.println("Train não tem route");
      return;
    }

    // 3) Buscar os RouteSegment dessa rota
    List<RouteSegment> routeSegments = db.findRouteSegmentsByRouteId(route.getId());
    if (routeSegments.isEmpty()) {
      System.out.println("Route " + route.getId() + " não tem routeSegments");
      return;
    }

    // Vamos usar o primeiro RailLine da rota
    RailLine railLine = routeSegments.get(0).getRailLine();

    // 4) Buscar os LineSegment dessa RailLine
    List<LineSegment> lineSegments = db.findLineSegmentsByRailLineId(railLine.getId());
    if (lineSegments.isEmpty()) {
      System.out.println("RailLine " + railLine.getId() + " não tem lineSegments");
      return;
    }

    LineSegment segment = lineSegments.get(0);

    // 5) Calcular velocidade efectiva
    double speed = calculator.calculateEffectiveSpeed(train, segment);

    System.out.println("Train " + train.getId()
        + " na line " + railLine.getName()
        + " / segment " + segment.getId()
        + " -> velocidade efectiva = " + speed + " km/h");

    System.out.println("Locomotivas no train: " + train.getLocomotives().size());
    System.out.println("Wagons no train: " + train.getWagons().size());
  }
}
