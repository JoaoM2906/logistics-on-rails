/* =======================================================================
   TABLES
   ======================================================================= */

CREATE TABLE Company
(
    id         number(10),
    vat_number varchar2(255) CONSTRAINT nn_Company_vat_number NOT NULL,
    name       varchar2(255) CONSTRAINT nn_Company_name       NOT NULL,
    short_name varchar2(255) CONSTRAINT nn_Company_short_name NOT NULL,
    CONSTRAINT pk_Company_id PRIMARY KEY (id),
    CONSTRAINT uq_Company_vat_number UNIQUE (vat_number)
);

CREATE TABLE Track_Type
(
    id         number(10),
    name       varchar2(255) CONSTRAINT nn_Track_Type_name       NOT NULL,
    num_tracks number(10)    CONSTRAINT nn_Track_Type_num_tracks NOT NULL,
    CONSTRAINT pk_Track_Type_id PRIMARY KEY (id),
    CONSTRAINT uq_Track_Type_name UNIQUE (name)
);

CREATE TABLE Facility_Type
(
    id        number(10),
    type_name varchar2(255) CONSTRAINT nn_Facility_Type_type_name NOT NULL,
    CONSTRAINT pk_Facility_Type_id PRIMARY KEY (id),
    CONSTRAINT uq_Facility_Type_name UNIQUE (type_name)
);

CREATE TABLE Facility
(
    id               number(10),
    facility_type_id number(10)       CONSTRAINT nn_Facility_facility_type_id NOT NULL,
    name             varchar2(255)    CONSTRAINT nn_Facility_name             NOT NULL,
    address          varchar2(255)    CONSTRAINT nn_Facility_address          NOT NULL,
    latitude         double precision CONSTRAINT nn_Facility_latitude         NOT NULL
                                      CONSTRAINT ck_Facility_lat CHECK (latitude BETWEEN -90 AND 90),
    longitude        double precision CONSTRAINT nn_Facility_longitude        NOT NULL
                                      CONSTRAINT ck_Facility_lon CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT pk_Facility_id PRIMARY KEY (id),
    CONSTRAINT uq_Facility_name UNIQUE (name)
);

CREATE TABLE Building_Type
(
    id        number(10),
    type_name nvarchar2(255) CONSTRAINT nn_Building_Type_type_name NOT NULL,
    CONSTRAINT pk_Building_Type_id PRIMARY KEY (id)
);

CREATE TABLE Building
(
    id               number(10),
    facility_id      number(10) CONSTRAINT nn_Building_facility_id      NOT NULL,
    building_type_id number(10) CONSTRAINT nn_Building_building_type_id NOT NULL,
    CONSTRAINT pk_Building_id PRIMARY KEY (id)
);

CREATE TABLE Gauge_Type
(
    id          number(10),
    name        varchar2(255) CONSTRAINT nn_Gauge_Type_name        NOT NULL,
    description varchar2(255) CONSTRAINT nn_Gauge_Type_description NOT NULL,
    CONSTRAINT pk_Gauge_Type_id PRIMARY KEY (id),
    CONSTRAINT uq_Gauge_Type_name UNIQUE (name)
);

CREATE TABLE Gauge
(
    id            number(10),
    gauge_type_id number(10) CONSTRAINT nn_Gauge_gauge_type_id NOT NULL,
    code          number(10) CONSTRAINT nn_Gauge_code          NOT NULL,
    width         number(6)  CONSTRAINT nn_Gauge_width         NOT NULL,
    CONSTRAINT pk_Gauge_id PRIMARY KEY (id),
    CONSTRAINT uq_Gauge_code UNIQUE (code)
);

CREATE TABLE Owner
(
    company_id number(10) CONSTRAINT nn_Owner_company_id NOT NULL,
    CONSTRAINT pk_Owner_company_id PRIMARY KEY (company_id)
);

CREATE TABLE Operator
(
    company_id number(10) CONSTRAINT nn_Operator_company_id NOT NULL,
    CONSTRAINT pk_Operator_company_id PRIMARY KEY (company_id)
);

