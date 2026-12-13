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
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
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
   public List<Aula> cerca(String aulaNome, String codice, Integer capienza, Boolean elettrificata) throws DatabaseException{
        String[] filtri = {"nome", "codice", "capienza","elettrificata"};
        String[] valori = {aulaNome, codice, capienza == null ? null : String.valueOf(capienza), elettrificata==null? null:String.valueOf(elettrificata)}; 
        List<Aula> filtrate = super.repository.scaricaConFiltro(filtri, valori);
        for(Aula a : filtrate)
            super.elementi.putIfAbsent(a.getCodice(), a);
        return filtrate;
   }

   /**
    * @brief Cerca le aule disponibili in una data e fascia oraria.
    *
    * Un'aula è disponibile se non esiste alcuna prenotazione la cui fascia si
    * sovrappone a quella richiesta; una fascia che inizia nell'istante in cui
    * un'altra termina non è in sovrapposizione.
    * La ricerca è rimandata al meccanismo di persistenza tramite l'interfaccia repository, pertanto la verifica avviene sull'interno storico
    *
    * @pre  dataOraInizio, dataOraFine e prenotazioni non sono null.
    * @pre  dataOraInizio precede dataOraFine.
    * @post gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo
    * @param[in] dataOraInizio data e ora di inizio della fascia richiesta
    * @param[in] dataOraFine   data e ora di fine della fascia richiesta
    * @return le aule disponibili, lista vuota se nessuna
    */
   public List<Aula> cercaDisponibili(LocalDateTime dataOraInizio, LocalDateTime dataOraFine){
       throw new UnsupportedOperationException("Not supported yet.");
   }
    
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge un'aula all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'aula viene aggiunta all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Aula elemento) throws DatabaseException {
        if(super.elementi.putIfAbsent(elemento.getCodice(), elemento) == null){
            repository.salva(elemento);
        }
    }
    /**
     * 
     * @param elemento 
     * @brief elimina l'aula dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'aula viene eliminato dall'elenco esterno e dall'elenco interno
     */
    
    @Override
    public void elimina(Aula elemento) throws DatabaseException {
        super.elementi.remove(elemento.getCodice());
        elemento.setDisponibile(false);
        repository.elimina(elemento);
        
    }

    /**
     * @brief popola la lista con le aule ottenute mediante l'interfaccia repository
     * @return la lista popolata con le aule ottenuti dall'interfaccia repository
     *
     */    
    @Override
    public List<Aula> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }
    
    
    /**
     * @brief Modifica nome, edificio, piano e capienza di un'aula presente nell'elenco.
     *
     * Il codice dell'aula non viene modificato perché la identifica univocamente.
     *
     * @pre  a non è null e i nuovi valori non sono null (newCapienza > 0).
     * @post Se l'aula appartiene all'elenco, i suoi dati sono aggiornati sia nell'elenco
     *       di RunTime sia nella Repository, così la persistenza resta sempre coerente.
     *       Altrimenti nessun dato viene modificato.
     *
     * @param[in] a            aula da modificare, già presente nell'elenco
     * @param[in] newNome      nuovo nome dell'aula
     * @param[in] newEdificio  nuovo edificio in cui si trova l'aula
     * @param[in] newPiano     nuovo piano dell'aula
     * @param[in] newCapienza  nuova capienza massima dell'aula
     *
     * @return true se l'aula esiste nell'elenco ed è stata modificata, false altrimenti
     */
    public boolean modificaAula(Aula a, String newNome, String newEdificio, Integer newPiano, Integer newCapienza, boolean newElettrificazione) throws DatabaseException{
       if(a == null || !super.elementi.containsKey(a.getCodice())){
           return false;
       }
       
       if(newCapienza != null && newCapienza <= 0){
           return false;
       }
       
        Aula newAula = super.elementi.get(a.getCodice());
        
        if(!StringUtils.isBlank(newNome)){
            newAula.setNome(newNome);
        }
        
        if(!StringUtils.isBlank(newEdificio)){
            newAula.setEdificio(newEdificio);
        }
        
        if(newPiano != null){
            newAula.setPiano(newPiano);
        }
        
        if(newCapienza != null){
            newAula.setCapienza(newCapienza);
        }
        
        newAula.setElettrificata(newElettrificazione);
        
        super.repository.aggiorna(newAula);
        return true;
   }
    /**
     * @brief popola la lista con TUTTI le aule memorizzati, mediante l'interfaccia repository
     * @return la lista popolata con i docenti ottenuti dall'interfaccia repository
     *
     */
    public List<Aula> getElementiTutti() throws DatabaseException {
        for (Aula a : repository.scaricaTutti()){
           super.elementi.putIfAbsent(a.getCodice(), a);
        }
        return getElementi();
    }

    
}
