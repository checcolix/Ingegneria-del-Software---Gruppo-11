/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.*;
/**
 *
 * @author sebastiano
 * @brief specializzazione della classe elenco, modella una collection di prenotazioni che interagisce con la repository mediante il reference alla medesima interfaccia
 */
public class ElencoPrenotazione extends Elenco<Prenotazione> {

    public ElencoPrenotazione(Repository<Prenotazione> repository){
        super(repository);
    }

    @Override
    protected String getId(Prenotazione elemento){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public List<Prenotazione> cercaPerDocente(Docente docente){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public List<Prenotazione> cercaPerAula(Aula aula){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void popolaFiltri() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void aggiungi(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void elimina(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public List<Prenotazione> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}
