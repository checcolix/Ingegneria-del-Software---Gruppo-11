package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class RegistrazioneService extends Service<Operatore> {

    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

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
            protected Operatore call() throws Exception {
                String hash = Password.hash(password)
                                      .addRandomSalt(16)
                                      .with(ARGON2)
                                      .getResult();
                Operatore op = new Operatore(nome, cognome, email, hash);
                model.getElenco().aggiungi(op); // se fallisce, lancia eccezione e attiva onFailed
                return op;
            }
        };
    }
}