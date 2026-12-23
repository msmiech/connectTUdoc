insert into address (id,city,country,door,floor,number,place,street,zip) values (1,'Vienna','Austria','1','7','7','Vienna','Zieglergasse',1070);
insert into address (id,city,country,door,floor,number,place,street,zip) values (2,'Vienna','Austria','7','7','5','Vienna','Loewengasse',1030);
insert into address (id,city,country,door,floor,number,place,street,zip) values (3,'Vienna','Austria','6','6','10','Vienna','Herzgasse',1100);
insert into address (id,city,country,door,floor,number,place,street,zip) values (4,'Vienna','Austria','1','1','3','Vienna','Karlsplatz',1010);

insert into office (id,name,phone,fax,address_id,email) values (1,'Praxis Dr. Mayer','125478','02658 741258',1,'office@hugo.example');
insert into office (id,name,phone,fax,address_id,email) values (2,'Praxis Dr. Hubert','125478','02658 741258',2,'dagobert@duck.example');
insert into office (id,name,phone,fax,address_id,email) values (3,'Praxis Dr. Hubert','125478','02658 741258',3,'psycho@farma.example');
insert into office (id,name,phone,fax,address_id,email) values (4,'Praxis Dr. Mueller','125478','02658 741258',4,'iron@man.example');

