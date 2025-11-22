package transport.domain.operations;

import transport.domain.companies.Company;
import transport.domain.rollingstock.Wagon;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Freight transported by one train on a given date.
 * In DB: Freight + Wagon_Freight.
 */
public class Freight {

  private final long id;
  private final Train train;
  private final Company operator;
  private final double totalWeightTons;
  private final String description;
  private final LocalDate startingDate;
  private final List<Wagon> wagons;

  public Freight(long id,
      Train train,
      Company operator,
      double totalWeightTons,
      String description,
      LocalDate startingDate,
      List<Wagon> wagons) {
    this.id = id;
    this.train = train;
    this.operator = operator;
    this.totalWeightTons = totalWeightTons;
    this.description = description;
    this.startingDate = startingDate;
    this.wagons = List.copyOf(wagons);
  }

  public long getId() {
    return id;
  }

  public Train getTrain() {
    return train;
  }

  public Company getOperator() {
    return operator;
  }

  public double getTotalWeightTons() {
    return totalWeightTons;
  }

  public String getDescription() {
    return description;
  }

  public LocalDate getStartingDate() {
    return startingDate;
  }

  public List<Wagon> getWagons() {
    return Collections.unmodifiableList(wagons);
  }
}