CREATE TABLE Maker
(
    id         number(10),
    name       varchar2(255) CONSTRAINT nn_Maker_name       NOT NULL,
    short_name varchar2(255) CONSTRAINT nn_Maker_short_name NOT NULL,
    CONSTRAINT pk_Maker_id PRIMARY KEY (id),
    CONSTRAINT uq_Maker_name UNIQUE (name)
);

CREATE TABLE RailLine
(
    id                      number(10),
    origin_facility_id      number(10)    CONSTRAINT nn_RailLine_origin_facility_id      NOT NULL,
    destination_facility_id number(10)    CONSTRAINT nn_RailLine_destination_facility_id NOT NULL,
    owner_company_id        number(10)    CONSTRAINT nn_RailLine_owner_company_id        NOT NULL,
    gauge_id                number(10)    CONSTRAINT nn_RailLine_gauge_id                NOT NULL,
    name                    varchar2(255) CONSTRAINT nn_RailLine_name                    NOT NULL,
    CONSTRAINT pk_RailLine_id PRIMARY KEY (id),
    CONSTRAINT uq_RailLine_name UNIQUE (name),
    CONSTRAINT ck_RailLine_origin_not_equal_destination CHECK (origin_facility_id <> destination_facility_id)
);

CREATE TABLE Line_Segment
(
    id             number(10),
    track_type_id  number(10) CONSTRAINT nn_Line_Segment_track_type_id  NOT NULL,
    rail_line_id   number(10) CONSTRAINT nn_Line_Segment_rail_line_id   NOT NULL,
    electrified    number(1)  CONSTRAINT nn_Line_Segment_electrified    NOT NULL
                              CONSTRAINT ck_LineSeg_electrified CHECK (electrified IN (0, 1)),
    max_weight     number(10) CONSTRAINT nn_Line_Segment_max_weight     NOT NULL
                              CONSTRAINT ck_LineSeg_weight_pos CHECK (max_weight > 0),
    max_speed      number(3)  CONSTRAINT nn_Line_Segment_max_speed      NOT NULL
                              CONSTRAINT ck_LineSeg_speed_pos CHECK (max_speed > 0),
    length         number(10) CONSTRAINT nn_Line_Segment_length         NOT NULL
                              CONSTRAINT ck_LineSeg_len_pos CHECK (length > 0),
    sequence_order number(3)  CONSTRAINT nn_Line_Segment_sequence_order NOT NULL
                              CONSTRAINT ck_LineSeg_seq_pos CHECK (sequence_order >= 1),
    CONSTRAINT pk_Line_Segment_id PRIMARY KEY (id),
    CONSTRAINT uq_Line_Segment_order UNIQUE (rail_line_id, sequence_order)
);

CREATE TABLE Siding
(
    line_segment_id number(10) CONSTRAINT nn_Siding_line_segment_id NOT NULL,
    siding_position number(10) CONSTRAINT nn_Siding_siding_position NOT NULL,
    siding_length   number(10) CONSTRAINT nn_Siding_siding_length   NOT NULL,
    CONSTRAINT pk_Siding_line_segment_id PRIMARY KEY (line_segment_id)
);

CREATE TABLE Route
(
    id                  number(10),
    operator_company_id number(10)    CONSTRAINT nn_Route_operator_company_id NOT NULL,
    name                varchar2(255) CONSTRAINT nn_Route_name                NOT NULL,
    CONSTRAINT pk_Route_id PRIMARY KEY (id),
    CONSTRAINT uq_Route_name UNIQUE (name)
);

CREATE TABLE Scheduled_Route
(
    route_id          number(10) CONSTRAINT nn_Scheduled_Route_route_id          NOT NULL,
    duration_in_hours number(10) CONSTRAINT nn_Scheduled_Route_duration_in_hours NOT NULL,
    CONSTRAINT pk_Scheduled_Route_route_id PRIMARY KEY (route_id)
);

CREATE TABLE Executed_Route
(
    route_id          number(10) CONSTRAINT nn_Executed_Route_route_id          NOT NULL,
    duration_in_hours number(10) CONSTRAINT nn_Executed_Route_duration_in_hours NOT NULL,
    CONSTRAINT pk_Executed_Route_route_id PRIMARY KEY (route_id)
);

