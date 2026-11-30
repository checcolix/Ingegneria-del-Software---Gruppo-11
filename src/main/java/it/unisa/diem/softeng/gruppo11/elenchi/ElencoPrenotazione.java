/**
 * @file ElencoPrenotazione.java
 * @brief Gestisce una collezione di prenotazioni sincronizzata con il meccanismo di persistenza.
 *
 * Questo file contiene la definizione di una classe specializzata
 * per la gestione degli oggetti Prenotazione, che consente di organizzare
 * le prenotazioni localmente e di interagire con il database.
 *
 * @author sebastiano
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.*;

/**
 * @brief Modella una collezione di prenotazioni gestita attraverso un repository.
 *
 * La classe ElencoPrenotazione specializza la classe astratta Elenco<Prenotazione>,
 * definendo una struttura dedicata alla gestione degli oggetti Prenotazione.
 *
 * Consente di aggiungere ed eliminare prenotazioni dalla collezione,
 * recuperare gli elementi presenti e ricercare le prenotazioni
 * attraverso specifici criteri, come il docente o l'aula associata.
 *
 * Utilizza l'interfaccia Repository<Prenotazione> per interagire con
 * il meccanismo di persistenza, mantenendo la gestione delle
 * operazioni di memorizzazione separata dalla logica applicativa.
 *
 * @see Elenco
 * @see Prenotazione
 * @see Docente
 * @see Aula
 * @see Repository
 */
public class ElencoPrenotazione extends Elenco<Prenotazione> {

    public ElencoPrenotazione(Repository<Prenotazione> repository){
        super(repository);
    }

    public List<Prenotazione> cercaPerDocente(Docente docente){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public List<Prenotazione> cercaPerAula(Aula aula){
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge la prenotazione all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post la prenotazione viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina la prenotazione dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post la prenotazione viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief popola la lista con le prenotazioni ottenute mediante l'interfaccia repository
     * @return la lista popolata con le prenotazioni ottenute dall'interfaccia repository
     *
     */
    @Override
    public List<Prenotazione> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}
