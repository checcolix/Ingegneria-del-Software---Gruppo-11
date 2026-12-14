/**
 * @file AulaModel.java
 * @brief Definisce il modello dati JavaFX per la gestione delle aule nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe AulaModel, che specializza
 * Model<Aula, ElencoAula> per esporre alla vista le operazioni di modifica e
 * rimozione delle aule mantenendo sincronizzate sia la persistenza sia le
 * prenotazioni associate.
 *
 * @author Sebastiano Centore
 * @date 13 Dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import java.time.LocalDateTime;
import java.util.List;
import javafx.collections.ObservableList;

/**
 * @brief Modello dati per la vista e la gestione delle aule.
 *
 * La classe AulaModel estende Model<Aula, ElencoAula> e coordina le operazioni
 * sulle aule con PrenotazioneModel, garantendo che l'eliminazione di un'aula
 * comporti anche la rimozione delle sue prenotazioni future e che la modifica
 * dei suoi attributi si rifletta immediatamente sulle prenotazioni caricate in memoria.
 *
 * @see Model
 * @see Aula
 * @see ElencoAula
 * @see PrenotazioneModel
 */
public final class AulaModel extends Model<Aula, ElencoAula> {
    private PrenotazioneModel prenotazioneModel;

    /**
     * @brief Costruisce un nuovo modello delle aule collegato al relativo elenco e al modello delle prenotazioni.
     *
     * Inizializza il modello padre con l'istanza di ElencoAula fornita e memorizza
     * il riferimento a PrenotazioneModel necessario per mantenere la coerenza delle
     * prenotazioni in caso di modifica o eliminazione di un'aula.
     *
     * @pre  elenco e prenotazioneModel non sono null.
     * @param[in] elenco            collezione gestita delle aule sincronizzata con il database
     * @param[in] prenotazioneModel modello delle prenotazioni da mantenere sincronizzato
     * @post Il modello è inizializzato con l'elenco delle aule e collegato a prenotazioneModel.
     * @throws DatabaseException se l'inizializzazione del modello padre fallisce durante l'accesso al database
     */
    public AulaModel(ElencoAula elenco, PrenotazioneModel prenotazioneModel) throws DatabaseException {
        super(elenco);
        this.prenotazioneModel = prenotazioneModel;
    }

    /**
     * @brief Rimuove un'aula insieme a tutte le sue prenotazioni future.
     *
     * Elimina l'aula dal modello e dalla persistenza, ricerca tutte le prenotazioni
     * associate al suo codice a partire dall'istante corrente (LocalDateTime.now())
     * e le rimuove tramite prenotazioneModel. Le prenotazioni già concluse o in
     * corso prima dell'istante attuale non vengono toccate.
     *
     * @pre  a non è null; prenotazioneModel è inizializzato.
     * @param[in] a aula da rimuovere
     * @post L'aula è rimossa dal modello e dal database, insieme a tutte le relative prenotazioni future.
     * @throws DatabaseException se l'eliminazione dell'aula o delle prenotazioni sul database fallisce
     */
    public void rimuoviConPrenotazioni(Aula a) throws DatabaseException {
        rimuovi(a);
        List<Prenotazione> prenotazioniDocente = prenotazioneModel.getElenco().cerca(a.getCodice(), null, null, null, LocalDateTime.now(), null, null);
        for (Prenotazione p : prenotazioniDocente) {
            prenotazioneModel.rimuovi(p);
        }
    }

    /**
     * @brief Modifica i dati di un'aula e aggiorna i riferimenti nelle prenotazioni caricate.
     *
     * Delega l'aggiornamento dei dati dell'aula all'elenco sottostante; se la modifica
     * va a buon fine, aggiorna il riferimento all'oggetto Aula in tutte le prenotazioni
     * presenti nell'elenco in memoria e sostituisce gli elementi interessati nella lista
     * osservabile di prenotazioneModel per notificare l'interfaccia grafica.
     *
     * @pre  a non è null; capienza > 0; prenotazioneModel è inizializzato.
     * @param[in] a             aula da modificare
     * @param[in] nome          nuovo nome dell'aula
     * @param[in] edificio      nuovo edificio in cui si trova l'aula
     * @param[in] piano         nuovo piano dell'aula
     * @param[in] capienza      nuova capienza massima dell'aula
     * @param[in] elettrificata nuovo stato di elettrificazione dell'aula
     * @post Se l'aula esiste nel modello, i suoi dati risultano aggiornati nella persistenza
     *       e riflessi nelle prenotazioni presenti in prenotazioneModel.
     * @return true se l'aula è stata trovata e modificata correttamente, false altrimenti
     * @throws DatabaseException se l'aggiornamento sul database fallisce
     */
    public boolean modifica(Aula a, String nome, String edificio, int piano, int capienza, boolean elettrificata) throws DatabaseException {
        boolean modificata = getElenco().modificaAula(a, nome, edificio, piano, capienza, elettrificata);
        if (modificata) {
            for (Prenotazione p : prenotazioneModel.getElenco().getElementi()) {
                if (p.getAula() != null && p.getAula().getCodice().equals(a.getCodice())) {
                    p.setAula(a);
                }
            }
            ObservableList<Prenotazione> listaPrenotazioni = prenotazioneModel.getLista();
            for (int i = 0; i < listaPrenotazioni.size(); i++) {
                Prenotazione p = listaPrenotazioni.get(i);
                if (p.getAula() != null && p.getAula().getCodice().equals(a.getCodice())) {
                    p.setAula(a);
                    listaPrenotazioni.set(i, p);
                }
            }
        }
        return modificata;
    }
}