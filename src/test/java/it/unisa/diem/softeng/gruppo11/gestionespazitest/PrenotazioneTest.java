/**
 * @file PrenotazioneTest.java
 * @brief Definisce la suite di test di unità per la classe Prenotazione.
 *
 * Questo file contiene l'implementazione della classe di test PrenotazioneTest,
 * responsabile della verifica funzionale del costruttore e di tutti i metodi
 * accessori (getter) e mutatori (setter) dell'entità di dominio Prenotazione.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.gestionespazitest;

import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.TipoAttivita;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi dell'entità Prenotazione.
 *
 * La classe PrenotazioneTest istanzia un oggetto Prenotazione completo di aula,
 * docente, tipo attività, intervallo temporale, token operatore e identificativo
 * di ricorrenza, verificando la corretta restituzione e modifica di ciascun attributo.
 *
 * @see Prenotazione
 * @see Aula
 * @see Docente
 * @see TipoAttivita
 */
public class PrenotazioneTest {

    private Prenotazione prenotazione;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private LocalDateTime inizio;
    private LocalDateTime fine;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia gli oggetti di supporto Aula, Docente, TipoAttivita e gli estremi
     * temporali inizio e fine, costruendo una nuova istanza di Prenotazione con
     * valori predefiniti.
     *
     * @post aula, docente, tipoAttivita, inizio, fine e prenotazione sono inizializzati e pronti per il test.
     */
    @BeforeEach
    public void setUp() {
        aula = new Aula("2fe", "Aula 1", "E2", 1, 150, true, true);
        docente = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
        tipoAttivita = TipoAttivita.values()[0];
        inizio = LocalDateTime.of(2026, 12, 11, 9, 0);
        fine = LocalDateTime.of(2026, 12, 11, 11, 0);

        prenotazione = new Prenotazione(
                "PR-1",
                aula,
                docente,
                tipoAttivita,
                "Ingegneria del Software",
                inizio,
                fine,
                "TOK-123",
                "RIC-1"
        );
    }

    /**
     * @brief Verifica che getId() restituisca l'identificativo univoco della prenotazione.
     *
     * @pre  prenotazione è inizializzata con ID "PR-1".
     * @post getId() restituisce "PR-1".
     */
    @Test
    public void testGetId() {
        assertEquals("PR-1", prenotazione.getId());
    }

    /**
     * @brief Verifica che getAula() restituisca l'aula associata alla prenotazione.
     *
     * @pre  prenotazione è inizializzata con l'istanza aula.
     * @post getAula() restituisce l'oggetto aula atteso.
     */
    @Test
    public void testGetAula() {
        assertEquals(aula, prenotazione.getAula());
    }

    /**
     * @brief Verifica che getDocente() restituisca il docente associato alla prenotazione.
     *
     * @pre  prenotazione è inizializzata con l'istanza docente.
     * @post getDocente() restituisce l'oggetto docente atteso.
     */
    @Test
    public void testGetDocente() {
        assertEquals(docente, prenotazione.getDocente());
    }

    /**
     * @brief Verifica che getTipoAttivita() restituisca la tipologia di attività della prenotazione.
     *
     * @pre  prenotazione è inizializzata con tipoAttivita.
     * @post getTipoAttivita() restituisce il valore TipoAttivita atteso.
     */
    @Test
    public void testGetTipoAttivita() {
        assertEquals(tipoAttivita, prenotazione.getTipoAttivita());
    }

    /**
     * @brief Verifica che getDenominazioneAttivita() restituisca la denominazione dell'attività.
     *
     * @pre  prenotazione è inizializzata con denominazione "Ingegneria del Software".
     * @post getDenominazioneAttivita() restituisce "Ingegneria del Software".
     */
    @Test
    public void testGetDenominazioneAttivita() {
        assertEquals("Ingegneria del Software", prenotazione.getDenominazioneAttivita());
    }

    /**
     * @brief Verifica che getDataOraInizio() restituisca la data e l'ora di inizio della prenotazione.
     *
     * @pre  prenotazione è inizializzata con inizio.
     * @post getDataOraInizio() restituisce il LocalDateTime di inizio atteso.
     */
    @Test
    public void testGetDataOraInizio() {
        assertEquals(inizio, prenotazione.getDataOraInizio());
    }

    /**
     * @brief Verifica che getDataOraFine() restituisca la data e l'ora di fine della prenotazione.
     *
     * @pre  prenotazione è inizializzata con fine.
     * @post getDataOraFine() restituisce il LocalDateTime di fine atteso.
     */
    @Test
    public void testGetDataOraFine() {
        assertEquals(fine, prenotazione.getDataOraFine());
    }

