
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


INSERT INTO LOCOMOTIVETYPE (ID, name)
VALUES ('1', 'eletric');

INSERT INTO LOCOMOTIVETYPE (ID, name)
VALUES('2', 'diesel');


INSERT INTO COMBUSTIONENGINE (ID, fuel_quantity)
VALUES ('1', '4882');

INSERT INTO COMBUSTIONENGINE (ID, fuel_quantity)
VALUES (0, 0);


INSERT INTO ELETRICENGINE (ID, voltage, frequency)
VALUES ('1', '25','50');

INSERT INTO ELETRICENGINE (ID, voltage, frequency)
VALUES (0, 0, 0);


INSERT INTO WAGONTYPE (ID, name)
VALUES ('1', 'Cereal wagon');

INSERT INTO WAGONTYPE (ID, name)
VALUES('2', 'Covered wagon with sliding door');

INSERT INTO WAGONTYPE (ID, name)
VALUES('3', 'Container wagon (max 40'' HC)');


INSERT INTO Gauge_Type (id, name, description)
VALUES (1, 'standard', 'worldwide common');

INSERT INTO Gauge_Type (id, name, description)
VALUES (2, 'broad', 'wider gauge' );


INSERT INTO Gauge (id, code, width, gauge_type_id)
VALUES (1, 10, 1668, 1);

INSERT INTO Gauge (id, code, width, gauge_type_id)
VALUES (2, 10, 1435, 1);


INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (1245, 1, 3, 'Tadgs 32 94 082 3', 56, 75, 24 , 3072, 17240, 4270, 120, 2, 'Duplo', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (1278, 1, 4, 'Tdgs 41 94 074 1', 26.2, 38, 13.8 , 3120, 9640, 4165.5, 100, 2, 'Duplo', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (1325, 2, 5, 'Gabs 81 94 181 1', 50.2, 110, 29.8 , 3180, 21700, 4170, 100, 2, 'Duplo', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (1104, 3, 3, 'Regmms 32 94 356 3', 60.6, 76.3, 21.2 , 3104, 14040, 2535, 120, 2, 'Duplo', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (985, 3, 3, 'Lgs 22 94 441 6', 28.1, 76.3, 11.9 , 2850, 13860, 1060, 120, 1, 'Simples', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (987, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo', 1 );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout, Gaugeid)
VALUES (988, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo', 2 );


INSERT INTO Station_Type (ID, type_name)
VALUES ('1', 'Station');

INSERT INTO Station_Type (ID, type_name)
VALUES ('2', 'Terminal');

INSERT INTO Station_Type (ID, type_name)
VALUES ('3', 'Freight yard');

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (1, 1, 'São Romão', 'Rua D. Afonso Henriques', '41.27896 ', '-8.55266 ', 1, 1, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (2, 1, 'Tamel', 'Rua de São Martinho', '41.60895 ', '-8.63475 ', 1, 0, 1  );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (3, 1, 'Senhora das Dores', 'Mosteirô', '41.33599 ', '-8.55771 ', 1, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (4, 1, 'Lousado', 'Largo da Estação', '41.35095 ', '-8.52649 ', 0, 0, 1  );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (5, 2, 'Porto Campanhã','Rua da Estação', '41.15083 ', '-8.58556 ', 0, 1, 0);

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (6, 1, 'Leandro', 'Apeadeiro de Leandro', '41.24375 ', '-8.55671 ', 1, 0, 1  );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (7, 2, 'Porto São Bento', 'Praça de Almeida Garrett', '41.14490 ', '-8.61083 ', 1, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (8, 1, 'Barcelos', 'Largo Marechal Gomes da Costa', '41.545 ', '-8.615 ', 0, 0, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (9, 1, 'Vila Nova da Cerveira','Rua da estação', '41.93611 ', '-8.74833 ', 0, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (10, 1, 'Midões','Travessa da estação Midoes', '41.46477 ', '-8.54605 ', 0, 0, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (11, 2, 'Valença', 'Avenida do Colégio Português', '41.382 ', '-8.726 ', 1, 1, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (12, 1, 'Darque','Rua da Estação', '41.680195 ', '-8.781742 ', 1, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (13, 1, 'Contumil', 'Rua das Linhas de Torres', '41.16583 ', '-8.57861 ', 0, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (14, 3, 'Ermesinde','Rua Rodrigues de Freitas', '41.219 ', '-8.531 ', 0, 0, 1  );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (15, 1, 'São Frutuoso','Avenida Augusto Ferreira Moutinho Ramos', '41.25905 ', '-8.55815 ', 1, 1, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (16, 1, 'São Pedro da Torre','Rua de Tras da Estação', '41.990 ', '-8667 ', 1, 0, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (17, 1, 'Viana do Castelo','Rua Gen. Humberto Delgado', '41.69519 ', '-8.83133 ', 1, 1, 0  );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (18, 1, 'Famalicão','Rua da Estação', '41.416 ', '-8.510 ', 0, 0, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (19, 1, 'Barroselas','Tv. da Esquina', '41.64627 ', '-8.70109 ', 1, 1, 0 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (20, 1, 'Nine','Rua Francisco Lima Novais', '41.45543 ', '-8.54605 ', 1, 1, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (21, 1, 'Caminha', 'Av. Saraiva de Carvalho', '41.87401 ', '-8.83453 ', 1, 0, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (22, 3, 'Carvalha','Rua das Carreiras', '41.97984 ', '-8.70251 ', 0, 0, 1 );

INSERT INTO STATION (ID, station_type_id, name, address, latitude, longitude, allow_loading, allow_sorting, allow_assembling)
VALUES (23, 1, 'Carreço','Rua da Estação', '41.750408 ', '-8.863376 ', 0, 1, 0 );

INSERT INTO LocomotiveModel (ID, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction, locomotive_type_id, company_id, combustion_engine_id, eletric_engine_id,gaugeid)
VALUES (1, 2, 'Bo-Bo', 5600, 19.2, 3, 4.375, 87, 220, 70, 300, 1, 7, 0, 1 ,1 );

INSERT INTO LocomotiveModel (ID, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction, locomotive_type_id, company_id, combustion_engine_id, eletric_engine_id,gaugeid)
VALUES (2, 2, 'Co-Co', 1623, 19.084, 3.062, 4.31, 117, 100, 42.5, 396, 2, 8, 1, 0,1  );


INSERT INTO Route (ID, name, description, operator_id)
VALUES (1, 'Rota do Douro','Inicio na Régua e fim no Porto', 2);

INSERT INTO Route (ID, name, description, operator_id)
VALUES (2, 'Rota do Minho', 'Inicio Viana do Castelo e fim Barcelos', 2  );


INSERT INTO TRAIN (id, operator_id, current_status, created_at,GAUGEID)
VALUES (1, 2, 'ready', TO_DATE('23-10-2025', 'DD-MM-YYYY'),1);

INSERT INTO TRAIN (id, operator_id, current_status, created_at,GAUGEID)
VALUES (2, 2, 'waiting', TO_DATE('27-09-2025', 'DD-MM-YYYY') ,1 );


INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (1, 1, 2, 1104, 3563077, 1987, 'water', 327  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (2, 1, 2, 1104, 3563078, 1987, 'milk', 350  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (3, 1, 2, 1104, 3563079, 1987, 'cookie', 389  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (4, 1, 2, 1104, 3563080, 1987, 'phone', 130  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (5, 1, 2, 1104, 3563081, 1987, 'pen', 89  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (6, 1, 2, 1104, 3563082, 1987, 'book', 101  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (7, 1, 2, 1104, 3563083, 1987,'wallet', 125  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (8, 1, 2,1104, 3563084, 1987, 'perfum', 200  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (9, 1, 2, 1104, 3563085, 1987, 'shoes', 217  );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (10, 1, 2, 1104, 3563086, 1987, 'jeans', 34 );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (11, 1, 2, 1104, 3563087, 1987, 'meat', 600 );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (12, 1, 2, 1104, 3563088, 1987, 'lamps', 430 );

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (13, 1, 2, 1104, 3563089, 1987, 'charger', 276);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (14, 1, 2, 1104, 3563090, 1987, 'rings', 90);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (15, 1, 2, 1104, 3563091, 1987,'fish', 560);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (16, 1, 2, 1104, 3563092, 1987,'potato', 430);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (17, 1, 2, 1245, 0823045, 1990, 'eletronics', 401);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (18, 1, 2, 1245, 0823046, 1990, 'windows', 350);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (19, 1, 2, 1245, 0823047, 1990, 'doors', 270);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (20, 1, 2, 1245, 0823048, 1990, 'oranges', 290);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (21, 1, 2, 1278, 0741001, 1977, 'banana', 305);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (22, 1, 2, 1278, 0741002, 1977, 'vegetables', 318);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (23, 1, 2, 1278, 0741003, 1977, 'fridges', 167);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (24, 1, 2, 1278, 0741004, 1977, 'gold', 50);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (25, 1, 2, 1278, 0741005, 1977, 'medicine', 800);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (26, 1, 2, 1278, 0741006, 1977, 'rockets', 489);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (27, 1, 2, 1325, 1811010, 1977, 'keys', 400);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (28, 1, 2, 1325, 1811011, 1977, 'umbrellas', 256);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (29, 1, 2, 1325, 1811012, 1977, 'towel', 300);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (30, 1, 2, 1325, 1811013, 1977, 'soap', 492);

INSERT INTO WAGON (id, train_id, operator_id, wagon_model_id, wagon_number, service_year, cargo_desc, cargo_weight)
VALUES (31, 1, 2, 1325, 1811014, 1977, 'bags', 367);


INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5621, 'Inês', 1, 1, 1995, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5623, 'Paz', 2, 1, 1995, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (5630, 'Helena', 1, 1, 1996, 2 );

INSERT INTO Locomotive (id, name, train_id, locomotive_model_id, service_year, operator_id)
VALUES (1903, 'Eva', 2, 2, 1981, 2 );


INSERT INTO Freight (id, train_id, route_id, operator_id, departure_time, arrival_time, total_weight, description)
VALUES (1, 1, 1, 2, TO_DATE('23-10-2025 14:30:00', 'DD-MM-YYYY HH24:MI:SS'), TO_DATE('24-10-2025 14:30:00', 'DD-MM-YYYY HH24:MI:SS'), 527, 'arrived at time'  );

INSERT INTO Freight (id, train_id, route_id, operator_id, departure_time, arrival_time, total_weight, description)
VALUES (2, 2, 1, 2, TO_DATE('20-10-2025 17:30:00', 'DD-MM-YYYY HH24:MI:SS'), TO_DATE('21-10-2025 19:30:00', 'DD-MM-YYYY HH24:MI:SS'), 400, 'had a delay'    );

