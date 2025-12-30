package transport.calc;

import transport.domain.TrainPhysicsData;

import java.sql.*;

public class TrainService {

    private Connection conn; // Assuma que isto é injetado ou inicializado

    public TrainService(Connection conn) {
        this.conn = conn;
    }

    // 1. Busca os dados brutos do PL/SQL
    public TrainPhysicsData getTrainPhysics(int trainId) {
        TrainPhysicsData data = new TrainPhysicsData();
        String sql = "{ ? = call fn_get_train_physics(?) }";

        try (CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.registerOutParameter(1, -10); // Oracle Cursor
            cstmt.setInt(2, trainId);
            cstmt.execute();

            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                if (rs.next()) {
                    data.setTotalMassTons(rs.getDouble("total_mass_ton"));
                    data.setTotalPowerKw(rs.getDouble("total_power_kw"));
                    data.setMaxPhysicalSpeedKmh(rs.getDouble("max_physical_speed"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar dados do trem", e);
        }
        return data;
    }

    // 2. O MOTOR DE FÍSICA: Calcula o tempo para atravessar um segmento
    // Supondo que você tem um objeto LineSegment com dados da tabela 'Line_Segment'
    public double calculateTravelTime(int trainId, SegmentoLinha segment) {

        // Passo A: Buscar dados do trem
        TrainPhysicsData train = getTrainPhysics(trainId);

        // --- CÁLCULO FÍSICO ---

        // Conversões básicas
        double massKg = train.getTotalMassTons() * 1000;
        double powerWatts = train.getTotalPowerKw() * 1000;
        double gravity = 9.81;

        // Resistência ao Rolamento (Atrito ferro-ferro é baixo, aprox 0.002)
        // F_roll = m * g * C_rr
        double rollingResistanceForce = massKg * gravity * 0.002;

        // Resistência da Inclinação (Grade/Declive)
        // O seu schema não mostra 'grade' explícito na tabela Line_Segment,
        // mas assumindo que existisse ou fosse calculado pela diferença de altura:
        // Se for plano, grade = 0.
        double gradePercent = 0.0; // Substitua pelo valor real se tiver no banco
        double slopeResistanceForce = massKg * gravity * Math.sin(Math.atan(gradePercent / 100.0));

        double totalResistance = rollingResistanceForce + slopeResistanceForce;
        if (totalResistance <= 0) totalResistance = 100.0; // Segurança

        // Velocidade possível baseada APENAS na força do motor
        // P = F * v  -->  v = P / F
        double maxSpeedByPowerMs = powerWatts / totalResistance;
        double maxSpeedByPowerKmh = maxSpeedByPowerMs * 3.6;

        // --- CÁLCULO DE LIMITES ---

        // A velocidade final é o MENOR valor entre:
        // 1. O que o motor aguenta puxar (Cálculo acima)
        // 2. O limite estrutural do trem (Vagões/Locomotivas)
        // 3. O limite da via (Tabela Line_Segment -> max_speed)

        double finalSpeed = Math.min(maxSpeedByPowerKmh, train.getMaxPhysicalSpeedKmh());
        finalSpeed = Math.min(finalSpeed, segment.getMaxSpeed()); // Do seu schema: Line_Segment.max_speed

        System.out.println("Velocidade Calculada para o Segmento " + segment.getId() + ": " + finalSpeed + " km/h");

        // --- CÁLCULO DE TEMPO ---
        // Tempo = Distância / Velocidade
        // Tabela Line_Segment -> length (supondo que esteja em metros ou km, verifique!)
        // Se length for metros:
        double distanceKm = segment.getLength() / 1000.0;

        if (finalSpeed <= 0) return 99999; // Trem parado/incapaz de subir

        double timeHours = distanceKm / finalSpeed;
        return timeHours * 60; // Retorna em Minutos
    }
}

// Classe auxiliar simples para representar o seu Line_Segment
class SegmentoLinha {
    private int id;
    private double maxSpeed; // Da tabela Line_Segment
    private double length;   // Da tabela Line_Segment

    // Getters e Setters
    public int getId() { return id; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getLength() { return length; }
    // ... construtor
}