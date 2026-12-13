/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author sebastiano
 */
public final class DocenteModel extends Model<Docente, ElencoDocente> {
    private PrenotazioneModel prenotazioneModel;
    public DocenteModel(ElencoDocente elenco,PrenotazioneModel prenotazioneModel) throws DatabaseException {
        super(elenco);
        this.prenotazioneModel=prenotazioneModel;
    }
    
    /**
    *
    * @brief Rimuove un docente insieme alle sue prenotazioni future.
    *
    * Elimina il docente e poi tutte le prenotazioni, dall'istante corrente
    * in avanti, associate alla sua email. Le prenotazioni già concluse non
    * vengono toccate.
    *
    * @param[in] d Docente da rimuovere.
    *
    * @throws DatabaseException se il docente non può essere eliminato.
    */
    public void rimuoviConPrenotazioni(Docente d) throws DatabaseException{
        super.rimuovi(d);
        List<Prenotazione> prenotazioniDocente=prenotazioneModel.getElenco().cerca(null, d.getEmail(), null, null, LocalDateTime.now(), null, null);
        for(Prenotazione p:prenotazioniDocente){
            prenotazioneModel.rimuovi(p);
        }
}
}
