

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

public class PrenotazioneTest {

    private Prenotazione prenotazione;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private LocalDateTime inizio;
    private LocalDateTime fine;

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

    @Test
    public void testGetId() {
        assertEquals("PR-1", prenotazione.getId());
    }

    @Test
    public void testGetAula() {
        assertEquals(aula, prenotazione.getAula());
    }

    @Test
    public void testGetDocente() {
        assertEquals(docente, prenotazione.getDocente());
    }

    @Test
    public void testGetTipoAttivita() {
        assertEquals(tipoAttivita, prenotazione.getTipoAttivita());
    }

    @Test
    public void testGetDenominazioneAttivita() {
        assertEquals("Ingegneria del Software", prenotazione.getDenominazioneAttivita());
    }

    @Test
    public void testGetDataOraInizio() {
        assertEquals(inizio, prenotazione.getDataOraInizio());
    }

    @Test
    public void testGetDataOraFine() {
        assertEquals(fine, prenotazione.getDataOraFine());
    }

    @Test
    public void testGetTokenOperatore() {
        assertEquals("TOK-123", prenotazione.getTokenOperatore());
    }

    @Test
    public void testGetIdRicorrenza() {
        assertEquals("RIC-1", prenotazione.getIdRicorrenza());
    }

    @Test
    public void testSetAula() {
        Aula nuovaAula = new Aula("3gh", "Aula 3", "E3", 2, 200, true, true);
        prenotazione.setAula(nuovaAula);
        assertEquals(nuovaAula, prenotazione.getAula());
    }

    @Test
    public void testSetDocente() {
        Docente nuovoDocente = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIIN", new ArrayList<>());
        prenotazione.setDocente(nuovoDocente);
        assertEquals(nuovoDocente, prenotazione.getDocente());
    }

    @Test
    public void testSetTipoAttivita() {
        TipoAttivita[] valori = TipoAttivita.values();
        TipoAttivita nuovoTipo = valori[valori.length - 1];
        prenotazione.setTipoAttivita(nuovoTipo);
        assertEquals(nuovoTipo, prenotazione.getTipoAttivita());
    }

    @Test
    public void testSetDenominazioneAttivita() {
        prenotazione.setDenominazioneAttivita("Basi di Dati");
        assertEquals("Basi di Dati", prenotazione.getDenominazioneAttivita());
    }

    @Test
    public void testSetDataOraInizio() {
        LocalDateTime nuovoInizio = LocalDateTime.of(2026, 12, 12, 10, 0);
        prenotazione.setDataOraInizio(nuovoInizio);
        assertEquals(nuovoInizio, prenotazione.getDataOraInizio());
    }

    @Test
    public void testSetDataOraFine() {
        LocalDateTime nuovaFine = LocalDateTime.of(2026, 12, 12, 12, 0);
        prenotazione.setDataOraFine(nuovaFine);
        assertEquals(nuovaFine, prenotazione.getDataOraFine());
    }

    @Test
    public void testSetTokenOperatore() {
        prenotazione.setTokenOperatore("TOK-999");
        assertEquals("TOK-999", prenotazione.getTokenOperatore());
    }

    @Test
    public void testSetIdRicorrenza() {
        prenotazione.setIdRicorrenza("RIC-999");
        assertEquals("RIC-999", prenotazione.getIdRicorrenza());
    }
}