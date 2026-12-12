/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.database.Database;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliSearcher;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author sebastiano
 */
public class PrenotazioneModel extends Model<Prenotazione, ElencoPrenotazione> {

    private Database database;
    private AuleDisponibiliSearcher auleDisponibiliSearcher;
    public PrenotazioneModel(ElencoPrenotazione elenco) throws DatabaseException {
        super(elenco);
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
    
    
        public List<Aula> getAuleLibere(List<LocalDateTime[]> occorrenze) throws DatabaseException {
            return auleDisponibiliSearcher.trovaAuleDisponibili(occorrenze);
    }
}
