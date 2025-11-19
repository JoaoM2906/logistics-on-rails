
INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (1, 'PT503933813', 'Infraestruturas de Portugal, SA', 'IP');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (2, 'PT509017800', 'Medway - Operador Ferroviário de Mercadorias, S.A', 'Medway');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (3, 'PT503933980', 'MetalSines', 'MS');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (4, 'PT503343980', 'EquiMetal', 'EM');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (5, 'PT503932223', 'Sepsa Cometna', 'SC');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (6, 'PT506666223', 'Emef', 'EF');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (7, 'PT503343111', 'Siemens', 'SS');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (8, 'PT503343456', 'Sorefame - Alsthom', 'SO');


INSERT INTO Engine_Type (ID, name)
VALUES ('1', 'eletric');

INSERT INTO Engine_Type (ID, name)
VALUES('2', 'diesel');


INSERT INTO Engine (id, fuel_quantity, voltage, frequency, engine_type_id)
VALUES (1, NULL, 25, 50, 1 );

INSERT INTO Engine (id, fuel_quantity, voltage, frequency, engine_type_id)
VALUES (2, 4882, NULL, NULL, 2 );


INSERT INTO Wagon_Type (ID, name)
VALUES ('1', 'Cereal wagon');

INSERT INTO Wagon_Type (ID, name)
VALUES('2', 'Covered wagon with sliding door');

INSERT INTO Wagon_Type (ID, name)
VALUES('3', 'Container wagon (max 40'' HC)');


INSERT INTO Gauge_Type (id, name, description)
VALUES (1, 'standard', 'worldwide common');

INSERT INTO Gauge_Type (id, name, description)
VALUES (2, 'broad', 'wider gauge' );


INSERT INTO Gauge (id, code, width, gauge_type_id)
VALUES (1, 10, 1668, 1);

INSERT INTO Gauge (id, code, width, gauge_type_id)
VALUES (2, 10, 1435, 1);

