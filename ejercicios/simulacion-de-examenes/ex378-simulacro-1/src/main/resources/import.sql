INSERT INTO region(id, name, country) VALUES (1, 'Northeast', 'USA');
INSERT INTO region(id, name, country) VALUES (2, 'Central', 'Spain');
ALTER SEQUENCE region_seq RESTART WITH 10;

INSERT INTO park(id, name, city, status, region_id) VALUES (1, 'Central Park', 'NewYork', 'OPEN', 1);
INSERT INTO park(id, name, city, status, region_id) VALUES (2, 'Retiro Park', 'Madrid', 'OPEN', 2);
ALTER SEQUENCE park_seq RESTART WITH 10;
