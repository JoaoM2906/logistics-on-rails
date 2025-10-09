# Glossary — Railway Data Domain (USBD01)

## 1) Core Concepts (Infrastructure & Rolling Stock)

| Term (PT)                         | Term (EN)                        | Definition (EN)                                                                                                                                                                                                                 |
|-----------------------------------|----------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Infraestrutura Ferroviária        | Railway Infrastructure           | The fixed network formed by rail lines and their line segments connecting endpoints (stations/terminals/yards).                                                                                                                 |
| Linha Ferroviária                 | Rail Line                        | A route that connects endpoints and groups one or more ordered line segments; each line has an owning entity.                                                                                                                   |
| Segmento de Linha                 | Line Segment                     | A section between two endpoints, with attributes such as gauge, length, track type (single/double), electrification, speed limit, and maximum supported load (kg/m).                                                            |
| Endpoint (Estação/Terminal/Pátio) | Endpoint (Station/Terminal/Yard) | A network node where lines or segments start/end or intersect and where trains may stop or pass.                                                                                                                                |
| Dono da Linha                     | Line Owner                       | The entity responsible for the maintenance and management of a rail line and its segments.                                                                                                                                      |
| Tipo de Via                       | Track Type                       | Classification of a line segment as single-track or double-track.                                                                                                                                                               |
| Eletrificação                     | Electrification                  | Presence of overhead catenary or third-rail power enabling operation of electric locomotives on a segment.                                                                                                                      |
| Bitola                            | Gauge                            | Distance between the rails that determines vehicle compatibility with the track.                                                                                                                                                |
| Operador Ferroviário              | Train Operator (TOC)             | Company that owns and operates rolling stock (locomotives and/or wagons).                                                                                                                                                       |
| Material Circulante               | Rolling Stock                    | All rail vehicles that move on the track: locomotives and freight wagons.                                                                                                                                                       |
| Locomotiva                        | Locomotive                       | Powered rail vehicle (diesel or electric) used to haul trains; key attributes include make, model, service year, type, power, acceleration, dimensions, total weight, number of bogies, fuel capacity (diesel only), and gauge. |
| Bogies (Truques)                  | Bogies                           | Wheeled chassis under a vehicle carrying axles, suspension, and brakes; used to derive weight per bogie (total weight ÷ number of bogies).                                                                                      |
| Vagão                             | Freight Car / Wagon              | Unpowered vehicle for goods (e.g., boxcar, flatcar, tank, hopper, refrigerated); key attributes include type, payload, volume, dimensions, tare, gauge, and operator.                                                           |

## 2) System User Profiles

| Perfil (PT)              | Profile (EN)                       | Definition (EN)                                                          |
|--------------------------|------------------------------------|--------------------------------------------------------------------------|
| Maquinista               | Train Driver / Locomotive Engineer | Operates trains according to schedules and safety procedures.            |
| Chefe de Estação         | Station Master                     | Oversees station operations and coordinates arrivals and departures.     |
| Gestor de Armazém/Parque | Station Storage Manager            | Manages loading/unloading areas, yards, and capacity within the station. |
| Gestor de Carga          | Freight Manager                    | Assigns wagons to cargo and monitors movement and availability.          |
| Planeador / Agendador    | Scheduler / Planner                | Designs and adjusts timetables and routes to maximize efficiency.        |
