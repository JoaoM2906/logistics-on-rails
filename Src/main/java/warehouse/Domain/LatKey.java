package warehouse.Domain;

import java.util.Objects;

/**
 * Composite key used to index stations by latitude and name.
 * <p>
 * Ordering rules:
 * <ol>
 *     <li>First by {@code latitude} (ascending);</li>
 *     <li>On ties, by {@code stationName} (lexicographically, case-sensitive).</li>
 * </ol>
 */
public class LatKey implements Comparable<LatKey> {

    private final double latitude;
    private final String stationName;

    /**
     * Creates a new latitude key.
     *
     * @param latitude    latitude value
     * @param stationName station name used as a tiebreaker (may be empty but not required)
     */
    public LatKey(double latitude, String stationName) {
        this.latitude = latitude;
        this.stationName = stationName;
    }

    @Override
    public int compareTo(LatKey o) {
        // First compare by latitude
        int cmp = Double.compare(this.latitude, o.latitude);
        if (cmp != 0) return cmp;

        // Then compare by station name to guarantee a total order
        return this.stationName.compareTo(o.stationName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;     //verifica se this e o estao no mesmo endereço de memoria
        if (!(o instanceof LatKey)) return false;       // Garante que o objeto 'o' não é nulo e é, de facto, uma instância de LatKey. Se for outra coisa qualquer (ex: uma String), retorna false.
        LatKey latKey = (LatKey) o;                     //transforma o 'Object' genérico numa referência específica 'LatKey' para acedermos aos seus campos.
        return Double.compare(latKey.latitude, latitude) == 0 &&        //ve se a latitude da chave e a minha latitude são iguais
                Objects.equals(stationName, latKey.stationName);    //Compara as Strings de forma segura, evitando erros se o nome for null.
    }

    @Override
    public int hashCode() {                 //Se dois objetos são iguais (pelo equals), têm de ter o mesmo hashCode
        return Objects.hash(latitude, stationName);
    }
}
