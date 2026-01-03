import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';

// Importa o Layout novo
import MainLayout from '../layouts/MainLayout';

// Importa as tuas Páginas existentes
import Dashboard from '../pages/Dashboard';
import Login from '../pages/Login';
import USLP08 from '../pages/USLP08';
import USLP09 from '../pages/USLP09';
import USLP10 from '../pages/USLP10';
import TrainDispatchDetail from '../pages/TrainDispatchDetail';

export default function AppRoutes() {
    return (
        <BrowserRouter>
            {/* Envolvemos tudo no MainLayout para a sidebar aparecer sempre */}
            <MainLayout>
                <Routes>
                    <Route path="/" element={<Dashboard />} />
                    <Route path="/login" element={<Login />} />

                    {/* As tuas User Stories */}
                    <Route path="/uslp08" element={<USLP08 />} />
                    <Route path="/uslp09" element={<USLP09 />} />
                    <Route path="/uslp10" element={<USLP10 />} />
                    <Route path="/scheduler/train/:trainId" element={<TrainDispatchDetail />} />
                </Routes>
            </MainLayout>
        </BrowserRouter>
    );
}