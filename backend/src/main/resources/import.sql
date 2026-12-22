-- Demo data. All people, addresses and IDs are invented.
-- Social security numbers start with 0 and have a wrong check digit, so they can never be valid.

delete from address;
delete from doctor_speciality;
delete from office_worker;
delete from medicalworker;
delete from appointment;
delete from office_hour;
delete from office;
delete from chat_thread;
delete from chat_message;
delete from office_patient;

insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','1','Wien','Musterstraße',1070);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','2','Wien','Musterstraße',1060);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','3','Wien','Musterstraße',1100);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','4','Wien','Musterstraße',1010);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','5','Wien','Musterstraße',1140);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','6','Wien','Musterstraße',1030);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','7','Wien','Musterstraße',1090);
insert into address (city,country,door,floor,number,place,street,zip) values ('Wien','Oesterreich','1','1','8','Wien','Musterstraße',1010);

insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 1','000000','000000',1,'praxis01@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 2','000000','000000',2,'praxis02@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 3','000000','000000',3,'praxis03@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 4','000000','000000',4,'praxis04@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 5','000000','000000',5,'praxis05@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 6','000000','000000',6,'praxis06@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 7','000000','000000',7,'praxis07@example.org');
insert into office (name,phone,fax,address_id,email) values ('Demo-Praxis 8','000000','000000',8,'praxis08@example.org');

