/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.UUID;

/**
 *
 * @author ALESSIO BRUNO
 */
public class Operatore extends Persona {
    private final String tokenAccount;
    private String password;
    
    //Costruttore per prima registrazione
    public Operatore(String nome, String cognome, String email, String password){
        super(nome, cognome, email);
        this.tokenAccount = UUID.randomUUID().toString(); ;
        this.password = password;
    }
    
    //Costruttore che permette di ricostruire l'oggetto esatto preservando l'identificativo originale
    public Operatore (String tokenAccount, String nome, String cognome, String email, String password){
        super(nome, cognome,email);
        this.tokenAccount = tokenAccount;
        this.password = password;
    }
    
//    --------Getter & Setter---------
    public String getTokenAccount(){
        return this.tokenAccount;
    }
    
    public String getPassword(){
        return this.password;
    }
       
    public void setPassword(String password){
        this.password = password;
    }
   
}
