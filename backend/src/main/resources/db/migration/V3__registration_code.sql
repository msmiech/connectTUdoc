-- One code per patient. A new code replaces the last one.
create table registration_code (
    patient_id bigint primary key references patient on delete cascade,
    code integer not null,
    expires timestamp(6) with time zone not null,
    attempts integer not null
);
