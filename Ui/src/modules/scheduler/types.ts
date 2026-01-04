// src/modules/scheduler/types.ts

export type TrainStatus = 'PENDING' | 'SCHEDULED' | 'CONFLICT' | 'NEEDS_ACTION' | 'INVALID_PATH';
export type LineType = 'SINGLE' | 'DOUBLE';
export type PathMode = 'AUTO' | 'MANUAL';

export interface PendingTrain {
  id: string;
  code: string;
  origin: string;
  destination: string;
  plannedDeparture: string;
  pathMode: PathMode;
  status: TrainStatus;
  estimatedArrival: string | null;
  conflictCount: number;
}

export interface TrainContext {
  id: string;
  code: string;
  origin: string;
  destination: string;
  plannedDeparture: string;
  status: TrainStatus;
  totalPowerKw: number;
  totalWeightTons: number;
  totalLengthMeters: number;
  locomotives: { id: string; model: string; powerKw: number }[];
  wagons: { id: string; tareWeight: number; cargoWeight: number; isLoaded: boolean }[];
}

export interface PathSegment {
  sequence: number;
  fromNode: string;
  toNode: string;
  distanceKm: number;
  lineType: LineType;
}

export interface PathResult {
  isValid: boolean;
  segments: PathSegment[];
}

export interface ScheduleResult {
  estimatedArrival: string;
  conflicts: { id: string; conflictingTrainCode: string; location: string; startTime: string; endTime: string }[];
  crossingOperations: { id: string; location: string; action: string; startTime: string; endTime: string; reason: string }[];
  passageTimes: { sequence: number; locationName: string; arrivalTime: string; departureTime: string;
    type: 'DEPART' | 'ARRIVE' | 'PASS' | 'STOP' | 'WAIT'; }[];
}