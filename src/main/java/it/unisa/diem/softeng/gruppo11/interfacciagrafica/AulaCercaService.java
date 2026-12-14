/**
 * @file AulaCercaService.java
 * @brief Definisce un servizio asincrono JavaFX per la ricerca delle aule.
 *
 * Questo file contiene l'implementazione della classe AulaCercaService,
 * che specializza javafx.concurrent.Service per eseguire in background
 * le interrogazioni sul modello delle aule e aggiornare progressivamente
 * l'interfaccia grafica senza bloccare il JavaFX Application Thread.
 *
 * @author Francesco Bonito
 * @date 13 Dicembre 2026
 * @version 2.0
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import javafx.concurrent.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.control.TableView;
import org.apache.commons.lang3.StringUtils;

/**
 * @brief Servizio asincrono per il caricamento e il filtraggio delle aule.
 *
 * La classe AulaCercaService estende Service<String> e crea un Task in
 * background che recupera tutte le aule oppure solo quelle corrispondenti
 * ai criteri di filtro impostati (codice, nome, capienza minima ed
 * elettrificazione), popolando gradualmente la lista osservabile del model.
 *
 * @see Service
 * @see Task
 * @see AulaModel
 * @see Aula
 */
public class AulaCercaService extends Service<String> {
    private AulaModel model;
    private String aulaCodice;
    private String aulaNome;
    private Integer aulaCapienza;
    private Boolean elettrificata;

    /**
     * @brief Costruisce un nuovo servizio di ricerca delle aule con i filtri specificati.
     *
     * Inizializza il servizio associandolo al model delle aule e memorizzando
     * i parametri di filtro che verranno applicati all'avvio del task.
     *
     * @pre  model non è null.
     * @param[in] model         modello delle aule da aggiornare con i risultati della ricerca
     * @param[in] aulaCodice    codice o sottostringa dell'aula da cercare (può essere null o vuoto)
     * @param[in] aulaNome      nome o sottostringa dell'aula da cercare (può essere null o vuoto)
     * @param[in] aulaCapienza  capienza minima richiesta (può essere null)
     * @param[in] elettrificata presenza di elettrificazione richiesta (può essere null)
     * @post Il servizio è configurato e pronto per essere avviato tramite start().
     */
    public AulaCercaService(AulaModel model, String aulaCodice, String aulaNome, Integer aulaCapienza, Boolean elettrificata) {
        this.model = model;
        this.aulaCodice = aulaCodice;
        this.aulaNome = aulaNome;
        this.aulaCapienza = aulaCapienza;
        this.elettrificata = elettrificata;
    }

    /**
     * @brief Crea ed esegue in background il task di ricerca e caricamento delle aule.
     *
     * Svuota la lista osservabile del model sul thread JavaFX e scarica l'elenco
     * completo delle aule se tutti i criteri di filtro risultano null o vuoti;
     * in caso contrario esegue una ricerca filtrata. I risultati ottenuti vengono
     * poi aggiunti uno alla volta alla lista osservabile aggiornabile dalla UI,
     * notificando lo stato di avanzamento e interrompendo l'operazione se il task
     * viene cancellato.
     *
     * @pre  model non è null e model.getElenco() è inizializzato.
     * @post Se non cancellato, model.getLista() contiene le aule risultanti dalla ricerca
     *       e i messaggi di avanzamento risultano aggiornati.
     * @return il Task<String> configurato per l'esecuzione asincrona della ricerca
     */
    @Override
    protected Task<String> createTask() {
        return new Task<String>() {
            @Override
            protected String call() throws Exception {
                List<Aula> risultati;
                if (StringUtils.isBlank(aulaCodice) && StringUtils.isBlank(aulaNome) && aulaCapienza == null && elettrificata == null) {
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().clear();
                    });
                    risultati = model.getElenco().getElementiTutti();
                } else {
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().clear();
                    });
                    risultati = model.getElenco().cerca(aulaNome, aulaCodice, aulaCapienza, elettrificata);
                }

                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Aula a = risultati.get(i);
                    Platform.runLater(() -> {
                        if (!isCancelled()) model.getLista().add(a);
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