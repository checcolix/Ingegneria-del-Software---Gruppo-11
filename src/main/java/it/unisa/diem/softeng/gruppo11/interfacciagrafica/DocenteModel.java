/**
 * @file DocenteModel.java
 * @brief Definisce il modello dati JavaFX per la gestione dei docenti nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe DocenteModel, che specializza
 * Model<Docente, ElencoDocente> per esporre alla vista le operazioni di modifica e
 * rimozione dei docenti mantenendo sincronizzate sia la persistenza sia le
 * prenotazioni associate.
 *
 * @author Sebastiano Centore, Francesco Bonito
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.List;
import javafx.collections.ObservableList;

/**
 * @brief Modello dati per la vista e la gestione dei docenti.
 *
 * La classe DocenteModel estende Model<Docente, ElencoDocente> e coordina le operazioni
 * sui docenti con PrenotazioneModel, garantendo che l'eliminazione di un docente
 * comporti anche la rimozione delle sue prenotazioni future e che la modifica
 * dei suoi dati anagrafici si rifletta immediatamente sulle prenotazioni caricate in memoria.
 *
 * @see Model
 * @see Docente
 * @see ElencoDocente
 * @see PrenotazioneModel
 */
public final class DocenteModel extends Model<Docente, ElencoDocente> {
    private PrenotazioneModel prenotazioneModel;

    /**
     * @brief Costruisce un nuovo modello dei docenti collegato al relativo elenco e al modello delle prenotazioni.
     *
     * Inizializza il modello padre con l'istanza di ElencoDocente fornita e memorizza
     * il riferimento a PrenotazioneModel necessario per mantenere la coerenza delle
     * prenotazioni in caso di modifica o eliminazione di un docente.
     *
     * @pre  elenco e prenotazioneModel non sono null.
     * @param[in] elenco            collezione gestita dei docenti sincronizzata con il database
     * @param[in] prenotazioneModel modello delle prenotazioni da mantenere sincronizzato
     * @post Il modello è inizializzato con l'elenco dei docenti e collegato a prenotazioneModel.
     * @throws DatabaseException se l'inizializzazione del modello padre fallisce durante l'accesso al database
     */
    public DocenteModel(ElencoDocente elenco, PrenotazioneModel prenotazioneModel) throws DatabaseException {
        super(elenco);
        this.prenotazioneModel = prenotazioneModel;
    }

    /**
     * @brief Rimuove un docente insieme a tutte le sue prenotazioni future.
     *
     * Elimina il docente dal modello e dalla persistenza, ricerca tutte le prenotazioni
     * associate alla sua email a partire dall'istante corrente (LocalDateTime.now())
     * e le rimuove tramite prenotazioneModel. Le prenotazioni già concluse o in
     * corso prima dell'istante attuale non vengono toccate.
     *
     * @pre  d non è null; prenotazioneModel è inizializzato.
     * @param[in] d docente da rimuovere
     * @post Il docente è rimosso dal modello e dal database, insieme a tutte le relative prenotazioni future.
     * @throws DatabaseException se l'eliminazione del docente o delle prenotazioni sul database fallisce
     */
    public void rimuoviConPrenotazioni(Docente d) throws DatabaseException {
        super.rimuovi(d);
        List<Prenotazione> prenotazioniDocente = prenotazioneModel.getElenco().cerca(null, d.getEmail(), null, null, LocalDateTime.now(), null, null);
        for (Prenotazione p : prenotazioniDocente) {
            prenotazioneModel.rimuovi(p);
        }
    }

    /**
     * @brief Modifica i dati anagrafici di un docente e aggiorna i riferimenti nelle prenotazioni caricate.
     *
     * Delega l'aggiornamento di nome, cognome e dipartimento del docente all'elenco
     * sottostante; se la modifica va a buon fine, aggiorna il riferimento all'oggetto
     * Docente in tutte le prenotazioni presenti nell'elenco in memoria e sostituisce gli
     * elementi interessati nella lista osservabile di prenotazioneModel per notificare
     * l'interfaccia grafica.
     *
     * @pre  d non è null; prenotazioneModel è inizializzato.
     * @param[in] d               docente da modificare
     * @param[in] newNome         nuovo nome del docente
     * @param[in] newCognome      nuovo cognome del docente
     * @param[in] newDipartimento nuovo dipartimento di appartenenza del docente
     * @post Se il docente esiste nel modello, i suoi dati risultano aggiornati nella persistenza
     *       e riflessi nelle prenotazioni presenti in prenotazioneModel.
     * @return true se il docente è stato trovato e modificato correttamente, false altrimenti
     * @throws DatabaseException se l'aggiornamento sul database fallisce
     */
    public boolean modifica(Docente d, String newNome, String newCognome, String newDipartimento) throws DatabaseException {
        boolean modificato = getElenco().modificaDocente(d, newNome, newCognome, newDipartimento);
        if (modificato) {
            for (Prenotazione p : prenotazioneModel.getElenco().getElementi()) {
                if (p.getDocente() != null && p.getDocente().getEmail().equals(d.getEmail())) {
                    p.setDocente(d);
                }
            }
            ObservableList<Prenotazione> listaPrenotazioni = prenotazioneModel.getLista();
            for (int i = 0; i < listaPrenotazioni.size(); i++) {
                Prenotazione p = listaPrenotazioni.get(i);
                if (p.getDocente() != null && p.getDocente().getEmail().equals(d.getEmail())) {
                    p.setDocente(d);
                    listaPrenotazioni.set(i, p);
                }
            }
        }
        return modificato;
    }
}