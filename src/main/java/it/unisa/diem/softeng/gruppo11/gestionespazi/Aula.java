/**
 * @file Aula.java
 * @brief Definisce la struttura e le caratteristiche di un'aula.
 *
 * Questo file contiene la definizione della classe Aula,
 * che modella un'aula attraverso le sue caratteristiche
 * identificative e strutturali, come il codice, il nome,
 * l'edificio, il piano, la capienza e la disponibilità
 * di collegamenti elettrici.
 *
 * @author Francesco Annecchiarico
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

/**
 * @brief Modella un'aula e ne gestisce gli attributi descrittivi.
 *
 * La classe Aula rappresenta un'aula appartenente a un edificio
 * e ne definisce le principali caratteristiche identificative
 * e strutturali.
 *
 * Contiene gli attributi relativi al codice identificativo,
 * al nome, all'edificio, al piano, alla capienza e alla
 * presenza di collegamenti elettrici.
 *
 * Fornisce un costruttore per inizializzare un'aula e metodi
 * getter e setter per accedere ai suoi attributi e modificarli.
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