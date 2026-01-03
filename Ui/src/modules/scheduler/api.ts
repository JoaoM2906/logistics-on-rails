// src/modules/scheduler/api.ts
import { PendingTrain, TrainContext, PathResult, ScheduleResult } from './types';
import { MOCK_TRAINS, MOCK_CONTEXT, MOCK_PATH, MOCK_SCHEDULE } from './mockData';

// Simular delay de rede
const delay = (ms: number) => new Promise(res => setTimeout(res, ms));

export const schedulerApi = {
  getPendingTrains: async (): Promise<PendingTrain[]> => {
    await delay(500);
    return MOCK_TRAINS;
  },
  getTrainContext: async (id: string): Promise<TrainContext> => {
    await delay(500);
    return { ...MOCK_CONTEXT, id, code: id === 't2' ? 'TR-999' : 'TR-101' }; // Pequeno hack para variar o titulo
  },
  computeAutoPath: async (id: string): Promise<PathResult> => {
    await delay(800);
    return MOCK_PATH;
  },
  computeSchedule: async (id: string): Promise<ScheduleResult> => {
    await delay(1200);
    return MOCK_SCHEDULE;
  },
  commitSchedule: async (id: string): Promise<void> => {
    await delay(800);
    console.log('Committed:', id);
  }
};