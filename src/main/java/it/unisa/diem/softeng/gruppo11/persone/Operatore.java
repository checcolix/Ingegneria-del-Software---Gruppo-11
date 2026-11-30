/**
 * @file Operatore.java
 * @brief Definizione della classe Operatore, specializzazione della classe Persona.
 *
 * Il file contiene l'implementazione della classe Operatore, che rappresenta un
 * operatore di segreteria abilitato all'accesso al sistema. La classe estende
 * Persona, ereditandone i dati anagrafici e l'indirizzo email, e introduce
 * gli attributi necessari alla gestione dell'account e all'autenticazione.
 *
 * In particolare, prevede un token identificativo univoco e immutabile,
 * generato automaticamente mediante UUID oppure acquisito durante la
 * ricostruzione di un account esistente, e una password modificabile
 * utilizzata per le credenziali di accesso.
 *
 * @author Alessio Bruno
 * @date 30 November 2026
 * @version 1.1
 */

package it.unisa.diem.softeng.gruppo11.persone;

import java.util.UUID;
/**
 * Importa la classe UUID del package java.util, utilizzata per generare
 * identificativi univoci universali. In particolare, consente di creare
 * un token identificativo casuale mediante il metodo statico randomUUID(),
 * utilizzato per identificare univocamente l'account di un operatore.
 */

/**
 * @brief Rappresenta un operatore di segreteria del sistema.
 *
 * La classe Operatore modella un utente abilitato alla gestione del sistema
 * e costituisce una specializzazione della classe Persona, dalla quale eredita
 * le informazioni anagrafiche e l'indirizzo email.
 *
 * Oltre agli attributi ereditati, gestisce un tokenAccount che identifica
 * univocamente l'account dell'operatore e una password utilizzata per
 * l'autenticazione.
 *
 * Il tokenAccount è dichiarato final, pertanto non può essere modificato
 * dopo l'inizializzazione dell'istanza. La classe mette a disposizione due
 * costruttori: il primo genera automaticamente un nuovo identificativo
 * mediante UUID casuale, mentre il secondo consente di ricostruire un
 * operatore esistente preservandone il token identificativo originale.
 *
 * La password, invece, può essere letta e aggiornata attraverso gli
 * appositi metodi getter e setter. Il tokenAccount è accessibile
 * esclusivamente in lettura.
 *
 * @author Alessio Bruno
 * @date 30 November 2026
 * @version 1.1
 *
 * @see Persona
 * @see java.util.UUID
 */
public class Operatore extends Persona {
    
    private final String tokenAccount;
    private String password;
    
    /**
     * @brief Costruttore per la prima registrazione di un nuovo Operatore.
     * 
     * Crea una nuova istanza di Operatore invocando il costruttore della superclasse Persona,
     * impostando la password e generando automaticamente un token identificativo univoco
     * tramite UUID casuale.
     * 
     * @param nome Nome dell'operatore.
     * @param cognome Cognome dell'operatore.
     * @param email Indirizzo email dell'operatore.
     * @param password Password dell'account (già hashata).
     * 
     * @post L'istanza di Operatore viene creata con un tokenAccount univoco generato casualmente.
     */
    public Operatore(String nome, String cognome, String email, String password) {
        super(nome, cognome, email);
        
        
        /*
        Genera un UUID casuale e lo converte in Stringa per inizializzare il token identificativo dell'account.
        */
        this.tokenAccount = UUID.randomUUID().toString();
        this.password = password;
    }
    
    /**
     * @brief Costruttore di ricostruzione dell'oggetto Operatore.
     * 
     * Permette di istanziare un oggetto Operatore esistente (ad esempio recuperato da database)
     * preservando il suo token identificativo originale anziché generarne uno nuovo.
     * 
     * @param tokenAccount Token identificativo univoco preesistente dell'operatore.
     * @param nome Nome dell'operatore.
     * @param cognome Cognome dell'operatore.
     * @param email Indirizzo email dell'operatore.
     * @param password Password dell'account (già hashata).
     * 
     * @pre tokenAccount non deve essere nullo o vuoto e deve corrispondere a un identificativo valido.
     * @post L'istanza di Operatore viene ricostruita mantenendo il tokenAccount specificato.
     */
    public Operatore(String tokenAccount, String nome, String cognome, String email, String password) {
        super(nome, cognome, email);
        this.tokenAccount = tokenAccount;
        this.password = password;
    }
    
    // -------- Getter & Setter ---------

    public String getTokenAccount() {
        return this.tokenAccount;
    }
    
    public String getPassword() {
        return this.password;
    }
       
    public void setPassword(String password) {
        this.password = password;
    }
   
}