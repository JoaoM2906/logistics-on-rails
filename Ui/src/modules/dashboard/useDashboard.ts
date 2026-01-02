// src/modules/dashboard/useDashboard.ts
import { useState, useEffect } from 'react';
import { DashboardData, MOCK_DASHBOARD_DATA } from './data';

export function useDashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Simulate network delay to check loading states
    const timer = setTimeout(() => {
      setData(MOCK_DASHBOARD_DATA);
      setIsLoading(false);
    }, 800);

    return () => clearTimeout(timer);
  }, []);

  return { data, isLoading };
}