insert into office_hour(id,office_id,begin_time,end_time,daytype) values (1,1,'07:00:00','12:00:00','MONTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (2,1,'13:00:00','16:00:00','MONTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (3,1,'08:00:00','11:00:00','DIENSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (4,1,'13:00:00','18:00:00','DONNERSTAG');

insert into office_hour(id,office_id,begin_time,end_time,daytype) values (5,2,'09:00:00','12:00:00','DIENSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (6,2,'14:00:00','17:00:00','DIENSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (7,2,'09:30:00','13:30:00','MITTWOCH');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (8,2,'08:00:00','12:00:00','DONNERSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (9,2,'14:00:00','16:00:00','DONNERSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (10,2,'13:00:00','18:00:00','FREITAG');

insert into office_hour(id,office_id,begin_time,end_time,daytype) values (11,3,'08:00:00','13:00:00','MONTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (12,3,'08:00:00','13:00:00','DIENSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (13,3,'08:00:00','13:00:00','MITTWOCH');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (14,3,'08:00:00','13:00:00','DONNERSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (15,3,'08:00:00','13:00:00','FREITAG');

insert into office_hour(id,office_id,begin_time,end_time,daytype) values (16,4,'09:00:00','13:00:00','DIENSTAG');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (17,4,'09:00:00','12:00:00','MITTWOCH');
insert into office_hour(id,office_id,begin_time,end_time,daytype) values (18,4,'14:00:00','18:00:00','MITTWOCH');

insert into speciality (id,speciality_name) values (1,'Gynaekologe');
insert into speciality (id,speciality_name) values (2,'Technician');
insert into speciality (id,speciality_name) values (3,'Dentist');
insert into speciality (id,speciality_name) values (4,'Common Allergic');
insert into speciality (id,speciality_name) values (5,'Technician');
insert into speciality (id,speciality_name) values (6,'Psychology');

insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (1,'test-staff-01','graf@dracu.example','Marcus','Mayer','Vamp','ire',0);
insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (2,'test-staff-02','max.muster@dracu.example','Max','Muster','Ass','tent',1);
insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (3,'test-staff-03','berta.hadel@dracu.example','Berta','Hadel','Dr','MSc',0);
insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (4,'test-staff-04','mist.eria@dracu.example','Mist','Eria','Dipl.Ing','',1);
insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (5,'test-staff-05','manuel.meister@dracu.example','Manuel','Meister','Dr.','',0);
insert into medicalworker (id,uid,e_mail,first_name,last_name,pos_title,pre_title,type) values (6,'test-staff-06','eva.jung@dracu.example','Eva','Jung','Dr.','',0);

insert into doctor_speciality (doctorid,specialityid) values (1,1);
insert into doctor_speciality (doctorid,specialityid) values (2,2);
insert into doctor_speciality (doctorid,specialityid) values (3,3);
insert into doctor_speciality (doctorid,specialityid) values (4,4);
insert into doctor_speciality (doctorid,specialityid) values (5,5);
insert into doctor_speciality (doctorid,specialityid) values (6,6);

insert into office_worker (officeid,medical_workerid) values (1,1);
insert into office_worker (officeid,medical_workerid) values (1,2);
insert into office_worker (officeid,medical_workerid) values (2,3);
insert into office_worker (officeid,medical_workerid) values (2,4);
insert into office_worker (officeid,medical_workerid) values (3,5);
insert into office_worker (officeid,medical_workerid) values (4,6);

insert into patient (id,uid,e_mail,first_name,last_name,pos_title,pre_title,svnr) values (1,'test-patient-01','hans@patient.example','Hans','Mueller','','Dr.','1111111111');
insert into patient (id,uid,e_mail,first_name,last_name,pos_title,pre_title,svnr) values (2,'test-patient-02','franz@patient.example','Franz','Walder','Bsc.','','2222111111');
insert into patient (id,uid,e_mail,first_name,last_name,pos_title,pre_title,svnr) values (3,'test-patient-03','maria@patient.example','Maria','Zotter','','','3333111111');

insert into office_patient (officeid,patientid) values (1,1);
insert into office_patient (officeid,patientid) values (1,2);
insert into office_patient (officeid,patientid) values (2,1);
insert into office_patient (officeid,patientid) values (2,2);
insert into office_patient (officeid,patientid) values (3,1);
insert into office_patient (officeid,patientid) values (4,1);

insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (1,1,1,'2018-12-10 11:00:00','2018-12-10 11:30:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (2,2,1,'2018-12-11 09:30:00','2018-12-11 10:00:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (3,3,1,'2018-12-4 12:00:00','2018-12-4 12:30:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (4,4,1,'2018-12-12 15:30:00','2018-12-12 16:00:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (5,1,2, '2018-12-10 09:30:00','2018-12-10 10:00:00');

insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (6,3,3,'2019-01-14 12:30:00','2019-01-14 13:00:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (7,4,2,'2019-01-15 12:00:00','2019-01-15 12:30:00');
insert into appointment (id,office_id,patient_id,appointment_begin,appointment_end) values (8,4,3,'2019-01-15 12:30:00','2019-01-15 13:00:00');

--medicine
insert into medicine (id,name) values ('1329497','Seractil forte 400mg-Filmtabletten');
insert into medicine (id,name) values ('0001370','Aknichthol Lotion');

-- chat values

insert into office_patient (officeid,patientid) values (3,2);

insert into chat_thread (id,office_id,patient_id) values (1,1,1);
insert into chat_thread (id,office_id,patient_id) values (2,1,2);

insert into chat_thread (id,office_id,patient_id) values (15,3,1);
insert into chat_thread (id,office_id,patient_id) values (16,3,2);

insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (1,'2017-02-11 08:11:00', 'Mir geht es nicht gut!', true, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (2,'2017-02-11 11:01:00', 'Was fehlt Ihnen denn', false, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (3,'2017-02-11 12:12:00', 'Bauchschmerzen', true, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (4,'2017-02-11 13:07:00', 'Ok, ich werde schauen was ich tun kann.', false, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (5,'2017-02-11 13:34:00', 'Vielen Dank!', true, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (6,'2017-02-11 13:50:00', 'Nehmen sie einmal taeglich XYZ', false, 1);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (7,'2017-02-11 14:12:00', 'Hallo!', true, 2);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (8,'2017-02-11 16:11:00', 'Hallo!', false, 2);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (9,'2017-02-11 17:11:00', 'Was fehlt Ihnen?', false, 2);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (40,'2017-02-11 08:11:00', 'Mir geht es nicht gut!', true, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (41,'2017-02-11 11:01:00', 'Was fehlt Ihnen denn', false, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (42,'2017-02-11 12:12:00', 'Bauchschmerzen', true, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (43,'2017-02-11 13:07:00', 'Ok, ich werde schauen was ich tun kann.', false, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (44,'2017-02-11 13:34:00', 'Vielen Dank!', true, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (45,'2017-02-11 14:01:00', 'Nehmen sie einmal taeglich XYZ', false, 15);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (100,'2017-02-11 14:12:00', 'Hallo!', true, 16);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (101,'2017-02-11 16:11:00', 'Hallo!', false, 16);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (102,'2017-02-11 17:11:00', 'Was fehlt Ihnen?', false, 16);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (103,'2017-02-11 18:11:00', 'Meine Leber macht mir wieder zu schaffen!', true, 16);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (104,'2017-02-11 19:11:00', 'Aber die Narbe am Fuß heilt sehr schnell', true, 16);
insert into chat_message (id,create_date_time, message, patient_message, chat_thread_id) values (105,'2017-02-11 20:11:00', 'Ok. Trinken Sie am Besten weniger Alkohol ;)', false, 16);
-- The rows above bring their own IDs. PostgreSQL needs to know the last one.
select setval('address_id_seq', (select max(id) from address));
select setval('appointment_id_seq', (select max(id) from appointment));
select setval('chat_message_id_seq', 141); -- ChatControllerTest expects 142 as the next ID
select setval('chat_thread_id_seq', (select max(id) from chat_thread));
select setval('medicalworker_id_seq', (select max(id) from medicalworker));
select setval('office_id_seq', (select max(id) from office));
select setval('office_hour_id_seq', (select max(id) from office_hour));
select setval('patient_id_seq', (select max(id) from patient));
select setval('speciality_id_seq', (select max(id) from speciality));
