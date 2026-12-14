/**
 * @file Docente.java
 * @brief Modella un docente universitario specializzando la classe Persona.
 *
 * Questo file contiene la definizione della classe Docente, che estende Persona
 * ereditandone i dati anagrafici di base e introducendo attributi specifici
 * quali il dipartimento di appartenenza, l'elenco dei corsi sostenuti e lo stato
 * di cancellazione logica, garantendo inoltre l'immutabilità dell'email istituzionale.
 *
 * @author Alessio Bruno,Francesco Annecchiarico
 * @date 30 November 2026
 * @version 1.1
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Rappresenta un docente del dipartimento universitario.
 *
 * La classe Docente estende Persona per riutilizzare le informazioni anagrafiche
 * e specializza il comportamento rendendo l'indirizzo email istituzionale
 * (utilizzato come identificativo univoco) non modificabile dopo la creazione.
 *
 * Consente inoltre di gestire l'elenco dei corsi sostenuti tramite operazioni di
 * aggiunta e rimozione evitando duplicati, e supporta la cancellazione logica
 * mediante un apposito flag booleano.
 *
 * @see Persona
 * @see ArrayList
 * @see List
 */
public class Docente extends Persona {
    private String dipartimento;
    private List<String> corsiSostenuti;
    private String emailDocente;
    private Boolean eliminato;

    /**
     * @brief Costruisce un nuovo oggetto Docente con i dati anagrafici, il dipartimento e i corsi specificati.
     *
     * Inizializza la superclasse Persona con nome, cognome ed email istituzionale,
     * imposta il dipartimento di appartenenza e la lista dei corsi sostenuti, e
     * inizializza il flag di eliminazione logica a false.
     *
     * @pre  nome, cognome, email e dipartimento non sono null; email rispetta il formato istituzionale ed è univoca.
     * @param[in] nome           nome del docente
     * @param[in] cognome        cognome del docente
     * @param[in] email          email istituzionale univoca del docente
     * @param[in] dipartimento   dipartimento di appartenenza (es. DIEM)
     * @param[in] corsiSostenuti lista iniziale dei corsi sostenuti dal docente
     * @post Il docente è inizializzato con i dati forniti e risulta attivo (eliminato == false).
     */
    public Docente(String nome, String cognome, String email, String dipartimento, ArrayList<String> corsiSostenuti) {
        super(nome, cognome, email);
        this.dipartimento = dipartimento;
        this.corsiSostenuti = corsiSostenuti;
        this.eliminato = false;
    }

    /**
     * @brief Restituisce il dipartimento di appartenenza del docente.
     *
     * @post Lo stato dell'oggetto Docente non viene modificato.
     * @return il nome o la sigla del dipartimento del docente
     */
    public String getDipartimento() {
        return this.dipartimento;
    }

    /**
     * @brief Imposta il dipartimento di appartenenza del docente.
     *
     * @param[in] dipartimento nuovo dipartimento da associare al docente
     * @post L'attributo dipartimento del docente assume il valore specificato.
     */
    public void setDipartimento(String dipartimento) {
        this.dipartimento = dipartimento;
    }

    /**
     * @brief Restituisce l'elenco dei corsi sostenuti dal docente.
     *
     * @post Lo stato dell'oggetto Docente non viene modificato.
     * @return la lista delle denominazioni dei corsi sostenuti dal docente
     */
    public List<String> getCorsiSostenuti() {
        return corsiSostenuti;
    }

    /**
     * @brief Restituisce lo stato di cancellazione logica del docente.
     *
     * @post Lo stato dell'oggetto Docente non viene modificato.
     * @return true se il docente è stato contrassegnato come eliminato, false altrimenti
     */
    public Boolean getEliminato() {
        return this.eliminato;
    }

    /**
     * @brief Contrassegna il docente come eliminato (cancellazione logica).
     *
     * Imposta a true il flag eliminato per disattivare il docente preservandone
     * lo storico nelle prenotazioni esistenti.
     *
     * @post L'attributo eliminato del docente risulta impostato a true.
     */
    public void setEliminato() {
        this.eliminato = true;
    }

    /**
     * @brief Imposta l'elenco dei corsi sostenuti dal docente.
     *
     * @param[in] corsiSostenuti nuova lista di corsi da associare al docente
     * @post L'attributo corsiSostenuti del docente fa riferimento alla lista passata come parametro.
     */
    public void setCorsiSostenuti(ArrayList<String> corsiSostenuti) {
        this.corsiSostenuti = corsiSostenuti;
    }

    /**
     * @brief Aggiunge un singolo corso all'elenco dei corsi sostenuti dal docente.
     *
     * Inserisce il corso nella lista interna solo se la stringa passata non è null
     * e non risulta già presente tra i corsi sostenuti, evitando duplicati.
     *
     * @pre  corsiSostenuti non è null.
     * @param[in] corso denominazione del corso da aggiungere
     * @post Se corso non era null né già presente, viene aggiunto a corsiSostenuti e la
     *       dimensione della lista aumenta di 1; altrimenti la lista resta invariata.
     * @return true se il corso è stato aggiunto con successo, false se è null o già presente
     */
    public boolean addCorso(String corso) {
        if (corso != null && !corsiSostenuti.contains(corso)) {
            corsiSostenuti.add(corso);
            return true;
        } else {
            return false;
        }
    }

    /**
     * @brief Rimuove un corso dall'elenco dei corsi sostenuti dal docente.
     *
     * Ricerca la prima occorrenza della denominazione indicata all'interno della
     * lista dei corsi sostenuti e, se presente, la rimuove.
     *
     * @pre  corsiSostenuti non è null.
     * @param[in] corso denominazione del corso da rimuovere
     * @post Se il corso era presente, non fa più parte di corsiSostenuti; altrimenti la lista resta invariata.
     * @return true se il corso era presente ed è stato rimosso, false altrimenti
     */
    public boolean removeCorso(String corso) {
        return corsiSostenuti.remove(corso);
    }

    /**
     * @brief Impedisce la modifica dell'email istituzionale del docente.
     *
     * Ridefinisce il metodo setEmail della superclasse Persona per garantire
     * l'immutabilità dell'identificativo univoco del docente anche in caso di
     * upcast a Persona.
     *
     * @param[in] emailDocente nuovo indirizzo email (non consentito)
     * @post Lo stato dell'oggetto Docente rimane invariato.
     * @throws IllegalStateException sempre lanciata per impedire la modifica dell'email istituzionale
     */
    @Override
    public void setEmail(String emailDocente) throws IllegalStateException {
        throw new IllegalStateException("Non è possibile modificare la mail di un docente");
    }

    /**
     * @brief Verifica l'uguaglianza tra questo docente e un altro oggetto.
     *
     * Due istanze di Docente sono considerate uguali se appartengono alla stessa
     * classe concreta e possiedono lo stesso indirizzo email istituzionale.
     *
     * @pre  this.getEmail() non è null.
     * @param[in] o oggetto da confrontare con l'istanza corrente
     * @post Lo stato di entrambi gli oggetti non viene modificato.
     * @return true se o è un'istanza di Docente con la stessa email, false altrimenti
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (this.getClass() != o.getClass()) return false;

        Docente docente = (Docente) o;
        return docente.getEmail().equals(this.getEmail());
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * Formatta il docente concatenando il nome e il cognome separati da uno spazio.
     *
     * @post Lo stato dell'oggetto Docente non viene modificato.
     * @return una stringa nel formato "Nome Cognome"
     */
    @Override
    public String toString() {
        return this.getNome() + " " + this.getCognome();
    }
}