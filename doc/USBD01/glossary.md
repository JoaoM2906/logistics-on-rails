# Glossary — Railway Data Domain (USBD01)

## 1) Core Concepts (Infrastructure, Rolling Stock & Operations)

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
| Estação                           | Station                          | A fixed location where trains can stop, load or unload cargo, perform sorting or assembling operations, or act as origin/destination for freight. Stations have operational attributes (allow loading, assembling, sorting, intermodal). |
| Pátio Ferroviário                 | Rail Yard / Depot                | A facility associated with a station where wagons and locomotives are parked, maintained, or assembled into trains. Commonly used for freight operations. |
| Rota Ferroviária                  | Route                            | A defined connection between an origin and destination station, composed of one or more line segments. Routes are used by trains to travel between locations and may be operated by multiple train operators. |
| Percurso (Caminho)                | Path / Itinerary                 | The ordered list of stations through which a train must pass (not necessarily stopping) to travel from origin to destination within a route. |
| Serviço de Carga                  | Freight                          | A transport operation consisting of one or more wagons that must be moved from a departure (origin) station to an arrival (destination) station, executed by a train along a route. Each freight has its own schedule, cargo, and assigned wagons. |
| Carga (Mercadoria)                | Cargo / Goods                    | The material or product transported inside wagons during a freight. Includes attributes such as type, description, total weight, and volume. |
| Composição (Comboio)              | Train                            | A group of one or more locomotives and wagons assembled together to perform transport services along a route. Each train belongs to a train operator. |
| Atribuição de Vagões              | Wagon Assignment                 | The process of associating specific wagons to a freight or train, depending on cargo type and route requirements. |
| Tipo de Serviço                   | Service Type                     | Classification of train operation type (e.g., freight, passenger, maintenance). |
| Operação Intermodal               | Intermodal Operation             | The combined transport of goods using multiple transport modes (e.g., rail + truck + ship), requiring stations with intermodal capability. |



## 2) System User Profiles

| Perfil (PT)              | Profile (EN)                       | Definition (EN)                                                          |
|--------------------------|------------------------------------|--------------------------------------------------------------------------|
| Maquinista               | Train Driver / Locomotive Engineer | Operates trains according to schedules and safety procedures.            |
| Chefe de Estação         | Station Master                     | Oversees station operations and coordinates arrivals and departures.     |
| Gestor de Armazém/Parque | Station Storage Manager            | Manages loading/unloading areas, yards, and capacity within the station. |
| Gestor de Carga          | Freight Manager                    | Assigns wagons to cargo and monitors movement and availability.          |
| Planeador / Agendador    | Scheduler / Planner                | Designs and adjusts timetables and routes to maximize efficiency.        |

## 3) Operational Management & Analysis Concepts

| Term (PT)                          | Term (EN)                        | Definition (EN) |
|------------------------------------|----------------------------------|-----------------|
| Gestão de Armazém e Parque         | Warehouse Management             | The process of managing storage areas, loading docks, and freight yards at stations. It includes inventory control, space optimization, cargo handling, and scheduling of loading/unloading activities. |
| Expedição e Análise de Cargas      | Freight Dispatching and Analysis  | The planning, coordination, and monitoring of freight operations, ensuring that trains depart with the correct composition and schedule. Includes analysis of cargo weight, route assignment, and train performance. |
| Segurança e Tráfego de Estação     | Station Traffic Security          | The control and supervision of train movements within and around stations, ensuring safe arrivals, departures, and maneuvering. Involves signaling systems, scheduling coordination, and yard traffic management. |
| Planeamento e Expedição            | Scheduling and Dispatching        | The coordinated planning of train departures, arrivals, and resource allocation (locomotives, wagons, crews). Dispatching ensures trains run according to schedule and safely along designated routes. |
| Operações de Carga e Descarga      | Loading and Unloading Operations  | Activities performed at stations or terminals to load or unload cargo from wagons. These operations require coordination between freight managers and warehouse staff to optimize turnaround times. |
| Transporte Intermodal              | Intermodal Transport              | The integration of multiple modes of transport (e.g., rail, road, maritime) within the same logistics chain. It enables cargo transfer between wagons, trucks, and ships at intermodal terminals. |
