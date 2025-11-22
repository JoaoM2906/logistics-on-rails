package transport.domain.rollingstock;

import transport.domain.infrastructure.Gauge;

public class LocomotiveGaugeCompatibility {

  private final LocomotiveModel model;
  private final Gauge gauge;

  public LocomotiveGaugeCompatibility(LocomotiveModel model, Gauge gauge) {
    this.model = model;
    this.gauge = gauge;
  }

  public LocomotiveModel getModel() {
    return model;
  }

  public Gauge getGauge() {
    return gauge;
  }
}
