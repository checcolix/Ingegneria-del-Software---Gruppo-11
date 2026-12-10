/*
 * @file PrenotazioneRepository.java
 * @brief Gestisce l'accesso ai dati delle prenotazioni nel database.
 *
 * Questa classe implementa le operazioni di persistenza relative
 * agli oggetti Prenotazione, consentendo il recupero, il salvataggio,
 * l'eliminazione e la ricerca tramite criteri di filtro.
 *
 * @author Francesco Bonito
 * @date 07 December 2026
 * @version 1.2
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @brief Repository per la gestione delle prenotazioni nel database.
 *
 * La classe implementa l'interfaccia Repository<Prenotazione>,
 * fornendo le operazioni necessarie per interagire con i dati
 * delle prenotazioni memorizzate nel database.
 *
 * Le operazioni disponibili comprendono il recupero di tutte
 * le prenotazioni, il salvataggio, l'eliminazione e il recupero
 * di prenotazioni che soddisfano specifici criteri di ricerca.
 *
 * @invariant L'istanza utilizza un riferimento a Database
 *            per accedere ai dati persistenti.
 *
 * @see Repository
 * @see Prenotazione
 * @see Database
 */
public class PrenotazioneRepository implements Repository<Prenotazione> {
    private Database database;
    private final AulaRepository aulaRepo;
    private final DocenteRepository docenteRepo;

    /**
     * @brief Costruttore della classe PrenotazioneRepository.
     * 
     * Inizializza il repository ricevendo l'istanza del database e i repository
     * necessari per risolvere le dipendenze dell'entità Prenotazione (Aula e Docente),
     * assicurando coerenza e integrità dei dati recuperati.
     * 
     * @param database istanza di connessione al database su cui operare
     * @param aulaRepo repository per l'accesso e il recupero delle aule
     * @param docenteRepo repository per l'accesso e il recupero dei docenti
     * @pre I parametri passati non devono essere null e devono provenire dallo stesso contesto applicativo 
     * @post L'istanza di PrenotazioneRepository è correttamente inizializzata e pronta per effettuare operazioni di persistenza
     */
    public PrenotazioneRepository(Database database, AulaRepository aulaRepo, DocenteRepository docenteRepo) {
        this.database = database;
        this.aulaRepo = aulaRepo;
        this.docenteRepo = docenteRepo;
    }    
    
    
    /**
     * @brief Recupera tutte le prenotazioni presenti nel database.
     *
     * Il metodo restituisce una lista contenente tutti gli oggetti
     * Prenotazione memorizzati nel database.
     *
     * @return una lista di oggetti Prenotazione;
     *         una lista vuota se non sono presenti prenotazioni.
     *
     * @throws DatabaseException se si verifica un errore durante
     *         la comunicazione con il database.
     */
    @Override
    public List<Prenotazione> scaricaTutti() throws DatabaseException {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        String sql = "SELECT * FROM prenotazioni";
        try {
            Connection connection = Database.getInstance().getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
 
                while (rs.next()) {
                    String aula_codice = rs.getString("aula_codice");
                    List<Aula> auleTrovate = this.aulaRepo.scaricaConFiltro(new String[]{"codice"}, new String[]{aula_codice});
                    Aula aula = auleTrovate.isEmpty() ? new Aula("0","Aula cancellata:"+aula_codice,"",-1,-1,false,false) : auleTrovate.get(0);

                    String docente_email = rs.getString("docente_email");
                    List<Docente> docentiTrovati = this.docenteRepo.scaricaConFiltro(new String[]{"email"}, new String[]{docente_email});
                    //nel caso in cui il docente sia stato elimina, viene restituito un placeholder
                    Docente docente = docentiTrovati.isEmpty() ? new Docente("eliminato","eliminato",docente_email,"---",null) : docentiTrovati.get(0);
                    

                    Prenotazione p = new Prenotazione(
                        rs.getString("id"),
                        aula,
                        docente,
                        TipoAttivita.valueOf(rs.getString("tipo_attivita")),
                        rs.getString("denominazione_attivita"),
                            
                        /**Timestamp.valueOf(LocalDateTime): metodo statico della classe java.sql.Timestamp, fa da ponte tra le API java.time e JDBC, 
                         * trasformando un LocalDateTime in un java.sql.Timestamp compatibile con le colonne TIMESTAMP di PostgreSQL 
                         * (se ricevesse null, lancerebbe una NullPointerException).
                        */
                        rs.getTimestamp("data_ora_inizio").toLocalDateTime(),
                        rs.getTimestamp("data_ora_fine").toLocalDateTime(),
                        rs.getString("token_operatore"),
                        rs.getString("id_ricorrenza")
                    );
                    prenotazioni.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il recupero delle prenotazioni: " + e.getMessage());
        }
        return prenotazioni;
    }

    /**
     * @brief Salva una prenotazione nel database.
     *
     * Il metodo memorizza l'oggetto Prenotazione specificato
     * all'interno del database.
     *
     * @param[in] elemento prenotazione da salvare nel database.
     *
     * @throws DatabaseException se si verifica un errore durante
     *         la comunicazione con il database.
     */
    @Override
    public void salva(Prenotazione elemento) throws DatabaseException {
        String sql = "INSERT INTO prenotazioni (id, aula_codice, docente_email, tipo_attivita, denominazione_attivita, data_ora_inizio, data_ora_fine, token_operatore,id_ricorrenza) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?,?)";
        try {
            Connection connection = this.database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getId());
                stmt.setString(2, elemento.getAula().getCodice());
                stmt.setString(3, elemento.getDocente().getEmail());
                stmt.setString(4, elemento.getTipoAttivita().name());
                stmt.setString(5, elemento.getDenominazioneAttivita());
                stmt.setTimestamp(6, Timestamp.valueOf(elemento.getDataOraInizio()));
                stmt.setTimestamp(7, Timestamp.valueOf(elemento.getDataOraFine()));
                stmt.setTimestamp(8, Timestamp.valueOf(elemento.getDataOraFine()));
                stmt.setString(9, elemento.getTokenOperatore());

                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il salvataggio della prenotazione: " + e.getMessage());
        }
    }

