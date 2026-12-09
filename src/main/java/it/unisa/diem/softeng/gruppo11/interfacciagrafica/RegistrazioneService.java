package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.Password;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

/**
 * @brief Service che registra un nuovo operatore in background.
 */
public class RegistrazioneService extends Service<Operatore> {

    private final OperatoreModel model;
    private final String nome;
    private final String cognome;
    private final String email;
    private final String password;

    public RegistrazioneService(OperatoreModel model, String nome, String cognome,
                                String email, String password) {
        this.model = model;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }

    @Override
    protected Task<Operatore> createTask() {
        return new Task<Operatore>() {
            @Override
            protected Operatore call() {
                // l'hash Argon2 è lento: è giusto farlo fuori dal thread grafico
                String hash = Password.hash(password).addRandomSalt(16).withArgon2().getResult();
                Operatore op = new Operatore(nome, cognome, email, hash);
                try {
                    model.getElenco().aggiungi(op);   // lancia eccezione se duplicato o errore DB
                } catch (DatabaseException ex) {
                    Logger.getLogger(RegistrazioneService.class.getName()).log(Level.SEVERE, null, ex);
                }
                return op;
            }
        };
    }
}