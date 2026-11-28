/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;

/**
 *
 * @author user
 */
public class Prenotazione {
    private final String id;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazioneAttivita;
    private LocalDateTime dataOraInizio;
    private LocalDateTime dataOraFine;
    private String tokenOperatore; //token dell'operatore che ha effettuato la prenotazione

    //costruttore

    public Prenotazione (String id, Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazioneAttivita, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, String tokenOperatore){
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraFine;
        this.tokenOperatore = tokenOperatore;
    }

    //metodi getter
    
    public String getId (){
        return this.id;
    }
    
    public Aula getAula (){
        return this.aula;
    }
    
    public Docente getDocente (){
        return this.docente;
    }
    
    public TipoAttivita getTipoAttivita (){
        return this.tipoAttivita;
    }
    
    public String getDenominazioneAttivita (){
        return this.denominazioneAttivita;
    }
    
    public LocalDateTime getDataOraInizio (){
        return this.dataOraInizio;
    }

    public LocalDateTime getDataOraFine (){
        return this.dataOraFine;
    }

    public String getTokenOperatore (){
        return this.tokenOperatore;
    }

    //metodi setter

    public void setAula (Aula aula){
        this.aula = aula;
    }

    public void setDocente (Docente docente){
        this.docente = docente;
    }

    public void setTipoAttivita (TipoAttivita tipoAttivita){
        this.tipoAttivita = tipoAttivita;
    }

    public void setDenominazioneAttivita (String denominazioneAttivita){
        this.denominazioneAttivita = denominazioneAttivita;
    }

    public void setDataOraInizio (LocalDateTime dataOraInizio){
        this.dataOraInizio = dataOraInizio;
    }

    public void setDataOraFine (LocalDateTime dataOraFine){
        this.dataOraFine = dataOraFine;
    }

    public void setTokenOperatore (String tokenOperatore){
        this.tokenOperatore = tokenOperatore;
    }
}
