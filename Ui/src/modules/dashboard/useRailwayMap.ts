import { useState, useEffect } from 'react';
import { Station, RailwayLine, MOCK_STATIONS, MOCK_LINES } from './mapData';

export function useRailwayMap() {
  const [stations, setStations] = useState<Station[]>([]);
  const [lines, setLines] = useState<RailwayLine[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const loadData = async () => {
      // --- FUTURE INTEGRATION POINT ---
      // When backend is ready, replace lines below with:
      // const response = await fetch('/api/network-map');
      // const data = await response.json();

      // For now, simulate network delay
      await new Promise(resolve => setTimeout(resolve, 500));

      setStations(MOCK_STATIONS);
      setLines(MOCK_LINES);
      setIsLoading(false);
    };

    loadData();
  }, []);

  return { stations, lines, isLoading };
}