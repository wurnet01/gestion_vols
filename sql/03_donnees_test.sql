-- =====================================================================
-- 03 - Jeu de données de démonstration (connecté en GESTIOS_VOLS_V1)
-- Les comptes (admin / pilote) sont créés automatiquement par le serveur.
-- =====================================================================
INSERT INTO compagnie VALUES ('AH', 'Air Algérie',      'Alger');
INSERT INTO compagnie VALUES ('TS', 'Tassili Airlines', 'Hassi Messaoud');

INSERT INTO avion VALUES ('AV001', 'Long-courrier',  'Airbus A330-200',   264);
INSERT INTO avion VALUES ('AV002', 'Moyen-courrier', 'Boeing 737-800',    162);
INSERT INTO avion VALUES ('AV003', 'Moyen-courrier', 'Airbus A320',       150);
INSERT INTO avion VALUES ('AV004', 'Régional',       'ATR 72-600',         70);

INSERT INTO pilote VALUES ('P001', 'Benali',    'Karim');
INSERT INTO pilote VALUES ('P002', 'Haddad',    'Samir');
INSERT INTO pilote VALUES ('P003', 'Messaoudi', 'Nadia');

INSERT INTO vol VALUES ('AH1001', 'Alger',  'Béjaïa',    DATE '2026-12-02', '08:00', '08:55', 'PLANIFIE', 'AH', 'AV002', 'P001');
INSERT INTO vol VALUES ('AH1002', 'Béjaïa', 'Alger',     DATE '2026-12-02', '10:00', '10:55', 'PLANIFIE', 'AH', 'AV002', 'P001');
INSERT INTO vol VALUES ('AH2001', 'Alger',  'Paris',     DATE '2026-12-03', '07:30', '10:20', 'PLANIFIE', 'AH', 'AV001', 'P002');
INSERT INTO vol VALUES ('TS3001', 'Alger',  'Oran',      DATE '2026-12-03', '09:15', '10:15', 'PLANIFIE', 'TS', 'AV003', 'P003');
INSERT INTO vol VALUES ('TS3002', 'Oran',   'Constantine', DATE '2026-12-04', '14:00', '15:10', 'PLANIFIE', 'TS', 'AV004', 'P003');
INSERT INTO vol VALUES ('AH2002', 'Paris',  'Alger',     DATE '2026-12-05', '12:00', '14:50', 'ANNULE',   'AH', 'AV001', 'P002');
COMMIT;
