/**
 * @file Persona.java
 * @brief Definisce la classe astratta Persona per la rappresentazione delle entità personali.
 *
 * Questo file contiene l'implementazione della classe astratta Persona, che
 * rappresenta il modello di base delle entità personali coinvolte nel sistema.
 * Definisce gli attributi anagrafici e di contatto comuni alle relative
 * specializzazioni, fornendo metodi per la gestione e l'aggiornamento
 * delle informazioni personali.
 *
 * @author Alessio Bruno, Francesco Annecchiarico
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
 * @see Objects
 */
public abstract class Persona {

    /** Nome della persona. */
    private String nome;
    /** Cognome della persona. */
    private String cognome;
    /** Indirizzo email della persona. */
    private String email;

    /**
     * @brief Costruisce una nuova istanza di Persona con i dati anagrafici e di contatto specificati.
     *
     * Inizializza gli attributi nome, cognome ed email della persona con i valori
     * passati come parametri.
     *
     * @pre  nome, cognome ed email non sono null.
     * @param[in] nome    nome della persona
     * @param[in] cognome cognome della persona
     * @param[in] email   indirizzo email della persona
     * @post L'istanza viene inizializzata con nome, cognome ed email specificati.
     */
    public Persona(String nome, String cognome, String email) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    // -------- Getter & Setter ---------

    /**
     * @brief Restituisce il nome della persona.
     *
     * @post Lo stato dell'oggetto Persona non viene modificato.
     * @return il nome della persona
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * @brief Imposta o aggiorna il nome della persona.
     *
     * @param[in] nome nuovo nome da assegnare alla persona
     * @post L'attributo nome della persona viene aggiornato al valore fornito.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce il cognome della persona.
     *
     * @post Lo stato dell'oggetto Persona non viene modificato.
     * @return il cognome della persona
     */
    public String getCognome() {
        return this.cognome;
    }

    /**
     * @brief Imposta o aggiorna il cognome della persona.
     *
     * @param[in] cognome nuovo cognome da assegnare alla persona
     * @post L'attributo cognome della persona viene aggiornato al valore fornito.
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce l'indirizzo email della persona.
     *
     * @post Lo stato dell'oggetto Persona non viene modificato.
     * @return l'indirizzo email della persona
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * @brief Imposta o aggiorna l'indirizzo email della persona.
     *
     * @note Nelle sottoclassi in cui l'email funge da identificativo immutabile
     *       (es. Docente), questo metodo può essere sovrascritto per impedirne la modifica.
     *
     * @param[in] email nuovo indirizzo email da assegnare
     * @post L'indirizzo email della persona viene aggiornato al valore fornito.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @brief Verifica l'uguaglianza tra questa persona e un altro oggetto.
     *
     * Due istanze della stessa sottoclasse concreta di Persona sono considerate
     * uguali se possiedono lo stesso indirizzo email.
     *
     * @param[in] o oggetto da confrontare con l'istanza corrente
     * @post Lo stato di entrambi gli oggetti non viene modificato.
     * @return true se gli oggetti appartengono alla stessa classe e hanno la stessa email, false altrimenti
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
     * @post Lo stato dell'oggetto Persona non viene modificato.
     * @return il valore intero rappresentante l'hashCode dell'oggetto
     */
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}