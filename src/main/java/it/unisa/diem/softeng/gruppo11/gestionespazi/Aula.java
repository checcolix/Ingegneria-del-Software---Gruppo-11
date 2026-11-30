package it.unisa.diem.softeng.gruppo11.gestionespazi;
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

public class Aula {
    private String codice; //identificativo univoco
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean elettrificata;
    
    /* @brief Costruttore della classe Aula.
     *
     * @param codice Identificativo univoco dell'aula.
     * @param nome Nome dell'aula.
     * @param edificio Edificio in cui si trova l'aula.
     * @param piano Piano dell'edificio in cui si trova l'aula.
     * @param capienza Numero massimo di persone che l'aula può contenere.
     * @param elettrificata Indica se l'aula è elettrificata o meno.
     *
     * @pre Il codice deve essere univoco per ogni aula.
     * @post Viene creata un'istanza della classe Aula con i parametri forniti.
     *
     * @throws IllegalArgumentException Se il codice non è univoco o se i parametri non sono validi. 
    
    */
    
    public Aula (String codice, String nome, String edificio, int piano, int capienza, boolean elettrificata){
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.elettrificata = elettrificata;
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
}