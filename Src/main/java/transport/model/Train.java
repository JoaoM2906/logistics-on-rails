package transport.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Train {

    private final String id;
    private final String operatorCompanyId;

    private final LocalDate departureDate;
    private final LocalTime departureTime;

    // A rota física do comboio → lista ordenada de IDs de estações
    private final List<String> pathStationIds;

    private final String startStationId;
    private final String endStationId;

    private final List<String> locomotiveIds;
    private final List<String> freightIds;

    public Train(String id,
                 String operatorCompanyId,
                 LocalDate departureDate,
                 LocalTime departureTime,
                 List<String> pathStationIds,
                 String startStationId,
                 String endStationId,
                 List<String> locomotiveIds,
                 List<String> freightIds) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Train id is required");

        if (operatorCompanyId == null || operatorCompanyId.isBlank())
            throw new IllegalArgumentException("Operator company id is required");

        if (departureDate == null)
            throw new IllegalArgumentException("Departure date is required");

        if (departureTime == null)
            throw new IllegalArgumentException("Departure time is required");

        if (pathStationIds == null || pathStationIds.isEmpty())
            throw new IllegalArgumentException("Path (station id sequence) is required");

        if (startStationId == null || endStationId == null)
            throw new IllegalArgumentException("Start and end station ids are required");

        // Validar coerência início/fim com o path
        if (!Objects.equals(pathStationIds.get(0), startStationId))
            throw new IllegalArgumentException("Path start does not match train start station");

        if (!Objects.equals(pathStationIds.get(pathStationIds.size() - 1), endStationId))
            throw new IllegalArgumentException("Path end does not match train end station");

        if (locomotiveIds == null || locomotiveIds.isEmpty())
            throw new IllegalArgumentException("At least one locomotive id is required");

        if (freightIds == null)
            throw new IllegalArgumentException("Freight id list cannot be null");

        this.id = id;
        this.operatorCompanyId = operatorCompanyId;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.pathStationIds = List.copyOf(pathStationIds);
        this.startStationId = startStationId;
        this.endStationId = endStationId;
        this.locomotiveIds = List.copyOf(locomotiveIds);
        this.freightIds = List.copyOf(freightIds);
    }

    public String id() { return id; }
    public String operatorCompanyId() { return operatorCompanyId; }
    public LocalDate departureDate() { return departureDate; }
    public LocalTime departureTime() { return departureTime; }

    public List<String> pathStationIds() {
        return Collections.unmodifiableList(pathStationIds);
    }

    public String startStationId() { return startStationId; }
    public String endStationId() { return endStationId; }

    public List<String> locomotiveIds() { return Collections.unmodifiableList(locomotiveIds); }
    public List<String> freightIds() { return Collections.unmodifiableList(freightIds); }

    public LocalDateTime plannedDepartureDateTime() {
        return LocalDateTime.of(departureDate, departureTime);
    }

    @Override
    public String toString() {
        return "Train{" +
                "id='" + id + '\'' +
                ", operator='" + operatorCompanyId + '\'' +
                ", departure=" + plannedDepartureDateTime() +
                ", startStation=" + startStationId +
                ", endStation=" + endStationId +
                ", locomotives=" + locomotiveIds +
                ", freights=" + freightIds +
                ", path=" + pathStationIds +
                '}';
    }
}
