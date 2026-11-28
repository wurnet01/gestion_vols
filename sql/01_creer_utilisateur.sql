-- =====================================================================
-- 01 - Création de l'utilisateur / "base" GESTIOS_VOLS_V1
-- À exécuter en tant que SYS ou SYSTEM  (sqlplus system@localhost:1521/XEPDB1)
-- Sous Oracle, une "base de données" applicative = un SCHÉMA = un UTILISATEUR.
-- =====================================================================

-- Oracle 12c+ (multitenant) : se placer dans la PDB, jamais dans CDB$ROOT.
--   Oracle XE 21c  -> XEPDB1      Oracle 23ai Free -> FREEPDB1     Autre -> ORCLPDB1
-- Si vous vous connectez déjà directement à la PDB, cette ligne est inutile.
ALTER SESSION SET CONTAINER = XEPDB1;

-- (Optionnel) pour repartir de zéro :
-- DROP USER gestios_vols_v1 CASCADE;

CREATE USER gestios_vols_v1
    IDENTIFIED BY "Vols_2026"
    DEFAULT TABLESPACE USERS
    TEMPORARY TABLESPACE TEMP
    QUOTA UNLIMITED ON USERS;

-- Privilèges nécessaires (et suffisants) pour créer et gérer le schéma
GRANT CREATE SESSION   TO gestios_vols_v1;   -- se connecter
GRANT CREATE TABLE     TO gestios_vols_v1;   -- tables + contraintes + index
GRANT CREATE VIEW      TO gestios_vols_v1;
GRANT CREATE SEQUENCE  TO gestios_vols_v1;
GRANT CREATE TRIGGER   TO gestios_vols_v1;
GRANT CREATE PROCEDURE TO gestios_vols_v1;
GRANT CREATE SYNONYM   TO gestios_vols_v1;
