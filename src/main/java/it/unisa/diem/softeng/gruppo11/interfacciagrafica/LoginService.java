/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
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
 *
 * @author Sebastiano
 */
public class LoginService extends Service<Operatore> {

    private static final Argon2Function ARGON2 = Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    private final OperatoreModel model;
    private final String mail;
    private final String password;

    public LoginService(OperatoreModel model, String mail, String password) {
        this.model = model;
        this.mail = mail;
        this.password = password;
    }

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
