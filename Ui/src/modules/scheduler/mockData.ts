// src/modules/scheduler/mockData.ts
import { PendingTrain, TrainContext, PathResult, ScheduleResult } from './types';

export const MOCK_TRAINS: PendingTrain[] = [
  { id: 't1', code: 'TR-101', origin: 'Lisboa', destination: 'Porto', plannedDeparture: '2026-01-03T08:00:00', pathMode: 'AUTO', status: 'PENDING', estimatedArrival: null, conflictCount: 0 },
  { id: 't2', code: 'TR-999', origin: 'Coimbra', destination: 'Faro', plannedDeparture: '2026-01-03T09:30:00', pathMode: 'AUTO', status: 'CONFLICT', estimatedArrival: '2026-01-03T14:15:00', conflictCount: 2 },
];

export const MOCK_CONTEXT: TrainContext = {
  id: 't1', code: 'TR-101', origin: 'Lisboa', destination: 'Porto', plannedDeparture: '2026-01-03T08:00:00', status: 'PENDING',
  totalPowerKw: 3000, totalWeightTons: 600, totalLengthMeters: 200,
  locomotives: [{ id: 'L1', model: 'Euro4000', powerKw: 3000 }],
  wagons: Array(10).fill({ id: 'W', tareWeight: 20, cargoWeight: 40, isLoaded: true })
};

export const MOCK_PATH: PathResult = {
  isValid: true,
  segments: [
    { sequence: 1, fromNode: 'Lisboa', toNode: 'Santarém', distanceKm: 80, lineType: 'DOUBLE' },
    { sequence: 2, fromNode: 'Santarém', toNode: 'Entroncamento', distanceKm: 40, lineType: 'DOUBLE' },
    { sequence: 3, fromNode: 'Entroncamento', toNode: 'Pombal', distanceKm: 60, lineType: 'SINGLE' }
  ]
};

export const MOCK_SCHEDULE: ScheduleResult = {
  estimatedArrival: '2026-01-03T10:45:00',
  conflicts: [{ id: 'c1', conflictingTrainCode: 'TR-101', location: 'Entroncamento', startTime: '09:45', endTime: '10:00' }],
  crossingOperations: [{ id: 'op1', location: 'Santarém', action: 'WAIT', startTime: '09:40', endTime: '09:55', reason: 'Allow TR-101 to pass' }],
  passageTimes: [
    { sequence: 1, locationName: 'Lisboa', arrivalTime: '08:00', departureTime: '08:00', type: 'PASS' },
    { sequence: 2, locationName: 'Santarém', arrivalTime: '08:40', departureTime: '08:55', type: 'STOP' },
    { sequence: 3, locationName: 'Entroncamento', arrivalTime: '09:30', departureTime: '09:30', type: 'PASS' },
  ]
};