CREATE TABLE Scheduled_Route_Stop
(
    sequence_number    number(10)   CONSTRAINT nn_Scheduled_Route_Stop_sequence_number    NOT NULL,
    scheduled_route_id number(10)   CONSTRAINT nn_Scheduled_Route_Stop_scheduled_route_id NOT NULL,
    facility_id        number(10)   CONSTRAINT nn_Scheduled_Route_Stop_facility_id        NOT NULL,
    planned_arrival    timestamp(0) CONSTRAINT nn_Scheduled_Route_Stop_planned_arrival    NOT NULL,
    planned_departure  timestamp(0)  ,
    CONSTRAINT pk_Scheduled_Route_Stop PRIMARY KEY (sequence_number, scheduled_route_id),
    CONSTRAINT ck_SchedStop_times CHECK (planned_departure >= planned_arrival)
);

CREATE TABLE Executed_Route_Stop
(
    sequence_number    number(10)   CONSTRAINT nn_Executed_Route_Stop_sequence_number   NOT NULL,
    executed_route_id  number(10)   CONSTRAINT nn_Executed_Route_Stop_executed_route_id NOT NULL,
    facility_id        number(10)   CONSTRAINT nn_Executed_Route_Stop_facility_id       NOT NULL,
    executed_arrival   timestamp(0) CONSTRAINT nn_Executed_Route_Stop_executed_arrival  NOT NULL,
    executed_departure timestamp(0) ,
    CONSTRAINT pk_Executed_Route_Stop PRIMARY KEY (sequence_number, executed_route_id),
    CONSTRAINT ck_ExecStop_times CHECK (executed_departure >= executed_arrival)
);

CREATE TABLE Train
(
    id             number(10),
    route_id       number(10)    CONSTRAINT nn_Train_route_id       NOT NULL,
    current_status varchar2(255) CONSTRAINT nn_Train_current_status NOT NULL,
    created_at     timestamp(0)  CONSTRAINT nn_Train_created_at     NOT NULL,
    maximum_length number(10)    CONSTRAINT nn_Train_maximum_length NOT NULL,
    CONSTRAINT pk_Train_id PRIMARY KEY (id)
);

CREATE TABLE Freight
(
    id                   number(10),
    train_id             number(10)       CONSTRAINT nn_Freight_train_id             NOT NULL,
    operator_company_id  number(10)       CONSTRAINT nn_Freight_operator_company_id  NOT NULL,
    starting_facility_id number(10)       CONSTRAINT nn_Freight_starting_facility_id NOT NULL,
    end_facility_id      number(10)       CONSTRAINT nn_Freight_end_facility_id      NOT NULL,
    total_weight         double precision CONSTRAINT nn_Freight_total_weight         NOT NULL,
    description          varchar2(255)    CONSTRAINT nn_Freight_description          NOT NULL,
    starting_date        timestamp(0)     CONSTRAINT nn_Freight_starting_date        NOT NULL,
    CONSTRAINT pk_Freight_id PRIMARY KEY (id)
);

CREATE TABLE Wagon_Type
(
    id   number(10),
    name varchar2(255) CONSTRAINT nn_Wagon_Type_name NOT NULL,
    CONSTRAINT pk_Wagon_Type_id PRIMARY KEY (id),
    CONSTRAINT uq_Wagon_Type_name UNIQUE (name)
);

CREATE TABLE Locomotive_Type
(
    id   number(10),
    name varchar2(255) CONSTRAINT nn_Locomotive_Type_name NOT NULL,
    CONSTRAINT pk_Locomotive_Type_id PRIMARY KEY (id),
    CONSTRAINT uq_Locomotive_Type_name UNIQUE (name)
);

