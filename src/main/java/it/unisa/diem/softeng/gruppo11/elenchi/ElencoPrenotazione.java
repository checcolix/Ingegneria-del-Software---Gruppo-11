/**
 * @file ElencoPrenotazione.java
 * @brief Definisce la collezione gestita delle prenotazioni delle aule.
 *
 * Questo file contiene l'implementazione della classe ElencoPrenotazione, che specializza
 * la classe astratta Elenco<Prenotazione> per gestire l'insieme delle prenotazioni in memoria
 * sincronizzandolo con il meccanismo di persistenza tramite Repository<Prenotazione>.
 *
 * @author Alessio Bruno
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.elenchi;

import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Specializzazione di Elenco che modella una collezione di prenotazioni gestita tramite repository.
 *
 * La classe ElencoPrenotazione definisce una struttura dedicata alla gestione degli oggetti
 * Prenotazione, consentendo di aggiungere, modificare, eliminare e ricercare le prenotazioni
 * in base a molteplici criteri di filtro, verificando il rispetto dei vincoli temporali
 * e di disponibilità di aule e docenti.
 *
 * Interagisce con il meccanismo di persistenza esclusivamente attraverso il riferimento
 * all'interfaccia Repository<Prenotazione>, mantenendo la logica applicativa separata dai
 * dettagli di memorizzazione.
 *
 * @invariant L'elenco in memoria (RunTime) e quello memorizzato nella Repository restano
 *            coerenti dopo ogni operazione di aggiunta, modifica ed eliminazione.
 *
 * @see Elenco
 * @see Prenotazione
 * @see Repository
 */
public class ElencoPrenotazione extends Elenco<Prenotazione> {

    /**
     * @brief Costruisce un elenco di prenotazioni collegato alla repository indicata.
     *
     * Inizializza la collezione interna e associa l'istanza di Repository<Prenotazione>
     * che verrà utilizzata per tutte le operazioni di persistenza.
     *
     * @pre  repository non è null.
     * @param[in] repository interfaccia verso il meccanismo di persistenza delle prenotazioni
     * @post L'elenco è inizializzato e collegato alla repository indicata.
     */
    public ElencoPrenotazione(Repository<Prenotazione> repository) {
        super(repository);
    }

    /**
     * @brief Cerca le prenotazioni che soddisfano tutti i criteri indicati.
     *
     * Inoltra la richiesta di ricerca filtrata alla repository passando i criteri
     * relativi ad aula, docente, tipo di attività, denominazione, intervallo temporale
     * e identificativo di ricorrenza; i parametri valorizzati a null vengono ignorati
     * dal filtro. Le prenotazioni restituite vengono inoltre inserite o aggiornate
     * nella cache in memoria.
     *
     * @pre  repository non è null.
     * @param[in] aulaCodice    codice dell'aula prenotata (può essere null)
     * @param[in] docenteEmail  email istituzionale del docente responsabile (può essere null)
     * @param[in] tipoAttivita  tipo di attività didattica o istituzionale (può essere null)
     * @param[in] denominazione testo o sottostringa da cercare nella denominazione dell'attività (può essere null)
     * @param[in] dataOraInizio limite temporale iniziale della ricerca (può essere null)
     * @param[in] dataOraFine   limite temporale finale della ricerca (può essere null)
     * @param[in] id_ricorrenza identificativo della serie ricorrente (può essere null)
     * @post Gli elementi trovati vengono inseriti anche nell'elenco in memoria su cui è invocato il metodo.
     * @return la lista delle prenotazioni che soddisfano i criteri indicati, ordinate per data e ora; lista vuota se nessuna corrisponde
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Prenotazione> cerca(String aulaCodice, String docenteEmail, String tipoAttivita,
            String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, String id_ricorrenza) throws DatabaseException {

        String[] filtri = {"aula_codice", "docente_email", "tipo_attivita", "denominazione_attivita", "data_ora_inizio", "data_ora_fine", "id_ricorrenza"};
        String[] valori = {
            aulaCodice,
            docenteEmail,
            tipoAttivita != null ? tipoAttivita : null,
            denominazione,
            dataOraInizio != null ? dataOraInizio.toString() : null,
            dataOraFine != null ? dataOraFine.toString() : null,
            id_ricorrenza != null ? id_ricorrenza : null
        };
        List<Prenotazione> filtrati = super.repository.scaricaConFiltro(filtri, valori);
        for (Prenotazione p : filtrati)
            super.elementi.put(p.getId(), p);
        return filtrati;
    }

    /**
     * @brief Aggiunge una prenotazione all'elenco in memoria e alla repository.
     *
     * Inserisce la prenotazione nella mappa interna indicizzandola tramite il suo
     * identificativo univoco; se non era già presente una prenotazione con lo stesso id,
     * procede al salvataggio nella repository persistente.
     *
     * @pre  elemento non è null e il suo id non è null.
     * @param[in] elemento prenotazione da aggiungere all'elenco e alla persistenza
     * @post Se non era già presente, la prenotazione viene aggiunta sia all'elenco in memoria
     *       sia alla repository.
     * @throws DatabaseException se il salvataggio nella repository fallisce
     */
    @Override
    public void aggiungi(Prenotazione elemento) throws DatabaseException {
        if (super.elementi.putIfAbsent(elemento.getId(), elemento) == null) {
            super.repository.salva(elemento);
        }
    }

