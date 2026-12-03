/**
 * @brief Modella una collezione di aule gestita attraverso un repository.
 *
 * La classe ElencoAula specializza la classe astratta Elenco<Aula>,
 * definendo una struttura dedicata alla gestione degli oggetti Aula.
 *
 * Consente di aggiungere ed eliminare aule dalla collezione,
 * recuperare gli elementi presenti e ricercare le aule in base
 * alla capienza minima richiesta.
 *
 * Utilizza l'interfaccia Repository<Aula> per interagire con
 * il meccanismo di persistenza, mantenendo la gestione delle
 * operazioni di memorizzazione separata dalla logica applicativa.
 *
 * @see Elenco
 * @see Aula
 * @see Repository
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.List;
/**
 *
 * @author sebastiano
 * @brief Specializzazione di Elenco che modella una collezione di aule.
 *
 * Interagisce con il meccanismo di persistenza solo attraverso il riferimento
 * all'interfaccia Repository<Aula>.
 * La classe in oggetto dipende solo da quest'ultima, rilanciando la responsabilità
 * dell'implementazione alle classi che la implementano .
 *
 * @invariant L'elenco di RunTime e quello memorizzato nella Repository restano coerenti
 *            dopo ogni operazione di aggiunta e di eliminazione.
 */
public class ElencoAula extends Elenco<Aula> {
    
    
    /**
    * @brief Costruisce un elenco di aule collegato alla repository indicata.
    *
    * @pre  repository non è null.
    * @post L'elenco è collegato alla repository e interagisce con la persistenza esclusivamente attraverso di essa.
    *
    * @param[in] repository interfaccia verso il meccanismo di persistenza delle aule
    */
    public ElencoAula(Repository<Aula> repository){
        super(repository);
    }

   /**
    * @brief Cerca le aule che soddisfano tutti i criteri indicati; un criterio null viene ignorato.
    * @param[in] nome           testo da cercare nel nome
    * @param[in] codice         codice identificativo esatto
    * @param[in] elettrificata  presenza di elettrificazione
    * @param[in] capienzaMinima capienza minima (maggiore o uguale)
    * @post gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo
    * @return le aule trovate, lista vuota se nessuna
    */
   public List<Aula> cerca(String nome, String codice, Boolean elettrificata, Integer capienzaMinima){
       throw new UnsupportedOperationException("Not supported yet.");
   }

   /**
    * @brief Cerca le aule disponibili in una data e fascia oraria.
    *
    * Un'aula è disponibile se non esiste alcuna prenotazione la cui fascia si
    * sovrappone a quella richiesta; una fascia che inizia nell'istante in cui
    * un'altra termina non è in sovrapposizione.
    *
    * @pre  dataOraInizio, dataOraFine e prenotazioni non sono null.
    * @pre  dataOraInizio precede dataOraFine.
    * @post gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo
    * @param[in] dataOraInizio data e ora di inizio della fascia richiesta
    * @param[in] dataOraFine   data e ora di fine della fascia richiesta
    * @param[in] prenotazioni  elenco delle prenotazioni da cui ricavare le aule occupate
    * @return le aule disponibili, lista vuota se nessuna
    */
   public List<Aula> cercaDisponibili(LocalDateTime dataOraInizio, LocalDateTime dataOraFine,
                                      ElencoPrenotazione prenotazioni){
       throw new UnsupportedOperationException("Not supported yet.");
   }
    
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge un'aula all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'aula viene aggiunta all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Aula elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    /**
     * 
     * @param elemento 
     * @brief elimina l'aula dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'aula viene eliminato dall'elenco esterno e dall'elenco interno
     */
    
    @Override
    public void elimina(Aula elemento) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     * @brief popola la lista con le aule ottenute mediante l'interfaccia repository
     * @return la lista popolata con le aule ottenuti dall'interfaccia repository
     *
     */    @Override
    public List<Aula> getElementi() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    
}
