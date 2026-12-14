/**
 * @file PrenotazioneModel.java
 * @brief Definisce il modello dati JavaFX per la gestione delle prenotazioni nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe PrenotazioneModel, che specializza
 * Model<Prenotazione, ElencoPrenotazione> per esporre alla vista le operazioni di ricerca
 * delle aule disponibili, verifica dei conflitti orari dei docenti e gestione delle
 * prenotazioni singole e ricorrenti.
 *
 * @author Sebastiano Centore
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliSearcher;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.TipoAttivita;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @brief Modello dati per la vista e la gestione delle prenotazioni.
 *
 * La classe PrenotazioneModel estende Model<Prenotazione, ElencoPrenotazione> e coordina
 * la logica applicativa relativa alle prenotazioni: interroga AuleDisponibiliSearcher
 * per individuare le aule libere in una o più fasce orarie, verifica la disponibilità
 * dei docenti, genera gli intervalli temporali per le serie ricorrenti e gestisce
 * l'aggiornamento o l'eliminazione selettiva delle occorrenze future.
 *
 * @see Model
 * @see Prenotazione
 * @see ElencoPrenotazione
 * @see AuleDisponibiliSearcher
 */
public class PrenotazioneModel extends Model<Prenotazione, ElencoPrenotazione> {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private AuleDisponibiliSearcher auleDisponibiliSearcher;

    /**
     * @brief Costruisce un nuovo modello delle prenotazioni collegato al relativo elenco e al ricercatore di aule.
     *
     * Inizializza il modello padre con l'istanza di ElencoPrenotazione fornita e memorizza
     * il riferimento ad AuleDisponibiliSearcher utilizzato per verificare la disponibilità
     * degli spazi nelle fasce orarie richieste.
     *
     * @pre  elenco e auleDisponibiliSearcher non sono null.
     * @param[in] elenco                  collezione gestita delle prenotazioni sincronizzata con il database
     * @param[in] auleDisponibiliSearcher strategia di ricerca delle aule disponibili nelle fasce orarie
     * @post Il modello è inizializzato con l'elenco delle prenotazioni e collegato ad auleDisponibiliSearcher.
     * @throws DatabaseException se l'inizializzazione del modello padre fallisce durante l'accesso al database
     */
    public PrenotazioneModel(ElencoPrenotazione elenco, AuleDisponibiliSearcher auleDisponibiliSearcher) throws DatabaseException {
        super(elenco);
        this.auleDisponibiliSearcher = auleDisponibiliSearcher;
    }

    /**
     * @brief Restituisce le aule libere in tutte le fasce orarie indicate.
     *
     * Delega ad AuleDisponibiliSearcher la ricerca delle aule che non risultano
     * occupate da alcuna prenotazione sovrapposta in nessuna delle occorrenze
     * temporali passate come parametro.
     *
     * @pre  occorrenze non è null e ogni elemento è una coppia {dataOraInizio, dataOraFine}.
     * @param[in] occorrenze lista di intervalli temporali [inizio, fine] da verificare
     * @post L'elenco e la lista osservabile del modello non vengono modificati.
     * @return la lista delle aule disponibili in tutte le occorrenze richieste, lista vuota se nessuna
     * @throws DatabaseException se l'interrogazione sul database fallisce
     */
    public List<Aula> getAuleLibere(List<LocalDateTime[]> occorrenze) throws DatabaseException {
        return auleDisponibiliSearcher.trovaAuleDisponibili(occorrenze);
    }

