package transport.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Freight {

    private final String id;
    private final String trainId;
    private final LocalDateTime startingDate;
    private final String operatorCompanyId;

    private final Station originStation;
    private final Station destinationStation;

    private final List<Wagon> wagons;

    public Freight(String id,
                   String trainId,
                   LocalDateTime startingDate,
                   String operatorCompanyId,
                   Station originStation,
                   Station destinationStation,
                   List<Wagon> wagons) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Freight id is required");

        if (trainId == null || trainId.isBlank())
            throw new IllegalArgumentException("Train id is required");

        if (operatorCompanyId == null || operatorCompanyId.isBlank())
            throw new IllegalArgumentException("Operator company id is required");

        if (originStation == null)
            throw new IllegalArgumentException("Origin station is required");

        if (destinationStation == null)
            throw new IllegalArgumentException("Destination station is required");

        this.id = id;
        this.trainId = trainId;
        this.startingDate = startingDate;
        this.operatorCompanyId = operatorCompanyId;
        this.originStation = originStation;
        this.destinationStation = destinationStation;

        this.wagons = wagons == null ? new ArrayList<>() : new ArrayList<>(wagons);
    }

    public String id() {
        return id;
    }

    public String trainId() {
        return trainId;
    }

    public LocalDateTime startingDate() {
        return startingDate;
    }

    public String operatorCompanyId() {
        return operatorCompanyId;
    }

    public Station originStation() {
        return originStation;
    }

    public Station destinationStation() {
        return destinationStation;
    }

    public List<Wagon> wagons() {
        return Collections.unmodifiableList(wagons);
    }

    @Override
    public String toString() {
        return "Freight " + id +
                " (train=" + trainId +
                ", origin=" + originStation.name() +
                ", destination=" + destinationStation.name() + ")";
    }
}
