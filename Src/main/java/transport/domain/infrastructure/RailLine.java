package transport.domain.infrastructure;

import transport.domain.companies.Company;

/**
 * Logical rail line between two stations, with a given gauge and owning company.
 */
public class RailLine {

  private final long id;
  private final Station origin;
  private final Station destination;
  private final Company ownerCompany;
  private final Gauge gauge;
  private final String name;

  public RailLine(long id,
      Station origin,
      Station destination,
      Company ownerCompany,
      Gauge gauge,
      String name) {
    this.id = id;
    this.origin = origin;
    this.destination = destination;
    this.ownerCompany = ownerCompany;
    this.gauge = gauge;
    this.name = name;
  }

  public long getId() {
    return id;
  }

  public Station getOrigin() {
    return origin;
  }

  public Station getDestination() {
    return destination;
  }

  public Company getOwnerCompany() {
    return ownerCompany;
  }

  public Gauge getGauge() {
    return gauge;
  }

  public String getName() {
    return name;
  }
}
