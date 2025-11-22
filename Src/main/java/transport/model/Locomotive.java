package transport.model;

public class Locomotive {

    private final int id;
    private final int operatorCompanyId;
    private final int locomotiveModelId;
    private final String name;
    private final int serviceYear;

    public Locomotive(int id,
                      int operatorCompanyId,
                      int locomotiveModelId,
                      String name,
                      int serviceYear) {

        if (id <= 0) {
            throw new IllegalArgumentException("id must be > 0");
        }
        if (operatorCompanyId <= 0) {
            throw new IllegalArgumentException("operatorCompanyId must be > 0");
        }
        if (locomotiveModelId <= 0) {
            throw new IllegalArgumentException("locomotiveModelId must be > 0");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (serviceYear <= 0) {
            throw new IllegalArgumentException("serviceYear must be > 0");
        }

        this.id = id;
        this.operatorCompanyId = operatorCompanyId;
        this.locomotiveModelId = locomotiveModelId;
        this.name = name.trim();
        this.serviceYear = serviceYear;
    }

    public int getId() {
        return id;
    }

    public int getOperatorCompanyId() {
        return operatorCompanyId;
    }

    public int getLocomotiveModelId() {
        return locomotiveModelId;
    }

    public String getName() {
        return name;
    }

    public int getServiceYear() {
        return serviceYear;
    }

    @Override
    public String toString() {
        return "Locomotive{" +
                "id=" + id +
                ", operatorCompanyId=" + operatorCompanyId +
                ", locomotiveModelId=" + locomotiveModelId +
                ", name='" + name + '\'' +
                ", serviceYear=" + serviceYear +
                '}';
    }
}
