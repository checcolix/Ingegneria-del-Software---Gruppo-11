/**
 * @file AuleDisponibiliDatabaseSearcher.java
 * @brief Definisce l'implementazione su database per la ricerca delle aule disponibili.
 *
 * Questo file contiene l'implementazione della classe AuleDisponibiliDatabaseSearcher,
 * che realizza l'interfaccia AuleDisponibiliSearcher interrogando il database tramite
 * JDBC per individuare le aule libere in determinate fasce orarie.
 *
 * @author Francesco Bonito
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.database.Database;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import java.sql.*;
import java.time.*;
import java.util.*;

/**
 * @brief Implementazione di AuleDisponibiliSearcher basata su database relazionale.
 *
 * La classe AuleDisponibiliDatabaseSearcher esegue query SQL attraverso la classe
 * Database per verificare la disponibilità delle aule registrate, escludendo quelle
 * che presentano prenotazioni sovrapposte agli intervalli temporali richiesti.
 *
 * @see AuleDisponibiliSearcher
 * @see Database
 * @see Aula
 */
public class AuleDisponibiliDatabaseSearcher implements AuleDisponibiliSearcher {
    private Database database;
    
    
    public AuleDisponibiliDatabaseSearcher(Database database){
        this.database=database;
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
     * @param[in] occorrenze lista di intervalli temporali [inizio, fine] da verificare
     * @return la lista delle aule libere nell'intervallo richiesto (lista vuota se nessuna è libera)
     * @throws DatabaseException se l'accesso al database fallisce
     */
    @Override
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
