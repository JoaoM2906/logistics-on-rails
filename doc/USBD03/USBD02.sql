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
  name                   varchar2(255) NOT NULL, 
  gauge_id               number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route (
  id          number(10) GENERATED AS IDENTITY, 
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  operator_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Locomotive (
  id                  number(10) GENERATED AS IDENTITY, 
  train_id            number(10) NOT NULL, 
  operator_id         number(10) NOT NULL, 
  locomotive_model_id number(10) NOT NULL, 
  name                varchar2(255) NOT NULL, 
  service_year        number(4) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Line_Segment (
  id             number(10) GENERATED AS IDENTITY, 
  owner_id       number(10) NOT NULL, 
  track_type_id  number(10) NOT NULL, 
  eletrified     number(1) NOT NULL, 
  max_weight     number(10) NOT NULL, 
  max_speed      number(3) NOT NULL, 
  length         number(10) NOT NULL, 
  sequence_order number(3) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Train (
  id             number(10) GENERATED AS IDENTITY, 
  operator_id    number(10) NOT NULL, 
  current_status varchar2(255) NOT NULL, 
  created_at     timestamp(0) NOT NULL, 
  gauge_id       number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Wagon (
  id             number(10) GENERATED AS IDENTITY, 
  train_id       number(10) NOT NULL, 
  operator_id    number(10) NOT NULL, 
  wagon_model_id number(10) NOT NULL, 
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
  route_id    number(10) NOT NULL, 
  RailLine_id number(10) NOT NULL, 
  PRIMARY KEY (route_id, 
  RailLine_id));
CREATE TABLE Track_Type (
  id         number(10) GENERATED AS IDENTITY, 
  name       varchar2(255) NOT NULL, 
  num_tracks number(10), 
  PRIMARY KEY (id));
CREATE TABLE Wagon_Model (
  id            number(10) GENERATED AS IDENTITY, 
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
  gauge_id      number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Station_Type (
  id        number(10) GENERATED AS IDENTITY, 
  type_name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Wagon_Type (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge (
  id            number(10) GENERATED AS IDENTITY, 
  code          number(10) NOT NULL, 
  width         number(6) NOT NULL, 
  gauge_type_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Gauge_Type (
  id          number(10) GENERATED AS IDENTITY, 
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Company (
  id         number(10) GENERATED AS IDENTITY, 
  vat_number varchar2(255) NOT NULL UNIQUE, 
  name       varchar2(255) NOT NULL, 
  short_name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Locomotive_Model (
  id                number(10) GENERATED AS IDENTITY, 
  num_bogies        number(2) NOT NULL, 
  bogie_config      varchar2(255) NOT NULL, 
  power             number(5) NOT NULL, 
  length            double precision NOT NULL, 
  width             double precision NOT NULL, 
  height            double precision NOT NULL, 
  weight            number(5) NOT NULL, 
  max_speed         number(3) NOT NULL, 
  operational_speed number(3) NOT NULL, 
  traction          number(3) NOT NULL, 
  company_id        number(10) NOT NULL, 
  gauge_id          number(10) NOT NULL, 
  engine_id         number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Engine_Type (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE EletricEngine (
  id        number(10) GENERATED AS IDENTITY, 
  voltage   number(4) NOT NULL, 
  frequency number(4) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE RailLine_LineSegment (
  RailLine_id     number(10) NOT NULL, 
  Line_Segment_id number(10) NOT NULL, 
  PRIMARY KEY (RailLine_id, 
  Line_Segment_id));
CREATE TABLE Engine (
  id             number(10) GENERATED AS IDENTITY, 
  fuel_quantity  number(10), 
  voltage        number(10), 
  frequency      number(10), 
  engine_type_id number(10) NOT NULL, 
  PRIMARY KEY (id));
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive52143 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight552305 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight810364 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon521393 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine327891 FOREIGN KEY (origin_station_id) REFERENCES Station (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine466890 FOREIGN KEY (destination_station_id) REFERENCES Station (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail56950 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail987924 FOREIGN KEY (RailLine_id) REFERENCES RailLine (id);
ALTER TABLE Line_Segment ADD CONSTRAINT FKLine_Segme778690 FOREIGN KEY (track_type_id) REFERENCES Track_Type (id);
ALTER TABLE Station ADD CONSTRAINT FKStation931812 FOREIGN KEY (station_type_id) REFERENCES Station_Type (id);
ALTER TABLE Wagon_Model ADD CONSTRAINT FKWagon_Mode422824 FOREIGN KEY (wagon_type_id) REFERENCES Wagon_Type (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon158659 FOREIGN KEY (wagon_model_id) REFERENCES Wagon_Model (id);
ALTER TABLE Route ADD CONSTRAINT FKRoute355138 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight528370 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Train ADD CONSTRAINT FKTrain438273 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive229851 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon168203 FOREIGN KEY (operator_id) REFERENCES Company (id);
ALTER TABLE Gauge ADD CONSTRAINT FKGauge723185 FOREIGN KEY (gauge_type_id) REFERENCES Gauge_Type (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine561350 FOREIGN KEY (owner_id) REFERENCES Company (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine963503 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Line_Segment ADD CONSTRAINT FKLine_Segme52361 FOREIGN KEY (owner_id) REFERENCES Company (id);
ALTER TABLE Locomotive ADD CONSTRAINT FKLocomotive614969 FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);
ALTER TABLE Locomotive_Model ADD CONSTRAINT FKLocomotive401759 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE Wagon_Model ADD CONSTRAINT FKWagon_Mode773857 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE Wagon_Model ADD CONSTRAINT FKWagon_Mode475327 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Locomotive_Model ADD CONSTRAINT FKLocomotive896770 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Train ADD CONSTRAINT FKTrain135279 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE RailLine_LineSegment ADD CONSTRAINT FKRailLine_L490107 FOREIGN KEY (RailLine_id) REFERENCES RailLine (id);
ALTER TABLE RailLine_LineSegment ADD CONSTRAINT FKRailLine_L163833 FOREIGN KEY (Line_Segment_id) REFERENCES Line_Segment (id);
ALTER TABLE Engine ADD CONSTRAINT FKEngine609158 FOREIGN KEY (engine_type_id) REFERENCES Engine_Type (id);
ALTER TABLE Locomotive_Model ADD CONSTRAINT FKLocomotive958545 FOREIGN KEY (engine_id) REFERENCES Engine (id);