insert into office_hour(office_id,begin_time,end_time,daytype) values (1,'07:00:00','12:00:00','MONTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (1,'13:00:00','16:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (1,'08:00:00','11:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (1,'13:00:00','18:00:00','DONNERSTAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'09:00:00','12:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'14:00:00','17:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'09:30:00','13:30:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'08:00:00','12:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'14:00:00','16:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (2,'13:00:00','18:00:00','FREITAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (3,'08:00:00','13:00:00','MONTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (3,'08:00:00','13:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (3,'08:00:00','13:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (3,'08:00:00','13:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (3,'08:00:00','13:00:00','FREITAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (4,'09:00:00','13:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (4,'09:00:00','12:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (4,'14:00:00','18:00:00','MITTWOCH');

insert into office_hour(office_id,begin_time,end_time,daytype) values (5,'09:00:00','13:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (5,'09:00:00','12:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (5,'14:00:00','18:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (5,'08:00:00','13:00:00','DONNERSTAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'09:00:00','12:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'14:00:00','17:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'09:30:00','13:30:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'08:00:00','12:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'14:00:00','16:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (6,'13:00:00','18:00:00','FREITAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (7,'09:00:00','13:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (7,'09:00:00','12:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (7,'14:00:00','18:00:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (7,'08:00:00','12:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (7,'14:00:00','16:00:00','DONNERSTAG');

insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'09:00:00','12:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'14:00:00','17:00:00','DIENSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'09:30:00','13:30:00','MITTWOCH');
insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'08:00:00','12:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'14:00:00','16:00:00','DONNERSTAG');
insert into office_hour(office_id,begin_time,end_time,daytype) values (8,'13:00:00','18:00:00','FREITAG');

insert into speciality (speciality_name) values ('Zahnarzt');
insert into speciality (speciality_name) values ('Frauenheilkunde und Geburtshilfe');
insert into speciality (speciality_name) values ('Augenheilkunde');
insert into speciality (speciality_name) values ('Hals-Nasen-Ohren-Heilkunde');
insert into speciality (speciality_name) values ('Humangenetik');
insert into speciality (speciality_name) values ('Arbeitsmedizin');
insert into speciality (speciality_name) values ('Biochemie');
insert into speciality (speciality_name) values ('Gefäßchirurgie');
insert into speciality (speciality_name) values ('Thoraxchirurgie');
insert into speciality (speciality_name) values ('Viszeralchirurgie');

insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-01','staff01@example.org','Anna','Arzt','','Dr.','','',0);  -- #1
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-02','staff02@example.org','Ben','Befund','','','','',1);  -- #2
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-03','staff03@example.org','Carla','Chirurg','','Dr.','','',0);  -- #3
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-04','staff04@example.org','David','Diagnose','','','','',1);  -- #4
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-05','staff05@example.org','Eva','Epikrise','','Dr.','','',0);  -- #5
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-06','staff06@example.org','Felix','Fieber','','Dr.','','',0);  -- #6
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-07','staff07@example.org','Greta','Gips','','Dr.','','',0);  -- #7
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-08','staff08@example.org','Hugo','Husten','','Dr.','','',0);  -- #8
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-09','staff09@example.org','Ida','Impfung','','Dr.','','',0);  -- #9
insert into medicalworker (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,type) values ('demo-staff-10','staff10@example.org','Jonas','Jod','','Dr.','','',0);  -- #10

insert into doctor_speciality (doctorid,specialityid) values (1,1);
insert into doctor_speciality (doctorid,specialityid) values (2,2);
insert into doctor_speciality (doctorid,specialityid) values (3,3);
insert into doctor_speciality (doctorid,specialityid) values (4,4);
insert into doctor_speciality (doctorid,specialityid) values (5,5);
insert into doctor_speciality (doctorid,specialityid) values (6,6);
insert into doctor_speciality (doctorid,specialityid) values (7,7);
insert into doctor_speciality (doctorid,specialityid) values (8,8);
insert into doctor_speciality (doctorid,specialityid) values (9,9);
insert into doctor_speciality (doctorid,specialityid) values (10,10);

insert into office_worker (officeid,medical_workerid) values (1,1);
insert into office_worker (officeid,medical_workerid) values (1,2);
insert into office_worker (officeid,medical_workerid) values (1,7);
insert into office_worker (officeid,medical_workerid) values (1,8);
insert into office_worker (officeid,medical_workerid) values (2,4);
insert into office_worker (officeid,medical_workerid) values (2,3);
insert into office_worker (officeid,medical_workerid) values (2,5);
insert into office_worker (officeid,medical_workerid) values (2,9);
insert into office_worker (officeid,medical_workerid) values (2,10);
insert into office_worker (officeid,medical_workerid) values (2,6);

insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-01','patient01@example.org','Karla','Kamille','','','','','0010010190');  -- #1
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-02','patient02@example.org','Leo','Lavendel','','','','','0020010190');  -- #2
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-03','patient03@example.org','Mia','Minze','','','','','0030010190');  -- #3
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-04','patient04@example.org','Nina','Nelke','','','','','0041010190');  -- #4
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-05','patient05@example.org','Otto','Oregano','','','','','0050010190');  -- #5
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-06','patient06@example.org','Pia','Petersilie','','','','','0060010190');  -- #6
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-07','patient07@example.org','Quentin','Quendel','','','','','0070010190');  -- #7
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-08','patient08@example.org','Rosa','Rosmarin','','','','','0080010190');  -- #8
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-09','patient09@example.org','Simon','Salbei','','','','','0090010190');  -- #9
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-10','patient10@example.org','Tina','Thymian','','','','','0100010190');  -- #10
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-11','patient11@example.org','Ulli','Ulme','','','','','0110010190');  -- #11
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-12','patient12@example.org','Vera','Veilchen','','','','','0121010190');  -- #12
insert into patient (uid,e_mail,first_name,last_name,pos_title,pre_title,private_key,public_key,svnr) values ('demo-patient-13','patient13@example.org','Willi','Weide','','','','','0130010190');  -- #13

insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 01','2019-01-03 11:10:00','2019-01-03 12:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 02','2019-01-07 11:10:00','2019-01-07 12:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 03','2019-01-14 08:10:00','2019-01-14 09:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 04','2019-01-21 11:10:00','2019-01-21 12:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 05','2019-01-22 13:30:00','2019-01-22 14:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 06','2019-01-22 14:15:00','2019-01-22 14:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 07','2019-01-22 15:00:00','2019-01-22 16:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 08','2019-01-22 08:15:00','2019-01-22 09:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 09','2019-01-22 09:15:00','2019-01-22 09:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 10','2019-01-22 10:15:00','2019-01-22 10:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 11','2019-01-24 15:15:00','2019-01-24 15:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 12','2019-01-24 16:00:00','2019-01-24 17:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 13','2019-01-24 17:10:00','2019-01-24 17:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 14','2019-01-24 13:00:00','2019-01-24 15:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 15','2019-01-21 07:40:00','2019-01-21 10:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (1,'Testperson 16','2019-01-21 10:15:00','2019-01-21 11:00:00');

insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (1,7,'2019-01-15 12:30:00','2019-01-15 13:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (1,8,'2019-01-15 09:15:00','2019-01-15 09:30:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (1,3,'2019-01-16 16:30:00','2019-01-16 17:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (1,7,'2019-01-28 16:30:00','2019-01-16 17:00:00');

insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 17','2019-01-03 11:10:00','2019-01-03 12:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 18','2019-01-07 11:10:00','2019-01-07 12:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 19','2019-01-14 08:10:00','2019-01-14 09:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 20','2019-01-23 10:10:00','2019-01-23 10:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 21','2019-01-23 11:00:00','2019-01-23 11:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 22','2019-01-23 11:30:00','2019-01-23 12:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 23','2019-01-22 11:40:00','2019-01-22 12:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 24','2019-01-22 15:00:00','2019-01-22 15:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 25','2019-01-22 15:30:00','2019-01-22 16:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 26','2019-01-22 16:00:00','2019-01-22 16:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 27','2019-01-24 08:10:00','2019-01-24 09:10:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 28','2019-01-24 09:10:00','2019-01-24 09:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 29','2019-01-24 09:30:00','2019-01-24 10:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 30','2019-01-24 10:30:00','2019-01-24 10:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 31','2019-01-24 11:00:00','2019-01-24 11:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 32','2019-01-24 15:00:00','2019-01-24 15:30:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 33','2019-01-24 15:30:00','2019-01-24 16:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 34','2019-01-25 15:00:00','2019-01-25 15:45:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 35','2019-01-25 16:00:00','2019-01-25 16:20:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 36','2019-01-25 16:30:00','2019-01-25 17:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 37','2019-01-25 17:00:00','2019-01-25 18:00:00');
insert into appointment (office_id,patient_name,appointment_begin,appointment_end) values (2,'Testperson 38','2019-01-23 09:30:00','2019-01-23 10:00:00');

insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,1,'2019-01-23 12:30:00','2019-01-23 13:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,2,'2019-01-25 13:15:00','2019-01-25 14:30:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,11,'2019-01-22 09:15:00','2019-01-22 11:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,12,'2019-01-22 11:15:00','2019-01-22 11:30:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,13,'2019-01-22 14:15:00','2019-01-22 15:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,9,'2019-01-22 16:30:00','2019-01-22 17:00:00');
insert into appointment (office_id,patient_id,appointment_begin,appointment_end) values (2,1,'2019-01-24 14:00:00','2019-01-24 15:00:00');

insert into appointment (office_id,appointment_begin,appointment_end) values (2,'2018-01-07 07:00:00','2018-01-07 08:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (2,'2018-12-11 09:00:00','2018-12-12 10:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (2,'2018-12-12 10:00:00','2018-12-12 11:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (2,'2018-12-12 12:00:00','2018-12-12 13:00:00');

insert into appointment (office_id,appointment_begin,appointment_end) values (3,'2018-03-12 14:15:00','2018-03-12 16:15:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (3,'2018-12-11 09:00:00','2018-12-12 10:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (3,'2018-12-12 10:00:00','2018-12-12 11:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (3,'2018-12-12 12:00:00','2018-12-12 13:00:00');

insert into appointment (office_id,appointment_begin,appointment_end) values (4,'2018-09-09 09:00:00','2018-09-09 09:30:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (4,'2018-12-11 09:00:00','2018-12-12 10:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (4,'2018-12-12 10:00:00','2018-12-12 11:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (4,'2018-12-12 12:00:00','2018-12-12 13:00:00');

insert into appointment (office_id,appointment_begin,appointment_end) values (5,'2018-09-09 09:00:00','2018-09-09 09:30:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (5,'2018-12-11 09:00:00','2018-12-12 10:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (5,'2018-12-12 10:00:00','2018-12-12 11:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (5,'2018-12-12 12:00:00','2018-12-12 13:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (5,'2018-12-13 08:00:00','2018-12-12 09:00:00');

insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-09-09 09:00:00','2018-09-09 09:30:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-12-11 09:00:00','2018-12-12 10:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-12-12 10:00:00','2018-12-12 11:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-12-12 12:00:00','2018-12-12 13:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-12-13 14:00:00','2018-12-12 15:00:00');
insert into appointment (office_id,appointment_begin,appointment_end) values (6,'2018-12-13 15:00:00','2018-12-12 16:00:00');

insert into office_patient (officeid,patientid) values (1,1);
insert into office_patient (officeid,patientid) values (1,2);
insert into office_patient (officeid,patientid) values (1,3);
insert into office_patient (officeid,patientid) values (1,11);
insert into office_patient (officeid,patientid) values (1,9);
insert into office_patient (officeid,patientid) values (1,12);
insert into office_patient (officeid,patientid) values (1,7);
insert into office_patient (officeid,patientid) values (1,8);

insert into office_patient (officeid,patientid) values (2,12);
insert into office_patient (officeid,patientid) values (2,3);
insert into office_patient (officeid,patientid) values (2,11);
insert into office_patient (officeid,patientid) values (2,7);
insert into office_patient (officeid,patientid) values (2,8);
insert into office_patient (officeid,patientid) values (2,9);
insert into office_patient (officeid,patientid) values (2,1);
insert into office_patient (officeid,patientid) values (2,4);
insert into office_patient (officeid,patientid) values (2,5);
insert into office_patient (officeid,patientid) values (2,13);

insert into office_patient (officeid,patientid) values (3,1);
insert into office_patient (officeid,patientid) values (3,2);
insert into office_patient (officeid,patientid) values (3,3);
insert into office_patient (officeid,patientid) values (3,4);
insert into office_patient (officeid,patientid) values (3,5);
insert into office_patient (officeid,patientid) values (3,6);
insert into office_patient (officeid,patientid) values (3,7);
insert into office_patient (officeid,patientid) values (3,8);
insert into office_patient (officeid,patientid) values (3,9);
insert into office_patient (officeid,patientid) values (3,10);
insert into office_patient (officeid,patientid) values (3,11);
insert into office_patient (officeid,patientid) values (3,12);
insert into office_patient (officeid,patientid) values (3,13);

insert into office_patient (officeid,patientid) values (4,7);
insert into office_patient (officeid,patientid) values (4,8);
insert into office_patient (officeid,patientid) values (4,9);
insert into office_patient (officeid,patientid) values (4,11);
insert into office_patient (officeid,patientid) values (4,12);
insert into office_patient (officeid,patientid) values (4,13);

insert into office_patient (officeid,patientid) values (5,3);
insert into office_patient (officeid,patientid) values (5,4);
insert into office_patient (officeid,patientid) values (5,5);
insert into office_patient (officeid,patientid) values (5,8);
insert into office_patient (officeid,patientid) values (5,9);
insert into office_patient (officeid,patientid) values (5,10);
insert into office_patient (officeid,patientid) values (5,11);

insert into office_patient (officeid,patientid) values (6,1);
insert into office_patient (officeid,patientid) values (6,2);
insert into office_patient (officeid,patientid) values (6,3);
insert into office_patient (officeid,patientid) values (6,5);
insert into office_patient (officeid,patientid) values (6,6);
insert into office_patient (officeid,patientid) values (6,8);
insert into office_patient (officeid,patientid) values (6,9);
insert into office_patient (officeid,patientid) values (6,11);
insert into office_patient (officeid,patientid) values (6,13);

insert into office_patient (officeid,patientid) values (7,4);
insert into office_patient (officeid,patientid) values (7,5);
insert into office_patient (officeid,patientid) values (7,6);
insert into office_patient (officeid,patientid) values (7,7);
insert into office_patient (officeid,patientid) values (7,8);
insert into office_patient (officeid,patientid) values (7,9);
insert into office_patient (officeid,patientid) values (7,10);

insert into office_patient (officeid,patientid) values (8,7);
insert into office_patient (officeid,patientid) values (8,8);
insert into office_patient (officeid,patientid) values (8,9);
insert into office_patient (officeid,patientid) values (8,10);
insert into office_patient (officeid,patientid) values (8,11);
insert into office_patient (officeid,patientid) values (8,12);
insert into office_patient (officeid,patientid) values (8,13);

insert into chat_thread (office_id,patient_id) values (1,1);
insert into chat_thread (office_id,patient_id) values (1,2);
insert into chat_thread (office_id,patient_id) values (1,3);
insert into chat_thread (office_id,patient_id) values (1,11);
insert into chat_thread (office_id,patient_id) values (1,9);
insert into chat_thread (office_id,patient_id) values (1,12);
insert into chat_thread (office_id,patient_id) values (1,7);
insert into chat_thread (office_id,patient_id) values (1,8);

insert into chat_thread (office_id,patient_id) values (2,12);
insert into chat_thread (office_id,patient_id) values (2,3);
insert into chat_thread (office_id,patient_id) values (2,11);
insert into chat_thread (office_id,patient_id) values (2,7);
insert into chat_thread (office_id,patient_id) values (2,8);
insert into chat_thread (office_id,patient_id) values (2,9);
insert into chat_thread (office_id,patient_id) values (2,1);
insert into chat_thread (office_id,patient_id) values (2,4);
insert into chat_thread (office_id,patient_id) values (2,5);
insert into chat_thread (office_id,patient_id) values (2,13);

insert into chat_thread (office_id,patient_id) values (3,1);
insert into chat_thread (office_id,patient_id) values (3,2);
insert into chat_thread (office_id,patient_id) values (3,3);
insert into chat_thread (office_id,patient_id) values (3,4);
insert into chat_thread (office_id,patient_id) values (3,5);
insert into chat_thread (office_id,patient_id) values (3,6);
insert into chat_thread (office_id,patient_id) values (3,7);
insert into chat_thread (office_id,patient_id) values (3,8);
insert into chat_thread (office_id,patient_id) values (3,9);
insert into chat_thread (office_id,patient_id) values (3,10);
insert into chat_thread (office_id,patient_id) values (3,11);
insert into chat_thread (office_id,patient_id) values (3,12);
insert into chat_thread (office_id,patient_id) values (3,13);

insert into chat_thread (office_id,patient_id) values (4,7);
insert into chat_thread (office_id,patient_id) values (4,8);
insert into chat_thread (office_id,patient_id) values (4,9);
insert into chat_thread (office_id,patient_id) values (4,11);
insert into chat_thread (office_id,patient_id) values (4,12);
insert into chat_thread (office_id,patient_id) values (4,13);

insert into chat_thread (office_id,patient_id) values (5,3);
insert into chat_thread (office_id,patient_id) values (5,4);
insert into chat_thread (office_id,patient_id) values (5,5);
insert into chat_thread (office_id,patient_id) values (5,8);
insert into chat_thread (office_id,patient_id) values (5,9);
insert into chat_thread (office_id,patient_id) values (5,10);
insert into chat_thread (office_id,patient_id) values (5,11);

insert into chat_thread (office_id,patient_id) values (6,1);
insert into chat_thread (office_id,patient_id) values (6,2);
insert into chat_thread (office_id,patient_id) values (6,3);
insert into chat_thread (office_id,patient_id) values (6,5);
insert into chat_thread (office_id,patient_id) values (6,6);
insert into chat_thread (office_id,patient_id) values (6,8);
insert into chat_thread (office_id,patient_id) values (6,9);
insert into chat_thread (office_id,patient_id) values (6,11);
insert into chat_thread (office_id,patient_id) values (6,13);

insert into chat_thread (office_id,patient_id) values (7,4);
insert into chat_thread (office_id,patient_id) values (7,5);
insert into chat_thread (office_id,patient_id) values (7,6);
insert into chat_thread (office_id,patient_id) values (7,7);
insert into chat_thread (office_id,patient_id) values (7,8);
insert into chat_thread (office_id,patient_id) values (7,9);
insert into chat_thread (office_id,patient_id) values (7,10);

insert into chat_thread (office_id,patient_id) values (8,7);
insert into chat_thread (office_id,patient_id) values (8,8);
insert into chat_thread (office_id,patient_id) values (8,9);
insert into chat_thread (office_id,patient_id) values (8,10);
insert into chat_thread (office_id,patient_id) values (8,11);
insert into chat_thread (office_id,patient_id) values (8,12);
insert into chat_thread (office_id,patient_id) values (8,13);