    /**
     * @brief Verifica che getTokenOperatore() restituisca il token dell'operatore che ha registrato la prenotazione.
     *
     * @pre  prenotazione è inizializzata con token "TOK-123".
     * @post getTokenOperatore() restituisce "TOK-123".
     */
    @Test
    public void testGetTokenOperatore() {
        assertEquals("TOK-123", prenotazione.getTokenOperatore());
    }

    /**
     * @brief Verifica che getIdRicorrenza() restituisca l'identificativo della ricorrenza associata.
     *
     * @pre  prenotazione è inizializzata con idRicorrenza "RIC-1".
     * @post getIdRicorrenza() restituisce "RIC-1".
     */
    @Test
    public void testGetIdRicorrenza() {
        assertEquals("RIC-1", prenotazione.getIdRicorrenza());
    }

    /**
     * @brief Verifica l'aggiornamento dell'aula associata alla prenotazione tramite setAula().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getAula() restituisce la nuova istanza nuovaAula.
     */
    @Test
    public void testSetAula() {
        Aula nuovaAula = new Aula("3gh", "Aula 3", "E3", 2, 200, true, true);
        prenotazione.setAula(nuovaAula);
        assertEquals(nuovaAula, prenotazione.getAula());
    }

    /**
     * @brief Verifica l'aggiornamento del docente associato alla prenotazione tramite setDocente().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getDocente() restituisce la nuova istanza nuovoDocente.
     */
    @Test
    public void testSetDocente() {
        Docente nuovoDocente = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIIN", new ArrayList<>());
        prenotazione.setDocente(nuovoDocente);
        assertEquals(nuovoDocente, prenotazione.getDocente());
    }

    /**
     * @brief Verifica l'aggiornamento della tipologia di attività tramite setTipoAttivita().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getTipoAttivita() restituisce nuovoTipo.
     */
    @Test
    public void testSetTipoAttivita() {
        TipoAttivita[] valori = TipoAttivita.values();
        TipoAttivita nuovoTipo = valori[valori.length - 1];
        prenotazione.setTipoAttivita(nuovoTipo);
        assertEquals(nuovoTipo, prenotazione.getTipoAttivita());
    }

    /**
     * @brief Verifica l'aggiornamento della denominazione dell'attività tramite setDenominazioneAttivita().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getDenominazioneAttivita() restituisce "Basi di Dati".
     */
    @Test
    public void testSetDenominazioneAttivita() {
        prenotazione.setDenominazioneAttivita("Basi di Dati");
        assertEquals("Basi di Dati", prenotazione.getDenominazioneAttivita());
    }

    /**
     * @brief Verifica l'aggiornamento della data e ora di inizio tramite setDataOraInizio().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getDataOraInizio() restituisce nuovoInizio.
     */
    @Test
    public void testSetDataOraInizio() {
        LocalDateTime nuovoInizio = LocalDateTime.of(2026, 12, 12, 10, 0);
        prenotazione.setDataOraInizio(nuovoInizio);
        assertEquals(nuovoInizio, prenotazione.getDataOraInizio());
    }

    /**
     * @brief Verifica l'aggiornamento della data e ora di fine tramite setDataOraFine().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getDataOraFine() restituisce nuovaFine.
     */
    @Test
    public void testSetDataOraFine() {
        LocalDateTime nuovaFine = LocalDateTime.of(2026, 12, 12, 12, 0);
        prenotazione.setDataOraFine(nuovaFine);
        assertEquals(nuovaFine, prenotazione.getDataOraFine());
    }

    /**
     * @brief Verifica l'aggiornamento del token operatore tramite setTokenOperatore().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getTokenOperatore() restituisce "TOK-999".
     */
    @Test
    public void testSetTokenOperatore() {
        prenotazione.setTokenOperatore("TOK-999");
        assertEquals("TOK-999", prenotazione.getTokenOperatore());
    }

    /**
     * @brief Verifica l'aggiornamento dell'identificativo di ricorrenza tramite setIdRicorrenza().
     *
     * @pre  prenotazione è inizializzata.
     * @post prenotazione.getIdRicorrenza() restituisce "RIC-999".
     */
    @Test
    public void testSetIdRicorrenza() {
        prenotazione.setIdRicorrenza("RIC-999");
        assertEquals("RIC-999", prenotazione.getIdRicorrenza());
    }
}