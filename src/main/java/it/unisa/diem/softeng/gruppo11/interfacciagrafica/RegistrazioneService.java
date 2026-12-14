/**
 * @file RegistrazioneService.java
 * @brief Definisce un servizio asincrono JavaFX per la registrazione di un nuovo operatore.
 *
 * Questo file contiene l'implementazione della classe RegistrazioneService, che specializza
 * javafx.concurrent.Service per eseguire in background l'hashing crittografico della
 * password tramite Argon2id e il salvataggio del nuovo account nel database senza
 * bloccare il JavaFX Application Thread.
 *
 * @author Sebastiano Centore
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

/**
 * @brief Servizio asincrono per la registrazione di un nuovo operatore nel sistema.
 *
 * La classe RegistrazioneService estende Service<Operatore> e crea un Task in background
 * che calcola l'hash sicuro della password inserita tramite l'algoritmo Argon2id con
 * salt casuale, istanzia il nuovo oggetto Operatore e ne richiede l'inserimento
 * nell'elenco e nella persistenza tramite OperatoreModel.
 *
 * @see Service
 * @see Task
 * @see OperatoreModel
 * @see Operatore
 */
public class RegistrazioneService extends Service<Operatore> {

    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    private final OperatoreModel model;
    private final String nome;
    private final String cognome;
    private final String email;
    private final String password;

    /**
     * @brief Costruisce un nuovo servizio di registrazione con i dati anagrafici e le credenziali specificate.
     *
     * Inizializza il servizio associandolo al model degli operatori e memorizzando
     * nome, cognome, indirizzo email e password in chiaro del nuovo account da creare
     * all'avvio del task.
     *
     * @pre  model, nome, cognome, email e password non sono null.
     * @param[in] model    modello degli operatori utilizzato per accedere all'elenco e alla persistenza
     * @param[in] nome     nome del nuovo operatore da registrare
     * @param[in] cognome  cognome del nuovo operatore da registrare
     * @param[in] email    indirizzo email da associare all'account del nuovo operatore
     * @param[in] password password in chiaro scelta dall'operatore
     * @post Il servizio è configurato e pronto per essere avviato tramite start().
     */
    public RegistrazioneService(OperatoreModel model, String nome, String cognome,
                                String email, String password) {
        this.model = model;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }

    /**
     * @brief Crea ed esegue in background il task di creazione e salvataggio del nuovo operatore.
     *
     * Genera l'hash crittografico della password mediante Argon2id con salt casuale
     * a 16 byte, istanzia un nuovo oggetto Operatore con i dati forniti e lo aggiunge
     * all'elenco e al database tramite model.getElenco().aggiungi(op). In caso di
     * errore durante il salvataggio (ad esempio email già registrata o fallimento
     * del database), l'eccezione viene propagata facendo fallire il task.
     *
     * @pre  model e model.getElenco() sono inizializzati.
     * @post Se l'operazione ha successo, il nuovo operatore è salvato nell'elenco e nel
     *       database e viene restituito come risultato del task.
     * @return il Task<Operatore> configurato per l'esecuzione asincrona della registrazione
     */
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