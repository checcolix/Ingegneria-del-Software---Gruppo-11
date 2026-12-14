/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliDatabaseSearcher;
import it.unisa.diem.softeng.gruppo11.interfacciagrafica.*;
import javafx.application.*;
import static javafx.application.Application.*;

import javafx.fxml.*;
import javafx.scene.*;
import javafx.stage.*;
import javafx.scene.image.*;
/**
 *
 * @author sebastiano
 */
public class Main extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        //*Istanzio oggetti del dominio*//
        Database database = Database.getInstance();
        
        AuleDisponibiliDatabaseSearcher adds = new  AuleDisponibiliDatabaseSearcher(database);
        AulaRepository aulaRepository = new AulaRepository(database);
        DocenteRepository docenteRepository = new DocenteRepository(database);
        OperatoreRepository operatoreRepository = new OperatoreRepository(database);
        PrenotazioneRepository prenotazioneRepository = new PrenotazioneRepository(database, aulaRepository, docenteRepository);

        ElencoAula elencoAula = new ElencoAula(aulaRepository);
        ElencoDocente elencoDocente = new ElencoDocente(docenteRepository);
        ElencoOperatore elencoOperatore = new ElencoOperatore(operatoreRepository);
        ElencoPrenotazione elencoPrenotazione = new ElencoPrenotazione(prenotazioneRepository);

        //*Istanzio Model*//
        
        
        OperatoreModel operatoreModel = new OperatoreModel(elencoOperatore);
        PrenotazioneModel prenotazioneModel = new PrenotazioneModel(elencoPrenotazione,adds);
        AulaModel aulaModel = new AulaModel(elencoAula, prenotazioneModel);
        DocenteModel docenteModel = new DocenteModel(elencoDocente,prenotazioneModel);

        //*Carico la View: i controller li crea l'FXMLLoader*//
        FXMLLoader loader = new FXMLLoader(getClass().getResource("interfacciagrafica/SchermataAvvio.fxml"));
        Parent root = loader.load();
        RegistrazioneLoginController rlController = loader.getController();
        rlController.initModel(operatoreModel,aulaModel,docenteModel,prenotazioneModel, operatoreModel);

        // Imposta l'icona della finestra e della barra delle applicazioni
        Image icona = new Image(getClass().getResourceAsStream("/it/unisa/diem/softeng/gruppo11/interfacciagrafica/logo_standard.png"));
        stage.getIcons().add(icona);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}