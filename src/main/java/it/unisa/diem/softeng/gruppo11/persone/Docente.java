/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.persone;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Rappresenta un docente del dipartimento.
 */


public class Docente extends Persona{
    private String dipartimento;
    private List<String> corsiSostenuti;
    private String emailDocente;
    
    public Docente(String nome, String cognome, String email, String dipartimento, ArrayList corsiSostenuti){
        super(nome, cognome, email);
        this.dipartimento = dipartimento;
        this.corsiSostenuti = new ArrayList<>();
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
    
    public void setCorsiSostenuti(ArrayList<String> corsiSostenuti){
        this.corsiSostenuti = corsiSostenuti;
    }
    
    public boolean addCorso(String corso) { 
        if (corso != null && !corsiSostenuti.contains(corso)) { 
            corsiSostenuti.add(corso);
            return true;
        }else{
            return false;
        } 
    }
    
    public boolean removeCorso(String corso) {
        return corsiSostenuti.remove(corso); 
    }
    
    /**
     * Scelta progettuale: Override di setEmail che lancia eccezione.
     * Impedisce la modifica dell'email istituzionale univoca anche in caso di upcast a Persona. 
     */
    
    @Override
    public void setEmail(String emailDocente) throws IllegalStateException{
        throw new IllegalStateException("Non è possibile modificare la mail di un docente");
    }
            
}
