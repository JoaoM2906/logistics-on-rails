package transport.calc;

import transport.calc.model.PhysicalSegment;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;

public class PhysicsEngine {

    private final TrainRepository trainRepository;

    // Physical Constants
    private static final double GRAVITY = 9.81; // m/s^2
    private static final double ROLLING_RESISTANCE_COEF = 0.002;

    public PhysicsEngine(TrainRepository trainRepository) {
        if (trainRepository == null) throw new IllegalArgumentException("trainRepository must not be null");
        this.trainRepository = trainRepository;
    }

    public TrainRepository getTrainRepository() {
        return this.trainRepository;
    }

    /**
     * Calculates the time required to cross a specific track segment.
     * @param trainId The ID of the train.
     * @param segment Segment physical data.
     * @return Time in MINUTES.
     */
    public double calculateTravelTime(int trainId, PhysicalSegment segment) {
        if (segment == null) throw new IllegalArgumentException("segment must not be null");

        TrainPhysicsData trainData = trainRepository.getTrainPhysicsData(trainId);
        if (trainData == null) {
            throw new IllegalArgumentException("Train not found or no active composition for ID: " + trainId);
        }

        // SI conversions
        double massKg = trainData.getTotalMassTons() * 1000.0;
        double powerWatts = trainData.getTotalPowerKw() * 1000.0;

        // Slope ignored for now
        double gradePercentage = 0.0;
        double gradeAngleRad = Math.atan(gradePercentage / 100.0);

        double slopeResistance = massKg * GRAVITY * Math.sin(gradeAngleRad);
        double rollingResistance = massKg * GRAVITY * ROLLING_RESISTANCE_COEF;
        double totalResistanceForce = slopeResistance + rollingResistance;

        if (totalResistanceForce <= 0.1) totalResistanceForce = 10.0;

        // v = P/F
        double maxSpeedByPowerMs = powerWatts / totalResistanceForce;
        double maxSpeedByPowerKmh = maxSpeedByPowerMs * 3.6;

        double effectiveSpeedKmh = Math.min(maxSpeedByPowerKmh, trainData.getMaxPhysicalSpeedKmh());
        effectiveSpeedKmh = Math.min(effectiveSpeedKmh, segment.getMaxSpeedKmh());

        if (effectiveSpeedKmh <= 0.0) {
            return Double.MAX_VALUE;
        }

        double lengthKm = segment.getLengthMeters() / 1000.0;
        double timeHours = lengthKm / effectiveSpeedKmh;
        double timeMinutes = timeHours * 60.0;

        // inertia penalty (simple)
        double inertiaPenalty = 1.0;

        return timeMinutes + inertiaPenalty;
    }
}
