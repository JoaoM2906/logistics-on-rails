CREATE TABLE Station (
  id               number(10) GENERATED AS IDENTITY, 
  station_type_id  number(10) NOT NULL, 
  name             varchar2(255) NOT NULL, 
  address          varchar2(255) NOT NULL, 
  latitude         double precision NOT NULL, 
  longitude        double precision NOT NULL, 
  allow_loading    number(1) NOT NULL, 
  allow_sorting    number(1) NOT NULL, 
  allow_assembling number(1) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE RailLine (
  id                     number(10) GENERATED AS IDENTITY, 
  origin_station_id      number(10) NOT NULL, 
  destination_station_id number(10) NOT NULL, 
  owner_id               number(10) NOT NULL, 
  gauge_id               number(10) NOT NULL, 
  track_type_id          number(10) NOT NULL, 
  name                   varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route (
  id          number(10) GENERATED AS IDENTITY, 
  operator_id number(10) NOT NULL, 
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Locomotive (
  id                  number(10) GENERATED AS IDENTITY, 
  train_id            number(10) NOT NULL, 
  operator_id         number(10) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  name                varchar2(255) NOT NULL, 
  service_year        number(4) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LineSegment (
  id             number(10) GENERATED AS IDENTITY, 
  rail_line_id   number(10) NOT NULL, 
  owner_id       number(10) NOT NULL, 
  track_type_id  number(10) NOT NULL, 
  num_tracks     number(2) NOT NULL, 
  eletrified     number(1) NOT NULL, 
  max_weight     number(4) NOT NULL, 
  max_speed      number(3) NOT NULL, 
  length         number(3) NOT NULL, 
  sequence_order number(3) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Train (
  id             number(10) GENERATED AS IDENTITY, 
  operator_id    number(10) NOT NULL, 
  current_status varchar2(255) NOT NULL, 
  created_at     timestamp(0) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Wagon (
  id             number(10) GENERATED AS IDENTITY, 
  train_id       number(10) NOT NULL, 
  wagon_model_id number(10) NOT NULL, 
  "operator _id" number(10) NOT NULL, 
  wagon_number   number(10) NOT NULL, 
  service_year   number(4) NOT NULL, 
  cargo_desc     varchar2(255) NOT NULL, 
  cargo_weight   double precision NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Freight (
  id             number(10) GENERATED AS IDENTITY, 
  train_id       number(10) NOT NULL, 
  route_id       number(10) NOT NULL, 
  operator_id    number(10) NOT NULL, 
  departure_time timestamp(0) NOT NULL, 
  arrival_time   timestamp(0) NOT NULL, 
  total_weight   double precision NOT NULL, 
  description    varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route_RailLine (
  route_id           number(10) NOT NULL, 
  rail_line_id       number(10) NOT NULL, 
  sequence_order     number(10) NOT NULL, 
  reversed_rail_line number(10) NOT NULL, 
  PRIMARY KEY (route_id, 
  rail_line_id));
CREATE TABLE TrackType (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE WagonModel (
  id            number(10) GENERATED AS IDENTITY, 
  wagon_type_id number(10) NOT NULL, 
  model_name    varchar2(255) NOT NULL, 
  maker         varchar2(255) NOT NULL, 
  payload       number(10) NOT NULL, 
  volume        double precision NOT NULL, 
  tare          double precision NOT NULL, 
  width         number(10) NOT NULL, 
  length        number(10) NOT NULL, 
  height        number(10) NOT NULL, 
  max_speed     number(5) NOT NULL, 
  num_bogies    number(1) NOT NULL, 
  bogies_layout varchar2(20) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Station_Type (
  id        number(10) GENERATED AS IDENTITY, 
  type_name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE WagonType (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge (
  id             number(10) GENERATED AS IDENTITY, 
  code           number(10) NOT NULL, 
  width          number(10) NOT NULL, 
  gauge_type_id  number(10) NOT NULL, 
  wagon_model_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge_Type (
  id          number(10) GENERATED AS IDENTITY, 
  name        number(10) NOT NULL, 
  description number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Company (
  vat_number          number(10) GENERATED AS IDENTITY, 
  name                varchar2(255) NOT NULL, 
  short_name          varchar2(255) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  PRIMARY KEY (vat_number));
CREATE TABLE Wagon_Gauge (
  wagon_id number(10) NOT NULL, 
  gauge_id number(10) NOT NULL, 
  PRIMARY KEY (wagon_id, 
  gauge_id));
CREATE TABLE Locomotive_Gauge (
  locomotive_id number(10) NOT NULL, 
  gauge_id      number(10) NOT NULL, 
  PRIMARY KEY (locomotive_id, 
  gauge_id));
CREATE TABLE LocomotiveModel (
  id                 number(10) GENERATED AS IDENTITY, 
  num_bogies         number(2) NOT NULL, 
  bogie_config       varchar2(255) NOT NULL, 
  power              number(5) NOT NULL, 
  length             double precision NOT NULL, 
  width              double precision NOT NULL, 
  height             double precision NOT NULL, 
  weight             number(5) NOT NULL, 
  max_speed          number(3) NOT NULL, 
  operational_speed  number(3) NOT NULL, 
  traction           number(3) NOT NULL, 
  locomotive_type_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LocomotiveType (
  id   number(10) GENERATED AS IDENTITY, 
  name number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE EletricEngine (
  id                  number(10) GENERATED AS IDENTITY, 
  voltage             number(10) NOT NULL, 
  frequency           number(10) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE CombustionEngine (
  id                  number(10) GENERATED AS IDENTITY, 
  fuel_quantity       number(10) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Train_Gauge (
  train_id number(10) NOT NULL, 
  gauge_id number(10) NOT NULL, 
  PRIMARY KEY (train_id, 
  gauge_id));
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen340066 FOREIGN KEY (rail_line_id) REFERENCES RailLine (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive52143 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight552305 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight810364 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon521393 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine327891 FOREIGN KEY (origin_station_id) REFERENCES Station (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine466890 FOREIGN KEY (destination_station_id) REFERENCES Station (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail56950 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail156538 FOREIGN KEY (rail_line_id) REFERENCES RailLine (id);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen465650 FOREIGN KEY (track_type_id) REFERENCES TrackType (id);
ALTER TABLE Station ADD CONSTRAINT FKStation931812 FOREIGN KEY (station_type_id) REFERENCES Station_Type (id);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel786112 FOREIGN KEY (wagon_type_id) REFERENCES WagonType (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon545360 FOREIGN KEY (wagon_model_id) REFERENCES WagonModel (id);
ALTER TABLE Route ADD CONSTRAINT FKRoute895412 FOREIGN KEY (operator_id) REFERENCES Company (vat_number);
ALTER TABLE Freight ADD CONSTRAINT FKFreight931354 FOREIGN KEY (operator_id) REFERENCES Company (vat_number);
ALTER TABLE Train ADD CONSTRAINT FKTrain978547 FOREIGN KEY (operator_id) REFERENCES Company (vat_number);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive282014 FOREIGN KEY (operator_id) REFERENCES Company (vat_number);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon925058 FOREIGN KEY ("operator _id") REFERENCES Company (vat_number);
ALTER TABLE Gauge ADD CONSTRAINT FKGauge723185 FOREIGN KEY (gauge_type_id) REFERENCES Gauge_Type (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine21076 FOREIGN KEY (owner_id) REFERENCES Company (vat_number);
ALTER TABLE Wagon_Gauge ADD CONSTRAINT FKWagon_Gaug357491 FOREIGN KEY (wagon_id) REFERENCES Wagon (id);
ALTER TABLE Wagon_Gauge ADD CONSTRAINT FKWagon_Gaug417141 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Locomotive_Gauge ADD CONSTRAINT FKLocomotive496765 FOREIGN KEY (locomotive_id) REFERENCES Locomotive (id);
ALTER TABLE Locomotive_Gauge ADD CONSTRAINT FKLocomotive954956 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine963503 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen447376 FOREIGN KEY (owner_id) REFERENCES Company (vat_number);
ALTER TABLE Gauge ADD CONSTRAINT FKGauge308514 FOREIGN KEY (wagon_model_id) REFERENCES WagonModel (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive176771 FOREIGN KEY (locomotive_model_id) REFERENCES LocomotiveModel (id);
ALTER TABLE Company ADD CONSTRAINT FKCompany580033 FOREIGN KEY (locomotive_model_id) REFERENCES LocomotiveModel (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine39350 FOREIGN KEY (track_type_id) REFERENCES TrackType (id);
ALTER TABLE CombustionEngine ADD CONSTRAINT FKCombustion538700 FOREIGN KEY (locomotive_model_id) REFERENCES LocomotiveModel (id);
ALTER TABLE EletricEngine ADD CONSTRAINT FKEletricEng115195 FOREIGN KEY (locomotive_model_id) REFERENCES LocomotiveModel (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive378563 FOREIGN KEY (locomotive_type_id) REFERENCES LocomotiveType (id);
ALTER TABLE Train_Gauge ADD CONSTRAINT FKTrain_Gaug989567 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Train_Gauge ADD CONSTRAINT FKTrain_Gaug574556 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
