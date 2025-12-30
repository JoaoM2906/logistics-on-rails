package transport.app;



import transport.domain.SegmentoLinha;
import transport.domain.TrainRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AppPhysicsTest {

    public static void main(String[] args) {
        System.out.println(">>> A iniciar Teste de Física e Base de Dados...");

        // 1. Configurar Conexão (AJUSTE AQUI OS SEUS DADOS)
        String url = "jdbc:oracle:thin:@db.freesql.com:1521/19c_fy05s"; // ou o IP da escola
        String user = "SQL_1241343_SCHEMA_O7UWA"; // O seu user
        String pass = "NBABIA61R3!Y1Dv559A9EGUJHT6BPG"; // A sua pass

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("1. Conexão Oracle: SUCESSO!");

            // 2. Instanciar as classes que criou
            TrainRepository repo = new TrainRepository(conn);
            transport.calc.PhysicsEngine engine = new transport.calc.PhysicsEngine(repo); // Passamos o repo para o engine

            // 3. Criar um Segmento de Linha Falso para teste
            // Imagine um trilho de 10km onde o limite é 100 km/h
            SegmentoLinha segmentoTeste = new SegmentoLinha();
            segmentoTeste.setLength(10000); // 10.000 metros = 10km
            segmentoTeste.setMaxSpeed(100); // Limite da via = 100 km/h
            // segmentoTeste.setId(99);

            int tremIdParaTestar = 1; // <--- COLOQUE UM ID QUE EXISTA NA SUA BD

            System.out.println("2. A calcular tempo para o Trem ID: " + tremIdParaTestar);

            // 4. CHAMADA MÁGICA
            double tempoMinutos = engine.calculateTravelTime(tremIdParaTestar, segmentoTeste);

            // 5. Resultado
            System.out.println("------------------------------------------------");
            System.out.println("RESULTADO FINAL:");
            System.out.printf("Tempo estimado: %.2f minutos \n", tempoMinutos);
            System.out.println("------------------------------------------------");

        } catch (SQLException e) {
            System.err.println("ERRO SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ERRO GERAL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}