INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME) 
VALUES (‘1’, ‘PT503933813', 'Infraestruturas de Portugal, SA', 'IP');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (‘2’, ‘PT509017800', 'Medway - Operador Ferroviário de Mercadorias, S.A', 'Medway');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (3, 'PT503933980', 'MetalSines', 'MS');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (4, 'PT503343980', 'EquiMetal', 'EM');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (5, 'PT503932223', 'Sepsa Cometna', 'SC');

INSERT INTO Company (ID, VAT_NUMBER, NAME, SHORT_NAME)
VALUES (6, 'PT506666223', 'Emef', 'EF');


INSERT INTO LOCOMOTIVETYPE (ID, name)
VALUES ('1', 'eletric');

INSERT INTO LOCOMOTIVETYPE (ID, name)
VALUES('2', 'diesel');


INSERT INTO COMBUSTIONENGINE (ID, fuel_quantity)
VALUES ('1', '4882');


INSERT INTO ELETRICENGINE (ID, voltage, frequency)
VALUES ('1', '25','50');


INSERT INTO WAGONTYPE (ID, name)
VALUES ('1', 'Cereal wagon');

INSERT INTO WAGONTYPE (ID, name)
VALUES('2', 'Covered wagon with sliding door');

INSERT INTO WAGONTYPE (ID, name)
VALUES('3', 'Container wagon (max 40'' HC)');


INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1245, 1, 3, 'Tadgs 32 94 082 3', 56, 75, 24 , 3072, 17240, 4270, 120, 2, 'Duplo' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1278, 1, 4, 'Tdgs 41 94 074 1', 26.2, 38, 13.8 , 3120, 9640, 4165.5, 100, 2, 'Duplo' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1325, 2, 5, 'Gabs 81 94 181 1', 50.2, 110, 29.8 , 3180, 21700, 4170, 100, 2, 'Duplo' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (1104, 3, 3, 'Regmms 32 94 356 3', 60.6, 76.3, 21.2 , 3104, 14040, 2535, 120, 2, 'Duplo' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (985, 3, 3, 'Lgs 22 94 441 6', 28.1, 76.3, 11.9 , 2850, 13860, 1060, 120, 1, 'Simples' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (987, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo' );

INSERT INTO WagonModel (ID, wagon_type_id, company_id, model_name, payload, volume, tare, width, length, height, max_speed, num_bogies, bogies_layout)
VALUES (988, 3, 6, 'Sgnss 12 94 455 2', 68.4, 76.3, 21.6 , 2950, 18116, 1030, 120, 2, 'Duplo' );


INSERT INTO Station_Type (ID, type_name)
VALUES ('1', 'Station');

INSERT INTO Station_Type (ID, type_name)
VALUES ('2', 'Station');

INSERT INTO Station_Type (ID, type_name)
VALUES ('3', 'Freight yard');


