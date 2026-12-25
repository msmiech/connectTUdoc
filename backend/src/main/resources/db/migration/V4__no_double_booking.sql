-- QR-01: two appointments of an office never overlap. One may begin when another ends.
create extension if not exists btree_gist;

alter table appointment
    alter column appointment_begin set not null,
    alter column appointment_end set not null,
    add constraint appointment_begins_before_it_ends check (appointment_begin < appointment_end),
    add constraint appointments_do_not_overlap
        exclude using gist (office_id with =, tsrange(appointment_begin, appointment_end) with &&);
