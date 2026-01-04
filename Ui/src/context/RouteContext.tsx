// src/context/RouteContext.tsx
import React, { createContext, useContext, useState, ReactNode } from 'react';

// --- Tipos compartilhados ---
export interface RouteStep {
  station: string;
  action?: string;
  cargo?: string;
  time?: string;
}

export interface RouteData {
  id: string;
  freightId?: string;
  steps: RouteStep[];
}

export type StockItem = {
  id: string;
  kind: string;
  status: 'parked' | 'in-transit';
  station?: string;
  finalDestination?: string;
  distance?: number; // simple metric used for sorting in UI
};

interface RouteContextType {
  route: RouteData | null;
  setRoute: (r: RouteData | null) => void;
  stock: StockItem[];
  setStock: (s: StockItem[]) => void;
  computeStockForRoute: (route: RouteData, baseStock?: StockItem[]) => StockItem[];
}

const RouteContext = createContext<RouteContextType | undefined>(undefined);

// --- Helper simples que gera/ajusta stock relativo à rota ---
function defaultStockForRoute(route: RouteData): StockItem[] {
  // generate a small set of parked units around stations in the route
  const stations = route.steps.map((s) => s.station);
  // create some mock parked items distributed across stations
  const stock: StockItem[] = [];
  const kinds = ['loco', 'wagon', 'container'];
  for (let i = 0; i < 6; i++) {
    const station = stations[i % Math.max(1, stations.length)] ?? undefined;
    stock.push({
      id: `ST-${100 + i}`,
      kind: kinds[i % kinds.length],
      status: 'parked',
      station,
      distance: stations.length ? stations.length - (i % stations.length) : 0,
    });
  }
  return stock;
}

export function RouteProvider({ children }: { children: ReactNode }) {
  const [route, setRoute] = useState<RouteData | null>(null);
  const [stock, setStock] = useState<StockItem[]>([]);

  const computeStockForRoute = (r: RouteData, baseStock?: StockItem[]) => {
    // If baseStock is provided, update distances and ensure parked/in-transit remain coherent
    const stations = r.steps.map((s) => s.station);

    if (!baseStock || baseStock.length === 0) {
      return defaultStockForRoute(r);
    }

    return baseStock.map((item, idx) => {
      if (item.status === 'parked') {
        // compute a simple distance metric: index of station in route (higher = closer to start)
        const stationIndex = stations.indexOf(item.station ?? '');
        const distance = stationIndex >= 0 ? stations.length - stationIndex : item.distance ?? 0;
        return { ...item, distance };
      }
      // for in-transit keep distance -1 and keep finalDestination
      return { ...item, distance: item.distance ?? -1 };
    });
  };

  return (
    <RouteContext.Provider value={{ route, setRoute, stock, setStock, computeStockForRoute }}>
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