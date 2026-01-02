// src/modules/dashboard/mapData.ts

export interface Station {
  id: string;
  name: string;
  coordinates: [number, number]; // [Long, Lat]
  status: 'active' | 'warning' | 'inactive';
  type: 'hub' | 'station'; // Hubs are bigger dots
}

export interface RailwayLine {
  id: string;
  name: string;
  color: string;
  stations: string[]; // List of Station IDs in order
}

export const MOCK_STATIONS: Station[] = [
  // Major Hubs
  { id: "lisboa", name: "Lisboa Oriente", coordinates: [-9.099, 38.768], status: "active", type: "hub" },
  { id: "porto", name: "Porto Campanhã", coordinates: [-8.585, 41.149], status: "active", type: "hub" },
  { id: "coimbra", name: "Coimbra-B", coordinates: [-8.441, 40.225], status: "warning", type: "hub" },
  { id: "entroncamento", name: "Entroncamento", coordinates: [-8.469, 39.464], status: "active", type: "hub" },

  // Linha do Sul / Algarve
  { id: "faro", name: "Faro", coordinates: [-7.934, 37.019], status: "active", type: "hub" },
  { id: "grandola", name: "Grândola", coordinates: [-8.571, 38.177], status: "active", type: "station" },

  // Interior / Border
  { id: "guarda", name: "Guarda", coordinates: [-7.270, 40.537], status: "inactive", type: "station" },
  { id: "covilha", name: "Covilhã", coordinates: [-7.509, 40.282], status: "active", type: "station" },
];

export const MOCK_LINES: RailwayLine[] = [
  {
    id: "linha-norte",
    name: "Linha do Norte",
    color: "#3b82f6", // Blue
    stations: ["lisboa", "entroncamento", "coimbra", "porto"]
  },
  {
    id: "linha-sul",
    name: "Linha do Sul",
    color: "#ef4444", // Red
    stations: ["lisboa", "grandola", "faro"]
  },
  {
    id: "linha-beira-alta",
    name: "Linha da Beira Alta",
    color: "#eab308", // Yellow
    stations: ["coimbra", "covilha", "guarda"]
  }
];