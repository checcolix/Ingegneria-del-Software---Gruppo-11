/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.Objects;

/**
 *
 * @author ALESSIO BRUNO
 */
public abstract class Persona {
    private String nome;
    private String cognome;
    private String email;
    
    public Persona(String nome, String cognome, String email){
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }
    
//    --------Getter & Setter---------
    
    public String getNome(){
        return this.nome;
    }
    
    public void setNome(String nome){
        this.nome = nome;
    }
    
    public String getCognome(){
        return this.cognome;
    }
    
    public void setCognome(String cognome){
        this.cognome = cognome;
    }
    
    public String getEmail(){
        return this.email;
    }
    
    public void setEmail(String email){
        this.email = email;
    }
    
    @Override 
    public boolean equals(Object o) { 
        if (this == o) return true; 
        if (o == null || getClass() != o.getClass()) return false; 
        Persona persona = (Persona) o; 
        return Objects.equals(email, persona.email); 
    } 
    
    @Override 
    public int hashCode() { 
        return Objects.hash(email); 
    }
}