CREATE TABLE Wagon_Model
(
    id            number(10),
    wagon_type_id number(10)       CONSTRAINT nn_Wagon_Model_wagon_type_id NOT NULL,
    maker_id      number(10)       CONSTRAINT nn_Wagon_Model_maker_id      NOT NULL,
    model_name    varchar2(255)    CONSTRAINT nn_Wagon_Model_model_name    NOT NULL,
    payload       double precision CONSTRAINT nn_Wagon_Model_payload       NOT NULL
                                   CONSTRAINT ck_Wagon_Model_payload       CHECK (payload >= 0),
    volume        double precision CONSTRAINT nn_Wagon_Model_volume        NOT NULL
                                   CONSTRAINT ck_Wagon_Model_volume        CHECK (volume >= 0),
    tare          double precision CONSTRAINT nn_Wagon_Model_tare          NOT NULL
                                   CONSTRAINT ck_Wagon_Model_tare          CHECK (tare > 0),
    width         number(5)        CONSTRAINT nn_Wagon_Model_width         NOT NULL
                                   CONSTRAINT ck_Wagon_Model_width         CHECK (width > 0),
    length        number(6)        CONSTRAINT nn_Wagon_Model_length        NOT NULL
                                   CONSTRAINT ck_Wagon_Model_length        CHECK (length > 0),
    height        double precision CONSTRAINT nn_Wagon_Model_height        NOT NULL
                                   CONSTRAINT ck_Wagon_Model_height        CHECK (height > 0),
    max_speed     number(3)        CONSTRAINT nn_Wagon_Model_max_speed     NOT NULL
                                   CONSTRAINT ck_Wagon_Model_max_speed     CHECK (max_speed > 0),
    num_bogies    number(2)        CONSTRAINT nn_Wagon_Model_num_bogies    NOT NULL
                                   CONSTRAINT ck_Wagon_Model_num_bogies    CHECK (num_bogies > 0),
    bogies_layout varchar2(20)     CONSTRAINT nn_Wagon_Model_bogies_layout NOT NULL,
    CONSTRAINT pk_Wagon_Model_id PRIMARY KEY (id),
    CONSTRAINT uq_Wagon_Model_ref UNIQUE (maker_id, model_name)
);

CREATE TABLE Locomotive_Model
(
    id                 number(10),
    maker_id           number(10)       CONSTRAINT nn_Locomotive_Model_maker_id           NOT NULL,
    locomotive_type_id number(10)       CONSTRAINT nn_Locomotive_Model_locomotive_type_id NOT NULL,
    model_name    varchar2(255)         CONSTRAINT nn_Locomotive_Model_model_name    NOT NULL,
    num_bogies         number(2)        CONSTRAINT nn_Locomotive_Model_num_bogies         NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_num_bogies         CHECK (num_bogies > 0),
    bogie_config       varchar2(255)    CONSTRAINT nn_Locomotive_Model_bogie_config       NOT NULL,
    power              number(5)        CONSTRAINT nn_Locomotive_Model_power              NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_power              CHECK (power > 0),
    length             double precision CONSTRAINT nn_Locomotive_Model_length             NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_length             CHECK (length > 0),
    width              double precision CONSTRAINT nn_Locomotive_Model_width              NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_width              CHECK (width > 0),
    height             double precision CONSTRAINT nn_Locomotive_Model_height             NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_height             CHECK (height > 0),
    weight             number(5)        CONSTRAINT nn_Locomotive_Model_weight             NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_weight             CHECK (weight > 0),
    max_speed          number(3)        CONSTRAINT nn_Locomotive_Model_max_speed          NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_max_speed          CHECK (max_speed > 0),
    operational_speed  number(3)        CONSTRAINT nn_Locomotive_Model_operational_speed  NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_op_speed           CHECK (operational_speed > 0),
    traction           number(3)        CONSTRAINT nn_Locomotive_Model_traction           NOT NULL
                                        CONSTRAINT ck_Locomotive_Model_traction           CHECK (traction >= 0),
    CONSTRAINT pk_Locomotive_Model_id PRIMARY KEY (id),
    CONSTRAINT uq_Locomotive_Model_Ref UNIQUE (maker_id, model_name)
);

CREATE TABLE Diesel_Locomotive_Model
(
    locomotive_model_id number(10) CONSTRAINT nn_Diesel_Locomotive_Model_locomotive_model_id NOT NULL,
    fuel_quantity       number(10) CONSTRAINT nn_Diesel_Locomotive_Model_fuel_quantity       NOT NULL
                                   CONSTRAINT ck_Diesel_Loco_fuel_qty            CHECK (fuel_quantity > 0),
    CONSTRAINT pk_Diesel_Locomotive_Model_id PRIMARY KEY (locomotive_model_id)
);

