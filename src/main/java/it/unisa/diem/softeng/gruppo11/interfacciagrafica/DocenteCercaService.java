/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;
import javafx.concurrent.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.control.TableView;
import org.apache.commons.lang3.StringUtils;
/**
 *
 * @author sebastiano
 */
public class DocenteCercaService extends Service<String>{
    private DocenteModel model;
    private String docenteCognome;
    private String docenteMail;
    private TableView tabella;

    public DocenteCercaService(DocenteModel model, String docenteCognome, String docenteMail) {
        this.model = model;
        this.docenteCognome = docenteCognome;
        this.docenteMail = docenteMail;
    }

    
    @Override
    protected Task<String> createTask() {
        return new Task<String>(){
            @Override
                //sarebbe la run del thread
                protected String call() throws Exception {
                    List<Docente> risultati;
                if (StringUtils.isBlank(docenteCognome) && StringUtils.isBlank(docenteMail)) {
                        //Svuoto la lista osservabile
                        Platform.runLater(() -> {
                            if (!isCancelled()) model.getLista().clear();
                        });
                        //Campi vuoti -> scarica tutto
                        risultati = model.getElenco().getElementiTutti();
                    } else {
                        //Svuoto la lista osservabile
                        Platform.runLater(() -> {
                            if (!isCancelled()) model.getLista().clear();
                        });
                        risultati = model.getElenco().cerca(docenteCognome, docenteMail);
                    }
                //animazione
                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Docente d = risultati.get(i);
                    //Animazione, inserisco un docente alla volta in un thread separato!
                    Platform.runLater(() -> {
                            if (!isCancelled()) model.getLista().add(d);
                        });

                    updateProgress(i + 1, n);
                    updateMessage("Caricamento " + (i + 1) + " di " + n);
                    Thread.sleep(100);
                }
                return null;
            }
        };
    }
}
