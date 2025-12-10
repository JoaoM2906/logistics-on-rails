CREATE TABLE Company
(
    id         number(10),
    vat_number varchar2(255) NOT NULL
                             UNIQUE,
    name       varchar2(255) NOT NULL,
    short_name varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE RailLine
(
    id                     number(10),
    origin_station_id      number(10)    CONSTRAINT nn_RailLine_origin_station_id NOT NULL,
    destination_station_id number(10)    NOT NULL,
    owner_company_id       number(10)    NOT NULL,
    gauge_id               number(10)    NOT NULL,
    name                   varchar2(255) NOT NULL,
    CONSTRAINT pk_RailLine_id PRIMARY KEY (id),
    CONSTRAINT ck_origin_not_equal_destination CHECK (origin_station_id <> destination_station_id
        )
);
CREATE TABLE Route_RailLine
(
    route_id    number(10) NOT NULL,
    railline_id number(10) NOT NULL,
    PRIMARY KEY (route_id, railline_id)
);
CREATE TABLE Line_Segment
(
    id               number(10),
    owner_company_id number(10) NOT NULL,
    track_type_id    number(10) NOT NULL,
    rail_line_id     number(10) NOT NULL,
    eletrified       number(1)  NOT NULL,
    max_weight       number(10) NOT NULL,
    max_speed        number(3)  NOT NULL,
    length           number(10) NOT NULL,
    sequence_order   number(3)  NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Track_Type
(
    id         number(10),
    name       varchar2(255) NOT NULL,
    num_tracks number(10)    NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Station
(
    id               number(10),
    station_type_id  number(10)       NOT NULL,
    name             varchar2(255)    NOT NULL,
    address          varchar2(255)    NOT NULL,
    latitude         double precision NOT NULL,
    longitude        double precision NOT NULL,
    allow_loading    number(1)        NOT NULL,
    allow_sorting    number(1)        NOT NULL,
    allow_assembling number(1)        NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Station_Type
(
    id        number(10),
    type_name varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Freight
(
    id                  number(10),
    train_id            number(10)       NOT NULL,
    operator_company_id number(10)       NOT NULL,
    total_weight        double precision NOT NULL,
    description         varchar2(255)    NOT NULL,
    starting_date       timestamp        NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Train
(
    id                  number(10),
    operator_company_id number(10)    NOT NULL,
    route_id            number(10)    NOT NULL,
    current_status      varchar2(255) NOT NULL,
    created_at          timestamp(0)  NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Locomotive
(
    id                  number(10),
    operator_company_id number(10) NOT NULL,
    locomotive_model_id number(10) NOT NULL,
    name                varchar2(255),
    service_year        number(6)  NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Wagon
(
    id                  number(10),
    operator_company_id number(10)       NOT NULL,
    wagon_model_id      number(10)       NOT NULL,
    wagon_number        number(10)       NOT NULL,
    service_year        number(4)        NOT NULL,
    cargo_desc          varchar2(255)    NOT NULL,
    cargo_weight        double precision NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Wagon_Model
(
    id            number(10),
    wagon_type_id number(10)       NOT NULL,
    maker_id      number(10)       NOT NULL,
    model_name    varchar2(255)    NOT NULL,
    payload       double precision NOT NULL,
    volume        double precision NOT NULL,
    tare          double precision NOT NULL,
    width         number(5)        NOT NULL,
    length        number(6)        NOT NULL,
    height        double precision NOT NULL,
    max_speed     number(3)        NOT NULL,
    num_bogies    number(2)        NOT NULL,
    bogies_layout varchar2(20)     NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Wagon_Type
(
    id   number(10),
    name varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Locomotive_Model
(
    id                 number(10),
    maker_id           number(10)       NOT NULL,
    locomotive_type_id number(10)       NOT NULL,
    num_bogies         number(2)        NOT NULL,
    bogie_config       varchar2(255)    NOT NULL,
    power              number(5)        NOT NULL,
    length             double precision NOT NULL,
    width              double precision NOT NULL,
    height             double precision NOT NULL,
    weight             number(5)        NOT NULL,
    max_speed          number(3)        NOT NULL,
    operational_speed  number(3)        NOT NULL,
    traction           number(3)        NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Gauge
(
    id            number(10),
    gauge_type_id number(10) NOT NULL,
    code          number(10) NOT NULL,
    width         number(6)  NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Gauge_Type
(
    id          number(10),
    name        varchar2(255) NOT NULL,
    description varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Locomotive_Type
(
    id   number(10),
    name varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Diesel_Locomotive_Model
(
    id                  number(10) NOT NULL,
    locomotive_model_id number(10) NOT NULL,
    fuel_quantity       number(10) NOT NULL,
    PRIMARY KEY (id, locomotive_model_id)
);
CREATE TABLE Eletric_Locomotive_Model
(
    id                  number(10) NOT NULL,
    locomotive_model_id number(10) NOT NULL,
    voltage             number(10) NOT NULL,
    frequency           number(10) NOT NULL,
    PRIMARY KEY (id, locomotive_model_id)
);
CREATE TABLE Owner
(
    company_id number(10) NOT NULL,
    PRIMARY KEY (company_id)
);
CREATE TABLE Operator
(
    company_id number(10) NOT NULL,
    PRIMARY KEY (company_id)
);
CREATE TABLE Maker
(
    id         number(10),
    name       varchar2(255) NOT NULL,
    short_name varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Gauge_Wagon_Model
(
    gauge_id       number(10) NOT NULL,
    wagon_model_id number(10) NOT NULL,
    PRIMARY KEY (gauge_id, wagon_model_id)
);
CREATE TABLE Gauge_Locomotive_Model
(
    gauge_id            number(10) NOT NULL,
    locomotive_model_id number(10) NOT NULL,
    PRIMARY KEY (gauge_id, locomotive_model_id)
);
CREATE TABLE Train_Locomotive
(
    train_id      number(10) NOT NULL,
    locomotive_id number(10) NOT NULL,
    PRIMARY KEY (train_id, locomotive_id)
);
CREATE TABLE Siding
(
    line_segment_id number(10) NOT NULL,
    siding_position number(10) NOT NULL,
    siding_lenght   number(10) NOT NULL,
    PRIMARY KEY (line_segment_id)
);
CREATE TABLE Scheduled_Route
(
    route_id          number(10) NOT NULL,
    duration_in_hours number(10) NOT NULL,
    PRIMARY KEY (route_id)
);
CREATE TABLE Executed_route
(
    route_id          number(10) NOT NULL,
    duration_in_hours number(10) NOT NULL,
    PRIMARY KEY (route_id)
);
CREATE TABLE Route
(
    id                  number(10),
    operator_company_id number(10)    NOT NULL,
    name                varchar2(255) NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE Executed_Route_Stop
(
    sequence_number    number(10)   NOT NULL,
    executed_route_id  number(10)   NOT NULL,
    station_id         number(10)   NOT NULL,
    executed_arrival   timestamp(0) NOT NULL,
    executed_departure timestamp(0) ,
    PRIMARY KEY (sequence_number, executed_route_id)
);
CREATE TABLE Scheduled_Route_Stop
(
    sequence_number      number(10)   NOT NULL,
    scheduled_route_id   number(10)   NOT NULL,
    station_id           number(10)   NOT NULL,
    planned_arrival      timestamp(0) NOT NULL,
    planned_departure timestamp(0) ,
    PRIMARY KEY (sequence_number, scheduled_route_id)
);
CREATE TABLE Wagon_Freight
(
    wagon_id   number(10) NOT NULL,
    freight_id number(10) NOT NULL,
    PRIMARY KEY (wagon_id, freight_id)
);
ALTER TABLE Route_RailLine
    ADD CONSTRAINT FKRoute_Rail541586 FOREIGN KEY (railline_id) REFERENCES RailLine (id);
ALTER TABLE Line_Segment
    ADD CONSTRAINT FKLineSegmen340066 FOREIGN KEY (rail_line_id) REFERENCES RailLine (id);
ALTER TABLE Line_Segment
    ADD CONSTRAINT FKLineSegmen128190 FOREIGN KEY (track_type_id) REFERENCES Track_Type (id);
ALTER TABLE Station
    ADD CONSTRAINT FKStation931812 FOREIGN KEY (station_type_id) REFERENCES Station_Type (id);
ALTER TABLE RailLine
    ADD CONSTRAINT FKRailLine327891 FOREIGN KEY (origin_station_id) REFERENCES Station (id);
ALTER TABLE RailLine
    ADD CONSTRAINT FKRailLine466890 FOREIGN KEY (destination_station_id) REFERENCES Station (id);
ALTER TABLE Freight
    ADD CONSTRAINT FKFreight810364 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Wagon_Model
    ADD CONSTRAINT FKWagon_Mode422824 FOREIGN KEY (wagon_type_id) REFERENCES Wagon_Type (id);
ALTER TABLE RailLine
    ADD CONSTRAINT FKRailLine963503 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Wagon
    ADD CONSTRAINT FKWagon158659 FOREIGN KEY (wagon_model_id) REFERENCES Wagon_Model (id);
ALTER TABLE Gauge
    ADD CONSTRAINT FKGauge723185 FOREIGN KEY (gauge_type_id) REFERENCES Gauge_Type (id);
ALTER TABLE Locomotive_Model
    ADD CONSTRAINT FKLocomotive930991 FOREIGN KEY (locomotive_type_id) REFERENCES Locomotive_Type (id);
ALTER TABLE Eletric_Locomotive_Model
    ADD CONSTRAINT FKEletric_Lo331894 FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);
ALTER TABLE Locomotive
    ADD CONSTRAINT FKLocomotive614969 FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);
ALTER TABLE Diesel_Locomotive_Model
    ADD CONSTRAINT FKDiesel_Loc989423 FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);
ALTER TABLE Owner
    ADD CONSTRAINT FKOwner81500 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE Operator
    ADD CONSTRAINT FKOperator559308 FOREIGN KEY (company_id) REFERENCES Company (id);
ALTER TABLE Train
    ADD CONSTRAINT FKTrain992474 FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);
ALTER TABLE Freight
    ADD CONSTRAINT FKFreight69213 FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);
ALTER TABLE Locomotive
    ADD CONSTRAINT FKLocomotive689008 FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);
ALTER TABLE RailLine
    ADD CONSTRAINT FKRailLine860434 FOREIGN KEY (owner_company_id) REFERENCES Owner (company_id);
ALTER TABLE Line_Segment
    ADD CONSTRAINT FKLineSegmen713264 FOREIGN KEY (owner_company_id) REFERENCES Owner (company_id);
ALTER TABLE Wagon
    ADD CONSTRAINT FKWagon262545 FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);
ALTER TABLE Locomotive_Model
    ADD CONSTRAINT FKLocomotive140147 FOREIGN KEY (maker_id) REFERENCES Maker (id);
ALTER TABLE Wagon_Model
    ADD CONSTRAINT FKWagon_Mode233873 FOREIGN KEY (maker_id) REFERENCES Maker (id);
ALTER TABLE Gauge_Wagon_Model
    ADD CONSTRAINT FKGauge_Wago947904 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Gauge_Wagon_Model
    ADD CONSTRAINT FKGauge_Wago75963 FOREIGN KEY (wagon_model_id) REFERENCES Wagon_Model (id);
ALTER TABLE Gauge_Locomotive_Model
    ADD CONSTRAINT FKGauge_Loco250095 FOREIGN KEY (gauge_id) REFERENCES Gauge (id);
ALTER TABLE Gauge_Locomotive_Model
    ADD CONSTRAINT FKGauge_Loco332219 FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);
ALTER TABLE Train_Locomotive
    ADD CONSTRAINT FKTrain_Loco616767 FOREIGN KEY (train_id) REFERENCES Train (id);
ALTER TABLE Train_Locomotive
    ADD CONSTRAINT FKTrain_Loco461561 FOREIGN KEY (locomotive_id) REFERENCES Locomotive (id);
ALTER TABLE Siding
    ADD CONSTRAINT FKSiding589085 FOREIGN KEY (line_segment_id) REFERENCES Line_Segment (id);
ALTER TABLE Executed_route
    ADD CONSTRAINT FKExecuted_r190499 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Scheduled_Route
    ADD CONSTRAINT FKScheduled_791239 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Train
    ADD CONSTRAINT FKTrain642402 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Route_RailLine
    ADD CONSTRAINT FKRoute_Rail56950 FOREIGN KEY (route_id) REFERENCES Route (id);
ALTER TABLE Route
    ADD CONSTRAINT FKRoute75610 FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);
ALTER TABLE Executed_Route_Stop
    ADD CONSTRAINT FKExecuted_R582111 FOREIGN KEY (executed_route_id) REFERENCES Executed_route (route_id);
ALTER TABLE Scheduled_Route_Stop
    ADD CONSTRAINT FKScheduled_757516 FOREIGN KEY (scheduled_route_id) REFERENCES Scheduled_Route (route_id);
ALTER TABLE Executed_Route_Stop
    ADD CONSTRAINT FKExecuted_R181132 FOREIGN KEY (station_id) REFERENCES Station (id);
ALTER TABLE Scheduled_Route_Stop
    ADD CONSTRAINT FKScheduled_588662 FOREIGN KEY (station_id) REFERENCES Station (id);
ALTER TABLE Wagon_Freight
    ADD CONSTRAINT FKWagon_Frei583963 FOREIGN KEY (wagon_id) REFERENCES Wagon (id);
ALTER TABLE Wagon_Freight
    ADD CONSTRAINT FKWagon_Frei296926 FOREIGN KEY (freight_id) REFERENCES Freight (id);
