// src/modules/dashboard/data.ts

export type TrendDirection = 'up' | 'down' | 'neutral';
export type StatusColor = 'emerald' | 'yellow' | 'red' | 'blue';

export interface KpiData {
  id: string;
  title: string;
  value: string | number;
  trendLabel: string;
  trendDirection: TrendDirection;
  statusColor: StatusColor;
  // Simple array for the sparkline charts
  chartData: { value: number }[];
}

export interface ActivityLogEntry {
  id: string;
  timestamp: string;
  message: string;
  statusColor: StatusColor;
}

export interface DashboardData {
  kpis: KpiData[];
  activityLog: ActivityLogEntry[];
}

// --- MOCK DATA ---
export const MOCK_DASHBOARD_DATA: DashboardData = {
  kpis: [
    {
      id: 'kpi-1',
      title: 'Active Trains',
      value: 24,
      trendLabel: 'Trend consistent',
      trendDirection: 'up',
      statusColor: 'emerald',
      chartData: [15, 18, 16, 20, 18, 22, 24].map(v => ({ value: v })),
    },
    {
      id: 'kpi-2',
      title: 'Network Load',
      value: '82%',
      trendLabel: 'Peak capacity',
      trendDirection: 'up',
      statusColor: 'yellow',
      chartData: [65, 70, 68, 75, 72, 80, 82].map(v => ({ value: v })),
    },
    {
      id: 'kpi-3',
      title: 'Pending Orders',
      value: 14,
      trendLabel: 'Neutral context',
      trendDirection: 'neutral',
      statusColor: 'blue',
      chartData: [20, 18, 15, 15, 15, 14, 14].map(v => ({ value: v })),
    },
    {
      id: 'kpi-4',
      title: 'System Alerts',
      value: 1,
      trendLabel: 'Critical Spike',
      trendDirection: 'down',
      statusColor: 'red',
      chartData: [2, 2, 3, 2, 4, 8, 10].map(v => ({ value: v })),
    },
  ],
  activityLog: [
    { id: 'a1', timestamp: '10:42 AM', message: 'Train TR-884 dispatched successfully', statusColor: 'emerald' },
    { id: 'a2', timestamp: '10:35 AM', message: 'Route optimization complete for Sector 7', statusColor: 'blue' },
    { id: 'a3', timestamp: '10:20 AM', message: 'Train TR-984 arrived at destination', statusColor: 'emerald' },
    { id: 'a4', timestamp: '10:15 AM', message: 'Weather warning: Reduced speed in Zone B', statusColor: 'yellow' },
    { id: 'a5', timestamp: '09:55 AM', message: 'Maintenance alert: Switch 402 malfunction', statusColor: 'red' },
  ]
};