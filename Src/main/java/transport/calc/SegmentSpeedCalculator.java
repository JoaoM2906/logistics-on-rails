package transport.calc;

import transport.domain.infrastructure.LineSegment;
import transport.domain.operations.Train;

/**
 * Improved physical speed calculator.
 *
 * Now considers:
 *  - Train starts at 0 km/h (Newton)
 *  - Acceleration based on mass and locomotive power
 *  - Cruise speed limited by: segment limit / power-to-weight / locomotive max speed
 *  - Effective speed is weighted so short segments are slower (acceleration dominates)
 */
public class SegmentSpeedCalculator {

    // Constant: proportion of locomotive power that can be converted into tractive force (approx.)
    private static final double TRACTIVE_EFFICIENCY = 0.75;

    /**
     * Computes effective operational speed over an entire line segment.
     *
     * The model uses:
     *  - F = P / v  (tractive force)
     *  - a = F / m
     *  - For v=0 (start), assume maximum tractive force = P / v_min
     *  - Acceleration phase reduces segment's average speed
     */
    public double calculateEffectiveSpeed(Train train, LineSegment segment) {
        if (train == null || segment == null) {
            throw new IllegalArgumentException("Train and segment must not be null");
        }

        double powerKw = calculateTotalLocomotivePower(train);  // kW
        double massTons = calculateTotalTrainWeight(train);      // tons
        double massKg = massTons * 1000.0;

        if (powerKw <= 0 || massTons <= 0) {
            throw new IllegalArgumentException("Power and weight must be positive");
        }

        // Step 1: compute steady-state cruise speed
        double cruiseSpeed = computeCruiseSpeedKmH(train, segment);

        // Step 2: compute acceleration time from 0 -> cruise
        double accelSeconds = computeAccelerationTimeSeconds(powerKw, massKg, cruiseSpeed);

        // Step 3: compute distance covered during acceleration
        double accelDistanceMeters = computeAccelerationDistanceMeters(accelSeconds, cruiseSpeed);

        // Segment length
        double L = segment.getLengthMeters();

        // If the segment is shorter than the acceleration distance → never reaches cruise speed
        if (accelDistanceMeters >= L) {
            // Solve backwards assuming average acceleration
            double v_avg = (cruiseSpeed * 1000.0/3600.0) / 2.0;
            return v_avg * 3.6; // to km/h
        }

        // Step 4: average speed over entire segment
        double cruiseMeters = L - accelDistanceMeters;

        double accelAvgSpeed = (cruiseSpeed * 1000.0/3600.0) / 2.0;   // m/s

        double cruiseSpeedMs = cruiseSpeed * 1000.0/3600.0;           // m/s

        double effectiveMs =
            (accelAvgSpeed * accelDistanceMeters + cruiseSpeedMs * cruiseMeters) / L;

        return effectiveMs * 3.6; // convert back to km/h
    }


    // -------------------------------------------------------------------------
    // PHYSICS HELPERS
    // -------------------------------------------------------------------------

    private double computeCruiseSpeedKmH(Train train, LineSegment segment) {
        // Existing logic: power-to-weight * factor, capped by segment & locomotive
        double powerBased = 1000.0 *
            (calculateTotalLocomotivePower(train) / calculateTotalTrainWeight(train));

        double maxLoco = getMaxLocomotiveOperationalSpeed(train);

        return Math.min(Math.min(powerBased, maxLoco), segment.getMaxSpeedKmH());
    }

    /**
     * Computes acceleration time from 0 to cruise speed using Newton:
     *  F = P / v  (tractive force decreases as speed increases)
     *
     * For stability we use a simplified approximation.
     */
    private double computeAccelerationTimeSeconds(double powerKw, double massKg, double cruiseKmH) {

        double cruiseMs = cruiseKmH * 1000.0/3600.0;

        // Approx max force at low speed:
        double v_min = 1.0; // 1 m/s to avoid division by zero
        double maxForce = (powerKw * 1000.0 * TRACTIVE_EFFICIENCY) / v_min;

        double avgForce = maxForce / 2.0; // rough approximation as force falls with speed
        double accel = avgForce / massKg; // m/s²

        if (accel <= 0.0001)
            return 9999;

        return cruiseMs / accel;
    }

    private double computeAccelerationDistanceMeters(double accelSeconds, double cruiseKmH) {
        double cruiseMs = cruiseKmH * 1000.0/3600.0;
        return 0.5 * cruiseMs * accelSeconds;
    }


    // -------------------------------------------------------------------------
    // ORIGINAL HELPERS (unchanged)
    // -------------------------------------------------------------------------

    private double calculateTotalLocomotivePower(Train train) {
        return train.getLocomotives().stream()
            .mapToDouble(l -> l.getModel().getPowerKw())
            .sum();
    }

    private double calculateTotalTrainWeight(Train train) {
        double locoW = train.getLocomotives().stream()
            .mapToDouble(l -> l.getModel().getWeightTons())
            .sum();

        double wagonW = train.getWagons().stream()
            .mapToDouble(w -> w.getModel().getTareTons() + w.getCargoWeightTons())
            .sum();

        return locoW + wagonW;
    }

    private double getMaxLocomotiveOperationalSpeed(Train train) {
        return train.getLocomotives().stream()
            .mapToDouble(l -> l.getModel().getOperationalSpeedKmH())
            .min()
            .orElse(Double.MAX_VALUE);
    }
}
