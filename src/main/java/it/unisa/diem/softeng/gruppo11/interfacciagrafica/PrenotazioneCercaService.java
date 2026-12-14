/**
 * @file PrenotazioneCercaService.java
 * @brief Definisce un servizio asincrono JavaFX per la ricerca delle prenotazioni.
 *
 * Questo file contiene l'implementazione della classe PrenotazioneCercaService,
 * che specializza javafx.concurrent.Service per eseguire in background
 * le interrogazioni sul modello delle prenotazioni e aggiornare progressivamente
 * l'interfaccia grafica senza bloccare il JavaFX Application Thread.
 *
 * @author Francesco Annecchiarico, Alessio Bruno
 * @date 13 Dicembre 2026
 * @version 2.0
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Servizio asincrono per il caricamento e il filtraggio delle prenotazioni.
 *
 * La classe PrenotazioneCercaService estende Service<String> e crea un Task in
 * background che recupera tutte le prenotazioni oppure solo quelle corrispondenti
 * ai criteri di filtro impostati (codice aula, email docente, tipo e denominazione
 * dell'attività, intervallo temporale e identificativo di ricorrenza), popolando
 * gradualmente la lista osservabile del model.
 *
 * @see Service
 * @see Task
 * @see PrenotazioneModel
 * @see Prenotazione
 */
public class PrenotazioneCercaService extends Service<String> {
    private String aulaCodice;
    private String docenteMail;
    private String tipoAttivita;
    private String denominazione;
    private LocalDateTime dataOraInizio;
    private LocalDateTime dataOraFine;
    private PrenotazioneModel model;
    private DocenteModel docenteModel;
    private AulaModel aulaModel;
    private String idRicorrenza;

    /**
     * @brief Costruisce un nuovo servizio di ricerca delle prenotazioni con i filtri specificati.
     *
     * Inizializza il servizio associandolo ai model applicativi e memorizzando
     * tutti i parametri di filtro che verranno applicati all'avvio del task.
     *
     * @pre  model non è null.
     * @param[in] aulaCodice    codice dell'aula prenotata da cercare (può essere null o vuoto)
     * @param[in] docenteMail   email istituzionale del docente da cercare (può essere null o vuoto)
     * @param[in] tipoAttivita  tipo di attività didattica o istituzionale (può essere null)
     * @param[in] denominazione testo o sottostringa della denominazione da cercare (può essere null o vuoto)
     * @param[in] dataOraInizio limite temporale iniziale della ricerca (può essere null)
     * @param[in] dataOraFine   limite temporale finale della ricerca (può essere null)
     * @param[in] model         modello delle prenotazioni da aggiornare con i risultati della ricerca
     * @param[in] docenteModel  modello dei docenti di riferimento
     * @param[in] aulaModel     modello delle aule di riferimento
     * @param[in] idRicorrenza  identificativo della serie ricorrente da filtrare (può essere null)
     * @post Il servizio è configurato e pronto per essere avviato tramite start().
     */
    public PrenotazioneCercaService(String aulaCodice, String docenteMail, String tipoAttivita, String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, PrenotazioneModel model, DocenteModel docenteModel, AulaModel aulaModel, String idRicorrenza) {
        this.aulaCodice = aulaCodice;
        this.docenteMail = docenteMail;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraFine;
        this.model = model;
        this.docenteModel = docenteModel;
        this.aulaModel = aulaModel;
        this.idRicorrenza = idRicorrenza;
    }

    /**
     * @brief Crea ed esegue in background il task di ricerca e caricamento delle prenotazioni.
     *
     * Aggiorna il messaggio di stato iniziale, svuota la lista osservabile del model
     * sul thread JavaFX e scarica l'elenco completo delle prenotazioni se i criteri
     * principali di filtro risultano null o vuoti; in caso contrario esegue una ricerca
     * filtrata. I risultati ottenuti vengono poi aggiunti uno alla volta alla lista
     * osservabile aggiornabile dalla UI, notificando lo stato di avanzamento e
     * interrompendo l'operazione se il task viene cancellato.
     *
     * @pre  model non è null e model.getElenco() è inizializzato.
     * @post Se non cancellato, model.getLista() contiene le prenotazioni risultanti dalla ricerca
     *       e i messaggi di avanzamento risultano aggiornati.
     * @return il Task<String> configurato per l'esecuzione asincrona della ricerca
     */
    @Override
    protected Task<String> createTask() {
        return new Task<String>() {
            @Override
            protected String call() throws Exception {
                updateMessage("Connessione al database");
                List<Prenotazione> risultati;
                if (StringUtils.isBlank(aulaCodice) && StringUtils.isBlank(docenteMail)
                        && tipoAttivita == null && StringUtils.isBlank(denominazione)
                        && dataOraInizio == null && dataOraFine == null) {
                    Platform.runLater(() -> {
                        if (!isCancelled()) {
                            model.getLista().clear();
                        }
                    });
                    risultati = model.getElenco().getElementiTutti();
                } else {
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().clear();
                    });

                    risultati = model.getElenco().cerca(
                            aulaCodice,
                            docenteMail,
                            tipoAttivita,
                            denominazione,
                            dataOraInizio,
                            dataOraFine,
                            idRicorrenza
                    );
                }

                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Prenotazione p = risultati.get(i);
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().add(p);
                    });

                    updateProgress(i + 1, n);
                    updateMessage("Scaricando dal database: " + (i + 1) + " di " + n);
                    Thread.sleep(100);
                }
                return null;
            }
        };
    }
}