/**
 * @file Operatore.java
 * @brief Modella un operatore di segreteria specializzando la classe Persona.
 *
 * Questo file contiene la definizione della classe Operatore, che estende Persona
 * ereditandone i dati anagrafici e l'indirizzo email e aggiungendo un token
 * identificativo univoco immodificabile (generato tramite UUID) e la password
 * per l'autenticazione nel sistema.
 *
 * @author Alessio Bruno, Francesco Annecchiarico
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.UUID;

/**
 * @brief Rappresenta un operatore di segreteria abilitato alla gestione del sistema.
 *
 * La classe Operatore modella un utente amministrativo del sistema e costituisce
 * una specializzazione della classe Persona, dalla quale eredita le informazioni
 * anagrafiche e l'indirizzo email.
 *
 * Oltre agli attributi ereditati, gestisce un tokenAccount final che identifica
 * univocamente l'account dell'operatore e una password utilizzata per
 * l'autenticazione. Mette a disposizione due costruttori: il primo genera
 * automaticamente un nuovo identificativo mediante UUID casuale in fase di
 * registrazione, mentre il secondo consente di ricostruire un operatore esistente
 * preservandone il token identificativo originale.
 *
 * @see Persona
 * @see UUID
 */
public class Operatore extends Persona {

    private final String tokenAccount;
    private String password;

    /**
     * @brief Costruisce una nuova istanza di Operatore per la prima registrazione.
     *
     * Crea una nuova istanza di Operatore invocando il costruttore della superclasse
     * Persona, impostando la password e generando automaticamente un token
     * identificativo univoco tramite UUID casuale.
     *
     * @pre  nome, cognome, email e password non sono null.
     * @param[in] nome     nome dell'operatore
     * @param[in] cognome  cognome dell'operatore
     * @param[in] email    indirizzo email dell'operatore
     * @param[in] password password dell'account (già sottoposta ad hashing)
     * @post L'istanza di Operatore viene creata con un tokenAccount univoco generato casualmente.
     */
    public Operatore(String nome, String cognome, String email, String password) {
        super(nome, cognome, email);

        /*
         * Genera un UUID casuale e lo converte in Stringa per inizializzare il token identificativo dell'account.
         */
        this.tokenAccount = UUID.randomUUID().toString();
        this.password = password;
    }

    /**
     * @brief Costruisce un'istanza di Operatore ricostruendola da dati preesistenti.
     *
     * Permette di istanziare un oggetto Operatore esistente (ad esempio recuperato
     * dal database) preservando il suo token identificativo originale anziché
     * generarne uno nuovo.
     *
     * @pre  tokenAccount, nome, cognome, email e password non sono null; tokenAccount non è vuoto.
     * @param[in] tokenAccount token identificativo univoco preesistente dell'operatore
     * @param[in] nome         nome dell'operatore
     * @param[in] cognome      cognome dell'operatore
     * @param[in] email        indirizzo email dell'operatore
     * @param[in] password     password dell'account (già sottoposta ad hashing)
     * @post L'istanza di Operatore viene ricostruita mantenendo il tokenAccount specificato.
     */
    public Operatore(String tokenAccount, String nome, String cognome, String email, String password) {
        super(nome, cognome, email);
        this.tokenAccount = tokenAccount;
        this.password = password;
    }

    // -------- Getter & Setter ---------

    /**
     * @brief Restituisce il token identificativo univoco dell'account dell'operatore.
     *
     * @post Lo stato dell'oggetto Operatore non viene modificato.
     * @return il token identificativo univoco dell'account
     */
    public String getTokenAccount() {
        return this.tokenAccount;
    }

    /**
     * @brief Restituisce l'hash della password dell'operatore.
     *
     * @post Lo stato dell'oggetto Operatore non viene modificato.
     * @return la stringa contenente la password hashata dell'account
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * @brief Aggiorna la password dell'account dell'operatore.
     *
     * @param[in] password nuova password dell'account (già sottoposta ad hashing)
     * @post L'attributo password dell'operatore assume il valore specificato.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * @brief Verifica l'uguaglianza tra questo operatore e un altro oggetto.
     *
     * Due istanze di Operatore sono considerate uguali se appartengono alla stessa
     * classe concreta e possiedono lo stesso indirizzo email.
     *
     * @pre  this.getEmail() non è null.
     * @param[in] o oggetto da confrontare con l'istanza corrente
     * @post Lo stato di entrambi gli oggetti non viene modificato.
     * @return true se o è un'istanza di Operatore con la stessa email, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (this.getClass() != o.getClass()) return false;

        Operatore operatore = (Operatore) o;
        return operatore.getEmail().equals(this.getEmail());
    }

    /**
     * @brief Calcola il codice hash dell'operatore basato sul suo indirizzo email.
     *
     * Genera un valore intero coerente con il metodo equals, utilizzando l'indirizzo
     * email dell'operatore come chiave di calcolo.
     *
     * @post Lo stato dell'oggetto Operatore non viene modificato.
     * @return il valore intero di hash calcolato per l'istanza corrente
     */
    @Override
    public int hashCode() {
        int hash = 7;
        String email = this.getEmail();
        hash = 53 * hash + (email == null ? 0 : email.hashCode());
        return hash;
    }

    /**
     * @brief Restituisce una rappresentazione testuale dell'operatore.
     *
     * Formatta le principali informazioni identificative dell'operatore
     * includendo nome, cognome e indirizzo email.
     *
     * @post Lo stato dell'oggetto Operatore non viene modificato.
     * @return una stringa contenente nome, cognome ed email dell'operatore
     */
    @Override
    public String toString() {
        return "Nome: " + getNome() + "\nCognome: " + getCognome() + "\nEmail: " + getEmail();
    }
}