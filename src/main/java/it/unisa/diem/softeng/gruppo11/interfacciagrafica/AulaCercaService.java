/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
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
 *
 * @author francescob
 */
public class AulaCercaService extends Service<String>{
    private AulaModel model;
    private String aulaCodice;
    private String aulaEdificio;
    private Integer aulaCapienza;
    private TableView tabella;

    public AulaCercaService(AulaModel model, String aulaCodice, String aulaEdificio, Integer aulaCapienza) {
        this.model = model;
        this.aulaCodice = aulaCodice;
        this.aulaEdificio = aulaEdificio;
        this.aulaCapienza = aulaCapienza;       
    }

   
    @Override
    protected Task<String> createTask() {
        return new Task<String>(){
            @Override
                //sarebbe la run del thread
                protected String call() throws Exception {
                    List<Aula> risultati;
                if (StringUtils.isBlank(aulaCodice) && StringUtils.isBlank(aulaEdificio) && aulaCapienza == null) {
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
                        risultati = model.getElenco().cerca(aulaEdificio,aulaCodice, aulaCapienza);
                    }
                //animazione
                int n = risultati.size();
                for (int i = 0; i < n; i++) {
                    if (isCancelled()) break;

                    final Aula a = risultati.get(i);
                    //Animazione, inserisco un docente alla volta in un thread separato!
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
