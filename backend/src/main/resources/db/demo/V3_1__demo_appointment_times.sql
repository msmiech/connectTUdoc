-- Some invented appointments ended before they began. V4 does not accept that.
update appointment set appointment_end = appointment_begin + interval '30 minutes' where appointment_end <= appointment_begin;
