package transport.domain.operations;
import transport.domain.companies.Company;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.Wagon;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class Train {

  private final long id;
  private final Company operator;
  private final Route route;
  private final TrainStatus status;
  private final LocalDateTime createdAt;
  private final List<Locomotive> locomotives;
  private final List<Wagon> wagons;

  public Train(long id,
      Company operator,
      Route route,
      TrainStatus status,
      LocalDateTime createdAt,
      List<Locomotive> locomotives,
      List<Wagon> wagons) {
    this.id = id;
    this.operator = operator;
    this.route = route;
    this.status = status;
    this.createdAt = createdAt;
    this.locomotives = List.copyOf(locomotives);
    this.wagons = List.copyOf(wagons);
  }

  public long getId() {
    return id;
  }

  public Company getOperator() {
    return operator;
  }

  public Route getRoute() {
    return route;
  }

  public TrainStatus getStatus() {
    return status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public List<Locomotive> getLocomotives() {
    return Collections.unmodifiableList(locomotives);
  }

  public List<Wagon> getWagons() {
    return Collections.unmodifiableList(wagons);
  }
}
