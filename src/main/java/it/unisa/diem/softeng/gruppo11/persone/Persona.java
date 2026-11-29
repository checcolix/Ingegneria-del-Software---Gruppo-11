/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.Objects;

/**
 * @file Persona.java
 * @brief Definizione della classe astratta Persona.
 * 
 * Contiene la rappresentazione di base delle entità personali coinvolte nel sistema
 * (come Docenti e Operatori), incapsulando i dati anagrafici comuni e la logica
 * di uguaglianza basata sull'indirizzo email.
 */

/**
 * @brief Classe astratta che modella una generica persona nel sistema.
 * 
 * Fornisce gli attributi e i metodi fondamentali condivisi da tutte le specializzazioni
 * di persona (nome, cognome ed email), definendo il contratto base per la gestione
 * dell'identità tramite l'indirizzo email.
 * 
 * @author ALESSIO BRUNO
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