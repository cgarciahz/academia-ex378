INSERT INTO department(id, code, wing) VALUES (1, 'CARDIO', 'North');
INSERT INTO department(id, code, wing) VALUES (2, 'TRAUMA', 'South');
ALTER SEQUENCE department_seq RESTART WITH 10;

INSERT INTO patient(id, recordcode, fullname, severity, status, department_id) VALUES (1, 'PAT-001', 'Ana Ruiz', 5, 'ADMITTED', 1);
INSERT INTO patient(id, recordcode, fullname, severity, status, department_id) VALUES (2, 'PAT-002', 'Luis Diaz', 2, 'ADMITTED', 1);
INSERT INTO patient(id, recordcode, fullname, severity, status, department_id) VALUES (3, 'PAT-003', 'Marta Gil', 4, 'ADMITTED', 1);
INSERT INTO patient(id, recordcode, fullname, severity, status, department_id) VALUES (4, 'PAT-004', 'Pedro Paz', 1, 'DISCHARGED', 2);
INSERT INTO patient(id, recordcode, fullname, severity, status, department_id) VALUES (5, 'PAT-005', 'Sofia Sol', 5, 'ADMITTED', 2);
ALTER SEQUENCE patient_seq RESTART WITH 20;
