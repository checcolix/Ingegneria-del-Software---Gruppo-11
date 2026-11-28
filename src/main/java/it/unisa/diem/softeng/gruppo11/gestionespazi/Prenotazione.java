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
}
