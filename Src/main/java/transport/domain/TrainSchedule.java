package transport.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class TrainSchedule {
    private int trainId;
    private List<Stop> stops = new ArrayList<>();

    public TrainSchedule(int trainId) {
        this.trainId = trainId;
    }

    public void addStop(String stationName, LocalDateTime arrival, LocalDateTime departure) {
        stops.add(new Stop(stationName, arrival, departure));
    }

    public void printSchedule() {
        System.out.println("=== TRAIN SCHEDULE FOR ID " + trainId + " ===");

        // Formatador para horas:minutos:segundos
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        for (Stop s : stops) {
            System.out.printf("Station: %-20s | Arrival: %s | Departure: %s\n",
                    s.stationName,
                    s.arrival.format(formatter),
                    s.departure.format(formatter));
        }
        System.out.println("==============================================");
    }

    // Inner class to represent a stop/checkpoint
    private static class Stop {
        String stationName;
        LocalDateTime arrival;
        LocalDateTime departure;

        public Stop(String stationName, LocalDateTime arrival, LocalDateTime departure) {
            this.stationName = stationName;
            this.arrival = arrival;
            this.departure = departure;
        }
    }
}