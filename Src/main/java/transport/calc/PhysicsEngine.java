package transport.calc;

import transport.domain.SegmentoLinha;
import transport.domain.TrainPhysicsData;
import transport.domain.TrainRepository;

public class PhysicsEngine {

    private final TrainRepository trainRepository;

    // Constantes Físicas
    private static final double GRAVITY = 9.81; // m/s^2
    private static final double ROLLING_RESISTANCE_COEF = 0.002; // Coeficiente médio ferro-ferro
    private static final double AIR_RESISTANCE_APPROX = 0.1; // Simplificação (pode ser ignorado no MVP)

    public PhysicsEngine(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    /**
     * Calcula o tempo necessário para atravessar um segmento.
     * @param trainId ID do comboio
     * @param segment Objeto com dados do trilho (comprimento, limite vel, declive)
     * @return Tempo em MINUTOS.
     */
    public double calculateTravelTime(int trainId, SegmentoLinha segment) {

        // 1. Obter dados da Base de Dados
        TrainPhysicsData trainData = trainRepository.getTrainPhysicsData(trainId);

        if (trainData == null) {
            throw new IllegalArgumentException("Trem não encontrado ou sem composição ativa: ID " + trainId);
        }

        // 2. Conversão de Unidades para S.I. (Metros, Kg, Watts, m/s)
        double massKg = trainData.getTotalMassTons() * 1000.0;
        double powerWatts = trainData.getTotalPowerKw() * 1000.0;

        // Grade (Declive): Assumindo 0 se não especificado. Se tiveres na BD, usa segment.getGrade()
        double gradePercentage = 0.0;
        double gradeAngleRad = Math.atan(gradePercentage / 100.0);

        // 3. Cálculo das Forças de Resistência
        // Força Gravitacional na direção do movimento (F = m * g * sin(theta))
        double slopeResistance = massKg * GRAVITY * Math.sin(gradeAngleRad);

        // Força de Atrito/Rolamento (F = m * g * Cr * cos(theta)) -> cos aprox 1 em declives baixos
        double rollingResistance = massKg * GRAVITY * ROLLING_RESISTANCE_COEF;

        double totalResistanceForce = slopeResistance + rollingResistance;

        // Segurança contra divisão por zero
        if (totalResistanceForce <= 0.1) totalResistanceForce = 10.0;

        // 4. Velocidade Máxima Possível pela Potência (v = P / F)
        double maxSpeedByPowerMs = powerWatts / totalResistanceForce; // m/s
        double maxSpeedByPowerKmh = maxSpeedByPowerMs * 3.6; // km/h

        // 5. Determinar a Velocidade Efetiva (O Gargalo)
        // É o MENOR valor entre: Potência, Limite do Trem e Limite da Via
        double effectiveSpeedKmh = Math.min(maxSpeedByPowerKmh, trainData.getMaxPhysicalSpeedKmh());
        effectiveSpeedKmh = Math.min(effectiveSpeedKmh, segment.getMaxSpeed());

        // Debug (Podes remover depois)
        // System.out.println("V.Potencia: " + maxSpeedByPowerKmh + " | V.Via: " + segment.getMaxSpeed() + " | V.Final: " + effectiveSpeedKmh);

        if (effectiveSpeedKmh <= 0) {
            // O trem não consegue subir a rampa
            return Double.MAX_VALUE;
        }

        // 6. Calcular Tempo (t = d / v)
        // Assumindo que segment.getLength() está em METROS
        double lengthKm = segment.getLength() / 1000.0;
        double timeHours = lengthKm / effectiveSpeedKmh;

        return timeHours * 60.0; // Retorna em Minutos
    }
}