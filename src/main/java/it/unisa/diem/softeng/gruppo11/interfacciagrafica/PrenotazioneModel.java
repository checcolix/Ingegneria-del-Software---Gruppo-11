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

    
    private AuleDisponibiliSearcher auleDisponibiliSearcher;
    
    public PrenotazioneModel(ElencoPrenotazione elenco, AuleDisponibiliSearcher auleDisponibiliSearcher ) throws DatabaseException {
        super(elenco);
        this.auleDisponibiliSearcher=auleDisponibiliSearcher;
    }
    
        public List<Aula> getAuleLibere(List<LocalDateTime[]> occorrenze) throws DatabaseException {
            return auleDisponibiliSearcher.trovaAuleDisponibili(occorrenze);
    }
}
