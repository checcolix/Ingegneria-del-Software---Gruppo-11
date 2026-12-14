/**
 * @file ElencoAula.java
 * @brief Definisce la collezione gestita delle aule dell'ateneo.
 *
 * Questo file contiene l'implementazione della classe ElencoAula, che specializza
 * la classe astratta Elenco<Aula> per gestire l'insieme delle aule in memoria
 * sincronizzandolo con il meccanismo di persistenza tramite Repository<Aula>.
 *
 * @author Alessio Bruno
 * @date 13 Dicembre 2026
 * @version 2.0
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
 * @brief Specializzazione di Elenco che modella una collezione di aule gestita tramite repository.
 *
 * La classe ElencoAula definisce una struttura dedicata alla gestione degli oggetti Aula,
 * consentendo di aggiungere, modificare, eliminare e ricercare le aule in base a diversi
 * criteri di filtro.
 *
 * Interagisce con il meccanismo di persistenza esclusivamente attraverso il riferimento
 * all'interfaccia Repository<Aula>, mantenendo la logica applicativa separata dai
 * dettagli di memorizzazione.
 *
 * @invariant L'elenco in memoria (RunTime) e quello memorizzato nella Repository restano
 *            coerenti dopo ogni operazione di aggiunta, modifica ed eliminazione.
 *
 * @see Elenco
 * @see Aula
 * @see Repository
 */
public class ElencoAula extends Elenco<Aula> {

    /**
     * @brief Costruisce un elenco di aule collegato alla repository indicata.
     *
     * Inizializza la collezione interna e associa l'istanza di Repository<Aula>
     * che verrà utilizzata per tutte le operazioni di persistenza.
     *
     * @pre  repository non è null.
     * @param[in] repository interfaccia verso il meccanismo di persistenza delle aule
     * @post L'elenco è inizializzato e collegato alla repository indicata.
     */
    public ElencoAula(Repository<Aula> repository) {
        super(repository);
    }

    /**
     * @brief Cerca le aule che soddisfano tutti i criteri indicati.
     *
     * Inoltra la richiesta di ricerca filtrata alla repository passando i criteri
     * relativi a nome, codice, capienza ed elettrificazione; i parametri valorizzati
     * a null vengono ignorati dal filtro. Le aule restituite vengono inoltre
     * memorizzate nella cache in memoria se non già presenti.
     *
     * @pre  repository non è null.
     * @param[in] aulaNome      testo da cercare nel nome dell'aula (può essere null)
     * @param[in] codice        codice identificativo dell'aula (può essere null)
     * @param[in] capienza      capienza minima richiesta (può essere null)
     * @param[in] elettrificata presenza di elettrificazione richiesta (può essere null)
     * @post Gli elementi trovati vengono inseriti anche nell'elenco in memoria su cui è invocato il metodo.
     * @return la lista delle aule che soddisfano i criteri indicati, lista vuota se nessuna corrisponde
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Aula> cerca(String aulaNome, String codice, Integer capienza, Boolean elettrificata) throws DatabaseException {
        String[] filtri = {"nome", "codice", "capienza", "elettrificata"};
        String[] valori = {aulaNome, codice, capienza == null ? null : String.valueOf(capienza), elettrificata == null ? null : String.valueOf(elettrificata)};
        List<Aula> filtrate = super.repository.scaricaConFiltro(filtri, valori);
        for (Aula a : filtrate)
            super.elementi.putIfAbsent(a.getCodice(), a);
        return filtrate;
    }

    /**
     * @brief Cerca le aule disponibili in una determinata data e fascia oraria.
     *
     * Un'aula è considerata disponibile se non esiste alcuna prenotazione la cui fascia
     * si sovrappone a quella richiesta; una fascia che inizia nell'istante in cui un'altra
     * termina non è considerata in sovrapposizione. Operazione attualmente non implementata
     * in questa classe.
     *
     * @pre  dataOraInizio e dataOraFine non sono null.
     * @pre  dataOraInizio precede dataOraFine.
     * @param[in] dataOraInizio data e ora di inizio della fascia richiesta
     * @param[in] dataOraFine   data e ora di fine della fascia richiesta
     * @post Gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo.
     * @return la lista delle aule disponibili, lista vuota se nessuna
     * @throws UnsupportedOperationException poiché l'operazione non è attualmente supportata
     */
    public List<Aula> cercaDisponibili(LocalDateTime dataOraInizio, LocalDateTime dataOraFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Aggiunge un'aula all'elenco in memoria e alla repository.
     *
     * Inserisce l'aula nella mappa interna indicizzandola tramite il suo codice;
     * se non era già presente un'aula con lo stesso codice, procede al salvataggio
     * nella repository persistente.
     *
     * @pre  elemento non è null e il suo codice non è null.
     * @param[in] elemento aula da aggiungere all'elenco e alla persistenza
     * @post Se non era già presente, l'aula viene aggiunta sia all'elenco in memoria sia alla repository.
     * @throws DatabaseException se il salvataggio nella repository fallisce
     */
    @Override
    public void aggiungi(Aula elemento) throws DatabaseException {
        if (super.elementi.putIfAbsent(elemento.getCodice(), elemento) == null) {
            repository.salva(elemento);
        }
    }

    /**
     * @brief Elimina un'aula dall'elenco in memoria e dalla repository.
     *
     * Rimuove l'aula dalla collezione in memoria, ne imposta lo stato di
     * disponibilità a false e ne richiede l'eliminazione nella repository.
     *
     * @pre  elemento non è null.
     * @param[in] elemento aula da eliminare dall'elenco e dalla persistenza
     * @post L'aula viene rimossa dall'elenco in memoria, contrassegnata come non disponibile ed eliminata dalla repository.
     * @throws DatabaseException se l'eliminazione nella repository fallisce
     */
    @Override
    public void elimina(Aula elemento) throws DatabaseException {
        super.elementi.remove(elemento.getCodice());
        elemento.setDisponibile(false);
        repository.elimina(elemento);
    }

    /**
     * @brief Restituisce tutte le aule attualmente presenti nell'elenco in memoria.
     *
     * Crea e restituisce una nuova lista contenente gli oggetti Aula presenti
     * nella collezione interna al momento dell'invocazione.
     *
     * @post L'elenco interno non viene modificato.
     * @return una nuova lista popolata con le aule presenti in memoria
     */
    @Override
    public List<Aula> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }

    /**
     * @brief Modifica i dati di un'aula presente nell'elenco e aggiorna la persistenza.
     *
     * Aggiorna nome, edificio, piano, capienza e stato di elettrificazione dell'aula
     * corrispondente al codice di quella passata come parametro, ignorando eventuali
     * campi opzionali null o stringhe vuote. Il codice dell'aula non viene modificato
     * perché la identifica univocamente.
     *
     * @pre  a non è null; se newCapienza non è null, deve essere maggiore di 0.
     * @param[in] a                   aula da modificare, già presente nell'elenco
     * @param[in] newNome             nuovo nome dell'aula (ignorato se null o vuoto)
     * @param[in] newEdificio         nuovo edificio in cui si trova l'aula (ignorato se null o vuoto)
     * @param[in] newPiano            nuovo piano dell'aula (ignorato se null)
     * @param[in] newCapienza         nuova capienza massima dell'aula (deve essere > 0 se non null)
     * @param[in] newElettrificazione nuovo stato di elettrificazione dell'aula
     * @post Se l'aula appartiene all'elenco e i valori sono validi, i suoi dati sono aggiornati
     *       sia nell'elenco in memoria sia nella repository. Altrimenti nessun dato viene modificato.
     * @return true se l'aula esiste nell'elenco ed è stata modificata, false altrimenti
     * @throws DatabaseException se l'aggiornamento nella repository fallisce
     */
    public boolean modificaAula(Aula a, String newNome, String newEdificio, Integer newPiano, Integer newCapienza, boolean newElettrificazione) throws DatabaseException {
        if (a == null || !super.elementi.containsKey(a.getCodice())) {
            return false;
        }

        if (newCapienza != null && newCapienza <= 0) {
            return false;
        }

        Aula newAula = super.elementi.get(a.getCodice());

        if (!StringUtils.isBlank(newNome)) {
            newAula.setNome(newNome);
        }

        if (!StringUtils.isBlank(newEdificio)) {
            newAula.setEdificio(newEdificio);
        }

        if (newPiano != null) {
            newAula.setPiano(newPiano);
        }

        if (newCapienza != null) {
            newAula.setCapienza(newCapienza);
        }

        newAula.setElettrificata(newElettrificazione);

        super.repository.aggiorna(newAula);
        return true;
    }

    /**
     * @brief Scarica tutte le aule memorizzate nella repository e le carica nell'elenco in memoria.
     *
     * Recupera l'intero elenco delle aule dal meccanismo di persistenza, inserisce
     * nell'elenco interno quelle non ancora presenti e restituisce la lista completa.
     *
     * @pre  repository non è null.
     * @post Tutte le aule presenti nella repository risultano inserite anche nell'elenco in memoria.
     * @return la lista completa delle aule ottenute dalla repository
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Aula> getElementiTutti() throws DatabaseException {
        for (Aula a : repository.scaricaTutti()) {
            super.elementi.putIfAbsent(a.getCodice(), a);
        }
        return getElementi();
    }
}