package it.unisa.diem.softeng.gruppo11.gestionespazi;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


/**
 *
 * @author user
 */
public class Aula {
    private String codice; //identificativo univoco
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean elettrificata;
    
    //costruttore
    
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
    
    public boolean getElettrificata (){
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