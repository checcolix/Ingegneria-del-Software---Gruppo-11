package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import javafx.fxml.FXML;

/**
 * @author sebastiano
 * @brief Controller della schermata principale: gestisce la barra superiore
 *        e inoltra i Model ai controller dei singoli tab
 */
public class HomeController {
    
    // Iniettati dall'FXMLLoader: nome = fx:id dell'fx:include + "Controller"
    @FXML private AulaController auleController;
    @FXML private DocenteController docentiController;
    @FXML private PrenotazioneController prenotazioniController;

    /**
     * @brief Passa i Model ai controller dei tab
     */
    public void initModel(AulaModel aulaModel, DocenteModel docenteModel, PrenotazioneModel prenotazioneModel) {
        docentiController.initModel(docenteModel);
        // auleController.initModel(aulaModel);                 // quando AulaController avrà initModel
        // prenotazioniController.initModel(prenotazioneModel); // idem
    }
}