    /**
     * @brief Elimina una prenotazione dall'elenco in memoria e dalla repository.
     *
     * Rimuove la prenotazione dalla collezione in memoria identificandola tramite il suo id
     * e ne richiede l'eliminazione nella repository.
     *
     * @pre  elemento non è null.
     * @param[in] elemento prenotazione da eliminare dall'elenco e dalla persistenza
     * @post La prenotazione viene rimossa dall'elenco in memoria ed eliminata dalla repository.
     * @throws DatabaseException se l'eliminazione nella repository fallisce
     */
    @Override
    public void elimina(Prenotazione elemento) throws DatabaseException {
        super.elementi.remove(elemento.getId());
        super.repository.elimina(elemento);
    }

    /**
     * @brief Restituisce tutte le prenotazioni attualmente presenti nell'elenco in memoria.
     *
     * Crea e restituisce una nuova lista contenente gli oggetti Prenotazione presenti
     * nella collezione interna al momento dell'invocazione.
     *
     * @post L'elenco interno non viene modificato.
     * @return una nuova lista (shallow copy) popolata con le prenotazioni presenti in memoria
     */
    @Override
    public List<Prenotazione> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }

    /**
     * @brief Scarica tutte le prenotazioni memorizzate nella repository e le carica nell'elenco in memoria.
     *
     * Recupera l'intero elenco delle prenotazioni dal meccanismo di persistenza, inserisce
     * nell'elenco interno quelle non ancora presenti e restituisce la lista completa.
     *
     * @pre  repository non è null.
     * @post Tutte le prenotazioni presenti nella repository risultano inserite anche nell'elenco in memoria.
     * @return la lista completa delle prenotazioni ottenute dalla repository
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public List<Prenotazione> getElementiTutti() throws DatabaseException {
        for (Prenotazione d : repository.scaricaTutti()) {
            super.elementi.putIfAbsent(d.getId(), d);
        }
        return getElementi();
    }

    /**
     * @brief Modifica i dati di una prenotazione presente nell'elenco e aggiorna la persistenza.
     *
     * Aggiorna i campi opzionali valorizzati (aula, docente, tipo di attività, denominazione,
     * data/ora di inizio e fine, token dell'operatore modificante) mantenendo invariati quelli
     * passati come null o vuoti. Prima di applicare le modifiche verifica che la data e ora
     * di fine siano successive a quelle di inizio e che né l'aula né il docente risultino
     * impegnati in altre prenotazioni nella fascia oraria risultante. L'id della prenotazione
     * non viene modificato.
     *
     * @pre  p non è null.
     * @param[in] p                         prenotazione da modificare, già presente nell'elenco
     * @param[in] newAula                   nuova aula prenotata (ignorata se null)
     * @param[in] newDocente                nuovo docente responsabile (ignorato se null)
     * @param[in] newTipoAttivita           nuovo tipo di attività (ignorato se null)
     * @param[in] newDenominazioneAttivita  nuova denominazione dell'attività (ignorata se null o vuota)
     * @param[in] newDataOraInizio          nuova data e ora di inizio (ignorata se null)
     * @param[in] newDataOraFine            nuova data e ora di fine (ignorata se null)
     * @param[in] tokenOperatoreModificante token dell'operatore che effettua la modifica (ignorato se null o vuoto)
     * @post Se la prenotazione appartiene all'elenco e i vincoli temporali e di disponibilità
     *       sono rispettati, i suoi dati sono aggiornati sia nell'elenco in memoria sia nella
     *       repository. Altrimenti nessun dato viene modificato.
     * @return true se la prenotazione esiste nell'elenco ed è stata modificata, false se non esiste o se i nuovi dati violano i vincoli
     * @throws DatabaseException se l'accesso o l'aggiornamento nella repository fallisce
     */
    public boolean modificaPrenotazione(Prenotazione p, Aula newAula, Docente newDocente, TipoAttivita newTipoAttivita, String newDenominazioneAttivita, LocalDateTime newDataOraInizio, LocalDateTime newDataOraFine, String tokenOperatoreModificante) throws DatabaseException {
        if (p == null || !super.elementi.containsKey(p.getId())) {
            return false;
        }

        Prenotazione newPrenotazione = super.elementi.get(p.getId());

        Aula aulaEffettiva = (newAula != null) ? newAula : newPrenotazione.getAula();
        Docente docenteEffettivo = (newDocente != null) ? newDocente : newPrenotazione.getDocente();
        LocalDateTime inizioEffettivo = (newDataOraInizio != null) ? newDataOraInizio : newPrenotazione.getDataOraInizio();
        LocalDateTime fineEffettiva = (newDataOraFine != null) ? newDataOraFine : newPrenotazione.getDataOraFine();

        if (!fineEffettiva.isAfter(inizioEffettivo)) {
            return false;
        }

        List<Prenotazione> esistenti = super.repository.scaricaTutti();
        for (Prenotazione prenotazione : esistenti) {
            if (prenotazione.getId().equals(p.getId())) {
                continue;
            }

            boolean sovrapposta = inizioEffettivo.isBefore(prenotazione.getDataOraFine())
                    && fineEffettiva.isAfter(prenotazione.getDataOraInizio());

            if (sovrapposta) {
                if (prenotazione.getAula().equals(aulaEffettiva) || prenotazione.getDocente().equals(docenteEffettivo)) {
                    return false;
                }
            }
        }

        if (newAula != null) {
            newPrenotazione.setAula(newAula);
        }
        if (newDocente != null) {
            newPrenotazione.setDocente(newDocente);
        }
        if (newTipoAttivita != null) {
            newPrenotazione.setTipoAttivita(newTipoAttivita);
        }
        if (!StringUtils.isEmpty(newDenominazioneAttivita)) {
            newPrenotazione.setDenominazioneAttivita(newDenominazioneAttivita.trim());
        }
        if (newDataOraInizio != null) {
            newPrenotazione.setDataOraInizio(newDataOraInizio);
        }
        if (newDataOraFine != null) {
            newPrenotazione.setDataOraFine(newDataOraFine);
        }
        if (!StringUtils.isEmpty(tokenOperatoreModificante)) {
            newPrenotazione.setTokenOperatore(tokenOperatoreModificante.trim());
        }

        super.repository.aggiorna(newPrenotazione);
        return true;
    }
}