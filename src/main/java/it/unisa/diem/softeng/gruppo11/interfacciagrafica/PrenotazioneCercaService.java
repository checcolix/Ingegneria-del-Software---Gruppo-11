/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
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
 *
 * @author sebastiano
 */
public class PrenotazioneCercaService extends Service<String>{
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

    public PrenotazioneCercaService(String aulaCodice, String docenteMail, String tipoAttivita, String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, PrenotazioneModel model, DocenteModel docenteModel, AulaModel aulaModel, String idRicorrenza ) {
        this.aulaCodice = aulaCodice;
        this.docenteMail = docenteMail;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraFine;
        this.model = model;
        this.docenteModel=docenteModel;
        this.aulaModel=aulaModel;
        this.idRicorrenza=idRicorrenza;
    }



    @Override
    protected Task<String> createTask() {
        return new Task<String>(){
            @Override
            //sarebbe la run del thread
            protected String call() throws Exception {
                updateMessage("Connessione al database");
                List<Prenotazione> risultati;
                if (StringUtils.isBlank(aulaCodice) && StringUtils.isBlank(docenteMail)
                        && tipoAttivita==null && StringUtils.isBlank(denominazione)
                        && dataOraInizio == null && dataOraFine == null) {
                    //Svuoto la lista osservabile
                    Platform.runLater(() -> {
                        if (!isCancelled()){ model.getLista().clear();}
                    });
                    //Campi vuoti -> scarica tutto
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
                //animazione
                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Prenotazione p = risultati.get(i);
                    //Animazione, inserisco una prenotazione alla volta in un thread separato!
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