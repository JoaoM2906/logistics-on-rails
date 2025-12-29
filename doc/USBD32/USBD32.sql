
INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (1, 'PT503933813', 'Infraestruturas de Portugal, SA', 'IP');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (2, 'PT509017800', 'Medway - Operador Ferroviário de Mercadorias, S.A', 'Medway');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (9, 'PT507832388', 'Captrain Portugal S.A.', 'Captrain');



INSERT INTO Owner (company_id)
VALUES (1);



INSERT INTO Operator (company_id)
VALUES (2);

INSERT INTO Operator (company_id)
VALUES (9);



INSERT INTO Maker (id, name, short_name)
VALUES (1, 'Siemens', 'SS');

INSERT INTO Maker (id, name, short_name)
VALUES (2, 'Sorefame - Alsthom', 'SO');

INSERT INTO Maker (id, name, short_name)
VALUES (3, 'Stadler', 'ST');

INSERT INTO Maker (id, name, short_name)
VALUES (4, 'MetalSines', 'MS');

INSERT INTO Maker (id, name, short_name)
VALUES (5, 'EquiMetal', 'EM');

INSERT INTO Maker (id, name, short_name)
VALUES (6, 'Sepsa Cometna', 'SC');

INSERT INTO Maker (id, name, short_name)
VALUES (7,  'Emef', 'EF');

INSERT INTO Maker (id, name, short_name)
VALUES (8,  'Simmering', 'SM');



INSERT INTO Wagon_Type (ID, name)
VALUES ('1', 'Cereal wagon');

INSERT INTO Wagon_Type (ID, name)
VALUES('2', 'Covered wagon with sliding door');

INSERT INTO Wagon_Type (ID, name)
VALUES('3', 'Container wagon (max 40'' HC)');

INSERT INTO Wagon_Type (ID, name)
VALUES('4', 'Biodiesel wagon');

INSERT INTO Wagon_Type (ID, name)
VALUES('5', 'Wood wagon');



INSERT INTO Gauge_Type (id, name, description)
VALUES (1, 'standard', 'worldwide common');

INSERT INTO Gauge_Type (id, name, description)
VALUES (2, 'broad', 'narrower gauge' );



INSERT INTO Gauge (id, gauge_type_id, code, width)
VALUES (1, 1, 10, 1668);

INSERT INTO Gauge (id, gauge_type_id, code, width)
VALUES (2, 2, 10, 1435);



INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1245, 1, 4, 'Tadgs 32 94 082 3', 56, 75, 24 , 3072, 17240, 4270, 120, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1278, 1, 5, 'Tdgs 41 94 074 1', 26.2, 38, 13.8 , 3120, 9640, 4165.5, 100, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1325, 2, 6, 'Gabs 81 94 181 1', 50.2, 110, 29.8 , 3180, 21700, 4170, 100, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1104, 3, 4, 'Regmms 32 94 356 3', 60.6, 76.3, 21.2 , 3104, 14040, 2535, 120, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (985, 3, 4, 'Lgs 22 94 441 6', 28.1, 76.3, 11.9 , 2850, 13860, 1060, 120, 1, 'Simples');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (987, 3, 7, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1523, 3, 5, 'Zaes 81 94 788', 57.1, 64.6, 22.9 , 2950, 13800, 1030, 120, 2, 'Duplo');

INSERT INTO Wagon_Model (ID, wagon_type_id, maker_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1212, 3, 8, 'Kbs 41 94 333', 25.8, 62.7, 14.2 , 2842, 14020, 1030, 120, 2, 'Simples');



INSERT INTO Facility_Type (ID, type_name)
VALUES (1, 'Station');

INSERT INTO Facility_Type (ID, type_name)
VALUES (2, 'Terminal');

INSERT INTO Facility_Type (ID, type_name)
VALUES (3, 'Freight Yard');



INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (1, 1, 'São Romão', 'Rua D. Afonso Henriques', '41.27896 ', '-8.55266 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (2, 1, 'Tamel', 'Rua de São Martinho', '41.60895 ', '-8.63475 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (3, 1, 'Senhora das Dores', 'Mosteirô', '41.33599 ', '-8.55771 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (4, 1, 'Lousado', 'Largo da Estação', '41.35095 ', '-8.52649 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (5, 2, 'Porto Campanhã','Rua da Estação', '41.15083 ', '-8.58556 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (6, 1, 'Leandro', 'Apeadeiro de Leandro', '41.24375 ', '-8.55671 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (7, 2, 'Porto São Bento', 'Praça de Almeida Garrett', '41.14490 ', '-8.61083 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (8, 1, 'Barcelos', 'Largo Marechal Gomes da Costa', '41.545 ', '-8.615 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (9, 1, 'Vila Nova da Cerveira','Rua da estação', '41.93611 ', '-8.74833 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (10, 1, 'Midões','Travessa da estação Midoes', '41.46477 ', '-8.54605 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (11, 2, 'Valença', 'Avenida do Colégio Português', '41.382 ', '-8.726 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (12, 1, 'Darque','Rua da Estação', '41.680195 ', '-8.781742 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (13, 1, 'Contumil', 'Rua das Linhas de Torres', '41.16583 ', '-8.57861 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (14, 3, 'Ermesinde','Rua Rodrigues de Freitas', '41.219 ', '-8.531 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (15, 1, 'São Frutuoso','Avenida Augusto Ferreira Moutinho Ramos', '41.25905 ', '-8.55815 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (16, 1, 'São Pedro da Torre','Rua de Tras da Estação', '41.990 ', '-8667 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (17, 1, 'Viana do Castelo','Rua Gen. Humberto Delgado', '41.69519 ', '-8.83133 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (18, 1, 'Famalicão','Rua da Estação', '41.416 ', '-8.510 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (19, 1, 'Barroselas','Tv. da Esquina', '41.64627 ', '-8.70109 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (20, 1, 'Nine','Rua Francisco Lima Novais', '41.45543 ', '-8.54605 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (21, 1, 'Caminha', 'Av. Saraiva de Carvalho', '41.87401 ', '-8.83453 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (22, 3, 'Carvalha','Rua das Carreiras', '41.97984 ', '-8.70251 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (23, 1, 'Carreço','Rua da Estação', '41.750408 ', '-8.863376 ');

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (30, 1, 'Braga','Rua da Caires', 41.5480, -8.4345);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (31, 1, 'Manzagão','Rua da Mangazão', 40.6039, -7.757);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (32, 1, 'Cerqueiral','Rua do Cerqueiral', 41.5956, -8.7382);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (33, 1, 'Gemieira','Rua de Santiago de Gemieira', 41.776, -8.520);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (35, 1, 'Paredes de Coura','Largo da Estação', 41.911, -8.560);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (43, 1, 'São Gemil','Rua Dr. António dos Santos', 41.19723, -8.57907);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (45, 1, 'São Mamede de Infesta','Rua da Estação', 41.19031, -8.61331);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (48, 1, 'Leça do Balio','Rua da Estação', 41.21224, -8.63390);

INSERT INTO Facility (ID, facility_type_id, name, address, latitude, longitude)
VALUES (50, 1, 'Leixões','Avenida Dr. Antunes Guimarães', 41.19205, -8.68494);



INSERT INTO Locomotive_Type (id, name)
VALUES (1, 'electric');

INSERT INTO Locomotive_Type (id, name)
VALUES (2, 'diesel');



INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction)
VALUES (1, 1, 1 ,2, 'Bo-Bo', 5600, 19.2, 3, 4.375, 87, 220, 70, 300);

INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction)
VALUES (2, 2, 2,  2, 'Co-Co', 1623, 19.084, 3.062, 4.31, 117, 100, 42.5, 396);

INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction)
VALUES (3, 3, 2,  3, 'Co-Co', 3178, 23.02, 3000, 4.264, 124, 120, 100, 400);



INSERT INTO Diesel_Locomotive_Model ( locomotive_model_id, fuel_quantity)
VALUES ( 3, 6700);

INSERT INTO Diesel_Locomotive_Model ( locomotive_model_id, fuel_quantity)
VALUES (2, 4882);



INSERT INTO Electric_Locomotive_Model ( locomotive_model_id, voltage, frequency)
VALUES ( 1, 25, 50);



INSERT INTO Route (ID, operator_company_id, name)
VALUES (1, 2,'Rota do Douro');

INSERT INTO Route (ID, operator_company_id, name)
VALUES (2, 2, 'Rota do Minho');



INSERT INTO Train (id, operator_company_id, route_id, current_status, created_at, maximum_lenght)
VALUES (5421, 2, 1, 'ready',TO_DATE('03-10-2025 09:45:00', 'DD-MM-YYYY HH24:MI:SS'), );

INSERT INTO Train (id, operator_company_id, route_id, current_status , created_at, maximum_lenght)
VALUES (5435, 2, 2, 'waiting' ,TO_DATE('03-10-2025 18:00:00', 'DD-MM-YYYY HH24:MI:SS'),  );

INSERT INTO Train (id, operator_company_id, route_id, current_status , created_at, maximum_lenght)
VALUES (5437, 2, 2, 'waiting' ,TO_DATE('06-10-2025 10:00:00', 'DD-MM-YYYY HH24:MI:SS'),  );



INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563077, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563078, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563079, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563080, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563081, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563082, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563083, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563084, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563085, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563086, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563087, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563088, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563089, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563090, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563091, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3563092, 1987, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0823045, 1990, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0823046, 1990, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0823047, 1990, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0823048, 1990, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741001, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741002, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741003, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741004, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741005, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741006, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741007, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741008, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741009, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741010, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741011, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741012, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741013, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (0741014, 1977, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330001, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330002, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330003, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330004, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330005, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330006, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330007, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330008, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330009, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (3330010, 2005, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (5621, 1995, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (5623, 1995, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (5630, 1996, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (1903, 1981, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (5034, 2017, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (5036, 2017, 2);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (335.001, 2019, 9);

INSERT INTO Rolling_Stock (id, service_year, operator_company_id)
VALUES (335.003, 2019, 9);



INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563077,  1104, 3563077,  'water', 327  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563078,  1104, 3563078,  'milk', 350  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3563079,   1104, 3563079,  'cookie', 389  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563080,   1104, 3563080,  'phone', 130  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563081,   1104, 3563081,  'pen', 89  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563082,   1104, 3563082,  'book', 101  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3563083,   1104, 3563083, 'wallet', 125  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563084,  1104, 3563084,  'perfum', 200  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563085,   1104, 3563085,  'shoes', 217  );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563086,   1104, 3563086,  'jeans', 34 );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563087,   1104, 3563087,  'meat', 600 );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563088,   1104, 3563088,  'lamps', 430 );

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563089,  1104, 3563089, 'charger', 276);

INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563090,   1104, 3563090,  'rings', 90);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3563091,   1104, 3563091, 'fish', 560);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3563092,   1104, 3563092, 'potato', 430);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0823045,   1245, 0823045,  'eletronics', 401);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0823046,   1245, 0823046,  'windows', 350);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0823047,   1245, 0823047,  'doors', 270);

INSERT INTO Wagon (rolling_stock_id,   wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0823048,   1245, 0823048,  'oranges', 290);

INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0741001,   1278, 0741001,  'banana', 305);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (0741002,   1278, 0741002,  'vegetables', 318);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (0741003,  1278, 0741003,  'fridges', 167);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (0741004,   1278, 0741004,  'gold', 50);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0741005,  1278, 0741005,  'medicine', 800);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (0741006,   1278, 0741006,  'rockets', 489);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (1811010,   1325, 1811010,  'keys', 400);

INSERT INTO Wagon (rolling_stock_id,   wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (1811011,   1325, 1811011,  'umbrellas', 256);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (1811012,  1325, 1811012,  'towel', 300);

INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (1811013,   1325, 1811013,  'soap', 492);

INSERT INTO Wagon (rolling_stock_id,   wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (1811014,   1325, 1811014,  'bags', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330001,   1325, 3330001,  'toys', 367);

INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330002,   1325, 3330002,  'silver', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330003,   1325, 3330003,  'work gloves', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330004,  1325, 3330004,  'tarps', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3330005,   1325, 3330005,  'wooden pallets', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330006,   1325, 3330006,  'wooden pallets', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3330007,   1325, 3330007,  'metal hooks', 367);

INSERT INTO Wagon (rolling_stock_id,  wagon_model_id, wagon_number, cargo_desc, cargo_weight)
VALUES (3330008,  1325, 3330008,  'flashlight', 367);

INSERT INTO Wagon (rolling_stock_id,   wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330009,  1325, 3330009,  'tool box', 367);

INSERT INTO Wagon (rolling_stock_id, wagon_model_id, wagon_number,  cargo_desc, cargo_weight)
VALUES (3330010,   1325, 3330010,  'tool box', 367);



INSERT INTO Locomotive (rolling_stock_id,  locomotive_model_id, name)
VALUES (5621,  1,  'Inês');

INSERT INTO Locomotive (rolling_stock_id,  locomotive_model_id, name)
VALUES (5623,  1,  'Paz');

INSERT INTO Locomotive (rolling_stock_id,  locomotive_model_id, name)
VALUES (5630,  1,  'Helena');

INSERT INTO Locomotive (rolling_stock_id, locomotive_model_id, name)
VALUES (1903,  2,  'Eva');

INSERT INTO Locomotive (rolling_stock_id,  locomotive_model_id, name)
VALUES (5034,  3,  'Adriana');

INSERT INTO Locomotive (rolling_stock_id,locomotive_model_id, name)
VALUES (5036, 3, 'Marina');

INSERT INTO Locomotive (rolling_stock_id, locomotive_model_id, name)
VALUES (335.001, 3, NULL);

INSERT INTO Locomotive (rolling_stock_id, locomotive_model_id, name)
VALUES (335.003, 3, NULL);



INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id,  total_weight, description, starting_date)
VALUES (2001, 5421,  2, 50, 12,  527, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY '));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
VALUES (2002, 5421,  2, 13, 11, 400, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
VALUES (2003, 5435,  2, 50, 11, 450, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id,  total_weight, description, starting_date)
VALUES (2004, 5435,  2, 50, 21, 470, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date )
VALUES (2005, 5435,  2, 20, 11, 200, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id,  end_facility_id, total_weight, description, starting_date)
VALUES (2006, 5435,  2,  12, 50,300, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
VALUES (2007, 5435,  2, 50,5, 390, 'simple', TO_DATE('03-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
VALUES (2050, 5435,  2, 12, 50,420, 'simple', TO_DATE('06-10-2025', 'DD-MM-YYYY' ));

INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id,  total_weight, description, starting_date)
VALUES (2051, 5435,  2,11, 50, 500, 'simple', TO_DATE('06-10-2025', 'DD-MM-YYYY' ));



INSERT INTO Track_Type (id, name, num_tracks)
VALUES (1, 'single', 1);

INSERT INTO Track_Type (id, name, num_tracks)
VALUES (2, 'double', 2);

INSERT INTO Track_Type (id, name, num_tracks)
VALUES (3, 'quadruple', 4);



INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (1, 7, 5, 1, 1, 'Ramal São Bento - Campanhã');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (2, 5, 13, 1, 1, 'Ramal Campanhã - Contumil');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (3, 13, 20, 1, 1, 'Ramal Contumil - Nine');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (4, 20, 8, 1, 1, 'Ramal Nine - Barcelos');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (5, 8, 12, 1, 1, 'Ramal Barcelos - Darque');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (6, 12, 17, 1, 1, 'Ramal Darque - Viana');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (7, 17, 21, 1, 1, 'Ramal Viana - Caminha');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (8, 21, 16, 1, 1, 'Ramal Caminha - Torre');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (9, 16, 11, 1, 1, 'Ramal Torre - Valença');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (21, 13, 43, 1, 1, 'Ramal Contumil - São Gemil');

INSERT INTO RailLine (id, origin_facility_id, destination_sfacility_id, owner_company_id, gauge_id, name)
VALUES (22, 43, 45, 1, 1, 'Ramal São Gemil - São Mamede de Infesta');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (23, 45, 48, 1, 1, 'Ramal São Mamede de Infesta - Leça do Balio');

INSERT INTO RailLine (id, origin_facility_id, destination_facility_id, owner_company_id, gauge_id, name)
VALUES (24, 48, 50, 1, 1, 'Ramal Leça do Balio - Leixões');



INSERT INTO Line_Segment (id,  track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (1,  3,1, 1, 8000, 100, 2618, 1);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id,  eletrified, max_weight, max_speed, length, sequence_order)
VALUES (3,  3, 2, 1, 8000, 100, 2443, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (10,  2, 3, 1, 8000, 100, 29003, 1);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (11,  2,3, 1, 8000, 100, 10000, 2);

INSERT INTO Line_Segment (id,  track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (15,  2,4, 1, 8000, 100, 5286, 1);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (16,  2,4, 1, 8000, 100, 0, 2);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id,eletrified, max_weight, max_speed, length, sequence_order)
VALUES (14,  2,5, 1, 8000, 100, 10387, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (12,  2,5, 1, 8000, 100, 12000, 2);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (13,  2, 5,1, 6400, 100, 8000, 3);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (20,  2, 6,1, 8000, 100, 6000, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id,eletrified, max_weight, max_speed, length, sequence_order)
VALUES (18,  1,7, 1, 8000, 100, 6000, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (21,  1, 7,1, 8000, 100, 3000, 2);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (22,  1, 7,1, 8000, 100, 15000, 3);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (25,  1,8, 1, 8000, 100, 20829, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (26,  1, 9,1, 8000, 100, 4264, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id,eletrified, max_weight, max_speed, length, sequence_order)
VALUES (30,  2,21, 1, 8000, 100, 3883, 1);

INSERT INTO Line_Segment (id,track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (31,  2,22, 1, 8000, 100, 1174, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id,eletrified, max_weight, max_speed, length, sequence_order)
VALUES (32,  2,22, 1, 8000, 100, 2534, 2);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (33,  2, 23,1, 8000, 100, 1566, 1);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (34,  2,23, 1, 8000, 100, 1453, 2);

INSERT INTO Line_Segment (id, track_type_id,  rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (35,  2,24,  1, 8100, 100, 3597, 1);

INSERT INTO Line_Segment (id, track_type_id, rail_line_id, eletrified, max_weight, max_speed, length, sequence_order)
VALUES (36,  2,24, 1, 8000, 100, 4334, 2);



INSERT INTO Siding (line_segment_id, siding_position, siding_lenght)
VALUES (21, 2000, 864);

INSERT INTO Siding (line_segment_id, siding_position, siding_lenght)
VALUES (25, 11000, 266);



INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 1);

INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 2);

INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 3);



INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1245);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1278);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1325);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1104);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 985);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 987);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (2, 987);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1523);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (2, 1523);

INSERT INTO Gauge_Wagon_Model (gauge_id, wagon_model_id)
VALUES (1, 1212);



INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2001);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2001);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2001);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2001);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2001);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2002);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (3, 2003);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (3, 2003);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (3, 2004);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2005);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2005);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2005);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2005);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2006);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2006);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2007);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2007);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2007);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2050);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2050);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2050);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2050);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (4, 2050);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (3, 2051);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (3, 2051);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2051);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2051);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2051);

