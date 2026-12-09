package com.lifeline.bloodconnect.util;

public final class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0088;
    /** Deliberately smaller than the real ~111 km per degree, so the bounding box is never too small. */
    private static final double SAFE_KM_PER_DEGREE = 110.0;

    private GeoUtils() {
    }

    /** Great-circle distance between two points using the Haversine formula. */
    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    /** Latitude half-height of a box that fully contains a circle of this radius. */
    public static double latitudeDelta(double radiusKm) {
        return radiusKm / SAFE_KM_PER_DEGREE;
    }

    /** Longitude half-width of a box that fully contains a circle of this radius at this latitude. */
    public static double longitudeDelta(double radiusKm, double latitude) {
        double cos = Math.max(Math.cos(Math.toRadians(latitude)), 0.01);   // avoid dividing by ~0 near the poles
        return radiusKm / (SAFE_KM_PER_DEGREE * cos);
    }
}