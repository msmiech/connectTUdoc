-- Some invented appointments lasted until the next day. FR-03 only allows appointments within a day.
update appointment set appointment_end = appointment_begin::date + appointment_end::time where appointment_begin::date <> appointment_end::date;