CREATE TABLE Electric_Locomotive_Model
(
    locomotive_model_id number(10) CONSTRAINT nn_Electric_Locomotive_Model_locomotive_model_id NOT NULL,
    voltage             number(10) CONSTRAINT nn_Electric_Locomotive_Model_voltage             NOT NULL
                                   CONSTRAINT ck_Electric_Loco_voltage             CHECK (voltage > 0),
    frequency           number(10) CONSTRAINT nn_Electric_Locomotive_Model_frequency           NOT NULL
                                   CONSTRAINT ck_Electric_Loco_frequency           CHECK (frequency > 0),
    CONSTRAINT pk_Electric_Locomotive_Model_id PRIMARY KEY (locomotive_model_id)
);

CREATE TABLE Rolling_Stock
(
    id                  number(10),
    service_year        number(10) CONSTRAINT nn_Rolling_Stock_service_year        NOT NULL
                                   CONSTRAINT ck_Rolling_Stock_year CHECK (service_year BETWEEN 1800 AND 2030),
    operator_company_id number(10) CONSTRAINT nn_Rolling_Stock_operator_company_id NOT NULL,
    CONSTRAINT pk_Rolling_Stock_id PRIMARY KEY (id)
);

CREATE TABLE Locomotive
(
    rolling_stock_id    number(10) CONSTRAINT nn_Locomotive_rolling_stock_id    NOT NULL,
    locomotive_model_id number(10) CONSTRAINT nn_Locomotive_locomotive_model_id NOT NULL,
    name                varchar2(255),
    CONSTRAINT pk_Locomotive_rolling_stock_id PRIMARY KEY (rolling_stock_id)
);

CREATE TABLE Wagon
(
    rolling_stock_id number(10)       CONSTRAINT nn_Wagon_rolling_stock_id NOT NULL,
    wagon_model_id   number(10)       CONSTRAINT nn_Wagon_wagon_model_id   NOT NULL,
    cargo_desc       varchar2(255)    CONSTRAINT nn_Wagon_cargo_desc       NOT NULL,
    cargo_weight     double precision CONSTRAINT nn_Wagon_cargo_weight     NOT NULL,
    CONSTRAINT pk_Wagon_rolling_stock_id PRIMARY KEY (rolling_stock_id)
);

CREATE TABLE Gauge_Wagon_Model
(
    gauge_id       number(10) CONSTRAINT nn_Gauge_Wagon_Model_gauge_id       NOT NULL,
    wagon_model_id number(10) CONSTRAINT nn_Gauge_Wagon_Model_wagon_model_id NOT NULL,
    CONSTRAINT pk_Gauge_Wagon_Model PRIMARY KEY (gauge_id, wagon_model_id)
);

CREATE TABLE Gauge_Locomotive_Model
(
    gauge_id            number(10) CONSTRAINT nn_Gauge_Locomotive_Model_gauge_id            NOT NULL,
    locomotive_model_id number(10) CONSTRAINT nn_Gauge_Locomotive_Model_locomotive_model_id NOT NULL,
    CONSTRAINT pk_Gauge_Locomotive_Model PRIMARY KEY (gauge_id, locomotive_model_id)
);

CREATE TABLE Wagon_Freight
(
    freight_id             number(10) CONSTRAINT nn_Wagon_Freight_freight_id             NOT NULL,
    wagon_rolling_stock_id number(10) CONSTRAINT nn_Wagon_Freight_wagon_rolling_stock_id NOT NULL,
    CONSTRAINT pk_Wagon_Freight PRIMARY KEY (freight_id, wagon_rolling_stock_id)
);

CREATE TABLE Train_Composition
(
    id         number(10),
    train_id   number(10) CONSTRAINT nn_Train_Composition_train_id   NOT NULL,
    valid_from timestamp(0),
    valid_to   timestamp(0) ,
    CONSTRAINT pk_Train_Composition_id PRIMARY KEY (id),
    CONSTRAINT ck_TrainComp_dates CHECK (valid_to >= valid_from)
);

CREATE TABLE Train_Composition_Item
(
    train_composition_id number(10) CONSTRAINT nn_Train_Composition_Item_train_composition_id NOT NULL,
    position_index       number(10) CONSTRAINT nn_Train_Composition_Item_position_index       NOT NULL,
    rolling_stock_id     number(10) CONSTRAINT nn_Train_Composition_Item_rolling_stock_id     NOT NULL,
    CONSTRAINT pk_Train_Composition_Item PRIMARY KEY (train_composition_id, position_index),
    CONSTRAINT uq_Train_Item_Stock UNIQUE (train_composition_id, rolling_stock_id)
);

