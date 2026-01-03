package Transport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import transport.app.NetworkOptimizationService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class NetworkOptimizationServiceTest {

    @TempDir
    Path tempDir;

    // ------------------------------------------------------------
    // Helpers: create small CSV datasets compatible with GraphLoader
    // ------------------------------------------------------------
    private Path writeStationsCsv(String fileName, String... lines) throws IOException {
        Path p = tempDir.resolve(fileName);
        Files.write(p, java.util.Arrays.asList(lines), StandardCharsets.UTF_8);
        return p;
    }

    private Path writeLinesCsv(String fileName, String... lines) throws IOException {
        Path p = tempDir.resolve(fileName);
        Files.write(p, java.util.Arrays.asList(lines), StandardCharsets.UTF_8);
        return p;
    }

    /**
     * stations.csv format (StationCsvMapper):
     * header (ignored)
     * id,name,lat,lon,coordX,coordY
     *
     * lines.csv format (LineCsvMapper):
     * header (ignored)
     * origId,destId,dist,capacity,cost
     */

    @Test
    void runUS15_invalidStationIds_returnsErrorMessage() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0"
        );

        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,5"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.runUS15(999, 2);
        assertTrue(out.contains("Invalid stid"), "Deveria avisar IDs inválidos");

        out = svc.runUS15(1, 999);
        assertTrue(out.contains("Invalid stid"), "Deveria avisar IDs inválidos");
    }

    @Test
    void runUS15_reachableShortestPath_formatsExpectedOutput() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0",
                "3,C,0,0,0,0"
        );

        // shortest path 1->2->3 with total cost 7 (vs 1->3 cost 10)
        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,5",
                "2,3,10,1,2",
                "1,3,10,1,10"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.runUS15(1, 3);

        assertTrue(out.contains("Shortest path (stid, accumulated cost)"), "Cabeçalho esperado");
        assertTrue(out.contains("Departure:"), "Deveria mostrar Departure");
        assertTrue(out.contains("(1, 0.00)"), "Departure deveria ser 0.00");

        assertTrue(out.contains("Intermediate stations:"), "Deveria ter intermédias");
        assertTrue(out.contains("(2, 5.00)"), "Acumulado no 2 deveria ser 5.00");

        assertTrue(out.contains("Target:"), "Deveria mostrar Target");
        assertTrue(out.contains("(3, 7.00)"), "Acumulado no target deveria ser 7.00");

        assertTrue(out.contains("Total cost to target: 7.00"), "Total esperado 7.00");
        assertTrue(out.contains("Hops: 2"), "Hops esperado 2");
    }

    @Test
    void runUS15_unreachable_returnsNoPathMessage() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0",
                "3,C,0,0,0,0"
        );

        // no edge reaching 3 from 1
        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,5"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.runUS15(1, 3);
        assertTrue(out.toLowerCase().contains("no path"), "Deveria indicar que não existe caminho");
    }

    @Test
    void runUS15_negativeCycle_returnsCycleDetails() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0"
        );

        // Negative cycle: 1->2 cost 1, 2->1 cost -3 (cycle sum -2)
        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,1",
                "2,1,10,1,-3"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.runUS15(1, 2);

        assertTrue(out.contains("Negative cycle detected!"), "Deveria detetar ciclo negativo");
        assertTrue(out.contains("Stations involved"), "Deveria listar stations do ciclo");
        assertTrue(out.contains("Edges involved"), "Deveria listar edges do ciclo");
        assertTrue(out.contains("Note: A negative cycle"), "Deveria explicar a consequência");
    }

    @Test
    void sampleStationsWithDegree_returnsSomeStations() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0",
                "3,C,0,0,0,0"
        );

        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,5",
                "1,3,10,1,2"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.sampleStationsWithDegree(5);
        assertTrue(out.contains("Sample stations"), "Cabeçalho esperado");
        assertTrue(out.contains("1 - A"), "Deveria mostrar station com outDegree > 0");
    }

    @Test
    void findReachablePair_returnsNonNullOnReachableDataset() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0",
                "3,C,0,0,0,0"
        );

        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,5",
                "2,3,10,1,2"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        int[] pair = svc.findReachablePair();
        assertNotNull(pair, "Deveria encontrar um par alcançável");
        assertEquals(2, pair.length, "Par deve ter 2 ids");
        assertNotEquals(pair[0], pair[1], "from e to devem ser diferentes");
    }

    @Test
    void findAnyNegativeCycleInDataset_returnsCycleOrNoCycleMessage() throws Exception {
        Path stations = writeStationsCsv("stations.csv",
                "stid,name,lat,lon,coordX,coordY",
                "1,A,0,0,0,0",
                "2,B,0,0,0,0"
        );

        Path lines = writeLinesCsv("lines.csv",
                "orig,dest,dist,cap,cost",
                "1,2,10,1,1",
                "2,1,10,1,-3"
        );

        NetworkOptimizationService svc =
                new NetworkOptimizationService(stations.toString(), lines.toString());

        String out = svc.findAnyNegativeCycleInDataset();
        assertTrue(out.contains("Negative cycle detected!") || out.contains("No negative cycle"),
                "Deveria reportar ciclo negativo ou confirmar ausência");
    }
}
