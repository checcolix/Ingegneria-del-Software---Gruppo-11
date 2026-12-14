/**
 * @file DocenteCercaService.java
 * @brief Definisce un servizio asincrono JavaFX per la ricerca dei docenti.
 *
 * Questo file contiene l'implementazione della classe DocenteCercaService,
 * che specializza javafx.concurrent.Service per eseguire in background
 * le interrogazioni sul modello dei docenti e aggiornare progressivamente
 * l'interfaccia grafica senza bloccare il JavaFX Application Thread.
 *
 * @author Sebastiano Centore
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import javafx.concurrent.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.control.TableView;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Servizio asincrono per il caricamento e il filtraggio dei docenti.
 *
 * La classe DocenteCercaService estende Service<String> e crea un Task in
 * background che recupera tutti i docenti oppure solo quelli corrispondenti
 * ai criteri di filtro impostati (cognome, email istituzionale e dipartimento),
 * popolando gradualmente la lista osservabile del model.
 *
 * @see Service
 * @see Task
 * @see DocenteModel
 * @see Docente
 */
public class DocenteCercaService extends Service<String> {
    private DocenteModel model;
    private String docenteCognome;
    private String docenteMail;
    private String dipartimento;

    /**
     * @brief Costruisce un nuovo servizio di ricerca dei docenti con i filtri specificati.
     *
     * Inizializza il servizio associandolo al model dei docenti e memorizzando
     * i parametri di filtro che verranno applicati all'avvio del task.
     *
     * @pre  model non è null.
     * @param[in] model          modello dei docenti da aggiornare con i risultati della ricerca
     * @param[in] docenteCognome cognome o sottostringa del docente da cercare (può essere null o vuoto)
     * @param[in] docenteMail    email istituzionale o sottostringa da cercare (può essere null o vuoto)
     * @param[in] dipartimento   dipartimento o sottostringa da cercare (può essere null o vuoto)
     * @post Il servizio è configurato e pronto per essere avviato tramite start().
     */
    public DocenteCercaService(DocenteModel model, String docenteCognome, String docenteMail, String dipartimento) {
        this.model = model;
        this.docenteCognome = docenteCognome;
        this.docenteMail = docenteMail;
        this.dipartimento = dipartimento;
    }

    /**
     * @brief Crea ed esegue in background il task di ricerca e caricamento dei docenti.
     *
     * Svuota la lista osservabile del model sul thread JavaFX e scarica l'elenco
     * completo dei docenti se tutti i criteri di filtro risultano null o vuoti;
     * in caso contrario esegue una ricerca filtrata. I risultati ottenuti vengono
     * poi aggiunti uno alla volta alla lista osservabile aggiornabile dalla UI,
     * notificando lo stato di avanzamento e interrompendo l'operazione se il task
     * viene cancellato.
     *
     * @pre  model non è null e model.getElenco() è inizializzato.
     * @post Se non cancellato, model.getLista() contiene i docenti risultanti dalla ricerca
     *       e i messaggi di avanzamento risultano aggiornati.
     * @return il Task<String> configurato per l'esecuzione asincrona della ricerca
     */
    @Override
    protected Task<String> createTask() {
        return new Task<String>() {
            @Override
            protected String call() throws Exception {
                List<Docente> risultati;
                if (StringUtils.isBlank(docenteCognome) && StringUtils.isBlank(docenteMail) && StringUtils.isBlank(dipartimento)) {
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().clear();
                    });
                    risultati = model.getElenco().getElementiTutti();
                } else {
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().clear();
                    });
                    risultati = model.getElenco().cerca(docenteCognome, docenteMail, dipartimento);
                }

                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Docente d = risultati.get(i);
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().add(d);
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