    /**
     * @brief Elimina una prenotazione dal database.
     *
     * Il metodo rimuove dal database la prenotazione identificata
     * dall'identificativo specificato.
     *
     * @param[in] id identificativo della prenotazione da eliminare.
     *
     * @throws DatabaseException se si verifica un errore durante
     *         la comunicazione con il database.
     */
    @Override
    public void elimina(Prenotazione elemento) throws DatabaseException {
        String sql = "DELETE FROM prenotazioni WHERE id = ?";
        try {
            Connection connection = this.database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getId());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'eliminazione della prenotazione: " + e.getMessage());
        }
    }

    /**
    * @brief Scarica gli elementi che soddisfano tutti i criteri di filtro indicati tramite corrispondenza parziale.
    *
    * I criteri sono espressi da due array allineati per posizione: il criterio
    * i-esimo è la coppia (filtro[i], valore[i]). Gli elementi restituiti
    * soddisfano tutte le coppie contemporaneamente. La ricerca non richiede una
    * corrispondenza esatta: il valore indicato viene cercato come sottostringa
    * all'interno del campo (senza distinzione tra maiuscole e minuscole).
    *
    * @pre  filtro e valore non sono null e hanno la stessa lunghezza.
    * @pre  Ogni elemento di filtro è il nome di un campo di dominio valido.
    * @param[in] filtro nomi dei campi su cui filtrare
    * @param[in] valore sottostringhe da cercare, nella stessa posizione del campo corrispondente in filtro
    * @return gli elementi che contengono i valori indicati per tutti i criteri, lista vuota se nessuno corrisponde
    * @throws DatabaseException se l'accesso al database fallisce
    */
    @Override
    public List<Prenotazione> scaricaConFiltro(String[] filtro, String[] valore) throws DatabaseException {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM prenotazioni WHERE 1=1");
        List<Object> parametri = new ArrayList<>();

        if (filtro != null && valore != null) {
            for (int i = 0; i < filtro.length; i++) {
                if (filtro[i] == null || valore[i] == null || valore[i].isEmpty()) continue;

                if (filtro[i].equals("dataDa")) {            // prenotazioni che finiscono dopo questo istante
                    sql.append(" AND data_ora_fine > ?");
                    parametri.add(Timestamp.valueOf(LocalDateTime.parse(valore[i])));
                } else if (filtro[i].equals("dataA")) {      // prenotazioni che iniziano prima di questo istante
                    sql.append(" AND data_ora_inizio < ?");
                    parametri.add(Timestamp.valueOf(LocalDateTime.parse(valore[i])));
                } else {
                    // camelCase -> snake_case (aulaCodice -> aula_codice) e confronto come testo
                    String colonna = filtro[i].replaceAll("([A-Z])", "_$1").toLowerCase();
                    sql.append(" AND ").append(colonna).append("::text ILIKE ?");
                    parametri.add("%" + valore[i] + "%");
                }
            }
        }

        try {
            Connection conn = this.database.getConnection();

            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < parametri.size(); i++) {
                    stmt.setObject(i + 1, parametri.get(i));
                }

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        // Recupera l'oggetto Aula associato tramite aula_codice
                        String aula_codice = rs.getString("aula_codice");
                        List<Aula> auleTrovate = this.aulaRepo.scaricaConFiltro(new String[]{"codice"}, new String[]{aula_codice});
                        Aula aula = auleTrovate.isEmpty() ? null : auleTrovate.get(0);

                        // Recupera l'oggetto Docente associato tramite docente_email
                        String docente_email = rs.getString("docente_email");
                        List<Docente> docentiTrovati = this.docenteRepo.scaricaConFiltro(
                            new String[]{"email"}, new String[]{docente_email});
                        Docente docente = docentiTrovati.isEmpty() ? null : docentiTrovati.get(0);

                        Prenotazione prenotazione = new Prenotazione(
                            rs.getString("id"),
                            aula,
                            docente,
                            TipoAttivita.valueOf(rs.getString("tipo_attivita")),
                            rs.getString("denominazione_attivita"),
                            rs.getTimestamp("data_ora_inizio").toLocalDateTime(),
                            rs.getTimestamp("data_ora_fine").toLocalDateTime(),
                            rs.getString("token_operatore"),
                            rs.getString("id_ricorrenza")
                        );
                        prenotazioni.add(prenotazione);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il filtraggio delle prenotazioni: " + e.getMessage());
        }

        return prenotazioni;
    }
    /**
     * @brief Aggiorna i dati di una prenotazione esistente all'interno del database.
     *
     * Identifica il record tramite la chiave primaria (id) e sovrascrive
     * tutti gli altri campi (aula_codice, docente_email, tipo_attivita,
     * denominazione_attivita, data_ora_inizio, data_ora_fine e token_operatore)
     * con i nuovi valori contenuti nell'oggetto passato.
     *
     * @pre  elemento non è null e contiene un id valido corrispondente a una prenotazione esistente.
     * @pre  elemento.getDataOraInizio() e elemento.getDataOraFine() non sono null.
     * @param[in] elemento l'oggetto Prenotazione contenente l'id identificativo e i nuovi dati da salvare
     * @throws DatabaseException se non esiste alcuna prenotazione con l'id specificato o se l'accesso al database fallisce
     */
    @Override
    public void aggiorna(Prenotazione elemento) throws DatabaseException {
        String sql = "UPDATE prenotazioni SET aula_codice = ?, docente_email = ?, tipo_attivita = ?, " +
                     "denominazione_attivita = ?, data_ora_inizio = ?, data_ora_fine = ?, token_operatore = ?, id_ricorrenza = ?" + 
                     "WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, elemento.getAula().getCodice());
            stmt.setString(2, elemento.getDocente().getEmail());
            stmt.setString(3,  elemento.getTipoAttivita().name());
            stmt.setString(4, elemento.getDenominazioneAttivita());
            stmt.setTimestamp(5, Timestamp.valueOf(elemento.getDataOraInizio()));
            stmt.setTimestamp(6, Timestamp.valueOf(elemento.getDataOraFine()));
            stmt.setString(7, elemento.getTokenOperatore());
            stmt.setString(8, elemento.getTokenOperatore());
            stmt.setString(9, elemento.getId());

            int righeModificate = stmt.executeUpdate();
            if (righeModificate == 0) {
                throw new DatabaseException("Nessuna prenotazione trovata con l'id specificato.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'aggiornamento della prenotazione: " + e.getMessage());
        }
    }
    
    /**
     * @brief Restituisce tutte le aule disponibili per la prenotazione indicata.
     *
     * Ricava l'intervallo temporale [dataOraInizio, dataOraFine) dall'oggetto
     * Prenotazione passato e seleziona tutte le aule che non hanno alcuna
     * prenotazione sovrapposta in quella fascia oraria (escludendo eventualmente
     * la prenotazione stessa in caso di modifica).
     *
     * @pre  elemento non è null, e elemento.getDataOraInizio() ed elemento.getDataOraFine() non sono null.
     * @pre  elemento.getDataOraInizio() è precedente a elemento.getDataOraFine().
     * @param[in] elemento l'oggetto Prenotazione da cui ricavare la fascia oraria da verificare
     * @return la lista delle aule libere nell'intervallo richiesto (lista vuota se nessuna è libera)
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Aula> trovaAuleDisponibili(List<LocalDateTime[]> occorrenze) throws DatabaseException {
        if (occorrenze == null || occorrenze.isEmpty()) {
            return new ArrayList<>();
        }

        StringBuilder condizioniSlot = new StringBuilder();
        for (int i = 0; i < occorrenze.size(); i++) {
            if (i > 0) condizioniSlot.append(" OR ");
            condizioniSlot.append("(p.data_ora_inizio < ? AND p.data_ora_fine > ?)");
        }

        String sql = "SELECT * FROM aule a " +
                     "WHERE a.disponibile = true " +
                     "  AND NOT EXISTS (" +
                     "      SELECT 1 FROM prenotazioni p " +
                     "      WHERE p.aula_codice = a.codice " +
                     "        AND (" + condizioniSlot + ")" +
                     "  )";

        List<Aula> auleLibere = new ArrayList<>();

        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                int paramIndex = 1;
                for (LocalDateTime[] slot : occorrenze) {
                    stmt.setTimestamp(paramIndex++, Timestamp.valueOf(slot[1])); // fine
                    stmt.setTimestamp(paramIndex++, Timestamp.valueOf(slot[0])); // inizio
                }

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Aula aula = new Aula(
                            rs.getString("codice"),
                            rs.getString("nome"),
                            rs.getString("edificio"),
                            rs.getInt("piano"),
                            rs.getInt("capienza"),
                            rs.getBoolean("elettrificata"),
                            rs.getBoolean("disponibile")
                        );
                        auleLibere.add(aula);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle aule disponibili: " + e.getMessage());
        }

        return auleLibere;
    }
}