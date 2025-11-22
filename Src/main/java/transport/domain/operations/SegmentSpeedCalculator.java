package transport.domain.operations;

import transport.domain.infrastructure.LineSegment;
import transport.domain.rollingstock.Locomotive;
import transport.domain.rollingstock.Wagon;

/**
 * Calculates the effective speed of a train on a given line segment, considering
 * locomotive power, train weight, and segment speed limits.
 */
public class SegmentSpeedCalculator {

    /**
     * Calculates the effective speed of a train on a line segment.
     * The effective speed is the minimum of the segment's maximum speed and the
     * power-based speed limit, determined by the total locomotive power and train weight.
     *
     * @param train       The train for which to calculate the speed.
     * @param segment     The line segment on which the train is traveling.
     * @return The effective speed in km/h as a double value.
     * @throws IllegalArgumentException if train or segment is null, or if power or weight is invalid.
     */
    public double calculateEffectiveSpeed(Train train, LineSegment segment) {
        if (train == null || segment == null) {
            throw new IllegalArgumentException("Train and segment must not be null");
        }

        double totalPowerKw = calculateTotalLocomotivePower(train);
        double totalWeightTons = calculateTotalTrainWeight(train);

        if (totalPowerKw <= 0 || totalWeightTons <= 0) {
            throw new IllegalArgumentException("Total power and weight must be positive");
        }

        // Calculate power-based speed (simplified formula: speed = k * (power/weight))
        // Constant k = 1000 to scale power-to-weight ratio to reasonable km/h values
        double powerBasedSpeed = 1000.0 * (totalPowerKw / totalWeightTons);

        // Cap the power-based speed to the maximum operational speed of locomotives
        double maxLocomotiveSpeed = getMaxLocomotiveOperationalSpeed(train);
        powerBasedSpeed = Math.min(powerBasedSpeed, maxLocomotiveSpeed);

        // Return the minimum of power-based speed and segment speed limit
        return Math.min(powerBasedSpeed, segment.getMaxSpeedKmH());
    }

    /**
     * Calculates the total locomotive power of the train in kilowatts.
     *
     * @param train The train whose locomotive power is to be calculated.
     * @return The total power in kW.
     */
    private double calculateTotalLocomotivePower(Train train) {
        return train.getLocomotives().stream()
                .mapToDouble(loco -> loco.getModel().getPowerKw())
                .sum();
    }

    /**
     * Calculates the total weight of the train in tons, including locomotives,
     * wagon tare weights, and wagon cargo weights.
     *
     * @param train The train whose total weight is to be calculated.
     * @return The total weight in tons.
     */
    private double calculateTotalTrainWeight(Train train) {
        double locomotiveWeight = train.getLocomotives().stream()
                .mapToDouble(loco -> loco.getModel().getWeightTons())
                .sum();

        double wagonWeight = train.getWagons().stream()
                .mapToDouble(wagon -> wagon.getModel().getTareTons() + wagon.getCargoWeightTons())
                .sum();

        return locomotiveWeight + wagonWeight;
    }

    /**
     * Determines the maximum operational speed of the train's locomotives.
     *
     * @param train The train whose locomotives are to be checked.
     * @return The minimum operational speed of all locomotives in km/h.
     */
    private double getMaxLocomotiveOperationalSpeed(Train train) {
        return train.getLocomotives().stream()
                .mapToDouble(loco -> loco.getModel().getOperationalSpeedKmH())
                .min()
                .orElse(Double.MAX_VALUE); // If no locomotives, no cap
    }
}