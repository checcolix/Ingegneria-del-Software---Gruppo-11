/**
 * @file ElencoDocente.java
 * @brief Definisce la collezione gestita dei docenti dell'ateneo.
 *
 * Questo file contiene l'implementazione della classe ElencoDocente, che specializza
 * la classe astratta Elenco<Docente> per gestire l'insieme dei docenti in memoria
 * sincronizzandolo con il meccanismo di persistenza tramite Repository<Docente>.
 *
 * @author Alessio Bruno
 * @date 14 Dicembre 2026
 * @version 1.1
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
 * @brief Specializzazione di Elenco che modella una collezione di docenti gestita tramite repository.
 *
 * La classe ElencoDocente definisce una struttura dedicata alla gestione degli oggetti Docente,
 * consentendo di aggiungere, modificare, eliminare e ricercare i docenti in base a diversi
 * criteri di filtro, oltre a gestire l'elenco dei corsi da essi sostenuti.
 *
 * Interagisce con il meccanismo di persistenza esclusivamente attraverso il riferimento
 * all'interfaccia Repository<Docente>, mantenendo la logica applicativa separata dai
 * dettagli di memorizzazione.
 *
 * @invariant L'elenco in memoria (RunTime) e quello memorizzato nella Repository restano
 *            coerenti dopo ogni operazione di aggiunta, modifica ed eliminazione.
 *
 * @see Elenco
 * @see Docente
 * @see Repository
 */
public class ElencoDocente extends Elenco<Docente> {

    /**
     * @brief Costruisce un elenco di docenti collegato alla repository indicata.
     *
     * Inizializza la collezione interna e associa l'istanza di Repository<Docente>
     * che verrà utilizzata per tutte le operazioni di persistenza.
     *
     * @pre  repository non è null.
     * @param[in] repository interfaccia verso il meccanismo di persistenza dei docenti
     * @post L'elenco è inizializzato e collegato alla repository indicata.
     */
    public ElencoDocente(Repository<Docente> repository) {
        super(repository);
    }

    /**
     * @brief Aggiunge un docente all'elenco in memoria e alla repository.
     *
     * Inserisce il docente nella mappa interna indicizzandolo tramite la sua email
     * istituzionale; se non era già presente e non risulta contrassegnato come
     * eliminato, procede al salvataggio nella repository persistente.
     *
     * @pre  elemento non è null e la sua email non è null.
     * @param[in] elemento docente da aggiungere all'elenco e alla persistenza
     * @post Se non era già presente e non è eliminato, il docente viene aggiunto sia
     *       all'elenco in memoria sia alla repository.
     * @throws DatabaseException se il salvataggio nella repository fallisce
     */
    @Override
    public void aggiungi(Docente elemento) throws DatabaseException {
        if (super.elementi.putIfAbsent(elemento.getEmail(), elemento) == null && elemento.getEliminato() == false) {
            repository.salva(elemento);
        }
    }

    /**
     * @brief Elimina un docente dall'elenco in memoria e dalla repository.
     *
     * Rimuove il docente dalla collezione in memoria, ne imposta il flag di
     * eliminazione logica e ne richiede l'eliminazione nella repository.
     *
     * @pre  elemento non è null.
     * @param[in] elemento docente da eliminare dall'elenco e dalla persistenza
     * @post Il docente viene rimosso dall'elenco in memoria, contrassegnato come
     *       eliminato ed eliminato dalla repository.
     * @throws DatabaseException se l'eliminazione nella repository fallisce
     */
    @Override
    public void elimina(Docente elemento) throws DatabaseException {
        super.elementi.remove(elemento.getEmail());
        elemento.setEliminato();
        repository.elimina(elemento);
    }

