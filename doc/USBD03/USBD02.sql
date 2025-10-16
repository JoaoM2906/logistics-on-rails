CREATE TABLE Owner (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Station (
  id               number(10) GENERATED AS IDENTITY, 
  name             varchar2(255) NOT NULL, 
  address          varchar2(255) NOT NULL, 
  latitude         double precision NOT NULL, 
  longitude        double precision NOT NULL, 
  placeId          varchar2(255) NOT NULL, 
  allow_loading    number(1) NOT NULL, 
  allow_sorting    number(1) NOT NULL, 
  allow_assembling number(1) NOT NULL, 
  intermodal       number(1) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE RailLine (
  id                     number(10) GENERATED AS IDENTITY, 
  name                   varchar2(255) NOT NULL, 
  owner_id               number(10) NOT NULL, 
  origin_station_id      number(10) NOT NULL, 
  destination_station_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route (
  id          number(10) GENERATED AS IDENTITY, 
  name        varchar2(255) NOT NULL, 
  description varchar2(255) NOT NULL, 
  operator_id number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Operator (
  id   number(10) GENERATED AS IDENTITY, 
  name varchar2(255) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Locomotives (
  id            number(10) GENERATED AS IDENTITY, 
  train_id      number(10) NOT NULL, 
  operator_id   number(10) NOT NULL, 
  make          varchar2(255) NOT NULL, 
  model         varchar2(255) NOT NULL, 
  service_year  number(5) NOT NULL, 
  type          varchar2(255) NOT NULL, 
  power         number(10) NOT NULL, 
  acceleration  double precision NOT NULL, 
  lenght_m      double precision NOT NULL, 
  weight_t      double precision NOT NULL, 
  bogies_count  number(3) NOT NULL, 
  max_speed     number(5) NOT NULL, 
  fuel_capacity number(10) NOT NULL, 
  gauge         double precision NOT NULL, 
  width         double precision NOT NULL, 
  height        double precision NOT NULL, 
  length        double precision NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE LineSegments (
  id          number(10) GENERATED AS IDENTITY, 
  railLine_id number(10) NOT NULL, 
  owner_id    number(10) NOT NULL, 
  num_tracks  number(2) NOT NULL, 
  eletrified  number(1) NOT NULL, 
  max_weight  double precision NOT NULL, 
  max_speed   number(10) NOT NULL, 
  gauge       double precision NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Train (
  id             number(10) GENERATED AS IDENTITY, 
  current_status varchar2(255) NOT NULL, 
  created_at     timestamp(0) NOT NULL, 
  assembled_at   timestamp(0) NOT NULL, 
  operator_id    number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Wagon (
  id           number(10) GENERATED AS IDENTITY, 
  train_id     number(10) NOT NULL, 
  operator_id  number(10) NOT NULL, 
  type         varchar2(255) NOT NULL, 
  gauge        double precision NOT NULL, 
  payload      number(10) NOT NULL, 
  volume       double precision NOT NULL, 
  tare         double precision NOT NULL, 
  cargo_desc   varchar2(255) NOT NULL, 
  cargo_weight double precision NOT NULL, 
  width        double precision NOT NULL, 
  height       double precision NOT NULL, 
  lenght       double precision NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Freight (
  id             number(10) GENERATED AS IDENTITY, 
  departure_time timestamp(0) NOT NULL, 
  arrival_time   timestamp(0) NOT NULL, 
  total_weight   double precision NOT NULL, 
  description    varchar2(255) NOT NULL, 
  operator_id    number(10) NOT NULL, 
  train_id       number(10) NOT NULL, 
  route_id       number(10) NOT NULL, 
  PRIMARY KEY (id));
CREATE TABLE Route_RailLine (
  route_id          number(10) NOT NULL, 
  railLine_id       number(10) NOT NULL, 
  sequence_order    number(10) NOT NULL, 
  reversed_railLine number(10) NOT NULL, 
  PRIMARY KEY (route_id, 
  railLine_id));
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine5273 FOREIGN KEY (owner_id) REFERENCES Owner (id);
ALTER TABLE LineSegments ADD CONSTRAINT FKLineSegmen240483 FOREIGN KEY (railLine_id) REFERENCES RailLine (id);
ALTER TABLE Locomotives ADD CONSTRAINT FKLocomotive617924 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight393360 FOREIGN KEY (operator_id) REFERENCES Operator (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight552305 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Freight ADD CONSTRAINT FKFreight810364 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon521393 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE LineSegments ADD CONSTRAINT FKLineSegmen375170 FOREIGN KEY (owner_id) REFERENCES Owner (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine327891 FOREIGN KEY (origin_station_id) REFERENCES Station (id);
ALTER TABLE RailLine ADD CONSTRAINT FKRailLine466890 FOREIGN KEY (destination_station_id) REFERENCES Station (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail56950 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Route_RailLine ADD CONSTRAINT FKRoute_Rail113358 FOREIGN KEY (railLine_id) REFERENCES RailLine (id);
ALTER TABLE Locomotives ADD CONSTRAINT FKLocomotive149941 FOREIGN KEY (operator_id) REFERENCES Operator (id);
ALTER TABLE Wagon ADD CONSTRAINT FKWagon246472 FOREIGN KEY (operator_id) REFERENCES Operator (id);
ALTER TABLE Train ADD CONSTRAINT FKTrain516542 FOREIGN KEY (operator_id) REFERENCES Operator (id);
ALTER TABLE Route ADD CONSTRAINT FKRoute433407 FOREIGN KEY (operator_id) REFERENCES Operator (id);
