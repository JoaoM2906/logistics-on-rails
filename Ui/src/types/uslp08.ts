// src/types/uslp08.ts

// Matches the "Freight" domain object partially
export interface Freight {
    id: string;
    client: string;
    origin: string;
    dest: string;
    weight: string;
    description: string; // Matches 'getDescription()' in Java
    status: 'pending' | 'urgent' | 'assigned';
}

// Matches "RoutePlanStop.java" class
export interface RoutePlanStop {
    seq: number;          // Matches: private final int seq;
    stationName: string;  // Matches: private final String stationName;
    loads: string[];      // Matches: List<String> loadTxt;
    unloads: string[];    // Matches: List<String> unloadTxt;
}

// Matches "RoutePlan.java" class
export interface RoutePlan {
    routeId: number;      // Matches: private final int routeId;
    routeName: string;    // Matches: private final String routeName;
    stops: RoutePlanStop[]; // Matches: private final List<RoutePlanStop> stops;
}