    /**
     * @brief Verifica che il docente non abbia altre prenotazioni sovrapposte alle fasce orarie indicate.
     *
     * Controlla ciascuna fascia oraria richiesta (singola o ricorrente) confrontandola con le
     * prenotazioni presenti nell'elenco: c'è conflitto se il docente è già assegnato a una
     * prenotazione la cui fascia oraria si sovrappone. Due fasce adiacenti (la fine di una
     * coincide con l'inizio dell'altra) non sono considerate sovrapposte.
     * Il controllo si ferma al primo conflitto trovato.
     *
     * @pre  docente e intervalli non sono null; ogni elemento di intervalli è una coppia
     *       {dataOraInizio, dataOraFine} con dataOraInizio precedente a dataOraFine.
     * @param[in] docente    docente di cui verificare la disponibilità
     * @param[in] intervalli fasce orarie richieste, ciascuna come coppia {dataOraInizio, dataOraFine}
     * @post La lista osservabile non viene modificata.
     * @return null se il docente è libero in tutte le fasce orarie; altrimenti il messaggio
     *         che descrive il primo conflitto trovato (docente, aula e fascia oraria)
     */
    public String verificaDisponibilitaDocente(Docente docente, List<LocalDateTime[]> intervalli) {
        for (LocalDateTime[] slot : intervalli) {
            try {
                /* invoco il metodo cerca così da popolare l'elenco con le sole prenotazioni che interessano l'intervallo passato, così non interrogo l'intero database
                 * e mi assicuro di poter verificare tutte le prenotazioni del caso
                 * l'intervallo è ampliato di 1 giorno
                 */
                for (Prenotazione esistente : getElenco().cerca(null, docente.getEmail(), null, null, slot[0].minusDays(1), slot[1].plusDays(1), null)) {
                    if (esistente.getDocente().equals(docente)
                            && slot[0].isBefore(esistente.getDataOraFine())
                            && slot[1].isAfter(esistente.getDataOraInizio())) {
                        return "Il docente " + docente + " sta già tenendo un'altra lezione in aula: '" + esistente.getAula() + "',in questa fascia oraria ("
                                + slot[0].format(FORMATO) + " - " + slot[1].toLocalTime() + ").";
                    }
                }
            } catch (DatabaseException ex) {
                Logger.getLogger(PrenotazioneModel.class.getName()).log(Level.SEVERE, null, ex);
                return "Impossibile verificare la disponibilità del docente: " + ex.getMessage();
            }
        }
        return null;
    }

    /**
     * @brief Elimina le prenotazioni della stessa ricorrenza di p, tutte oppure solo quelle in un intervallo di date.
     *
     * Considera le prenotazioni dell'elenco con lo stesso idRicorrenza di p. Se sono indicate le date,
     * elimina solo quelle la cui data di inizio è compresa tra dataInizio e dataFine (estremi inclusi);
     * un estremo null indica nessun limite da quel lato, quindi con entrambi null elimina l'intera ricorrenza.
     * L'eliminazione avviene sia nell'elenco e nella lista osservabile sia nella repository.
     *
     * @pre  p non è null e appartiene a una ricorrenza (p.getIdRicorrenza() != null).
     * @pre  dataInizio e dataFine, se non null, hanno dataInizio non successiva a dataFine.
     * @param[in] p          prenotazione di cui si individua la ricorrenza
     * @param[in] dataInizio data da cui eliminare (inclusa), null per nessun limite iniziale
     * @param[in] dataFine   data fino a cui eliminare (inclusa), null per nessun limite finale
     * @post Le prenotazioni della ricorrenza comprese nell'intervallo non sono più presenti
     *       né nell'elenco, né nella lista osservabile, né nella repository.
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public void eliminaPrenotazioneRicorrente(Prenotazione p, LocalDate dataInizio, LocalDate dataFine) throws DatabaseException {
        if (p.getIdRicorrenza() == null) return;
        // Copia la lista per evitare ConcurrentModificationException durante model.rimuovi(x)
        for (Prenotazione x : new ArrayList<>(getElenco().getElementi())) {
            LocalDate data = x.getDataOraInizio().toLocalDate();
            boolean inIntervallo = (dataInizio == null || !data.isBefore(dataInizio))
                                && (dataFine == null || !data.isAfter(dataFine));

            if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza()) && inIntervallo) {
                rimuovi(x);
            }
        }
    }

    /**
     * @brief Modifica aula, docente, tipo e denominazione di tutte le occorrenze future della ricorrenza di una prenotazione.
     *
     * Considera le prenotazioni dell'elenco con lo stesso idRicorrenza di p la cui data e ora di inizio
     * non è precedente a quella attuale (quindi anche p, se è futura). Ognuna viene modificata
     * secondo le stesse regole di ElencoPrenotazione.modificaPrenotazione: un'occorrenza che viola
     * i vincoli di disponibilità viene saltata e le altre vengono comunque aggiornate.
     *
     * @pre  p non è null e appartiene a una ricorrenza (p.getIdRicorrenza() != null).
     * @param[in] p             prenotazione di cui si individua la ricorrenza
     * @param[in] aula          nuova aula
     * @param[in] docente       nuovo docente
     * @param[in] tipo          nuovo tipo di attività
     * @param[in] denominazione nuova denominazione dell'attività
     * @post Le occorrenze future che rispettano i vincoli hanno i nuovi valori, sia nell'elenco
     *       sia nella repository; le altre restano invariate.
     * @return true se tutte le occorrenze future sono state modificate,
     *         false se almeno una è stata rifiutata
     * @throws DatabaseException se l'accesso al database fallisce
     */
    public boolean modificaRicorrenzeFuture(Prenotazione p, Aula aula, Docente docente, TipoAttivita tipo, String denominazione) throws DatabaseException {
        if (p.getIdRicorrenza() == null) return false;
        LocalDateTime adesso = LocalDateTime.now();
        boolean tutteOk = true;
        for (Prenotazione x : new ArrayList<>(getElenco().getElementi())) {
            if (Objects.equals(x.getIdRicorrenza(), p.getIdRicorrenza())
                    && !x.getDataOraInizio().isBefore(adesso)) {
                boolean ok = getElenco().modificaPrenotazione(x, aula, docente, tipo, denominazione, null, null, null);
                if (!ok) tutteOk = false;
            }
        }
        return tutteOk;
    }