/* =======================================================================
   FOREIGN KEYS
   ======================================================================= */

ALTER TABLE Owner
    ADD CONSTRAINT fk_Owner_company_id FOREIGN KEY (company_id) REFERENCES Company (id);

ALTER TABLE Operator
    ADD CONSTRAINT fk_Operator_company_id FOREIGN KEY (company_id) REFERENCES Company (id);

ALTER TABLE Facility
    ADD CONSTRAINT fk_Facility_facility_type_id FOREIGN KEY (facility_type_id) REFERENCES Facility_Type (id);

ALTER TABLE Building
    ADD CONSTRAINT fk_Building_facility_id FOREIGN KEY (facility_id) REFERENCES Facility (id);

ALTER TABLE Building
    ADD CONSTRAINT fk_Building_building_type_id FOREIGN KEY (building_type_id) REFERENCES Building_Type (id);

ALTER TABLE Gauge
    ADD CONSTRAINT fk_Gauge_gauge_type_id FOREIGN KEY (gauge_type_id) REFERENCES Gauge_Type (id);

ALTER TABLE RailLine
    ADD CONSTRAINT fk_RailLine_origin_facility_id FOREIGN KEY (origin_facility_id) REFERENCES Facility (id);

ALTER TABLE RailLine
    ADD CONSTRAINT fk_RailLine_destination_facility_id FOREIGN KEY (destination_facility_id) REFERENCES Facility (id);

ALTER TABLE RailLine
    ADD CONSTRAINT fk_RailLine_owner_company_id FOREIGN KEY (owner_company_id) REFERENCES Owner (company_id);

ALTER TABLE RailLine
    ADD CONSTRAINT fk_RailLine_gauge_id FOREIGN KEY (gauge_id) REFERENCES Gauge (id);

ALTER TABLE Line_Segment
    ADD CONSTRAINT fk_Line_Segment_track_type_id FOREIGN KEY (track_type_id) REFERENCES Track_Type (id);

ALTER TABLE Line_Segment
    ADD CONSTRAINT fk_Line_Segment_rail_line_id FOREIGN KEY (rail_line_id) REFERENCES RailLine (id);

ALTER TABLE Siding
    ADD CONSTRAINT fk_Siding_line_segment_id FOREIGN KEY (line_segment_id) REFERENCES Line_Segment (id);

ALTER TABLE Route
    ADD CONSTRAINT fk_Route_operator_company_id FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);

ALTER TABLE Scheduled_Route
    ADD CONSTRAINT fk_Scheduled_Route_route_id FOREIGN KEY (route_id) REFERENCES Route (id);

ALTER TABLE Executed_Route
    ADD CONSTRAINT fk_Executed_Route_route_id FOREIGN KEY (route_id) REFERENCES Route (id);

ALTER TABLE Scheduled_Route_Stop
    ADD CONSTRAINT fk_Scheduled_Route_Stop_scheduled_route_id FOREIGN KEY (scheduled_route_id) REFERENCES Scheduled_Route (route_id);

ALTER TABLE Scheduled_Route_Stop
    ADD CONSTRAINT fk_Scheduled_Route_Stop_facility_id FOREIGN KEY (facility_id) REFERENCES Facility (id);

ALTER TABLE Executed_Route_Stop
    ADD CONSTRAINT fk_Executed_Route_Stop_executed_route_id FOREIGN KEY (executed_route_id) REFERENCES Executed_Route (route_id);

ALTER TABLE Executed_Route_Stop
    ADD CONSTRAINT fk_Executed_Route_Stop_facility_id FOREIGN KEY (facility_id) REFERENCES Facility (id);

ALTER TABLE Train
    ADD CONSTRAINT fk_Train_route_id FOREIGN KEY (route_id) REFERENCES Route (id);

ALTER TABLE Freight
    ADD CONSTRAINT fk_Freight_train_id FOREIGN KEY (train_id) REFERENCES Train (id);

ALTER TABLE Freight
    ADD CONSTRAINT fk_Freight_operator_company_id FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);

