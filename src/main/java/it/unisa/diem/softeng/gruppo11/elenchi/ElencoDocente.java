/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang3.StringUtils;
/**
 *
 * @author sebastiano
 * @brief Specializzazione di Elenco che modella una collezione di docenti.
 *
 * Interagisce con il meccanismo di persistenza solo attraverso il riferimento
 * all'interfaccia Repository<Docente>.
 * La classe in oggetto dipende solo da quest'ultima, rilanciando la responsabilità
 * dell'implementazione alle classi che la implementano .
 *
 * @invariant L'elenco di RunTime e quello memorizzato nella Repository restano coerenti
 *            dopo ogni operazione di aggiunta e di eliminazione.
 */
public class ElencoDocente extends Elenco<Docente>{
    
    /**
    * @brief Costruisce un elenco di docenti collegato alla repository indicata.
    *
    * @pre  repository non è null.
    * @post L'elenco è collegato alla repository e interagisce con la persistenza esclusivamente attraverso di essa.
    *
    * @param[in] repository interfaccia verso il meccanismo di persistenza dei docenti
    */
    public ElencoDocente(Repository<Docente> repository){
        super(repository);
    
    }
    
    /**
     * 
     * @param elemento 
     * @brief aggiunge un docente all'elenco al RunTime e alla repository ai fini della memorizzazione
     * @post il docente viene aggiunto all'elenco esterno e all'elenco interno
     */
    @Override
    public void aggiungi(Docente elemento) throws DatabaseException {
        if(super.elementi.putIfAbsent(elemento.getEmail(), elemento) == null && elemento.getEliminato()==false){
            repository.salva(elemento);
        }
    }
    
    /**
     * 
     * @param elemento 
     * @brief elimina il docente dall'elenco al RunTime e dalla repository ai fini della memorizzazione
     * @post il docente viene eliminato dall'elenco esterno e dall'elenco interno
     */
    @Override
    public void elimina(Docente elemento) throws DatabaseException {
        super.elementi.remove(elemento.getEmail());
        elemento.setEliminato();
        repository.elimina(elemento);
    }
    
