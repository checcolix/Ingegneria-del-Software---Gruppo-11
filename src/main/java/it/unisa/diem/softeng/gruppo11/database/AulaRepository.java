/**
 * @file AulaRepository.java
 * @brief Gestisce l'accesso ai dati delle aule memorizzate nel database.
 *
 * Questa classe si occupa di recuperare, salvare, eliminare
 * e filtrare gli oggetti Aula presenti nel database,
 * fornendo un livello di astrazione tra la logica applicativa
 * e la gestione della persistenza dei dati.
 *
 * @author Francesco Bonito, sebastianoCentore
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.*;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.sql.*;
import java.util.*;

/**
 * @brief Gestisce le operazioni di persistenza degli oggetti Aula.
 *
 * La classe implementa l'interfaccia Repository<Aula>,
 * definendo le operazioni necessarie per interagire con
 * il database relativamente ai dati delle aule.
 *
 * Consente di recuperare tutte le aule, salvarne di nuove,
 * eliminarle e recuperarle attraverso specifici criteri di filtro.
 *
 * @see Repository
 * @see Aula
 * @see Database
 * @see DatabaseException
 */
public class AulaRepository implements Repository<Aula>{
    private Database database;
    
    /**
     * @brief Costruttore della classe AulaRepository.
     * 
     * Inizializza il repository associandolo all'istanza del database
     * su cui verranno eseguite le operazioni di persistenza.
     * 
     * @param database istanza di connessione al database su cui operare
     * 
     * @pre Il parametro database non deve essere null e deve rappresentare una connessione valida
     * @post L'istanza di AulaRepository è correttamente inizializzata e pronta per operare sul database
     */
    public AulaRepository(Database database) {
        this.database = database;
    }
    
    
    /**
     * @return una lista di oggetti Aula
     * @brief Recupera tutte le aule salvate nel database.
     * @throws DatabaseException in caso di errore di comunicazione da e per il database 
     */
    @Override
    public List<Aula> scaricaTutti() throws DatabaseException {
        List<Aula> aule = new ArrayList<>();
        String sql = "SELECT * FROM aule";
        try {
            Connection conn = database.getConnection();

            // Prepara la query SQL sulla connessione al database, creando un oggetto che permette di impostare i parametri ed eseguirla.
            PreparedStatement stmt = conn.prepareStatement(sql);

            // Esegue la SELECT e memorizza i risultati nel ResultSet.
            // Esso contiene le righe e le colonne dei risultati restituiti da una query SELECT.
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Aula s = new Aula(
                    rs.getString("codice"),
                    rs.getString("nome"),
                    rs.getString("edificio"),
                    rs.getInt("piano"),
                    rs.getInt("capienza"),
                    rs.getBoolean("elettrificata"),
                    rs.getBoolean("disponibile")
                );
                aule.add(s);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante lo scaricamento delle aule: " + e.getMessage());
        }
        return aule;
    }
    
    /**
     * 
     * @param elemento 
     * @brief salva un'aula all'interno del database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database 
     *
     */
    @Override
    public void salva(Aula elemento) throws DatabaseException {
        String sql = "INSERT INTO aule (codice, nome, edificio, piano, capienza, elettrificata) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getCodice());
                stmt.setString(2, elemento.getNome());
                stmt.setString(3, elemento.getEdificio());
                stmt.setInt(4, elemento.getPiano());
                stmt.setInt(5, elemento.getCapienza());
                stmt.setBoolean(6, elemento.isElettrificata());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il salvataggio dell'aula: " + e.getMessage());
        }
    }
    /**
     * 
     * @param elemento 
     * @brief elimina un'aula dal database
     * @throws DatabaseException in caso di errore di comunicazione da e per il database
     */
    @Override
    public void elimina(Aula elemento) throws DatabaseException {
        String sql = "DELETE FROM aule WHERE codice = ?";
        try {
            Connection connection = database.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, elemento.getCodice());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'eliminazione dell'aula: " + e.getMessage());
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
    public List<Aula> scaricaConFiltro(String[] filtro, String[] valore) throws DatabaseException {
        List<Aula> aule = new ArrayList<>();

        // "WHERE 1=1" è una condizione sempre vera: serve come base neutra per poter
        // accodare liberamente uno o più "AND ..." senza dover controllare se è il primo filtro.
        String sql = "SELECT * FROM aule WHERE 1=1";
        for (int i = 0; i < filtro.length; i++) {
            // Salta la coppia se manca il nome del campo o il valore da cercare
            if (filtro[i] != null && valore[i] != null) {
                // Costruisce dinamicamente la condizione racchiudendo il valore tra apici singoli ('...').
                // Il .replace("'", "''") raddoppia eventuali apostrofi nel testo
                // per evitare che PostgreSQL li interpreti come fine stringa generando un errore di sintassi.
                if (filtro[i].equalsIgnoreCase("capienza")) { //ILIKE non funziona con i tipi non stringa
                    sql += " AND capienza >= " + Integer.parseInt(valore[i]);
                } else { 
                    sql += " AND " + filtro[i] + " ILIKE '" + valore[i].replace("'", "''") + "%'";
                }
            }
        }

        try {
            Connection conn = database.getConnection();

            // try-with-resources: chiude in automatico stmt e rs al termine del blocco,
            // anche se dovesse verificarsi un'eccezione durante la lettura.
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                // Sposta il cursore dei risultati riga per riga finché ci sono record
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
                    aule.add(aula);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante il filtraggio delle aule: " + e.getMessage());
        }

        return aule;
    }
    /**
     * @brief Aggiorna i dati di un'aula esistente all'interno del database.
     *
     * Identifica il record tramite la chiave primaria (codice) e sovrascrive
     * tutti gli altri campi (nome, edificio, piano, capienza ed elettrificata)
     * con i nuovi valori contenuti nell'oggetto passato.
     *
     * @pre  elemento non è null e contiene un codice valido corrispondente a un'aula esistente.
     * @pre  elemento.getCapienza() è maggiore di 0.
     * @param[in] elemento l'oggetto Aula contenente il codice identificativo e i nuovi dati da salvare
     * @throws DatabaseException se non esiste alcuna aula con il codice specificato o se l'accesso al database fallisce
     */
    @Override
    public void aggiorna(Aula elemento) throws DatabaseException {
        String sql = "UPDATE aule SET nome = ?, edificio = ?, piano = ?, capienza = ?, elettrificata = ? WHERE codice = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, elemento.getNome());
            stmt.setString(2, elemento.getEdificio());
            stmt.setInt(3, elemento.getPiano());
            stmt.setInt(4, elemento.getCapienza());
            stmt.setBoolean(5, elemento.isElettrificata());
            stmt.setString(6, elemento.getCodice());

            int righeModificate = stmt.executeUpdate();
            if (righeModificate == 0) {
                throw new DatabaseException("Nessuna aula trovata con il codice specificato.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore durante l'aggiornamento dell'aula: " + e.getMessage());
        }
    }
    
}