--atualizar ultimos 3--
INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1245, 1, 3, 'Tadgs 32 94 082 3', 56, 75, 24 , 3072, 17240, 4270, 120, 2, 'Duplo', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1278, 1, 4, 'Tdgs 41 94 074 1', 26.2, 38, 13.8 , 3120, 9640, 4165.5, 100, 2, 'Duplo', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1325, 2, 5, 'Gabs 81 94 181 1', 50.2, 110, 29.8 , 3180, 21700, 4170, 100, 2, 'Duplo', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1104, 3, 3, 'Regmms 32 94 356 3', 60.6, 76.3, 21.2 , 3104, 14040, 2535, 120, 2, 'Duplo', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (985, 3, 3, 'Lgs 22 94 441 6', 28.1, 76.3, 11.9 , 2850, 13860, 1060, 120, 1, 'Simples', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (987, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo', 1 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (988, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo', 2 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1525, 3, 6, 'Zaes 81 94 788', 57.1, 64.6, 22.9 , 2950, 13800, 1030, 120, 2, 'Duplo', 2 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1523, 3, 6, 'Zaes 81 94 788', 57.1, 64.6, 22.9 , 2950, 13800, 1030, 120, 2, 'Duplo', 2 );

INSERT INTO Wagon_Model (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, gauge_id)
VALUES (1212, 3, 6, 'Kbs 41 94 333', 25.8, 62.7, 14.2 , 2842, 14020, 1030, 120, 2, 'Simples', 2 );

INSERT INTO Station_Type (ID, type_name)
VALUES ('1', 'Station');

INSERT INTO Station_Type (ID, type_name)
VALUES ('2', 'Terminal');

INSERT INTO Station_Type (ID, type_name)
VALUES ('3', 'Freight yard');


INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (1, 1, 'São Romão', 'Rua D. Afonso Henriques', '41.27896 ', '-8.55266 ', 1, 1, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (2, 1, 'Tamel', 'Rua de São Martinho', '41.60895 ', '-8.63475 ', 1, 0, 1  );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (3, 1, 'Senhora das Dores', 'Mosteirô', '41.33599 ', '-8.55771 ', 1, 1, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (4, 1, 'Lousado', 'Largo da Estação', '41.35095 ', '-8.52649 ', 0, 0, 1  );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (5, 2, 'Porto Campanhã','Rua da Estação', '41.15083 ', '-8.58556 ', 0, 1, 0);

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (6, 1, 'Leandro', 'Apeadeiro de Leandro', '41.24375 ', '-8.55671 ', 1, 0, 1  );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (7, 2, 'Porto São Bento', 'Praça de Almeida Garrett', '41.14490 ', '-8.61083 ', 1, 1, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (8, 1, 'Barcelos', 'Largo Marechal Gomes da Costa', '41.545 ', '-8.615 ', 0, 0, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (9, 1, 'Vila Nova da Cerveira','Rua da estação', '41.93611 ', '-8.74833 ', 0, 1, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (10, 1, 'Midões','Travessa da estação Midoes', '41.46477 ', '-8.54605 ', 0, 0, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (11, 2, 'Valença', 'Avenida do Colégio Português', '41.382 ', '-8.726 ', 1, 1, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (12, 1, 'Darque','Rua da Estação', '41.680195 ', '-8.781742 ', 1, 1, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (13, 1, 'Contumil', 'Rua das Linhas de Torres', '41.16583 ', '-8.57861 ', 0, 1, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (14, 3, 'Ermesinde','Rua Rodrigues de Freitas', '41.219 ', '-8.531 ', 0, 0, 1  );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (15, 1, 'São Frutuoso','Avenida Augusto Ferreira Moutinho Ramos', '41.25905 ', '-8.55815 ', 1, 1, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (16, 1, 'São Pedro da Torre','Rua de Tras da Estação', '41.990 ', '-8667 ', 1, 0, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (17, 1, 'Viana do Castelo','Rua Gen. Humberto Delgado', '41.69519 ', '-8.83133 ', 1, 1, 0  );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (18, 1, 'Famalicão','Rua da Estação', '41.416 ', '-8.510 ', 0, 0, 0 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (19, 1, 'Barroselas','Tv. da Esquina', '41.64627 ', '-8.70109 ', 1, 1, 0 );

INSERT INTO Station(ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (20, 1, 'Nine','Rua Francisco Lima Novais', '41.45543 ', '-8.54605 ', 1, 1, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (21, 1, 'Caminha', 'Av. Saraiva de Carvalho', '41.87401 ', '-8.83453 ', 1, 0, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (22, 3, 'Carvalha','Rua das Carreiras', '41.97984 ', '-8.70251 ', 0, 0, 1 );

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (23, 1, 'Carreço','Rua da Estação', '41.750408 ', '-8.863376 ', 0, 1, 0 );
--atualizar 50 45 48 43--

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (50, 1, 'Leixões','Avenida Dr. Antunes Guimarães', 41.19205, -8.68494, 0, 1, 0);

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (45, 1, 'São Mamede de Infesta','Rua da Estação', 41.19031, -8.61331, 0, 1, 0);

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (48, 1, 'Leça do Balio','Rua da Estação', 41.21224, -8.63390, 0, 1, 0);

INSERT INTO Station (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (43, 1, 'São Gemil','Rua Dr. António dos Santos', 41.19723, -8.57907, 0, 1, 0);


INSERT INTO Locomotive_Model (id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction, company_id, gauge_id, engine_id)
VALUES (1, 2, 'Bo-Bo', 5600, 19.2, 3, 4.375, 87, 220, 70, 300, 2, 1, 1 );

INSERT INTO Locomotive_Model (id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction, company_id, gauge_id, engine_id)
VALUES (2, 2, 'Co-Co', 1623, 19.084, 3.062, 4.31, 117, 100, 42.5, 396, 2, 1, 2 );


INSERT INTO Route (ID, name, description, operator_id)
VALUES (1, 'Rota do Douro','Inicio na Régua e fim no Porto', 2);

INSERT INTO Route (ID, name, description, operator_id)
VALUES (2, 'Rota do Minho', 'Inicio Viana do Castelo e fim Barcelos', 2  );


INSERT INTO Train (id, operator_id, current_status, created_at, gauge_id)
VALUES (1, 2, 'ready', TO_DATE('23-10-2025', 'DD-MM-YYYY'),1);

INSERT INTO Train (id, operator_id, current_status, created_at, gauge_id)
VALUES (2, 2, 'waiting', TO_DATE('27-09-2025', 'DD-MM-YYYY') ,1 );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (1, 1, 2, 1104, 3563077, 1987, 'water', 327  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (2, 1, 2, 1104, 3563078, 1987, 'milk', 350  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (3, 1, 2, 1104, 3563079, 1987, 'cookie', 389  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (4, 1, 2, 1104, 3563080, 1987, 'phone', 130  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (5, 1, 2, 1104, 3563081, 1987, 'pen', 89  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (6, 1, 2, 1104, 3563082, 1987, 'book', 101  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (7, 1, 2, 1104, 3563083, 1987,'wallet', 125  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (8, 1, 2,1104, 3563084, 1987, 'perfum', 200  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (9, 1, 2, 1104, 3563085, 1987, 'shoes', 217  );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (10, 1, 2, 1104, 3563086, 1987, 'jeans', 34 );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (11, 1, 2, 1104, 3563087, 1987, 'meat', 600 );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (12, 1, 2, 1104, 3563088, 1987, 'lamps', 430 );

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (13, 1, 2, 1104, 3563089, 1987, 'charger', 276);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (14, 1, 2, 1104, 3563090, 1987, 'rings', 90);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (15, 1, 2, 1104, 3563091, 1987,'fish', 560);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (16, 1, 2, 1104, 3563092, 1987,'potato', 430);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (17, 1, 2, 1245, 0823045, 1990, 'eletronics', 401);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (18, 1, 2, 1245, 0823046, 1990, 'windows', 350);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (19, 1, 2, 1245, 0823047, 1990, 'doors', 270);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (20, 1, 2, 1245, 0823048, 1990, 'oranges', 290);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (21, 1, 2, 1278, 0741001, 1977, 'banana', 305);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (22, 1, 2, 1278, 0741002, 1977, 'vegetables', 318);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (23, 1, 2, 1278, 0741003, 1977, 'fridges', 167);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (24, 1, 2, 1278, 0741004, 1977, 'gold', 50);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (25, 1, 2, 1278, 0741005, 1977, 'medicine', 800);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (26, 1, 2, 1278, 0741006, 1977, 'rockets', 489);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (27, 1, 2, 1325, 1811010, 1977, 'keys', 400);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (28, 1, 2, 1325, 1811011, 1977, 'umbrellas', 256);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (29, 1, 2, 1325, 1811012, 1977, 'towel', 300);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (30, 1, 2, 1325, 1811013, 1977, 'soap', 492);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (31, 1, 2, 1325, 1811014, 1977, 'bags', 367);
--atualizar 32 - 41--
INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (32, 1, 2, 1325, 3330001, 2005, 'toys', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (33, 1, 2, 1325, 3330002, 2005, 'silver', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (34, 1, 2, 1325, 3330003, 2005, 'work gloves', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (35, 1, 2, 1325, 3330004, 2005, 'tarps', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (36, 1, 2, 1325, 3330005, 2005, 'wooden pallets', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (37, 1, 2, 1325, 3330006, 2005, 'wooden pallets', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (38, 1, 2, 1325, 3330007, 2005, 'metal hooks', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (39, 1, 2, 1325, 3330008, 2005, 'flashlight', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (40, 1, 2, 1325, 3330009, 2005, 'tool box', 367);

INSERT INTO Wagon (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (41, 1, 2, 1325, 3330010, 2005, 'tool box', 367);

--atualizar ultimoss 2--
INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5621, 'Inês', 1, 1, 1995, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5623, 'Paz', 2, 1, 1995, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5630, 'Helena', 1, 1, 1996, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (1903, 'Eva', 2, 2, 1981, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5034, 'Adriana', 2, 2, 2017, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5036, 'Mariana', 2, 2, 2017, 2 );


INSERT INTO Freight (id, train_id, route_id, operator_id, departure_time, arrival_time, total_weight, description)
VALUES (1, 1, 1, 2, TO_DATE('23-10-2025 14:30:00', 'DD-MM-YYYY HH24:MI:SS'), TO_DATE('24-10-2025 14:30:00', 'DD-MM-YYYY HH24:MI:SS'), 527, 'arrived at time'  );

INSERT INTO Freight (id, train_id, route_id, operator_id, departure_time, arrival_time, total_weight, description)
VALUES (2, 2, 1, 2, TO_DATE('20-10-2025 17:30:00', 'DD-MM-YYYY HH24:MI:SS'), TO_DATE('21-10-2025 19:30:00', 'DD-MM-YYYY HH24:MI:SS'), 400, 'had a delay'    );


INSERT INTO Track_Type (id, name, num_tracks)
VALUES (1, 'single', 2);

INSERT INTO Track_Type (id, name, num_tracks)
VALUES (2, 'double', 4);

--atualizar 3 18 30 31 32 33 34 35 36--
INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (1, 1, 2, 1, 8000, 100, 2618, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (3, 1, 2, 1, 8000, 100, 2443, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (10, 1, 1, 1, 8000, 100, 29003, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (11, 1, 1, 1, 8000, 100, 10000, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (15, 1, 1, 1, 8000, 100, 5286, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (16, 1, 1, 1, 8000, 100, 0, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (14, 1, 1, 1, 8000, 100, 10387, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (12, 1, 1, 1, 8000, 100, 12000, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (13, 1, 1, 1, 6400, 100, 8000, 3);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (20, 1, 1, 1, 8000, 100, 6000, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (18, 1, 2, 1, 8000, 100, 6000, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (21, 1, 1, 1, 8000, 100, 3000, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (22, 1, 1, 1, 8000, 100, 15000, 3);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (25, 1, 1, 1, 8000, 100, 20829, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (26, 1, 1, 1, 8000, 100, 4264, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (30, 1, 2, 1, 8000, 100, 3883, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (31, 1, 2, 1, 8000, 100, 1174, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (32, 1, 2, 1, 8000, 100, 2534, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (33, 1, 2, 1, 8000, 100, 1566, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (34, 1, 2, 1, 8000, 100, 1453, 2);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (35, 1, 2, 1, 8100, 100, 3597, 1);

INSERT INTO Line_Segment (id, owner_id, track_type_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (36, 1, 2, 1, 8000, 100, 4334, 2);

--atualizar --
INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (1, 7, 5, 1, 'Ramal São Bento - Campanhã', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (2, 5, 13, 1, 'Ramal Campanhã - Contumil', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (3, 13, 20, 1, 'Ramal Contumil - Nine', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (4, 20, 8, 1, 'Ramal Nine - Barcelos', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (5, 8, 12, 1, 'Ramal Barcelos - Darque', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (6, 12, 17, 1, 'Ramal Darque - Viana', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (7, 17, 21, 1, 'Ramal Viana - Caminha', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (8, 21, 16, 1, 'Ramal Caminha - Torre', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (9, 16, 11, 1, 'Ramal Torre - Valença', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (21, 13, 43, 1, 'Ramal Contumil - São Gemil', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (22, 43, 45, 1, 'Ramal São Gemil - São Mamede de Infesta', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (23, 45, 48, 1, 'Ramal São Mamede de Infesta - Leça do Balio', 1);

INSERT INTO RailLine (id, origin_station_id, destination_station_id, owner_id, name, gauge_id)
VALUES (24, 48, 50, 1, 'Ramal Leça do Balio - Leixões', 1);


INSERT INTO Route_RailLine (route_id, RailLine_id)
VALUES (1, 2);

INSERT INTO Route_RailLine (route_id, RailLine_id)
VALUES (2, 4);