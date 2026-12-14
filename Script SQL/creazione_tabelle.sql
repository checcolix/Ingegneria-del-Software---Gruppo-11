-- ============================================================================
-- PROGETTO INGEGNERIA DEL SOFTWARE - GRUPPO 11 (UniSA)
-- File 1: Creazione dello Schema e delle Tabelle (DDL - PostgreSQL / NeonDB)
-- Ordine di esecuzione: 1° (eseguire come amministratore/owner del database)
-- ============================================================================

-- 1. Tabella OPERATORI
-- Memorizza gli operatori di segreteria abilitati all'accesso (con password cifrata Argon2id)
CREATE TABLE operatori (
    token_account VARCHAR(255) PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    cognome       VARCHAR(100) NOT NULL,
    email         VARCHAR(255) UNIQUE NOT NULL,
    password      VARCHAR(255) NOT NULL
);

-- 2. Tabella DOCENTI
-- Memorizza i docenti e l'elenco dei corsi sostenuti tramite array nativo PostgreSQL (TEXT[]).
-- Il flag 'eliminato' implementa la cancellazione logica (soft-delete) per preservare lo storico.
CREATE TABLE docenti (
    email           VARCHAR(255) PRIMARY KEY,
    nome            VARCHAR(100) NOT NULL,
    cognome         VARCHAR(100) NOT NULL,
    dipartimento    VARCHAR(150) NOT NULL,
    corsi_sostenuti TEXT[]       NOT NULL DEFAULT '{}',
    eliminato       BOOLEAN      NOT NULL DEFAULT FALSE
);

-- 3. Tabella AULE
-- Memorizza le aule dell'ateneo con vincolo di capienza positiva e stato di disponibilità.
CREATE TABLE aule (
    codice        VARCHAR(50)  PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    edificio      VARCHAR(100) NOT NULL,
    piano         INT          NOT NULL,
    capienza      INT          NOT NULL CHECK (capienza > 0),
    elettrificata BOOLEAN      NOT NULL DEFAULT FALSE,
    disponibile   BOOLEAN      NOT NULL DEFAULT TRUE
);

-- 4. Tabella PRENOTAZIONI
-- Collega aule, docenti e operatori. 'id_ricorrenza' è valorizzato (UUID condiviso)
-- solo quando la prenotazione appartiene a una serie ricorrente, altrimenti è NULL.
CREATE TABLE prenotazioni (
    id                      VARCHAR(100) PRIMARY KEY,
    aula_codice             VARCHAR(50)  NOT NULL,
    docente_email           VARCHAR(255) NOT NULL,
    tipo_attivita           VARCHAR(50)  NOT NULL,
    denominazione_attivita  VARCHAR(200) NOT NULL,
    data_ora_inizio         TIMESTAMP    NOT NULL,
    data_ora_fine           TIMESTAMP    NOT NULL,
    token_operatore         VARCHAR(255) NOT NULL,
    id_ricorrenza           VARCHAR(100) NULL,

    -- Vincolo di dominio: impone che la fine della prenotazione sia strettamente successiva all'inizio
    CONSTRAINT chk_intervallo_orario CHECK (data_ora_fine > data_ora_inizio),

    -- Integrità referenziale: collega la prenotazione a un'aula esistente tramite il codice univoco
    CONSTRAINT fk_prenotazioni_aula      FOREIGN KEY (aula_codice)     REFERENCES aule(codice),

    -- Integrità referenziale: associa la prenotazione al docente responsabile tramite la sua email istituzionale
    CONSTRAINT fk_prenotazioni_docente   FOREIGN KEY (docente_email)   REFERENCES docenti(email),

    -- Integrità referenziale: identifica l'operatore di segreteria che ha inserito la prenotazione tramite il suo token UUID
    CONSTRAINT fk_prenotazioni_operatore FOREIGN KEY (token_operatore) REFERENCES operatori(token_account)
);
