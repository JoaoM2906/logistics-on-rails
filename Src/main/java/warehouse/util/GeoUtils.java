package warehouse.util;

/**
 * Geo utilities: Haversine distance (km) and small helpers for KD-tree pruning.
 */
public class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Haversine distance in kilometers between two (lat, lon) points.
     *
     * @param lat1 latitude point 1 in degrees
     * @param lon1 longitude point 1 in degrees
     * @param lat2 latitude point 2 in degrees
     * @param lon2 longitude point 2 in degrees
     * @return distance in kilometers
     */
    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(rLat1) * Math.cos(rLat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Approximate minimal distance in km from (tLat,tLon) to the infinite latitude line lat = splitLat.
     * Implemented as haversine(tLat,tLon, splitLat, tLon) — minimal along same longitude.
     */
    public static double distanceToLatitudeLineKm(double tLat, double tLon, double splitLat) {
        return haversine(tLat, tLon, splitLat, tLon);
    }

    /**
     * Approximate minimal distance in km from (tLat,tLon) to the infinite longitude line lon = splitLon.
     * Implemented as haversine(tLat,tLon, tLat, splitLon).
     */
    public static double distanceToLongitudeLineKm(double tLat, double tLon, double splitLon) {
        return haversine(tLat, tLon, tLat, splitLon);
    }
}