ALTER TABLE Freight
    ADD CONSTRAINT fk_Freight_starting_facility_id FOREIGN KEY (starting_facility_id) REFERENCES Facility (id);

ALTER TABLE Freight
    ADD CONSTRAINT fk_Freight_end_facility_id FOREIGN KEY (end_facility_id) REFERENCES Facility (id);

ALTER TABLE Wagon_Model
    ADD CONSTRAINT fk_Wagon_Model_wagon_type_id FOREIGN KEY (wagon_type_id) REFERENCES Wagon_Type (id);

ALTER TABLE Wagon_Model
    ADD CONSTRAINT fk_Wagon_Model_maker_id FOREIGN KEY (maker_id) REFERENCES Maker (id);

ALTER TABLE Locomotive_Model
    ADD CONSTRAINT fk_Locomotive_Model_locomotive_type_id FOREIGN KEY (locomotive_type_id) REFERENCES Locomotive_Type (id);

ALTER TABLE Locomotive_Model
    ADD CONSTRAINT fk_Locomotive_Model_maker_id FOREIGN KEY (maker_id) REFERENCES Maker (id);

ALTER TABLE Diesel_Locomotive_Model
    ADD CONSTRAINT fk_Diesel_Locomotive_Model_locomotive_model_id FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);

ALTER TABLE Electric_Locomotive_Model
    ADD CONSTRAINT fk_Electric_Locomotive_Model_locomotive_model_id FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);

ALTER TABLE Rolling_Stock
    ADD CONSTRAINT fk_Rolling_Stock_operator_company_id FOREIGN KEY (operator_company_id) REFERENCES Operator (company_id);

ALTER TABLE Locomotive
    ADD CONSTRAINT fk_Locomotive_rolling_stock_id FOREIGN KEY (rolling_stock_id) REFERENCES Rolling_Stock (id);

ALTER TABLE Locomotive
    ADD CONSTRAINT fk_Locomotive_locomotive_model_id FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);

ALTER TABLE Wagon
    ADD CONSTRAINT fk_Wagon_rolling_stock_id FOREIGN KEY (rolling_stock_id) REFERENCES Rolling_Stock (id);

ALTER TABLE Wagon
    ADD CONSTRAINT fk_Wagon_wagon_model_id FOREIGN KEY (wagon_model_id) REFERENCES Wagon_Model (id);

ALTER TABLE Gauge_Wagon_Model
    ADD CONSTRAINT fk_Gauge_Wagon_Model_gauge_id FOREIGN KEY (gauge_id) REFERENCES Gauge (id);

ALTER TABLE Gauge_Wagon_Model
    ADD CONSTRAINT fk_Gauge_Wagon_Model_wagon_model_id FOREIGN KEY (wagon_model_id) REFERENCES Wagon_Model (id);

ALTER TABLE Gauge_Locomotive_Model
    ADD CONSTRAINT fk_Gauge_Locomotive_Model_gauge_id FOREIGN KEY (gauge_id) REFERENCES Gauge (id);

ALTER TABLE Gauge_Locomotive_Model
    ADD CONSTRAINT fk_Gauge_Locomotive_Model_locomotive_model_id FOREIGN KEY (locomotive_model_id) REFERENCES Locomotive_Model (id);

ALTER TABLE Wagon_Freight
    ADD CONSTRAINT fk_Wagon_Freight_freight_id FOREIGN KEY (freight_id) REFERENCES Freight (id);

ALTER TABLE Wagon_Freight
    ADD CONSTRAINT fk_Wagon_Freight_wagon_rolling_stock_id FOREIGN KEY (wagon_rolling_stock_id) REFERENCES Wagon (rolling_stock_id);

ALTER TABLE Train_Composition
    ADD CONSTRAINT fk_Train_Composition_train_id FOREIGN KEY (train_id) REFERENCES Train (id);

ALTER TABLE Train_Composition_Item
    ADD CONSTRAINT fk_Train_Composition_Item_train_composition_id FOREIGN KEY (train_composition_id) REFERENCES Train_Composition (id);

ALTER TABLE Train_Composition_Item
    ADD CONSTRAINT fk_Train_Composition_Item_rolling_stock_id FOREIGN KEY (rolling_stock_id) REFERENCES Rolling_Stock (id);
