/*
 * @file Prenotazione.java
 * @brief Definizione della classe Prenotazione
 * 
 * Questa classe rappresenta una prenotazione di un'aula da parte di un docente per un'attività specifica, 
 * contenente informazioni come l'aula prenotata, il docente, il tipo di attività, la denominazione dell'attività,
 * le date e gli orari di inizio e fine della prenotazione, e il token dell'operatore che ha effettuato la prenotazione.
 * @author Francesco Annecchiarico, Alessio Bruno
 * @date 30 November 2026 
 * 
*/
package it.unisa.diem.softeng.gruppo11.gestionespazi;

import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;

/*
 * @brief Rappresenta una prenotazione di un'aula da parte di un docente per un'attività specifica.
 * 
 * La classe prevede che ci sia un identificativo univoco per ogni prenotazione, al fine di evitare duplicati.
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
    private String idRicorrenza;

    /*
    * @brief Costruttore della classe Prenotazione.
    * @paramin id Identificativo univoco della prenotazione.
    * @paramin aula Aula prenotata.
    * @paramin docente Docente che ha effettuato la prenotazione.
    * @paramin tipoAttivita Tipo di attività per cui è stata effettuata la prenotazione.
    * @paramin denominazioneAttivita Denominazione dell'attività per cui è stata effettuata la prenotazione.
    * @paramin dataOraInizio Data e ora di inizio della prenotazione.
    * @paramin dataOraFine Data e ora di fine della prenotazione.
    * @paramin tokenOperatore Token dell'operatore che ha effettuato la prenotazione.
    * 
    * @pre L'id deve essere univoco per ogni prenotazione.
    * @post Viene creata un'istanza della classe Prenotazione con i parametri forniti.
    * 
    * @return Un'istanza della classe Prenotazione.
    * @throws IllegalArgumentException Se l'id non è univoco o se i parametri non sono validi. 
    */

    public Prenotazione (String id, Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazioneAttivita, LocalDateTime dataOraInizio, LocalDateTime dataOraFine, String tokenOperatore,String idRicorrenza){
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
        this.dataOraInizio = dataOraInizio;
        this.dataOraFine = dataOraFine;
        this.tokenOperatore = tokenOperatore;
        this.idRicorrenza=idRicorrenza;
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
    public String getIdRicorrenza (){
        return this.idRicorrenza;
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
    public void setIdRicorrenza (String idRicorrenza){
        this.idRicorrenza=idRicorrenza;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (!o.getClass().equals(this.getClass())) return false;
        Prenotazione that = (Prenotazione) o;
        return this.id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return (this.id.hashCode());
    }
    
}
