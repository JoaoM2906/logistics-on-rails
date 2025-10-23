CREATE TABLE Station (
  id               number(10) NOT NULL,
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
  id                     number(10) NOT NULL,
  origin_station_id      number(10) NOT NULL, 
  destination_station_id number(10) NOT NULL, 
  gauge_id               number(10) NOT NULL, 
  track_type_id          number(10) NOT NULL, 
  owner_id               number(10) NOT NULL, 
  name                   varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route (
  id          number(10) NOT NULL,
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  operator_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Locomotive (
  id                  number(10) NOT NULL,
  train_id            number(10) NOT NULL, 
  operator_id         number(10) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  name                varchar2(255) NOT NULL, 
  service_year        number(4) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LineSegment (
  id             number(10) NOT NULL,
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
  id             number(10) NOT NULL,
  operator_id    number(10) NOT NULL, 
  current_status varchar2(255) NOT NULL, 
  created_at     timestamp(0) NOT NULL, 
  Gaugeid        number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Wagon (
  id             number(10) NOT NULL,
  train_id       number(10) NOT NULL, 
  operator_id    number(10) NOT NULL, 
  wagon_model_id number(10) NOT NULL, 
  wagon_number   number(10) NOT NULL, 
  service_year   number(4) NOT NULL, 
  cargo_desc     varchar2(255) NOT NULL, 
  cargo_weight   double precision NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Freight (
  id             number(10)NOT NULL,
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
  sequence_order     varchar2(255) NOT NULL, 
  reversed_rail_line number(3) NOT NULL, 
  PRIMARY KEY (route_id, 
  rail_line_id));
CREATE TABLE TrackType (
  id   number(10) NOT NULL,
  name varchar2(255) NOT NULL,
  PRIMARY KEY (id));
CREATE TABLE WagonModel (
  id            number(10) NOT NULL,
  wagon_type_id number(10) NOT NULL, 
  company_id    number(10) NOT NULL, 
  model_name    varchar2(255) NOT NULL, 
  payload       double precision NOT NULL, 
  volume        double precision NOT NULL, 
  tare          double precision NOT NULL, 
  width         number(5) NOT NULL, 
  length        number(6) NOT NULL, 
  height        double precision NOT NULL, 
  max_speed     number(3) NOT NULL, 
  num_bogies    number(2) NOT NULL, 
  bogies_layout varchar2(20) NOT NULL, 
  Gaugeid       number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Station_Type (
  id        number(10) NOT NULL,
  type_name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE WagonType (
  id   number(10) NOT NULL,
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge (
  id            number(10) NOT NULL,
  code          number(10) NOT NULL, 
  width         number(6) NOT NULL, 
  gauge_type_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge_Type (
  id          number(10) NOT NULL,
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Company (
  id         number(10) NOT NULL,
  vat_number varchar2(255) NOT NULL UNIQUE, 
  name       varchar2(255) NOT NULL, 
  short_name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LocomotiveModel (
  id                   number(10) NOT NULL,
  num_bogies           number(2) NOT NULL, 
  bogie_config         varchar2(255) NOT NULL, 
  power                number(5) NOT NULL, 
  length               double precision NOT NULL, 
  width                double precision NOT NULL, 
  height               double precision NOT NULL, 
  weight               number(5) NOT NULL, 
  max_speed            number(3) NOT NULL, 
  operational_speed    number(3) NOT NULL, 
  traction             number(3) NOT NULL, 
  locomotive_type_id   number(10) NOT NULL, 
  company_id           number(10) NOT NULL, 
  combustion_engine_id number(10), 
  eletric_engine_id    number(10), 
  Gaugeid              number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LocomotiveType (
  id   number(10) NOT NULL,
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE EletricEngine (
  id        number(10)NOT NULL,
  voltage   number(4) NOT NULL, 
  frequency number(4) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE CombustionEngine (
  id            number(10)NOT NULL,
  fuel_quantity number(6) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE RailLine_LineSegment (
  RailLineid    number(10) NOT NULL, 
  LineSegmentid number(10) NOT NULL, 
  PRIMARY KEY (RailLineid, 
  LineSegmentid));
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
ALTER TABLE Route ADD CONSTRAINT FKRoute355138 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight528370 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Train ADD CONSTRAINT FKTrain438273 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive229851 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon168203 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Gauge ADD CONSTRAINT FKGauge723185 FOREIGN KEY (gauge_type_id) REFERENCES Gauge_Type (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine561350 FOREIGN KEY (owner_id) REFERENCES Company (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine963503 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE LineSegment ADD CONSTRAINT FKLineSegmen12349 FOREIGN KEY (owner_id) REFERENCES Company (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive176771 FOREIGN KEY (locomotive_model_id) REFERENCES LocomotiveModel (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine39350 FOREIGN KEY (track_type_id) REFERENCES TrackType (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive378563 FOREIGN KEY (locomotive_type_id) REFERENCES LocomotiveType (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive839957 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive334119 FOREIGN KEY (combustion_engine_id) REFERENCES CombustionEngine (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive992082 FOREIGN KEY (eletric_engine_id) REFERENCES EletricEngine (id);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel493713 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE WagonModel ADD CONSTRAINT FKWagonModel105286 FOREIGN KEY (Gaugeid) REFERENCES Gauge (id);
ALTER TABLE LocomotiveModel ADD CONSTRAINT FKLocomotive228385 FOREIGN KEY (Gaugeid) REFERENCES Gauge (id);
ALTER TABLE Train ADD CONSTRAINT FKTrain149354 FOREIGN KEY (Gaugeid) REFERENCES Gauge (id);
ALTER TABLE RailLine_LineSegment ADD CONSTRAINT FKRailLine_L365980 FOREIGN KEY (RailLineid) REFERENCES RailLine (id);
ALTER TABLE RailLine_LineSegment ADD CONSTRAINT FKRailLine_L345503 FOREIGN KEY (LineSegmentid) REFERENCES LineSegment (id);