    /**
     * @brief popola la lista con i docenti ottenuti fin ora (cache) mediante l'interfaccia repository
     * @return la lista popolata con i docenti ottenuti dall'interfaccia repository
     *
     */
    @Override
    public List<Docente> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }
    
    /**
    * @brief Cerca i docenti che soddisfano tutti i criteri indicati; un criterio null viene ignorato.
    *
    * Se tutti i criteri sono null vengono restituiti tutti i docenti.
    *
    * @param[in] cognome cognome da cercare
    * @param[in] email   email istituzionale da cercare
    * @post gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo
    * @return i docenti trovati, ordinati per cognome e nome; lista vuota se nessuno
    */
   public List<Docente> cerca(String cognome, String email, String dipartimento) throws DatabaseException{
        String[] filtri = {"cognome", "email", "dipartimento"};
        String[] valori = {cognome, email, dipartimento}; 
        List<Docente> filtrati = super.repository.scaricaConFiltro(filtri, valori);
         for(Docente d : filtrati)
            super.elementi.putIfAbsent(d.getEmail(), d);
        return filtrati;
   }
       
    
    
    /**
    * @brief Modifica nome, cognome e dipartimento di un docente presente nell'elenco.
    *
    * L'email non viene modificata perché identifica univocamente il docente.
    *
    * @pre  d non è null e i nuovi valori non sono null.
    * @post Se il docente appartiene all'elenco, i suoi dati sono aggiornati sia nell'elenco
    *       di RunTime sia nella Repository, così la persistenza resta sempre coerente.
    *       Altrimenti nessun dato viene modificato.
    *
    * @param[in] d               docente da modificare, già presente nell'elenco
    * @param[in] newName         nuovo nome del docente
    * @param[in] newCognome      nuovo cognome del docente
    * @param[in] newDipartimento nuovo dipartimento di appartenenza del docente
    *
    * @return true se il docente esiste nell'elenco ed è stato modificato, false altrimenti
    */
    public boolean modificaDocente(Docente d, String newNome, String newCognome, String newDipartimento) throws DatabaseException{
        if(d == null || !super.elementi.containsKey(d.getEmail())){
           return false;
       }
       

       
        Docente newDocente = super.elementi.get(d.getEmail());
        if(!StringUtils.isBlank(newNome)){
            newDocente.setNome(newNome);
        }
        if(!StringUtils.isBlank(newCognome)){
            newDocente.setCognome(newCognome);
        }
        if(!StringUtils.isBlank(newDipartimento)){
            newDocente.setDipartimento(newDipartimento);
        }
        
        // inserire metodo di modifica invece che salvataggio
        super.repository.aggiorna(newDocente);
        return true;
    }
    
    /**
     * @brief dato un docente esistente aggiunge il corso ai suoi corsi sostenuti
     * @pre Docente d è diverso da null ed esiste nell'elenco
     * @post il corso è aggiunto alla lista dei corsi sostenuti dal docente
     *
     */
    public void aggiungiCorsoDocente(Docente d, String corso){
        if(d==null){
            throw new NullPointerException("Il docente passato è null");
        }
        if (d.getCorsiSostenuti()==null){
            d.setCorsiSostenuti(new ArrayList<>());
        }
        d.getCorsiSostenuti().add(corso);
    }
    
    /**
    * @brief Rimuove un corso dall'elenco dei corsi sostenuti da un docente.
    *
    * Se il docente non ha una lista di corsi, il metodo non fa nulla. Se il corso
    * non è presente nella lista, la lista resta invariata.
    *
    * @param d     docente a cui rimuovere il corso
    * @param corso nome del corso da rimuovere
    *
    * @pre d è diverso da null
    * @post se il corso era presente, non fa più parte dei corsi sostenuti da d
    * @post se il corso non era presente, i corsi di d restano invariati
    *
    * @throws NullPointerException se d è null
    */
    public void rimuoviCorsoDocente(Docente d, String corso){
        if(d==null){
            throw new NullPointerException("Il docente passato è null");
        }
        if (d.getCorsiSostenuti()==null){
            return;
        }
        d.getCorsiSostenuti().remove(corso);
    }
    
    /**
    * @brief Sostituisce un corso sostenuto da un docente con un nuovo nome.
    *
    * Il corso nella posizione indicata viene rimpiazzato da quello nuovo, poi
    * il docente aggiornato viene salvato nel repository. In caso di errore del
    * database l'eccezione viene registrata nel log e non viene propagata.
    *
    * @param d     docente a cui modificare il corso
    * @param corso nuovo nome del corso che prende il posto del vecchio
    * @param index posizione, nella lista dei corsi del docente, del corso da sostituire
    *
    * @pre d è diverso da null ed esiste nell'elenco
    * @pre corso è diverso da null
    * @pre 0 <= index < d.getCorsiSostenuti().size()
    * @post il corso in posizione index è stato sostituito da corso
    * @post la dimensione della lista dei corsi del docente è invariata
    */
    public void modificaCorsoDocente(Docente d, String corso, int index){
        List<String> listaCorsi = d.getCorsiSostenuti();
            try {
                listaCorsi.set(index, corso);
                repository.aggiorna(d);
            } catch (DatabaseException ex) {
                Logger.getLogger(ElencoDocente.class.getName()).log(Level.SEVERE, null, ex);
            }
    }
    
    
    /**
     * @brief popola la lista con TUTTI i docenti memorizzati, mediante l'interfaccia repository
     * @return la lista popolata con i docenti ottenuti dall'interfaccia repository
     *
     */
    public List<Docente> getElementiTutti() throws DatabaseException {
        for (Docente d : repository.scaricaTutti()){
           super.elementi.putIfAbsent(d.getEmail(), d);
        }
        return getElementi();
    }
    
}
