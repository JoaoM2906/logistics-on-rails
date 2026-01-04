export type TrendDirection = 'up' | 'down' | 'neutral';
// Adicionei 'violet' aqui
export type StatusColor = 'emerald' | 'yellow' | 'red' | 'blue' | 'violet';

export interface KpiData {
  id: string;
  title: string;
  value: string | number;
  trendLabel: string;
  trendDirection: TrendDirection;
  statusColor: StatusColor;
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
      title: 'Locomotives',
      value: 12,
      trendLabel: 'All Operational',
      trendDirection: 'neutral',
      statusColor: 'emerald', // Verde
      chartData: [10, 10, 11, 11, 12, 12, 12].map(v => ({ value: v })),
    },
    {
      id: 'kpi-2',
      title: 'Wagons',
      value: 85,
      trendLabel: 'Capacity OK',
      trendDirection: 'up',
      statusColor: 'blue', // Azul
      chartData: [80, 82, 81, 85, 84, 85, 85].map(v => ({ value: v })),
    },
    {
      id: 'kpi-3',
      title: 'Stations',
      value: 14,
      trendLabel: 'Network Stable',
      trendDirection: 'neutral',
      statusColor: 'violet', // <--- MUDEI PARA ROXO
      chartData: [14, 14, 14, 14, 14, 14, 14].map(v => ({ value: v })),
    },
    {
      id: 'kpi-4',
      title: 'Freights',
      value: 8,
      trendLabel: 'High Demand',
      trendDirection: 'up',
      statusColor: 'yellow', // Amarelo
      chartData: [4, 5, 5, 6, 7, 7, 8].map(v => ({ value: v })),
    },
  ],
  activityLog: []
};