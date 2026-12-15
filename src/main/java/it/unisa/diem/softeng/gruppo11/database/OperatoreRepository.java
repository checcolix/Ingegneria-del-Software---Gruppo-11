/**
 * @file OperatoreRepository.java
 * @brief Gestisce l'accesso ai dati degli operatori memorizzati nel database.
 *
 * Questa classe si occupa di recuperare, salvare, eliminare
 * e filtrare gli oggetti Operatore presenti nel database,
 * fornendo un livello di astrazione tra la logica applicativa
 * e la gestione della persistenza dei dati.
 *
 * @author Francesco Annecchiarico, Alessio Bruno
 * @date 30 November 2026
 * @version 1.2
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.sql.*;
import java.util.*;

/**
 * @brief Gestisce le operazioni di persistenza degli oggetti Operatore.
 *
 * La classe implementa l'interfaccia Repository<Operatore>,
 * definendo le operazioni necessarie per interagire con
 * il database relativamente ai dati degli operatori.
 *
 * Consente di recuperare tutti gli operatori, salvarne di nuovi,
 * eliminarli e recuperarli attraverso specifici criteri di filtro.
 *
 * @see Repository
 * @see Operatore
 * @see Database
 * @see DatabaseException
 */
public class OperatoreRepository implements Repository<Operatore>{
    private Database database;

    /**
     * @brief Costruttore della classe OperatoreRepository.
     * 
     * Inizializza il repository associandolo all'istanza del database
     * su cui verranno eseguite le operazioni di persistenza.
     * 
     * @param database istanza di connessione al database su cui operare
     * 
     * @pre Il parametro database non deve essere null e deve rappresentare una connessione valida
     * @post L'istanza di OperatoreRepository è correttamente inizializzata e pronta per operare sul database
     */
    public OperatoreRepository(Database database) {
        this.database = database;
    }
    
    
    /**
     * 
     * @return una lista di oggetti Aula
     * @brief Recupera tutti gli operatori salvati nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public List<Operatore> scaricaTutti() throws DatabaseException{
        List<Operatore> operatori = new ArrayList<>();
        String sql = "SELECT * FROM operatori";
        try {
            Connection connection = database.getConnection();

            // Prepara la query SQL sulla connessione al database, creando un oggetto che permette di impostare i parametri ed eseguirla.
            PreparedStatement stmt = connection.prepareStatement(sql);
            
            // Esegue la SELECT e memorizza i risultati nel ResultSet.
            // Esso contiene le righe e le colonne dei risultati restituiti da una query SELECT.
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Operatore s = new Operatore(
                    rs.getString("token_account"),
                    rs.getString("nome"),
                    rs.getString("cognome"),
                    rs.getString("email"),
                    rs.getString("password")
                );
                operatori.add(s);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante lo scaricamento delle aule: " + e.getMessage());
        }
        return operatori;
    }
    
    /**
     * 
     * @param elemento 
     * @brief salva un operatore all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void salva(Operatore elemento) throws DatabaseException{
        String sql = "INSERT INTO operatori (token_account, nome, cognome, email, password) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getTokenAccount());
                stmt.setString(2, elemento.getNome());
                stmt.setString(3, elemento.getCognome());
                stmt.setString(4, elemento.getEmail());
                stmt.setString(5, elemento.getPassword());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il salvataggio del docente: " + e.getMessage());
        };
    }
    
    
    /**
     * 
     * @param elemento 
     * @brief elimina un operatore dal database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void elimina(Operatore elemento) throws DatabaseException{
        String sql = "DELETE FROM operatori WHERE token_account = ?";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getTokenAccount());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'eliminazione dell'operatore: " + e.getMessage());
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
    public List<Operatore> scaricaConFiltro(String[] filtro , String[] valore) throws DatabaseException{
        List<Operatore> operatori = new ArrayList<>();

        String sql = "SELECT * FROM operatori WHERE 1=1";
        for (int i = 0; i < filtro.length; i++) {
            if (filtro[i] != null && valore[i] != null) {
                sql += " AND " + filtro[i] + " ILIKE '" + valore[i].replace("'", "''") + "%'";
            }
        }
        try {
            Connection conn = database.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Operatore operatore = new Operatore(
                        rs.getString("token_account"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("email"),
                        rs.getString("password")
                    );
                    operatori.add(operatore);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il filtraggio degli operatori: " + e.getMessage());
        }

        return operatori;
    }
    /**
     * @brief Aggiorna i dati di un operatore esistente all'interno del database.
     *
     * Identifica il record tramite la chiave primaria (token_account) e sovrascrive
     * tutti gli altri campi (nome, cognome, email e password) con i nuovi valori
     * contenuti nell'oggetto passato.
     *
     * @pre  elemento non è null e contiene un tokenAccount valido corrispondente a un record esistente.
     * @pre  elemento.getEmail() non è già associata a un altro operatore nel database.
     * @param[in] elemento l'oggetto Operatore contenente il token identificativo e i nuovi dati da salvare
     * @throws DatabaseException se non esiste alcun operatore con il token specificato, se l'email è duplicata o se l'accesso al database fallisce
     */
    @Override
    public void aggiorna(Operatore elemento) throws DatabaseException {
        String sql = "UPDATE operatori SET nome = ?, cognome = ?, email = ?, password = ? WHERE token_account = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, elemento.getNome());
            stmt.setString(2, elemento.getCognome());
            stmt.setString(3, elemento.getEmail());
            stmt.setString(4, elemento.getPassword());
            stmt.setString(5, elemento.getTokenAccount());

            int righeModificate = stmt.executeUpdate();
            if (righeModificate == 0) {
                throw new DatabaseException("Nessun operatore trovato con il token specificato.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'aggiornamento dell'operatore: " + e.getMessage());
        }
    }
}
