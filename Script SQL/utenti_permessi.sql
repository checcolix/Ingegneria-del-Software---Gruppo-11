-- ============================================================================
-- PROGETTO INGEGNERIA DEL SOFTWARE - GRUPPO 11 (UniSA)
-- File 2: Configurazione Utente Applicativo e Permessi (DCL - PostgreSQL)
-- Ordine di esecuzione: 2° (dopo la creazione delle tabelle)
--
-- Principio del Minimo Privilegio (Least Privilege):
-- L'applicazione Java si connette tramite il ruolo dedicato 'app_java', dotato
-- esclusivamente dei permessi DML (SELECT, INSERT, UPDATE, DELETE) sulle
-- tabelle, senza privilegi DDL (DROP, ALTER, TRUNCATE) sulla struttura del DB.
-- ============================================================================

-- 1. Creazione del ruolo applicativo utilizzato dal backend Java (JDBC)
CREATE ROLE app_java WITH LOGIN PASSWORD 'ScegliUnaPasswordSicura123!';

-- 2. Abilitazione della connessione al database di progetto
GRANT CONNECT ON DATABASE neondb TO app_java;

-- 3. Concessione dei permessi sullo schema public e sulle tabelle/sequenze esistenti
GRANT USAGE ON SCHEMA public TO app_java;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_java;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_java;

-- 4. Estensione automatica degli stessi permessi a eventuali tabelle e sequenze future
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO app_java;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT USAGE, SELECT ON SEQUENCES TO app_java;
