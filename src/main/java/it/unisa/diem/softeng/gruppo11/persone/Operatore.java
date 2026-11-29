/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.UUID;

/**
 * @file Operatore.java
 * @brief Definizione della classe Operatore, specializzazione di Persona.
 * 
 * Contiene l'implementazione della classe che modella un operatore di segreteria
 * abilitato alla gestione del sistema, includendo un token identificativo univoco
 * immutabile e le credenziali di accesso (password).
 */

/**
 * @brief Rappresenta un operatore di segreteria del sistema.
 * 
 * Questa classe estende Persona per ereditare i dati anagrafici e l'indirizzo email,
 * aggiungendo un identificativo univoco di account (tokenAccount) generato automaticamente
 * alla registrazione e la password per l'autenticazione.
 * 
 * @author ALESSIO BRUNO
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