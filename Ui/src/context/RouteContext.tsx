// src/context/RouteContext.tsx
import React, { createContext, useContext, useState, ReactNode } from 'react';

// Define o formato dos dados da rota que vamos partilhar entre páginas
export interface RouteData {
    id: string;
    origin: string;
    destination: string;
    distanceKm: number;
    segments: any[];
}

interface RouteContextType {
    selectedRoute: RouteData | null;
    setSelectedRoute: (route: RouteData | null) => void;
}

const RouteContext = createContext<RouteContextType | undefined>(undefined);

export function RouteProvider({ children }: { children: ReactNode }) {
    const [selectedRoute, setSelectedRoute] = useState<RouteData | null>(null);

    return (
        <RouteContext.Provider value={{ selectedRoute, setSelectedRoute }}>
            {children}
        </RouteContext.Provider>
    );
}

export function useRoute() {
    const context = useContext(RouteContext);
    if (context === undefined) {
        throw new Error('useRoute must be used within a RouteProvider');
    }
    return context;
}