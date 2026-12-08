/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;

/**
 *
 * @author sebastiano
 */
public class PrenotazioneModel extends Model<Prenotazione, ElencoPrenotazione> {
    public PrenotazioneModel(ElencoPrenotazione elenco) throws DatabaseException {
        super(elenco);
    }
}
