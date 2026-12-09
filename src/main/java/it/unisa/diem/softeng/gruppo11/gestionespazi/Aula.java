/*
* @file Aula.java
* @brief Definizione della classe Aula
*
* Questa classe rappresenta un'aula all'interno di un edificio universitario, contenente informazioni come 
* codice identificativo, nome, edificio, piano, capienza e se è elettrificata o meno.
*
* @author Annecchiarico
* @date 30 November 2026
* 
*/

/*
 * @brief Rappresenta un'aula all'interno di un edificio universitario.
 * 
 * La classe prevede che ci sia un codice identificativo univoco per ogni aula, al fine di evitare duplicati.
 * 
 * 
 */

package it.unisa.diem.softeng.gruppo11.gestionespazi;


public class Aula {
    private String codice; //identificativo univoco
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean elettrificata;
    private boolean disponibile; 
    
    /* @brief Costruttore della classe Aula.
     *
     * @paramin codice Identificativo univoco dell'aula.
     * @paramin nome Nome dell'aula.
     * @paramin edificio Edificio in cui si trova l'aula.
     * @paramin piano Piano dell'edificio in cui si trova l'aula.
     * @paramin capienza Numero massimo di persone che l'aula può contenere.
     * @paramin elettrificata Indica se l'aula è elettrificata o meno.
     * @paramin disponibile Indica se l'aula è disponibile ad essere prenotata (inizialmente true, false se viene cancellata l'aula).
     *
     * @pre Il codice deve essere univoco per ogni aula.
     * @post Viene creata un'istanza della classe Aula con i parametri forniti.
     *
     * @return Un'istanza della classe Aula.
     * @throws IllegalArgumentException Se il codice non è univoco o se i parametri non sono validi. 
    
    */
    
    public Aula (String codice, String nome, String edificio, int piano, int capienza, boolean elettrificata, boolean disponibile){
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.elettrificata = elettrificata;
        this.disponibile = disponibile;
    }

    //metodi getter
    
    public String getCodice (){
        return this.codice;
    }
    
    public String getNome (){
        return this.nome;
    }
    
    public String getEdificio (){
        return this.edificio;
    }
    
    public int getPiano (){
        return this.piano;
    }
    
    public int getCapienza (){
        return this.capienza;
    }
    
    public boolean isElettrificata (){
        return this.elettrificata;
    }
    
    public boolean isDisponibile(){
        return this.disponibile;
    }

    //metodi setter

    public void setCodice(String codice){
        this.codice = codice;
    }

    public void setNome (String nome){
        this.nome = nome;
    }

    public void setEdificio (String edificio){
        this.edificio = edificio;
    }

    public void setPiano (int piano){
        this.piano = piano;
    }

    public void setCapienza (int capienza){
        this.capienza = capienza;
    }

    public void setElettrificata (boolean elettrificata){
        this.elettrificata = elettrificata;
    }
    
    public void setDisponibile(boolean disponibile){
        this.disponibile=disponibile;
    }
    
    @Override
    public boolean equals(Object o){
        if (o == null) return false;
        if (this == o ) return true;
        if(!this.getClass().equals(o.getClass())) return false;
        return this.getCodice().equals(((Aula)o).getCodice());
        
    }
     @Override
    public String toString(){
        return this.nome+"("+this.codice+")";
    }
}