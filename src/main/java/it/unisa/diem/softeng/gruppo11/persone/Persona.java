/**
 * @file Persona.java
 * @brief Definizione della classe astratta Persona.
 *
 * Il file contiene l'implementazione della classe astratta Persona, che
 * rappresenta il modello di base delle entità personali coinvolte nel sistema.
 * Definisce gli attributi anagrafici e di contatto comuni alle relative
 * specializzazioni, fornendo metodi per la gestione e l'aggiornamento
 * delle informazioni personali.
 *
 *
 * @author Alessio Bruno
 * @date 30 November 2026
 * @version 1.1
 */

package it.unisa.diem.softeng.gruppo11.persone;

import java.util.Objects;

/**
 * @brief Classe astratta che modella una generica persona nel sistema.
 *
 * La classe Persona costituisce la struttura di base per la rappresentazione
 * delle entità personali del sistema e fornisce gli attributi e le operazioni
 * comuni alle classi che la estendono.
 *
 * Incapsula le informazioni anagrafiche e di contatto attraverso tre attributi:
 * nome, cognome ed email. Mette a disposizione appositi metodi getter e setter
 * per accedere e aggiornare tali informazioni.
 *
 * Definisce inoltre una logica di uguaglianza attraverso la ridefinizione
 * dei metodi equals() e hashCode(). Due istanze sono considerate uguali
 * se appartengono alla stessa classe concreta e possiedono lo stesso
 * indirizzo email. Il codice hash viene calcolato utilizzando esclusivamente
 * l'indirizzo email, mantenendo la coerenza con il criterio di uguaglianza
 * adottato.
 *
 * Essendo una classe astratta, Persona non può essere istanziata direttamente,
 * ma viene utilizzata come superclasse per le diverse tipologie di persone
 * rappresentate nel sistema.
 *
 * @author Alessio Bruno
 * @date 30 November 2026
 * @version 1.1
 *
 * @see Objects
 */
public abstract class Persona {
    
    private String nome; ///< Nome della persona.
    private String cognome; ///< Cognome della persona.
    private String email; ///< Indirizzo email della persona.
    
    /**
     * @brief Costruttore della classe astratta Persona.
     * 
     * Inizializza gli attributi anagrafici e di contatto di base della persona.
     * 
     * @param nome Nome della persona.
     * @param cognome Cognome della persona.
     * @param email Indirizzo email della persona.
     * 
     * @post L'istanza viene inizializzata con nome, cognome ed email specificati.
     */
    public Persona(String nome, String cognome, String email) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }
    
    // -------- Getter & Setter ---------
    
    public String getNome() {
        return this.nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getCognome() {
        return this.cognome;
    }
    
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }
    
    public String getEmail() {
        return this.email;
    }
    
    /**
     * @brief Imposta o aggiorna l'indirizzo email della persona.
     * 
     * @note Nelle sottoclassi in cui l'email funge da identificativo immutabile
     * (es. Docente), questo metodo può essere sovrascritto per impedirne la modifica.
     * 
     * @param email Nuovo indirizzo email da assegnare.
     * @post L'indirizzo email della persona viene aggiornato al valore fornito.
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * @brief Verifica l'uguaglianza tra questa persona e un altro oggetto.
     * 
     * Due istanze della stessa sottoclasse di Persona sono considerate uguali
     * se possiedono lo stesso indirizzo email.
     * 
     * @param o Oggetto da confrontare con l'istanza corrente.
     * @return true se gli oggetti appartengono alla stessa classe e hanno la stessa email, false altrimenti.
     */
    @Override 
    public boolean equals(Object o) { 
        if (this == o) return true; 
        if (o == null || getClass() != o.getClass()) return false; 
        Persona persona = (Persona) o; 
        return Objects.equals(email, persona.email); 
    } 
    
    /**
     * @brief Calcola il codice hash della persona.
     * 
     * Il calcolo è basato esclusivamente sull'indirizzo email, garantendo
     * coerenza con il metodo equals().
     * 
     * @return Valore intero rappresentante l'hashCode dell'oggetto.
     */
    @Override 
    public int hashCode() { 
        return Objects.hash(email); 
    }
}