package transport.domain;


import transport.domain.TrainPhysicsData;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import oracle.jdbc.OracleTypes; // Se der erro, use o número -10

public class TrainRepository {

    private final Connection connection;

    public TrainRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Busca os dados físicos de um comboio através de função PL/SQL.
     * @param trainId O ID do comboio na BD.
     * @return DTO preenchido ou null se não encontrar.
     */
    public TrainPhysicsData getTrainPhysicsData(int trainId) {
        TrainPhysicsData data = null;
        String sql = "{ ? = call fn_get_train_physics(?) }";

        try (CallableStatement cstmt = connection.prepareCall(sql)) {

            // 1. Registrar o parâmetro de saída (CURSOR)
            // Se "OracleTypes.CURSOR" ficar vermelho, substitua por -10
            cstmt.registerOutParameter(1, OracleTypes.CURSOR);

            // 2. Definir o parâmetro de entrada (ID do comboio)
            cstmt.setInt(2, trainId);

            // 3. Executar
            cstmt.execute();

            // 4. Ler o ResultSet retornado
            try (ResultSet rs = (ResultSet) cstmt.getObject(1)) {
                if (rs != null && rs.next()) {
                    data = new TrainPhysicsData();
                    // Os nomes das colunas devem bater certo com o SELECT da função PL/SQL
                    data.setTotalMassTons(rs.getDouble("total_mass_ton"));
                    data.setTotalPowerKw(rs.getDouble("total_power_kw"));
                    data.setMaxPhysicalSpeedKmh(rs.getDouble("max_physical_speed"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar dados do trem ID " + trainId);
            e.printStackTrace();
            // Em produção, lance uma exceção personalizada aqui
        }

        return data;
    }
}