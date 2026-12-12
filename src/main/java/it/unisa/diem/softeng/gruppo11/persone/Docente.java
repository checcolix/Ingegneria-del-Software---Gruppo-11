package it.unisa.diem.softeng.gruppo11.persone;

import java.util.ArrayList;
import java.util.List;

/**
 * @file Docente.java
 * @brief Modella un docente universitario specializzando la classe Persona.
 *
 * La classe Docente estende la classe Persona, ereditandone
 * le informazioni anagrafiche e introducendo attributi specifici
 * relativi al dipartimento di appartenenza, ai corsi sostenuti
 * e all'indirizzo email istituzionale.
 *
 * Consente di gestire l'elenco dei corsi del docente attraverso
 * operazioni di aggiunta e rimozione, evitando l'inserimento
 * di corsi duplicati.
 *
 * Ridefinisce inoltre il metodo setEmail della superclasse
 * per impedire la modifica dell'indirizzo email istituzionale,
 * utilizzato come identificativo del docente.
 *
 * @see Persona
 * @see ArrayList
 */


/**
 * @brief Rappresenta un docente del dipartimento universitario.
 * 
 * Questa classe estende Persona per riutilizzare i dati anagrafici di base e
 * specializza il comportamento rendendo l'email istituzionale (identificativo univoco)
 * non modificabile dopo la creazione.
 * 
 * @author ALESSIO BRUNO
 */
public class Docente extends Persona{
    private String dipartimento;
    private List<String> corsiSostenuti;
    private String emailDocente;
    private Boolean eliminato;
    
/**
 * @brief Costruttore della classe Docente.
 * Inizializza un nuovo oggetto Docente invocando il costruttore della superclasse Persona
 * e impostando il dipartimento e una lista vuota di corsi
 * 
 * @param nome nome del docente
 * @param cognome cognome del docente
 * @param email email istituzionale univoca
 * @param dipartimento dipartimento di appartenenza (es.DIEM) 
 * 
 * @pre L'email deve rispettare il formato istituzionale ed essere univoca
 * @post Il docente viene creato con un elenco di corsi inizialmente vuoto
 */
    public Docente(String nome, String cognome, String email, String dipartimento, ArrayList<String> corsiSostenuti){
        super(nome, cognome, email);
        this.dipartimento = dipartimento;
        this.corsiSostenuti = corsiSostenuti;
        this.eliminato=false;
    }
 
//    --------Getter & Setter---------
    public String getDipartimento(){
        return this.dipartimento;
    }
    
    public void setDipartimento(String dipartimento){
        this.dipartimento = dipartimento;
    }
    
    public List<String> getCorsiSostenuti(){
        return corsiSostenuti;
    }
    public Boolean getEliminato(){
        return this.eliminato;
    }
    public void setEliminato(){
        this.eliminato=true;
    }
    
    public void setCorsiSostenuti(ArrayList<String> corsiSostenuti){
        this.corsiSostenuti = corsiSostenuti;
    }
    
    
    /**
     * @brief Aggiunge un singolo corso all'elenco dei corsi sostenuti dal docente.
     * 
     * L'inserimento avviene solo se il nome del corso non è nullo e non è già
     * presente nella lista dei corsi del docente (evita duplicati).
     * 
     * @param corso Nome del corso da aggiungere.
     * @return true se il corso è stato aggiunto con successo, false se è null o già presente.
     * 
     * @post Se l'operazione ha successo, la dimensione di corsiSostenuti aumenta di 1.
     */
    public boolean addCorso(String corso) { 
        if (corso != null && !corsiSostenuti.contains(corso)) { 
            corsiSostenuti.add(corso);
            return true;
        }else{
            return false;
        } 
    }
    
    /**
     * @brief Rimuove un corso dall'elenco dei corsi sostenuti dal docente.
     * 
     * @param corso Nome del corso da rimuovere.
     * @return true se il corso era presente ed è stato rimosso, false altrimenti.
     * 
     * @post Se il corso era presente, non fa più parte di corsiSostenuti.
     */
    public boolean removeCorso(String corso) {
        return corsiSostenuti.remove(corso); 
    }
    
    
    /**
     * @brief Impedisce la modifica dell'email istituzionale del docente.
     * 
     * Scelta progettuale: Override del metodo setEmail della superclasse Persona per
     * garantire l'immutabilità dell'identificativo univoco anche in caso di upcast a Persona.
     * 
     * @param emailDocente Nuovo indirizzo email (non ammesso).
     * @exception IllegalStateException Lanciata sempre per impedire la modifica dell'email istituzionale.
     */
    @Override
    public void setEmail(String emailDocente)throws IllegalStateException{
        throw new IllegalStateException("Non è possibile modificare la mail di un docente");
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if(this.getClass() != o.getClass()) return false;       

        Docente docente = (Docente) o;
        return docente.getEmail().equals(this.getEmail());
    }
    @Override
    public String toString(){
        return this.getNome()+" "+this.getCognome();
    }
            
}