INSERT INTO Wagon_Freight (wagon_rolling_stock_id, freight_id)
VALUES (1, 2051);



INSERT INTO Executed_route (route_id, duration_in_hours)
VALUES (1, 2);

INSERT INTO Executed_route (route_id, duration_in_hours)
VALUES (2, 4);



INSERT INTO Scheduled_route (route_id, duration_in_hours)
VALUES (1, 3);

INSERT INTO Scheduled_route (route_id, duration_in_hours)
VALUES (2, 3);



INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (1, 1, 50, TO_DATE('2025-11-21 08:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:02:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (2, 1, 48, TO_DATE('2025-11-21 08:17:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:19:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (3, 1, 45, TO_DATE('2025-11-21 08:34:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:36:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (4, 1, 43, TO_DATE('2025-11-21 08:51:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:53:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (5, 1, 13, TO_DATE('2025-11-21 09:08:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:10:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (6, 1, 20, TO_DATE('2025-11-21 09:25:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:27:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (7, 1, 8, TO_DATE('2025-11-21 09:42:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:44:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (8, 1, 12, TO_DATE('2025-11-21 09:59:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:01:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (9, 1, 17, TO_DATE('2025-11-21 10:16:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:18:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (10, 1, 21, TO_DATE('2025-11-21 10:33:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:35:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (11, 1, 16, TO_DATE('2025-11-21 10:50:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:52:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES  (12, 1, 11, TO_DATE('2025-11-21 11:07:00','YYYY-MM-DD HH24:MI:SS'), NULL);

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (1, 2, 11, TO_DATE('2025-11-21 08:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:02:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (2, 2, 16, TO_DATE('2025-11-21 08:17:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:19:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (3, 2, 21, TO_DATE('2025-11-21 08:34:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:36:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (4, 2, 17, TO_DATE('2025-11-21 08:51:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:53:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (5, 2, 12, TO_DATE('2025-11-21 09:08:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:10:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (6, 2, 8, TO_DATE('2025-11-21 09:25:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:27:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (7, 2, 20, TO_DATE('2025-11-21 09:42:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:44:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (8, 2, 13, TO_DATE('2025-11-21 09:59:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:01:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (9, 2, 43, TO_DATE('2025-11-21 10:16:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:18:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (10, 2, 45, TO_DATE('2025-11-21 10:33:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:35:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (11, 2, 48, TO_DATE('2025-11-21 10:50:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:52:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Executed_Route_Stop (sequence_number, executed_route_id, facility_id, executed_arrival, executed_departure)
VALUES (12, 2, 50, TO_DATE('2025-11-21 11:07:00','YYYY-MM-DD HH24:MI:SS'), NULL);



INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (1, 1, 50, TO_DATE('2025-11-21 08:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:02:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (2, 1, 48, TO_DATE('2025-11-21 08:17:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:19:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (3, 1, 45, TO_DATE('2025-11-21 08:34:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:36:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (4, 1, 43, TO_DATE('2025-11-21 08:51:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:53:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (5, 1, 13, TO_DATE('2025-11-21 09:08:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:10:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (6, 1, 20, TO_DATE('2025-11-21 09:25:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:27:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (7, 1, 8, TO_DATE('2025-11-21 09:42:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:44:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (8, 1, 12, TO_DATE('2025-11-21 09:59:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:01:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (9, 1, 17, TO_DATE('2025-11-21 10:16:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:18:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (10, 1, 21, TO_DATE('2025-11-21 10:33:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:35:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (11, 1, 16, TO_DATE('2025-11-21 10:50:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:52:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (12, 1, 11, TO_DATE('2025-11-21 11:07:00','YYYY-MM-DD HH24:MI:SS'), NULL);

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (1, 2, 11, TO_DATE('2025-11-21 08:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:02:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (2, 2, 16, TO_DATE('2025-11-21 08:17:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:19:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (3, 2, 21, TO_DATE('2025-11-21 08:34:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:36:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (4, 2, 17, TO_DATE('2025-11-21 08:51:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 08:53:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (5, 2, 12, TO_DATE('2025-11-21 09:08:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:10:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (6, 2, 8, TO_DATE('2025-11-21 09:25:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:27:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (7, 2, 20, TO_DATE('2025-11-21 09:42:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 09:44:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (8, 2, 13, TO_DATE('2025-11-21 09:59:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:01:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (9, 2, 43, TO_DATE('2025-11-21 10:16:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:18:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (10, 2, 45, TO_DATE('2025-11-21 10:33:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:35:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (11, 2, 48, TO_DATE('2025-11-21 10:50:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2025-11-21 10:52:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO Scheduled_Route_Stop (sequence_number, scheduled_route_id, facility_id, planned_arrival, planned_departure)
VALUES (12, 2, 50, TO_DATE('2025-11-21 11:07:00','YYYY-MM-DD HH24:MI:SS'), NULL);



INSERT INTO Train_Composition (id, train_id, valid_from, valid_to)
VALUES (1,5421, TO_TIMESTAMP('2025-10-03 09:45:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);

INSERT INTO Train_Composition (id, train_id, valid_from, valid_to)
VALUES (2,5435, TO_TIMESTAMP('2025-10-03 18:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);

INSERT INTO Train_Composition (id, train_id, valid_from, valid_to)
VALUES (3,5437, TO_TIMESTAMP('2025-10-06 10:00:00', 'YYYY-MM-DD HH24:MI:SS'), NULL);



INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 1, 5621);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 2, 5623);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 3, 3330001);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 4, 3330002);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 5, 3330004);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 6, 3330005);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 7, 3330006);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 8, 3563089);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 9, 1811011);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 10, 1811012);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 11, 1811013);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 12, 3563077);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 13,  3563078);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 14,  3563079);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (1, 15,  3563080);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (2, 1,  5623);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (2, 2,  3330003);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (2, 3,   3330007);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 1,   5621);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 2,   3330001);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 3,   3330002);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 4,   3330004);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 5,   3330005);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 6,   3330006);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 7,   1811011);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 8,   1811012);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 9,   3563077);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 10,   3563078);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 11,   3563079);

INSERT INTO Train_Composition_Item (train_composition_id, position_index, roling_stock_id)
VALUES (3, 12,   3563080);


INSERT INTO Building_Type (id, type_name)
VALUES (1, 'warehouse');

INSERT INTO Building_Type (id, type_name)
VALUES (2, 'refrigerated area');

INSERT INTO Building (id, type_name)
VALUES (3,  'grain silo');



INSERT INTO Building (id, facility_id, building_type_id)
VALUES (1, 4, 3);

INSERT INTO Building (id, facility_id, building_type_id)
VALUES (2, 22, 2);

INSERT INTO Building (id, facility_id, building_type_id)
VALUES (3, 45, 1);



