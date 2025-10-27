package Src.warehouse.transport.model;

import java.util.Objects;

/** Railway station (immutable). */
public class Station {
    private final String code;   // short unique id, e.g., "CAMP"
    private final String name;   // display name, e.g., "Porto-Campanhã"

    public Station(String code, String name) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("code");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        this.code = code.trim();
        this.name = name.trim();
    }

    public final String code() { return code; }
    public final String name() { return name; }

    @Override public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Station)) return false;
        Station that = (Station) o;
        return code.equals(that.code);
    }

    @Override public final int hashCode() { return Objects.hash(code); }

    @Override public final String toString() { return name + " [" + code + "]"; }
}
