/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import java.time.LocalDateTime;
import java.util.List;
import javafx.collections.ObservableList;

/**
 *
 * @author sebastiano
 */
public final class AulaModel extends Model<Aula, ElencoAula> {
    private PrenotazioneModel prenotazioneModel;
    
    public AulaModel(ElencoAula elenco, PrenotazioneModel prenotazioneModel) throws DatabaseException {
        super(elenco);
        this.prenotazioneModel=prenotazioneModel;
    }
    
    /**
    *
    * @brief Rimuove un'aula insieme alle sue prenotazioni future.
    *
    * Elimina l'aula e poi tutte le prenotazioni, dall'istante corrente
    * in avanti, associate al suo codice. Le prenotazioni già concluse non
    * vengono toccate.
    *
    * @param[in] a Aula da rimuovere.
    *
    * @throws DatabaseException se l'aula non può essere eliminata.
    */
    public void rimuoviConPrenotazioni(Aula a) throws DatabaseException{
        rimuovi(a);
        List<Prenotazione> prenotazioniDocente=prenotazioneModel.getElenco().cerca(a.getCodice(),null, null, null, LocalDateTime.now(), null, null);
        for(Prenotazione p:prenotazioniDocente){
            prenotazioneModel.rimuovi(p);
        }
    } 
    
    public boolean modifica(Aula a, String nome, String edificio, int piano, int capienza, boolean elettrificata) throws DatabaseException {
        boolean modificata = getElenco().modificaAula(a, nome, edificio, piano, capienza, elettrificata);
        if (modificata) {
            for (Prenotazione p : prenotazioneModel.getElenco().getElementi()) {
                if (p.getAula() != null && p.getAula().getCodice().equals(a.getCodice())) {
                    p.setAula(a);
                }
            }
            ObservableList<Prenotazione> listaPrenotazioni = prenotazioneModel.getLista();
            for (int i = 0; i < listaPrenotazioni.size(); i++) {
                Prenotazione p = listaPrenotazioni.get(i);
                if (p.getAula() != null && p.getAula().getCodice().equals(a.getCodice())) {
                    p.setAula(a);
                    listaPrenotazioni.set(i, p);
                }
            }
        }
        return modificata;
    }

}
