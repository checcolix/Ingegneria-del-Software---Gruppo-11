package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Tab;

/**
 * @author sebastiano
 * @brief Controller della schermata principale: gestisce la barra superiore
 *        e inoltra i Model ai controller dei singoli tab
 */
public class HomeController implements Initializable{
    @FXML private AulaController auleController;
    @FXML private Tab auleTab;
    @FXML private DocenteController docentiController;
    @FXML private Tab docentiTab;
    
    
    /**
     * @brief Passa i Model ai controller dei tab
     */
    public void initModel(AulaModel aulaModel, DocenteModel docenteModel, PrenotazioneModel prenotazioneModel) {
        docentiController.initModel(docenteModel);
        auleController.initModel(aulaModel);                 
        // prenotazioniController.initModel(prenotazioneModel);  // quando prenotazioniController avrà initModel
        if (auleTab.isSelected() && auleTab.getUserData() == null) {
            auleController.lanciaCercaService("", "", null,null);
            auleTab.setUserData(true);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        docentiTab.setOnSelectionChanged(e -> {
            if (docentiTab.isSelected() && docentiTab.getUserData() == null) {
                //Riempo la lista chuiamando un cerca service con campi vuoti
                docentiController.lanciaCercaService("","","");
                //lo si fa solo al primo avvio per evitare di ripopolare la lista inutilmente ad ogni cambio tab, campo interno generico
                docentiTab.setUserData(true); // Segna il tab come già caricato
            }
        });
    }
    
    
}