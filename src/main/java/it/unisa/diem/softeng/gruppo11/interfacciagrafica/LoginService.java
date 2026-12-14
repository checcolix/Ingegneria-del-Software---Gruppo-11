/**
 * @file LoginService.java
 * @brief Definisce un servizio asincrono JavaFX per l'autenticazione degli operatori.
 *
 * Questo file contiene l'implementazione della classe LoginService, che specializza
 * javafx.concurrent.Service per eseguire in background il recupero dell'account
 * dal database e la verifica crittografica della password tramite Argon2id senza
 * bloccare il JavaFX Application Thread.
 *
 * @author Sebastiano Centore, Alessio Bruno
 * @date 13 Dicembre 2026
 * @version 2.0
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.Password;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;

/**
 * @brief Servizio asincrono per la verifica delle credenziali di accesso di un operatore.
 *
 * La classe LoginService estende Service<Operatore> e crea un Task in background
 * che interroga il modello degli operatori tramite l'indirizzo email fornito e
 * confronta l'hash della password salvata con quella inserita dall'utente mediante
 * l'algoritmo Argon2id.
 *
 * @see Service
 * @see Task
 * @see OperatoreModel
 * @see Operatore
 */
public class LoginService extends Service<Operatore> {

    private static final Argon2Function ARGON2 = Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    private final OperatoreModel model;
    private final String mail;
    private final String password;

    /**
     * @brief Costruisce un nuovo servizio di autenticazione con le credenziali specificate.
     *
     * Inizializza il servizio associandolo al model degli operatori e memorizzando
     * l'indirizzo email e la password in chiaro da verificare all'avvio del task.
     *
     * @pre  model, mail e password non sono null.
     * @param[in] model    modello degli operatori utilizzato per interrogare la persistenza
     * @param[in] mail     indirizzo email dell'operatore che tenta l'accesso
     * @param[in] password password in chiaro inserita dall'utente da verificare
     * @post Il servizio è configurato e pronto per essere avviato tramite start().
     */
    public LoginService(OperatoreModel model, String mail, String password) {
        this.model = model;
        this.mail = mail;
        this.password = password;
    }

    /**
     * @brief Crea ed esegue in background il task di verifica delle credenziali.
     *
     * Aggiorna il messaggio di stato del servizio, scarica dal database l'operatore
     * corrispondente all'email indicata e verifica la corrispondenza della password
     * tramite Argon2id. Restituisce l'oggetto Operatore autenticato in caso di
     * successo, oppure null se l'email non è registrata o la password non coincide.
     *
     * @pre  model e model.getElenco() sono inizializzati.
     * @post Il task termina restituendo l'operatore autenticato se le credenziali sono valide,
     *       oppure null in caso contrario.
     * @return il Task<Operatore> configurato per l'esecuzione asincrona del login
     */
    @Override
    protected Task<Operatore> createTask() {
        return new Task<Operatore>() {
            @Override
            protected Operatore call() throws Exception {
                updateMessage("Verifica credenziali...");
                Operatore ottenuto = model.getElenco().scaricaOperatore(mail);   // DB, in background
                if (ottenuto != null && Password.check(password, ottenuto.getPassword()).with(ARGON2)) {
                    return ottenuto;   // login ok
                }
                return null;           // email inesistente o password errata
            }
        };
    }
}