    /**
     * @brief Restituisce tutti i docenti attualmente presenti nell'elenco in memoria.
     *
     * Crea e restituisce una nuova lista contenente gli oggetti Docente presenti
     * nella cache interna al momento dell'invocazione.
     *
     * @post L'elenco interno non viene modificato.
     * @return una nuova lista popolata con i docenti presenti in memoria
     */
    @Override
    public List<Docente> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }

    /**
     * @brief Cerca i docenti che soddisfano tutti i criteri indicati.
     *
     * Inoltra la richiesta di ricerca filtrata alla repository passando i criteri
     * relativi a cognome, email e dipartimento; i parametri valorizzati a null
     * vengono ignorati dal filtro. I docenti restituiti vengono inoltre
     * memorizzati nella cache in memoria se non già presenti.
     *
     * @pre  repository non è null.
     * @param[in] cognome      cognome o sottostringa da cercare (può essere null)
     * @param[in] email        email istituzionale o sottostringa da cercare (può essere null)
     * @param[in] dipartimento dipartimento o sottostringa da cercare (può essere null)
     * @post Gli elementi trovati vengono inseriti anche nell'elenco in memoria su cui è invocato il metodo.
     * @return la lista dei docenti che soddisfano i criteri indicati, ordinati per cognome e nome; lista vuota se nessuno corrisponde
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Docente> cerca(String cognome, String email, String dipartimento) throws DatabaseException {
        String[] filtri = {"cognome", "email", "dipartimento"};
        String[] valori = {cognome, email, dipartimento};
        List<Docente> filtrati = super.repository.scaricaConFiltro(filtri, valori);
        for (Docente d : filtrati)
            super.elementi.putIfAbsent(d.getEmail(), d);
        return filtrati;
    }

    /**
     * @brief Modifica i dati di un docente presente nell'elenco e aggiorna la persistenza.
     *
     * Aggiorna nome, cognome e dipartimento del docente corrispondente all'email di
     * quello passato come parametro, ignorando eventuali campi opzionali null o stringhe
     * vuote. L'email non viene modificata perché identifica univocamente il docente.
     *
     * @pre  d non è null.
     * @param[in] d               docente da modificare, già presente nell'elenco
     * @param[in] newNome         nuovo nome del docente (ignorato se null o vuoto)
     * @param[in] newCognome      nuovo cognome del docente (ignorato se null o vuoto)
     * @param[in] newDipartimento nuovo dipartimento di appartenenza del docente (ignorato se null o vuoto)
     * @post Se il docente appartiene all'elenco, i suoi dati sono aggiornati sia nell'elenco
     *       in memoria sia nella repository. Altrimenti nessun dato viene modificato.
     * @return true se il docente esiste nell'elenco ed è stato modificato, false altrimenti
     * @throws DatabaseException se l'aggiornamento nella repository fallisce
     */
    public boolean modificaDocente(Docente d, String newNome, String newCognome, String newDipartimento) throws DatabaseException {
        if (d == null || !super.elementi.containsKey(d.getEmail())) {
            return false;
        }

        Docente newDocente = super.elementi.get(d.getEmail());
        if (!StringUtils.isBlank(newNome)) {
            newDocente.setNome(newNome);
        }
        if (!StringUtils.isBlank(newCognome)) {
            newDocente.setCognome(newCognome);
        }
        if (!StringUtils.isBlank(newDipartimento)) {
            newDocente.setDipartimento(newDipartimento);
        }

        super.repository.aggiorna(newDocente);
        return true;
    }

    /**
     * @brief Aggiunge un corso all'elenco dei corsi sostenuti da un docente.
     *
     * Se la lista dei corsi sostenuti dal docente non è ancora inizializzata (null),
     * viene creata una nuova lista vuota prima di inserirvi il corso indicato.
     *
     * @pre  d è diverso da null ed esiste nell'elenco.
     * @param[in] d     docente a cui aggiungere il corso
     * @param[in] corso denominazione del corso da aggiungere
     * @post Il corso indicato risulta inserito nella lista dei corsi sostenuti da d.
     * @throws NullPointerException se d è null
     */
    public void aggiungiCorsoDocente(Docente d, String corso) {
        if (d == null) {
            throw new NullPointerException("Il docente passato è null");
        }
        if (d.getCorsiSostenuti() == null) {
            d.setCorsiSostenuti(new ArrayList<>());
        }
        d.getCorsiSostenuti().add(corso);
    }

    /**
     * @brief Rimuove un corso dall'elenco dei corsi sostenuti da un docente.
     *
     * Se il docente non ha una lista di corsi inizializzata, il metodo termina senza
     * effettuare modifiche. Se il corso non è presente nella lista, quest'ultima
     * resta invariata.
     *
     * @pre  d è diverso da null.
     * @param[in] d     docente a cui rimuovere il corso
     * @param[in] corso denominazione del corso da rimuovere
     * @post Se il corso era presente, non fa più parte dei corsi sostenuti da d;
     *       altrimenti i corsi di d restano invariati.
     * @throws NullPointerException se d è null
     */
    public void rimuoviCorsoDocente(Docente d, String corso) {
        if (d == null) {
            throw new NullPointerException("Il docente passato è null");
        }
        if (d.getCorsiSostenuti() == null) {
            return;
        }
        d.getCorsiSostenuti().remove(corso);
    }

    /**
     * @brief Sostituisce un corso sostenuto da un docente con una nuova denominazione.
     *
     * Il corso nella posizione indicata viene rimpiazzato da quello nuovo e il docente
     * aggiornato viene salvato nella repository. In caso di errore del database
     * l'eccezione viene catturata, registrata nel log e non propagata.
     *
     * @pre  d è diverso da null ed esiste nell'elenco.
     * @pre  corso è diverso da null.
     * @pre  0 <= index < d.getCorsiSostenuti().size().
     * @param[in] d     docente a cui modificare il corso
     * @param[in] corso nuova denominazione del corso che sostituisce la precedente
     * @param[in] index posizione nella lista dei corsi del docente del corso da sostituire
     * @post Il corso in posizione index è sostituito da corso e la dimensione della lista resta invariata.
     */
    public void modificaCorsoDocente(Docente d, String corso, int index) {
        List<String> listaCorsi = d.getCorsiSostenuti();
        try {
            listaCorsi.set(index, corso);
            repository.aggiorna(d);
        } catch (DatabaseException ex) {
            Logger.getLogger(ElencoDocente.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * @brief Scarica tutti i docenti memorizzati nella repository e li carica nell'elenco in memoria.
     *
     * Recupera l'intero elenco dei docenti dal meccanismo di persistenza, inserisce
     * nell'elenco interno quelli non ancora presenti e restituisce la lista completa.
     *
     * @pre  repository non è null.
     * @post Tutti i docenti presenti nella repository risultano inseriti anche nell'elenco in memoria.
     * @return la lista completa dei docenti ottenuti dalla repository
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Docente> getElementiTutti() throws DatabaseException {
        for (Docente d : repository.scaricaTutti()) {
            super.elementi.putIfAbsent(d.getEmail(), d);
        }
        return getElementi();
    }
}