    /**
     * @brief Genera tutte le coppie [inizio, fine] di una prenotazione ricorrente settimanale.
     *
     * A partire da dataInizio e fino a dataFine (estremi inclusi), calcola per ciascun
     * giorno della settimana presente nella mappa orariPerGiorno tutte le occorrenze
     * successive distanziate dal numero di settimane specificato in passoSettimane,
     * associando a ciascuna data la rispettiva fascia oraria [oraInizio, oraFine].
     *
     * @pre  dataInizio, dataFine e orariPerGiorno non sono null; passoSettimane >= 1;
     *       ogni valore in orariPerGiorno è un array di 2 elementi {oraInizio, oraFine}.
     * @param[in] dataInizio     data di inizio del periodo di ricorrenza
     * @param[in] dataFine       data di fine del periodo di ricorrenza (inclusa)
     * @param[in] passoSettimane frequenza in settimane tra un'occorrenza e la successiva (es. 1 per settimanale)
     * @param[in] orariPerGiorno mappa che associa a ogni DayOfWeek selezionato la coppia {oraInizio, oraFine}
     * @post Nessuna struttura esterna viene modificata.
     * @return la lista di coppie [LocalDateTime inizio, LocalDateTime fine] generate nell'intervallo
     */
    public static List<LocalDateTime[]> generaIntervalliRicorrenti(LocalDate dataInizio, LocalDate dataFine, int passoSettimane, Map<DayOfWeek, LocalTime[]> orariPerGiorno) {
        List<LocalDateTime[]> intervalli = new ArrayList<>();

        // Scorre ogni giorno selezionato (es. MONDAY -> [09:00, 11:00])
        for (Map.Entry<DayOfWeek, LocalTime[]> entry : orariPerGiorno.entrySet()) {
            DayOfWeek giorno = entry.getKey();
            LocalTime oraInizio = entry.getValue()[0];
            LocalTime oraFine = entry.getValue()[1];

            // Trova la prima occorrenza valida di quel giorno a partire da dataInizio
            LocalDate corrente = dataInizio.with(TemporalAdjusters.nextOrSame(giorno));

            // Genera tutte le occorrenze fino a dataFine saltando di 'passoSettimane' settimane
            while (!corrente.isAfter(dataFine)) {
                intervalli.add(new LocalDateTime[]{
                    LocalDateTime.of(corrente, oraInizio),
                    LocalDateTime.of(corrente, oraFine)
                });
                corrente = corrente.plusWeeks(passoSettimane);
            }
        }

        return intervalli;
    }
}