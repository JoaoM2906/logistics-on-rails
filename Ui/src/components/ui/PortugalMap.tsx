import React, { useState } from "react";
import { ComposableMap, Geographies, Geography, Marker, Line, ZoomableGroup } from "react-simple-maps";
import { useRailwayMap } from "@/modules/dashboard/useRailwayMap";
import { Station, RailwayLine } from "@/modules/dashboard/mapData";
import { Plus, Minus, RotateCcw } from "lucide-react"; // Import Icons

const GEO_URL = "/portugal-districts.json";

export function PortugalMap() {
  const { stations, lines, isLoading } = useRailwayMap();
  const [tooltip, setTooltip] = useState<string | null>(null);

  // ZOOM STATE
  const [position, setPosition] = useState({ coordinates: [-8.2245, 39.3999], zoom: 1 });

  // 1. MOUSE WHEEL HANDLER
  const handleWheel = (event: React.WheelEvent) => {
    // Zoom factor per scroll tick
    const zoomFactor = 1.1;
    const direction = event.deltaY > 0 ? 'out' : 'in';

    if (direction === 'in') {
      if (position.zoom >= 10) return; // Max zoom
      setPosition((pos) => ({ ...pos, zoom: pos.zoom * zoomFactor }));
    } else {
      if (position.zoom <= 1) return; // Min zoom
      setPosition((pos) => ({ ...pos, zoom: pos.zoom / zoomFactor }));
    }
  };

  // Button Handlers
  const handleZoomIn = () => setPosition((pos) => ({ ...pos, zoom: Math.min(pos.zoom * 1.5, 10) }));
  const handleZoomOut = () => setPosition((pos) => ({ ...pos, zoom: Math.max(pos.zoom / 1.5, 1) }));
  const handleMoveEnd = (position: { coordinates: [number, number]; zoom: number }) => setPosition(position);
  const handleReset = () => setPosition({ coordinates: [-8.2245, 39.3999], zoom: 1 });

  const getCoords = (id: string) => stations.find((s) => s.id === id)?.coordinates;

  if (isLoading) return <div className="text-xs text-slate-500 flex justify-center mt-20">Loading...</div>;

  return (
      // Added "onWheelCapture" to the container
      <div
          className="w-full h-full relative group cursor-move"
          onWheelCapture={handleWheel}
      >

        {/* MAP CONTROLS */}
        <div className="absolute top-4 right-4 flex flex-col gap-2 z-50">
          <button onClick={handleZoomIn} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><Plus size={16} /></button>
          <button onClick={handleZoomOut} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><Minus size={16} /></button>
          <button onClick={handleReset} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><RotateCcw size={16} /></button>
        </div>

        <ComposableMap
            projection="geoAzimuthalEqualArea"
            projectionConfig={{ rotate: [8.0, -39.5, 0], scale: 4200 }}
            className="w-full h-full"
        >
          <ZoomableGroup
              zoom={position.zoom}
              center={position.coordinates as [number, number]}
              onMoveEnd={handleMoveEnd}
              maxZoom={10}
          >
            {/* Base Map */}
            <Geographies geography={GEO_URL}>
              {({ geographies }: { geographies: any[] }) =>
                  geographies.map((geo: any) => (
                      <Geography
                          key={geo.rsmKey}
                          geography={geo}
                          style={{
                            default: { fill: "#1e293b", stroke: "#0f172a", strokeWidth: 0.5/position.zoom, outline: "none" },
                            hover: { fill: "#334155", stroke: "#475569", strokeWidth: 1/position.zoom, outline: "none" },
                            pressed: { fill: "#1e293b", outline: "none" },
                          }}
                      />
                  ))
              }
            </Geographies>

            {/* Lines */}
            {lines.map((line: RailwayLine) => {
              const segments = [];
              for (let i = 0; i < line.stations.length - 1; i++) {
                const start = getCoords(line.stations[i]);
                const end = getCoords(line.stations[i+1]);
                if (start && end) segments.push({ start, end });
              }
              return (
                  <g key={line.id}>
                    {segments.map((seg, idx) => (
                        <Line
                            key={idx}
                            from={seg.start}
                            to={seg.end}
                            stroke={line.color}
                            strokeWidth={2 / position.zoom}
                            strokeLinecap="round"
                            style={{ opacity: 0.6, filter: "drop-shadow(0px 0px 2px rgba(0,0,0,0.5))" }}
                        />
                    ))}
                  </g>
              );
            })}

            {/* Stations */}
            {stations.map((station: Station) => (
                <Marker
                    key={station.id}
                    coordinates={station.coordinates}
                    onMouseEnter={() => setTooltip(station.name)}
                    onMouseLeave={() => setTooltip(null)}
                >
                  {station.type === 'hub' && <circle r={6 / position.zoom} fill={station.status === 'warning' ? '#F59E0B' : '#34D399'} opacity={0.3} className="animate-pulse" />}
                  <circle
                      r={(station.type === 'hub' ? 3 : 2) / position.zoom}
                      fill={station.status === 'warning' ? '#F59E0B' : station.status === 'inactive' ? '#64748B' : '#fff'}
                      stroke="#0f172a"
                      strokeWidth={1 / position.zoom}
                  />
                </Marker>
            ))}
          </ZoomableGroup>
        </ComposableMap>

        {tooltip && (
            <div className="absolute top-4 left-4 pointer-events-none bg-slate-900/90 backdrop-blur border border-slate-700 px-3 py-1 rounded text-xs text-white shadow-xl z-50">
              {tooltip}
            </div>
        )}
      </div>
  );
}