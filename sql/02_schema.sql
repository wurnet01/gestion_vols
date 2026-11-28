-- =====================================================================
-- 02 - Modèle relationnel / création des tables
-- À exécuter connecté en tant que GESTIOS_VOLS_V1
--   sqlplus gestios_vols_v1/Vols_2026@localhost:1521/XEPDB1
-- =====================================================================

CREATE TABLE compagnie (
    code_compagnie VARCHAR2(10)  CONSTRAINT pk_compagnie PRIMARY KEY,
    nom            VARCHAR2(100) NOT NULL,
    siege_social   VARCHAR2(150) NOT NULL
);

CREATE TABLE avion (
    code_avion   VARCHAR2(10) CONSTRAINT pk_avion PRIMARY KEY,
    type_avion   VARCHAR2(50) NOT NULL,
    modele       VARCHAR2(50) NOT NULL,
    nb_passagers NUMBER(4)    NOT NULL CONSTRAINT ck_avion_pax CHECK (nb_passagers > 0)
);

CREATE TABLE pilote (
    id_pilote VARCHAR2(10) CONSTRAINT pk_pilote PRIMARY KEY,
    nom       VARCHAR2(60) NOT NULL,
    prenom    VARCHAR2(60) NOT NULL
);

-- Un vol : 1 compagnie (propose), 1 avion (assuré par), 1 pilote (gère)
CREATE TABLE vol (
    numero_vol     VARCHAR2(10) CONSTRAINT pk_vol PRIMARY KEY,
    ville_depart   VARCHAR2(60) NOT NULL,
    ville_arrivee  VARCHAR2(60) NOT NULL,
    date_vol       DATE         NOT NULL,
    heure_depart   VARCHAR2(5)  NOT NULL,          -- format HH:MM
    heure_arrivee  VARCHAR2(5)  NOT NULL,          -- format HH:MM
    statut         VARCHAR2(10) DEFAULT 'PLANIFIE' NOT NULL,
    code_compagnie VARCHAR2(10) NOT NULL,
    code_avion     VARCHAR2(10) NOT NULL,
    id_pilote      VARCHAR2(10) NOT NULL,
    CONSTRAINT fk_vol_compagnie FOREIGN KEY (code_compagnie) REFERENCES compagnie (code_compagnie),
    CONSTRAINT fk_vol_avion     FOREIGN KEY (code_avion)     REFERENCES avion (code_avion),
    CONSTRAINT fk_vol_pilote    FOREIGN KEY (id_pilote)      REFERENCES pilote (id_pilote),
    CONSTRAINT ck_vol_statut    CHECK (statut IN ('PLANIFIE', 'ANNULE')),
    CONSTRAINT ck_vol_villes    CHECK (ville_depart <> ville_arrivee),
    CONSTRAINT ck_vol_hdep      CHECK (REGEXP_LIKE(heure_depart,  '^([01][0-9]|2[0-3]):[0-5][0-9]$')),
    CONSTRAINT ck_vol_harr      CHECK (REGEXP_LIKE(heure_arrivee, '^([01][0-9]|2[0-3]):[0-5][0-9]$')),
    CONSTRAINT ck_vol_heures    CHECK (heure_depart < heure_arrivee)
);

CREATE INDEX idx_vol_compagnie ON vol (code_compagnie);
CREATE INDEX idx_vol_avion     ON vol (code_avion, date_vol);
CREATE INDEX idx_vol_pilote    ON vol (id_pilote, date_vol);

-- Cas d'utilisation "S'authentifier" (Responsable des vols / Pilote)
CREATE TABLE utilisateur (
    login        VARCHAR2(30)  CONSTRAINT pk_utilisateur PRIMARY KEY,
    mot_de_passe VARCHAR2(100) NOT NULL,           -- hash BCrypt
    role         VARCHAR2(10)  NOT NULL CONSTRAINT ck_user_role CHECK (role IN ('ADMIN', 'PILOTE')),
    id_pilote    VARCHAR2(10),
    CONSTRAINT fk_user_pilote FOREIGN KEY (id_pilote) REFERENCES pilote (id_pilote)
);
