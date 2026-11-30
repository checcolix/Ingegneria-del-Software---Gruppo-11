/**
 * @file Prenotazione.java
 * @brief Definisce la struttura e le caratteristiche di una prenotazione.
 *
 * Questo file contiene la definizione della classe Prenotazione,
 * che modella una prenotazione relativa a un'aula e a un docente,
 * specificando il tipo e la denominazione dell'attività,
 * l'intervallo temporale previsto e il token dell'operatore
 * che ha effettuato la prenotazione.
 *
 * @author Francesco Annecchiarico
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;

/**
 * @brief Modella una prenotazione associata a un'aula e a un docente.
 *
 * La classe Prenotazione rappresenta una prenotazione di un'aula
 * per lo svolgimento di una determinata attività, definendone
 * le informazioni identificative, organizzative e temporali.
 *
 * Contiene gli attributi relativi all'identificativo univoco,
 * all'aula prenotata, al docente associato, al tipo e alla
 * denominazione dell'attività, alla data e all'ora di inizio
 * e fine e al token dell'operatore che ha effettuato la prenotazione.
 *
 * Fornisce un costruttore per inizializzare una prenotazione,
 * metodi getter per accedere ai suoi attributi e metodi setter
 * per modificarne le caratteristiche, ad eccezione dell'identificativo,
 * che viene definito come immutabile.
 *
 * @see Aula
 * @see Docente
 * @see TipoAttivita
 * @see LocalDateTime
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
