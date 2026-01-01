package transport.calc;

import transport.domain.LineSegment;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;

public class PhysicsEngine {

    private final TrainRepository trainRepository;

    // Physical Constants
    private static final double GRAVITY = 9.81; // m/s^2
    private static final double ROLLING_RESISTANCE_COEF = 0.002; // Average steel-on-steel coefficient
    // private static final double AIR_RESISTANCE_APPROX = 0.1; // Simplified for MVP

    public PhysicsEngine(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    public TrainRepository getTrainRepository() {
        return this.trainRepository;
    }

    /**
     * Calculates the time required to cross a specific track segment.
     * @param trainId The ID of the train.
     * @param segment The track segment details (length, max speed, etc.).
     * @return Time in MINUTES.
     */
    public double calculateTravelTime(int trainId, LineSegment segment) {

        // 1. Get Train Data from Database
        TrainPhysicsData trainData = trainRepository.getTrainPhysicsData(trainId);

        if (trainData == null) {
            throw new IllegalArgumentException("Train not found or no active composition for ID: " + trainId);
        }

        // 2. Unit Conversions (to SI Units: Meters, Kg, Watts)
        double massKg = trainData.getTotalMassTons() * 1000.0;
        double powerWatts = trainData.getTotalPowerKw() * 1000.0;

        // Grade (Slope): Assuming 0 if not specified.
        double gradePercentage = 0.0;
        double gradeAngleRad = Math.atan(gradePercentage / 100.0);

        // 3. Calculate Resistance Forces
        // Gravitational Force along the slope: F = m * g * sin(theta)
        double slopeResistance = massKg * GRAVITY * Math.sin(gradeAngleRad);

        // Rolling Resistance: F = m * g * Cr
        double rollingResistance = massKg * GRAVITY * ROLLING_RESISTANCE_COEF;

        double totalResistanceForce = slopeResistance + rollingResistance;

        // Safety check to avoid division by zero
        if (totalResistanceForce <= 0.1) totalResistanceForce = 10.0;

        // 4. Calculate Max Possible Speed based on Power (v = P / F)
        double maxSpeedByPowerMs = powerWatts / totalResistanceForce; // m/s
        double maxSpeedByPowerKmh = maxSpeedByPowerMs * 3.6; // km/h

        // 5. Determine Effective Speed (The Bottleneck)
        // It is the MINIMUM of: Engine Power Speed, Train Limit, and Track Limit
        double effectiveSpeedKmh = Math.min(maxSpeedByPowerKmh, trainData.getMaxPhysicalSpeedKmh());
        effectiveSpeedKmh = Math.min(effectiveSpeedKmh, segment.getMaxSpeed());

        if (effectiveSpeedKmh <= 0) {
            // Train cannot move (e.g., too heavy for the slope)
            return Double.MAX_VALUE;
        }

        // 6. Calcular Tempo Base (t = d / v)
        double lengthKm = segment.getLength() / 1000.0;
        double timeHours = lengthKm / effectiveSpeedKmh;
        double timeMinutes = timeHours * 60.0;

        // --- O TOQUE DE NEWTON (Simplificado) ---
        // O professor disse: "Trains start at zero".
        // Acelerar centenas de toneladas demora tempo.
        // Adicionamos uma "Penalidade de Inércia" de 1 minuto para simular a aceleração inicial (a -> 0)
        // Isto é uma aproximação física válida para não termos de usar equações diferenciais.
        double inertiaPenalty = 1.0; // 1 minuto para ganhar velocidade

        return timeMinutes + inertiaPenalty;
    }
}