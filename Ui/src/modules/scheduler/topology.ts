// src/modules/scheduler/topology.ts

export interface StationNode {
  id: string;
  name: string;
  x: number; // Posição percentual no mapa (0-100)
  y: number; // Posição percentual no mapa (0-100)
  connections: string[]; // IDs das estações vizinhas
}

export const NETWORK_TOPOLOGY: Record<string, StationNode> = {
  'Lisboa':    { id: 'Lisboa', name: 'Lisboa (Oriente)', x: 30, y: 75, connections: ['Santarém', 'Sines', 'Entroncamento'] },
  'Sines':     { id: 'Sines', name: 'Sines (Porto)', x: 25, y: 85, connections: ['Lisboa'] },
  'Santarém':  { id: 'Santarém', name: 'Santarém', x: 35, y: 65, connections: ['Lisboa', 'Entroncamento'] },
  'Entroncamento': { id: 'Entroncamento', name: 'Entroncamento', x: 40, y: 60, connections: ['Santarém', 'Pombal', 'Abrantes'] },
  'Pombal':    { id: 'Pombal', name: 'Pombal', x: 38, y: 50, connections: ['Entroncamento', 'Coimbra'] },
  'Coimbra':   { id: 'Coimbra', name: 'Coimbra-B', x: 40, y: 45, connections: ['Pombal', 'Aveiro'] },
  'Aveiro':    { id: 'Aveiro', name: 'Aveiro', x: 35, y: 35, connections: ['Coimbra', 'Porto'] },
  'Porto':     { id: 'Porto', name: 'Porto (Campanhã)', x: 35, y: 25, connections: ['Aveiro', 'Braga', 'Viana'] },
  'Braga':     { id: 'Braga', name: 'Braga', x: 45, y: 15, connections: ['Porto'] },
  'Viana':     { id: 'Viana', name: 'Viana do Castelo', x: 25, y: 15, connections: ['Porto', 'Valença'] },
  'Valença':   { id: 'Valença', name: 'Valença', x: 30, y: 5, connections: ['Viana'] },
  'Abrantes':  { id: 'Abrantes', name: 'Abrantes', x: 55, y: 62, connections: ['Entroncamento', 'Elvas'] },
  'Elvas':     { id: 'Elvas', name: 'Elvas', x: 70, y: 65, connections: ['Abrantes'] },
  'Faro':      { id: 'Faro', name: 'Faro', x: 60, y: 95, connections: ['Lisboa'] } // Simplificado
};

export const getStationOptions = () => Object.values(NETWORK_TOPOLOGY).map(s => s.id);