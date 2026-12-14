/**
 * @file Main.java
 * @brief Punto di ingresso principale dell'applicazione JavaFX (Java 8).
 *
 * @author sebastiano
 */
package it.unisa.diem.softeng.gruppo11;

import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliDatabaseSearcher;
import it.unisa.diem.softeng.gruppo11.interfacciagrafica.*;
import javafx.application.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

/**
 * @brief Avvia l'applicazione inizializzando database, model e interfaccia grafica.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Istanzio oggetti del dominio
        Database database = Database.getInstance();

        AuleDisponibiliDatabaseSearcher adds = new AuleDisponibiliDatabaseSearcher(database);
        AulaRepository aulaRepository = new AulaRepository(database);
        DocenteRepository docenteRepository = new DocenteRepository(database);
        OperatoreRepository operatoreRepository = new OperatoreRepository(database);
        PrenotazioneRepository prenotazioneRepository = new PrenotazioneRepository(database, aulaRepository, docenteRepository);

        ElencoAula elencoAula = new ElencoAula(aulaRepository);
        ElencoDocente elencoDocente = new ElencoDocente(docenteRepository);
        ElencoOperatore elencoOperatore = new ElencoOperatore(operatoreRepository);
        ElencoPrenotazione elencoPrenotazione = new ElencoPrenotazione(prenotazioneRepository);

        // Istanzio Model
        OperatoreModel operatoreModel = new OperatoreModel(elencoOperatore);
        PrenotazioneModel prenotazioneModel = new PrenotazioneModel(elencoPrenotazione, adds);
        AulaModel aulaModel = new AulaModel(elencoAula, prenotazioneModel);
        DocenteModel docenteModel = new DocenteModel(elencoDocente, prenotazioneModel);

        // Carico la View: i controller li crea l'FXMLLoader
        FXMLLoader loader = new FXMLLoader(getClass().getResource("interfacciagrafica/SchermataAvvio.fxml"));
        Parent root = loader.load();
        RegistrazioneLoginController rlController = loader.getController();
        rlController.initModel(operatoreModel, aulaModel, docenteModel, prenotazioneModel, operatoreModel);

        // Icona per Windows/Linux (finestra e barra applicazioni) e macOS (barra del titolo)
        String pathIcona = "/it/unisa/diem/softeng/gruppo11/interfacciagrafica/logo_standard.png";
        stage.getIcons().add(new Image(getClass().getResourceAsStream(pathIcona)));

        // Icona nel Dock in basso su macOS (API Java 8 via reflection per compatibilità multipiattaforma)
        if (System.getProperty("os.name", "").toLowerCase().contains("mac")) {
            try {
                java.awt.Image dockIcon = ImageIO.read(getClass().getResource(pathIcona));
                Class<?> appClass = Class.forName("com.apple.eawt.Application");
                Object app = appClass.getMethod("getApplication").invoke(null);
                appClass.getMethod("setDockIconImage", java.awt.Image.class).invoke(app, dockIcon);
            } catch (Exception ignored) { }
        }

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}