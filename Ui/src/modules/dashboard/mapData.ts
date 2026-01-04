// src/modules/dashboard/mapData.ts

export interface Station {
  id: string;
  name: string;
  coordinates: [number, number]; // [Lon, Lat]
  type: 'hub' | 'station' | 'freight';
  status: 'active' | 'inactive' | 'warning';
}

export interface RailwayLine {
  id: string;
  name: string;
  color: string;
  stations: string[]; // Lista ordenada de IDs
}

// 1. ESTAÇÕES (SQL: Facility)
export const MOCK_STATIONS: Station[] = [
  { id: "7",  name: "Porto São Bento", coordinates: [-8.61083, 41.14490], type: "hub", status: "active" },
  { id: "5",  name: "Porto Campanhã", coordinates: [-8.58556, 41.15083], type: "hub", status: "active" },
  { id: "13", name: "Contumil", coordinates: [-8.57861, 41.16583], type: "station", status: "active" },
  { id: "20", name: "Nine", coordinates: [-8.54605, 41.45543], type: "station", status: "active" },
  { id: "8",  name: "Barcelos", coordinates: [-8.615, 41.545], type: "station", status: "active" },
  { id: "12", name: "Darque", coordinates: [-8.781742, 41.680195], type: "station", status: "active" },
  { id: "17", name: "Viana do Castelo", coordinates: [-8.83133, 41.69519], type: "station", status: "active" },
  { id: "21", name: "Caminha", coordinates: [-8.83453, 41.87401], type: "station", status: "active" },
  { id: "16", name: "São Pedro da Torre", coordinates: [-8.667, 41.990], type: "station", status: "active" },
  { id: "11", name: "Valença", coordinates: [-8.726, 41.382], type: "hub", status: "active" },

  // Linha de Leixões
  { id: "43", name: "São Gemil", coordinates: [-8.57907, 41.19723], type: "station", status: "active" },
  { id: "45", name: "S. Mamede de Infesta", coordinates: [-8.61331, 41.19031], type: "station", status: "active" },
  { id: "48", name: "Leça do Balio", coordinates: [-8.63390, 41.21224], type: "station", status: "active" },
  { id: "50", name: "Leixões", coordinates: [-8.68494, 41.19205], type: "freight", status: "active" },

  // Outras (SQL Facility, mas não usadas nas linhas principais acima)
  { id: "14", name: "Ermesinde", coordinates: [-8.531, 41.219], type: "station", status: "active" },
  { id: "18", name: "Famalicão", coordinates: [-8.510, 41.416], type: "station", status: "active" },
  { id: "2",  name: "Tamel", coordinates: [-8.63475, 41.60895], type: "station", status: "active" }
];

// 2. LINHAS (SQL: RailLine)
// Reconstruí a sequência lógica baseada no Origin->Destination dos teus inserts
export const MOCK_LINES: RailwayLine[] = [
  {
    id: "linha-minho",
    name: "Linha do Minho",
    color: "#34d399", // Verde
    stations: ["7", "5", "13", "20", "8", "12", "17", "21", "16", "11"]
    // Caminho: S.Bento -> Campanhã -> Contumil -> Nine -> Barcelos -> Darque -> Viana -> Caminha -> Torre -> Valença
  },
  {
    id: "linha-leixoes",
    name: "Linha de Leixões",
    color: "#60a5fa", // Azul
    stations: ["13", "43", "45", "48", "50"]
    // Caminho: Contumil -> S.Gemil -> S.Mamede -> Leça -> Leixões
  }
];