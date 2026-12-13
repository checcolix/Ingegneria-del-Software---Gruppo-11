/**
 * @file ElencoOperatore.java
 * @brief Gestisce una collezione di operatori sincronizzata con il meccanismo di persistenza.
 *
 * Questo file contiene la definizione di una classe specializzata
 * per la gestione degli oggetti Operatore, che consente di organizzare
 * gli operatori localmente e di interagire con il database.
 *
 * @author sebastiano
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Modella una collezione di operatori gestita attraverso un repository.
 *
 * @author sebastiano
 * @brief Specializzazione di Elenco che modella una collezione di operatori.
 *
 * Interagisce con il meccanismo di persistenza solo attraverso il riferimento
 * all'interfaccia Repository<Operatore>.
 * La classe in oggetto dipende solo da quest'ultima, rilanciando la responsabilità
 * dell'implementazione alle classi che la implementano .
 *
 * @invariant L'elenco di RunTime e quello memorizzato nella Repository restano coerenti
 *            dopo ogni operazione di aggiunta e di eliminazione.
 */
public class ElencoOperatore extends Elenco<Operatore> {
    
    /**
    * @brief Costruisce un elenco di Operatori collegato alla repository indicata.
    *
    * @pre  repository non è null.
    * @post L'elenco è collegato alla repository e interagisce con la persistenza esclusivamente attraverso di essa.
    *
    * @param[in] repository interfaccia verso il meccanismo di persistenza degli operatori
    */
    public ElencoOperatore(Repository<Operatore> repository){
        super(repository);
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge l'operatore all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post l'operatore viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Operatore elemento) throws DatabaseException {
        if(super.elementi.putIfAbsent(elemento.getTokenAccount(), elemento) == null){
            repository.salva(elemento);
        }
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina l'operatore dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post l'operatore viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Operatore elemento) throws DatabaseException {
        super.elementi.remove(elemento.getTokenAccount());
        repository.elimina(elemento);
    }
    
    /**
     * @brief popola la lista con gli operatori ottenuti mediante l'interfaccia repository
     * @return la lista popolata con gli operatori ottenuti dall'interfaccia repository
     *
     */
    @Override
    public List<Operatore> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }
    
    /**
    * @brief Modifica nome, cognome, email e password di un operatore presente nell'elenco.
    *
    * Il token dell'account non viene modificato: identifica univocamente l'operatore
    * e resta invariato anche quando cambiano gli altri dati.
    *
    * @pre  op non è null e i nuovi valori non sono null né vuoti.
    * @post Se l'operatore appartiene all'elenco, i suoi dati sono aggiornati sia nell'elenco
    *       di RunTime sia nella Repository, così la persistenza resta sempre coerente.
    *       Altrimenti nessun dato viene modificato.
    *
    * @param[in] op           operatore da modificare, già presente nell'elenco
    * @param[in] newName      nuovo nome dell'operatore
    * @param[in] newCognome   nuovo cognome dell'operatore
    * @param[in] newEmail     nuova email dell'operatore
    * @param[in] newPassword  nuova password dell'operatore
    *
    * @return true se l'operatore esiste nell'elenco ed è stato modificato, false altrimenti
    */
   public boolean modificaOperatore(Operatore op, String newNome, String newCognome, String newEmail, String newPassword) throws DatabaseException{
       if(op == null || !super.elementi.containsKey(op.getTokenAccount())){
           return false;
       }
       
        Operatore newOperatore = super.elementi.get(op.getTokenAccount());
        
        if(!StringUtils.isBlank(newNome)){
            newOperatore.setNome(newNome);
        }
        
        if(!StringUtils.isBlank(newCognome)){
            newOperatore.setCognome(newCognome);
        }
        
        if(!StringUtils.isBlank(newEmail)){
            newOperatore.setEmail(newEmail);
        }
         
        if(!StringUtils.isBlank(newPassword)){
            newOperatore.setPassword(newPassword);
        }
        
        super.repository.aggiorna(newOperatore);
        return true;
   }
   
   public Operatore scaricaOperatore(String email) throws DatabaseException{
       String[] campi = {"email"};
       String[] valori = {email};
       List<Operatore> result = repository.scaricaConFiltro(campi, valori);
       if(result.size()>1){
           throw new IllegalArgumentException("Duplicati nel database");
       }
       return result.isEmpty() ? null : result.get(0);
       
   }
    
}

    
    
    
    
    
