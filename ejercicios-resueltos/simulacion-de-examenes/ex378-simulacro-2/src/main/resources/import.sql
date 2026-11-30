INSERT INTO warehouse(id, code, country) VALUES (1, 'WH-MEX', 'Mexico');
INSERT INTO warehouse(id, code, country) VALUES (2, 'WH-ESP', 'Spain');
ALTER SEQUENCE warehouse_seq RESTART WITH 10;

INSERT INTO shipment(id, trackingcode, status, priority, weight, warehouse_id) VALUES (1, 'TRK-001', 'PENDING', 'HIGH', 120.5, 1);
INSERT INTO shipment(id, trackingcode, status, priority, weight, warehouse_id) VALUES (2, 'TRK-002', 'PENDING', 'NORMAL', 45.0, 1);
INSERT INTO shipment(id, trackingcode, status, priority, weight, warehouse_id) VALUES (3, 'TRK-003', 'PENDING', 'HIGH', 310.0, 1);
INSERT INTO shipment(id, trackingcode, status, priority, weight, warehouse_id) VALUES (4, 'TRK-004', 'IN_TRANSIT', 'LOW', 80.0, 2);
INSERT INTO shipment(id, trackingcode, status, priority, weight, warehouse_id) VALUES (5, 'TRK-005', 'PENDING', 'HIGH', 250.0, 2);
ALTER SEQUENCE shipment_seq RESTART WITH 20;
