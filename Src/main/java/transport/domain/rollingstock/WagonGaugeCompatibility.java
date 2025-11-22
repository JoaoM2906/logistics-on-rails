package transport.domain.rollingstock;


import transport.domain.infrastructure.Gauge;

public class WagonGaugeCompatibility {

  private final WagonModel model;
  private final Gauge gauge;

  public WagonGaugeCompatibility(WagonModel model, Gauge gauge) {
    this.model = model;
    this.gauge = gauge;
  }

  public WagonModel getModel() {
    return model;
  }

  public Gauge getGauge() {
    return gauge;
  }
}
