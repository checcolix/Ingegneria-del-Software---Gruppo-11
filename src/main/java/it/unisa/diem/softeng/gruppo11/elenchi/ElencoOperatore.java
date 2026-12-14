/**
 * @file ElencoOperatore.java
 * @brief Definisce la collezione gestita degli operatori di segreteria.
 *
 * Questo file contiene l'implementazione della classe ElencoOperatore, che specializza
 * la classe astratta Elenco<Operatore> per gestire l'insieme degli operatori in memoria
 * sincronizzandolo con il meccanismo di persistenza tramite Repository<Operatore>.
 *
 * @author Alessio Bruno
 * @date 13 Dicembre 2026
 * @version 2.0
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
 * @brief Specializzazione di Elenco che modella una collezione di operatori gestita tramite repository.
 *
 * La classe ElencoOperatore definisce una struttura dedicata alla gestione degli oggetti Operatore,
 * consentendo di aggiungere, modificare, eliminare e ricercare gli operatori registrati nel sistema.
 *
 * Interagisce con il meccanismo di persistenza esclusivamente attraverso il riferimento
 * all'interfaccia Repository<Operatore>, mantenendo la logica applicativa separata dai
 * dettagli di memorizzazione.
 *
 * @invariant L'elenco in memoria (RunTime) e quello memorizzato nella Repository restano
 *            coerenti dopo ogni operazione di aggiunta, modifica ed eliminazione.
 *
 * @see Elenco
 * @see Operatore
 * @see Repository
 */
public class ElencoOperatore extends Elenco<Operatore> {

    /**
     * @brief Costruisce un elenco di operatori collegato alla repository indicata.
     *
     * Inizializza la collezione interna e associa l'istanza di Repository<Operatore>
     * che verrà utilizzata per tutte le operazioni di persistenza.
     *
     * @pre  repository non è null.
     * @param[in] repository interfaccia verso il meccanismo di persistenza degli operatori
     * @post L'elenco è inizializzato e collegato alla repository indicata.
     */
    public ElencoOperatore(Repository<Operatore> repository) {
        super(repository);
    }

    /**
     * @brief Aggiunge un operatore all'elenco in memoria e alla repository.
     *
     * Inserisce l'operatore nella mappa interna indicizzandolo tramite il suo token
     * identificativo; se non era già presente un operatore con lo stesso token,
     * procede al salvataggio nella repository persistente.
     *
     * @pre  elemento non è null e il suo tokenAccount non è null.
     * @param[in] elemento operatore da aggiungere all'elenco e alla persistenza
     * @post Se non era già presente, l'operatore viene aggiunto sia all'elenco in memoria
     *       sia alla repository.
     * @throws DatabaseException se il salvataggio nella repository fallisce
     */
    @Override
    public void aggiungi(Operatore elemento) throws DatabaseException {
        if (super.elementi.putIfAbsent(elemento.getTokenAccount(), elemento) == null) {
            repository.salva(elemento);
        }
    }

    /**
     * @brief Elimina un operatore dall'elenco in memoria e dalla repository.
     *
     * Rimuove l'operatore dalla collezione in memoria identificandolo tramite il suo
     * token account e ne richiede l'eliminazione nella repository.
     *
     * @pre  elemento non è null.
     * @param[in] elemento operatore da eliminare dall'elenco e dalla persistenza
     * @post L'operatore viene rimosso dall'elenco in memoria ed eliminato dalla repository.
     * @throws DatabaseException se l'eliminazione nella repository fallisce
     */
    @Override
    public void elimina(Operatore elemento) throws DatabaseException {
        super.elementi.remove(elemento.getTokenAccount());
        repository.elimina(elemento);
    }

    /**
     * @brief Restituisce tutti gli operatori attualmente presenti nell'elenco in memoria.
     *
     * Crea e restituisce una nuova lista contenente gli oggetti Operatore presenti
     * nella collezione interna al momento dell'invocazione.
     *
     * @post L'elenco interno non viene modificato.
     * @return una nuova lista popolata con gli operatori presenti in memoria
     */
    @Override
    public List<Operatore> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }

    /**
     * @brief Modifica i dati di un operatore presente nell'elenco e aggiorna la persistenza.
     *
     * Aggiorna nome, cognome, email e password dell'operatore corrispondente al token
     * di quello passato come parametro, ignorando eventuali campi null o composti da soli
     * spazi. Il token dell'account non viene modificato perché identifica univocamente
     * l'operatore.
     *
     * @pre  op non è null.
     * @param[in] op          operatore da modificare, già presente nell'elenco
     * @param[in] newNome     nuovo nome dell'operatore (ignorato se null o vuoto)
     * @param[in] newCognome  nuovo cognome dell'operatore (ignorato se null o vuoto)
     * @param[in] newEmail    nuova email dell'operatore (ignorata se null o vuoto)
     * @param[in] newPassword nuova password dell'operatore (ignorata se null o vuoto)
     * @post Se l'operatore appartiene all'elenco, i suoi dati sono aggiornati sia nell'elenco
     *       in memoria sia nella repository. Altrimenti nessun dato viene modificato.
     * @return true se l'operatore esiste nell'elenco ed è stato modificato, false altrimenti
     * @throws DatabaseException se l'aggiornamento nella repository fallisce
     */
    public boolean modificaOperatore(Operatore op, String newNome, String newCognome, String newEmail, String newPassword) throws DatabaseException {
        if (op == null || !super.elementi.containsKey(op.getTokenAccount())) {
            return false;
        }

        Operatore newOperatore = super.elementi.get(op.getTokenAccount());

        if (!StringUtils.isBlank(newNome)) {
            newOperatore.setNome(newNome);
        }

        if (!StringUtils.isBlank(newCognome)) {
            newOperatore.setCognome(newCognome);
        }

        if (!StringUtils.isBlank(newEmail)) {
            newOperatore.setEmail(newEmail);
        }

        if (!StringUtils.isBlank(newPassword)) {
            newOperatore.setPassword(newPassword);
        }

        super.repository.aggiorna(newOperatore);
        return true;
    }

    /**
     * @brief Scarica dalla repository l'operatore corrispondente all'email indicata.
     *
     * Interroga il meccanismo di persistenza filtrando per il campo email e verifica
     * l'unicità del risultato restituito. Se non viene trovata alcuna corrispondenza
     * restituisce null.
     *
     * @pre  repository non è null.
     * @param[in] email indirizzo email dell'operatore da ricercare
     * @post L'elenco in memoria non viene modificato.
     * @return l'operatore corrispondente all'email indicata, oppure null se non trovato
     * @throws IllegalArgumentException se nel database risultano più operatori con la stessa email
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public Operatore scaricaOperatore(String email) throws DatabaseException {
        String[] campi = {"email"};
        String[] valori = {email};
        List<Operatore> result = repository.scaricaConFiltro(campi, valori);
        if (result.size() > 1) {
            throw new IllegalArgumentException("Duplicati nel database");
        }
        return result.isEmpty() ? null : result.get(0);
    }
}