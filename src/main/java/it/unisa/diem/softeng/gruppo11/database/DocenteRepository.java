/**
 * @file DocenteRepository.java
 * @brief Gestisce l'accesso ai dati dei docenti memorizzati nel database.
 *
 * Questa classe si occupa di recuperare, salvare, eliminare
 * e filtrare gli oggetti Docente presenti nel database,
 * fornendo un livello di astrazione tra la logica applicativa
 * e la gestione della persistenza dei dati.
 *
 * @author Francesco Bonito, sebastianoCentore
 * @date 4 Dicembre 2026
 * @version 1.3
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.sql.*;
import java.util.*;

/**
 * @brief Gestisce le operazioni di persistenza degli oggetti Docente.
 *
 * La classe implementa l'interfaccia Repository<Docente>,
 * definendo le operazioni necessarie per interagire con
 * il database relativamente ai dati dei docenti.
 *
 * Consente di recuperare tutti i docenti, salvarne di nuovi,
 * eliminarli e recuperarli attraverso specifici criteri di filtro.
 *
 * @see Repository
 * @see Docente
 * @see Database
 * @see DatabaseException
 */
public class DocenteRepository implements Repository<Docente>{
    private Database database;
    
    /**
     * @brief Costruttore della classe DocenteRepository.
     * 
     * Inizializza il repository associandolo all'istanza del database
     * su cui verranno eseguite le operazioni di persistenza.
     * 
     * @param database istanza di connessione al database su cui operare
     * 
     * @pre Il parametro database non deve essere null e deve rappresentare una connessione valida
     * @post L'istanza di DocenteRepository è correttamente inizializzata e pronta per operare sul database
     */
    public DocenteRepository(Database database) {
        this.database = database;
    }
    
    
    /**
     * 
     * @return una lista di oggetti Aula
     * @brief Recupera tutti i docenti salvati nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public List<Docente> scaricaTutti() throws DatabaseException{
        List<Docente> docenti = new ArrayList<>();
        String sql = "SELECT * FROM docenti WHERE eliminato = FALSE";
        try {
            Connection conn = database.getConnection();

            // Prepara la query SQL sulla connessione al database, creando un oggetto che permette di impostare i parametri ed eseguirla.
            PreparedStatement stmt = conn.prepareStatement(sql);

            // Esegue la SELECT e memorizza i risultati nel ResultSet.
            // Esso contiene le righe e le colonne dei risultati restituiti da una query SELECT.
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                // 1. Recupera l'oggetto Array SQL dalla colonna del ResultSet
                java.sql.Array corsiSql = rs.getArray("corsi_sostenuti");

                // 2. Estrae l'array Java nativo e lo converte in String[]
                String[] arrayCorsi = (String[]) corsiSql.getArray();

                // 3. Converte l'array in List e popola il nuovo ArrayList
                ArrayList<String> corsiSostenuti = new ArrayList<>(Arrays.asList(arrayCorsi));
                
                Docente d = new Docente(
                    rs.getString("nome"),
                    rs.getString("cognome"),
                    rs.getString("email"),
                    rs.getString("dipartimento"),
                    corsiSostenuti
                );
                docenti.add(d);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante lo scaricamento dei docenti: " + e.getMessage());
        }
        return docenti;
    }
    /**
     * 
     * @param elemento 
     * @brief salva un docente all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void salva(Docente elemento) throws DatabaseException {
        String sql = "INSERT INTO docenti (nome, cognome, email, dipartimento, corsi_sostenuti) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getNome());
                stmt.setString(2, elemento.getCognome());
                stmt.setString(3, elemento.getEmail());
                stmt.setString(4, elemento.getDipartimento());

                // Converte l'ArrayList in String[] e poi in java.sql.Array (TEXT[] su PostgreSQL)
                List<String> corsi = elemento.getCorsiSostenuti();
                String[] arrayCorsi = corsi.toArray(new String[0]);
                // Crea un array SQL di tipo TEXT a partire dall'array Java contenente i corsi sostenuti.
                java.sql.Array sqlArray = connection.createArrayOf("text", arrayCorsi);
                stmt.setArray(5, sqlArray);

                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il salvataggio del docente: " + e.getMessage());
        }
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina un docente dal database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void elimina(Docente elemento) throws DatabaseException {
        String sql = "UPDATE docenti SET eliminato = TRUE WHERE email = ?";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getEmail());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'eliminazione del docente: " + e.getMessage());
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
    public List<Docente> scaricaConFiltro(String[] filtro, String[] valore) throws DatabaseException {
        List<Docente> docenti = new ArrayList<>();

        // "WHERE 1=1" è una condizione sempre vera: serve come base neutra per poter
        // accodare liberamente uno o più "AND ..." senza dover controllare se è il primo filtro.
        String sql = "SELECT * FROM docenti WHERE eliminato = FALSE";

        for (int i = 0; i < filtro.length; i++) {
            // Salta la coppia se manca il nome del campo o il valore da cercare
            if (filtro[i] != null && valore[i] != null) {
                // Costruisce dinamicamente la condizione con ILIKE (ricerca parziale case-insensitive).
                // Il .replace("'", "''") raddoppia eventuali apostrofi nel testo
                // per evitare che PostgreSQL li interpreti come fine stringa generando un errore di sintassi.
                sql += " AND " + filtro[i] + " ILIKE '" + valore[i].replace("'", "''") + "%'";
            }
        }

        try {
            Connection conn = database.getConnection();

            // try-with-resources: chiude in automatico stmt e rs al termine del blocco,
            // anche se dovesse verificarsi un'eccezione durante la lettura.
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Array corsiSql = rs.getArray("corsi_sostenuti");
                    ArrayList<String> corsiSostenuti = new ArrayList<>();
                    if (corsiSql != null) {
                        String[] arrayCorsi = (String[]) corsiSql.getArray();
                        corsiSostenuti.addAll(Arrays.asList(arrayCorsi));
                    }
                    Docente docente = new Docente(
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("email"),
                        rs.getString("dipartimento"),
                        corsiSostenuti
                    );
                    docenti.add(docente);
                    
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il filtraggio dei docenti: " + e.getMessage());
        }
        
        return docenti;
    }
    
    
    public List<Docente> scaricaConFiltro(String[] filtro, String[] valore,Boolean scaricaEliminati) throws DatabaseException {
        if(scaricaEliminati!=null){
            return scaricaConFiltro(filtro, valore);
        }
        List<Docente> docenti = new ArrayList<>();

        // "WHERE 1=1" è una condizione sempre vera: serve come base neutra per poter
        // accodare liberamente uno o più "AND ..." senza dover controllare se è il primo filtro.
        String sql = "SELECT * FROM docenti WHERE 1=1";

        for (int i = 0; i < filtro.length; i++) {
            // Salta la coppia se manca il nome del campo o il valore da cercare
            if (filtro[i] != null && valore[i] != null) {
                // Costruisce dinamicamente la condizione con ILIKE (ricerca parziale case-insensitive).
                // Il .replace("'", "''") raddoppia eventuali apostrofi nel testo
                // per evitare che PostgreSQL li interpreti come fine stringa generando un errore di sintassi.
                sql += " AND " + filtro[i] + " ILIKE '" + valore[i].replace("'", "''") + "%'";
            }
            
        }
        

        try {
            Connection conn = database.getConnection();

            // try-with-resources: chiude in automatico stmt e rs al termine del blocco,
            // anche se dovesse verificarsi un'eccezione durante la lettura.
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Array corsiSql = rs.getArray("corsi_sostenuti");
                    ArrayList<String> corsiSostenuti = new ArrayList<>();
                    if (corsiSql != null) {
                        String[] arrayCorsi = (String[]) corsiSql.getArray();
                        corsiSostenuti.addAll(Arrays.asList(arrayCorsi));
                    }
                    Docente docente = new Docente(
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("email"),
                        rs.getString("dipartimento"),
                        corsiSostenuti
                    );
                    docenti.add(docente);
                    
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il filtraggio dei docenti: " + e.getMessage());
        }
        
        return docenti;
    }
    /**
     * @brief Aggiorna i dati di un docente esistente all'interno del database.
     *
     * Identifica il record tramite la chiave primaria (email) e sovrascrive
     * tutti gli altri campi (nome, cognome, dipartimento e lista dei corsi
     * sostenuti) con i nuovi valori contenuti nell'oggetto passato.
     *
     * @pre  elemento non è null e contiene un'email valida corrispondente a un record esistente.
     * @pre  elemento.getCorsiSostenuti() non è null.
     * @param[in] elemento l'oggetto Docente contenente l'email identificativa e i nuovi dati da salvare
     * @throws DatabaseException se non esiste alcun docente con l'email specificata o se l'accesso al database fallisce
     */
    @Override
    public void aggiorna(Docente elemento) throws DatabaseException {
        String sql = "UPDATE docenti SET nome = ?, cognome = ?, dipartimento = ?,corsi_sostenuti = ? WHERE email = ?";

        try (Connection connection = database.getConnection();
            PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, elemento.getNome());
            stmt.setString(2, elemento.getCognome());
            stmt.setString(3, elemento.getDipartimento());
            
            List<String> corsi = elemento.getCorsiSostenuti();
            String[] arrayCorsi = corsi.toArray(new String[0]);
            java.sql.Array sqlArray = connection.createArrayOf("text", arrayCorsi);
            
            stmt.setArray(4,sqlArray);
            stmt.setString(5, elemento.getEmail()); 

            int righeModificate = stmt.executeUpdate();
            if (righeModificate == 0) {
                throw new DatabaseException("Nessun operatore trovato con il token specificato.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'aggiornamento: " + e.getMessage());
        }
    }

}
