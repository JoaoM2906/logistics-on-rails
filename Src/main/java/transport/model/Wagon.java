package transport.model;


public class Wagon {

    private final String id;
    private final String operatorCompanyId;
    private final String wagonModelId;
    private final int serviceYear;
    private final String cargoDescription;
    private final double cargoWeight;

    public Wagon(String id,
                 String operatorCompanyId,
                 String wagonModelId,
                 int serviceYear,
                 String cargoDescription,
                 double cargoWeight) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Wagon id is required");

        if (operatorCompanyId == null || operatorCompanyId.isBlank())
            throw new IllegalArgumentException("operatorCompanyId is required");

        if (wagonModelId == null || wagonModelId.isBlank())
            throw new IllegalArgumentException("wagonModelId is required");

        if (serviceYear <= 0)
            throw new IllegalArgumentException("serviceYear must be > 0");

        if (cargoWeight < 0)
            throw new IllegalArgumentException("cargoWeight must be >= 0");

        this.id = id;
        this.operatorCompanyId = operatorCompanyId;
        this.wagonModelId = wagonModelId;
        this.serviceYear = serviceYear;
        this.cargoDescription = cargoDescription == null ? "" : cargoDescription;
        this.cargoWeight = cargoWeight;
    }

    public String getId() {
        return id;
    }

    public String getOperatorCompanyId() {
        return operatorCompanyId;
    }

    public String getWagonModelId() {
        return wagonModelId;
    }

    public int getServiceYear() {
        return serviceYear;
    }

    public String getCargoDescription() {
        return cargoDescription;
    }

    public double getCargoWeight() {
        return cargoWeight;
    }

    @Override
    public String toString() {
        return "Wagon{" +
                "id='" + id + '\'' +
                ", operatorCompanyId='" + operatorCompanyId + '\'' +
                ", wagonModelId='" + wagonModelId + '\'' +
                ", serviceYear=" + serviceYear +
                ", cargoDescription='" + cargoDescription + '\'' +
                ", cargoWeight=" + cargoWeight +
                '}';
    }
}
