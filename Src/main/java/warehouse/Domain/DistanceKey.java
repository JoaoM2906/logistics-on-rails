package warehouse.Domain;

import java.util.Objects;

/**
 * Chave composta para ordenar estações por distância e, em caso de empate,
 * por nome da estação em ordem DESC (decrescente).
 *
 * Ordenação:
 *  - primeiro por distanceKm (ASC),
 *  - em empate, por stationName (DESC).
 */
public class DistanceKey implements Comparable<DistanceKey> {

    private final double distanceKm;
    private final String stationName;

    public DistanceKey(double distanceKm, String stationName) {
        this.distanceKm = distanceKm;
        this.stationName = stationName;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public String getStationName() {
        return stationName;
    }

    @Override
    public int compareTo(DistanceKey other) {
        int cmp = Double.compare(this.distanceKm, other.distanceKm);
        if (cmp != 0) {
            return cmp; // distância ASC
        }
        // Nome em ordem DESC
        return other.stationName.compareTo(this.stationName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DistanceKey)) return false;
        DistanceKey that = (DistanceKey) o;
        return Double.compare(that.distanceKm, distanceKm) == 0 &&
                Objects.equals(stationName, that.stationName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(distanceKm, stationName);
    }

    @Override
    public String toString() {
        return String.format("DistanceKey{%.3f km, '%s'}", distanceKm, stationName);
    }
}
