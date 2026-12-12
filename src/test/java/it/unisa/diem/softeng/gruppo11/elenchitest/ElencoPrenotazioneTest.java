package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.TipoAttivita;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoPrenotazioneTest {

    private FakePrenotazioneRepository repo;
    private ElencoPrenotazione elenco;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private Prenotazione pren1;
    private Prenotazione pren2;
    private LocalDateTime inizio;
    private LocalDateTime fine;

    @BeforeEach
    public void setUp() {
        repo = new FakePrenotazioneRepository();
        elenco = new ElencoPrenotazione(repo);

        aula1 = new Aula("A1", "Aula 1", "E2", 1, 120, true, true);
        aula2 = new Aula("A2", "Aula 2", "F4", 2, 200, false, true);
        docente1 = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
        docente2 = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIIN", new ArrayList<>());

        inizio = LocalDateTime.of(2026, 12, 11, 9, 0);
        fine = LocalDateTime.of(2026, 12, 11, 11, 0);

        TipoAttivita tipo = TipoAttivita.values()[0];
        pren1 = new Prenotazione("P1", aula1, docente1, tipo, "IS", inizio, fine, "TOK-1", "RIC-1");
        pren2 = new Prenotazione("P2", aula2, docente2, tipo, "BD", inizio.plusHours(2), fine.plusHours(2), "TOK-1", "RIC-2");
    }

    @Test
    public void testAggiungiEGetElementi() throws DatabaseException {
        elenco.aggiungi(pren1);
        assertEquals(1, elenco.getElementi().size());
        assertEquals(1, repo.salvati.size());

        // Stesso ID: non deve duplicare né salvare di nuovo
        Prenotazione duplicato = new Prenotazione("P1", aula2, docente2, TipoAttivita.values()[0], "Altro", inizio, fine, "TOK-2", "RIC-1");
        elenco.aggiungi(duplicato);
        assertEquals(1, elenco.getElementi().size());
        assertEquals(1, repo.salvati.size());
    }

    @Test
    public void testElimina() throws DatabaseException {
        elenco.aggiungi(pren1);
        elenco.elimina(pren1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    @Test
    public void testGetElementiTutti() throws DatabaseException {
        elenco.aggiungi(pren1);
        repo.archivio.put(pren2.getId(), pren2);

        List<Prenotazione> tutte = elenco.getElementiTutti();
        assertEquals(2, tutte.size());
    }
    /* Da rifare
    @Test
    public void testGetAuleLibereConRepositoryNonPrenotazioneRepository() throws DatabaseException {
        List<LocalDateTime[]> occorrenze = new ArrayList<>();
        occorrenze.add(new LocalDateTime[]{inizio, fine});
        assertNull(elenco.getAuleLibere(occorrenze));
    }*/

    @Test
    public void testCercaInoltraFiltri() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(pren1);
        String tipoStr = TipoAttivita.values()[0].toString();

        List<Prenotazione> trovate = elenco.cerca("A1", "p.bruno@unisa.it", tipoStr, "IS", inizio, fine, "RIC-1");

        assertEquals(1, trovate.size());
        assertEquals("P1", trovate.get(0).getId());
        assertArrayEquals(
                new String[]{"aula_codice", "docente_email", "tipo_attivita", "denominazione_attivita", "data_ora_inizio", "data_ora_fine", "id_ricorrenza"},
                repo.ultimiFiltri
        );
        assertArrayEquals(
                new String[]{"A1", "p.bruno@unisa.it", tipoStr, "IS", inizio.toString(), fine.toString(), "RIC-1"},
                repo.ultimiValori
        );
    }

    @Test
    public void testModificaPrenotazioneValida() throws DatabaseException {
        elenco.aggiungi(pren1);
        repo.archivio.put(pren1.getId(), pren1);

        LocalDateTime nuovoInizio = inizio.plusHours(3);
        LocalDateTime nuovaFine = fine.plusHours(3);
        TipoAttivita nuovoTipo = TipoAttivita.values()[TipoAttivita.values().length - 1];

        boolean modificata = elenco.modificaPrenotazione(
                pren1, aula2, docente2, nuovoTipo, "  Laboratorio  ", nuovoInizio, nuovaFine, "  TOK-MOD  "
        );

        assertTrue(modificata);
        assertEquals(aula2, pren1.getAula());
        assertEquals(docente2, pren1.getDocente());
        assertEquals(nuovoTipo, pren1.getTipoAttivita());
        assertEquals("Laboratorio", pren1.getDenominazioneAttivita());
        assertEquals(nuovoInizio, pren1.getDataOraInizio());
        assertEquals(nuovaFine, pren1.getDataOraFine());
        assertEquals("TOK-MOD", pren1.getTokenOperatore());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaPrenotazioneRifiutaOrarioNonValidoESovrapposizione() throws DatabaseException {
        elenco.aggiungi(pren1);
        repo.archivio.put(pren1.getId(), pren1);

        // Fine uguale o precedente a inizio -> false
        assertFalse(elenco.modificaPrenotazione(
                pren1, aula1, docente1, TipoAttivita.values()[0], "IS", fine, inizio, "TOK-MOD"
        ));

        // Sovrapposizione su aula1 nella stessa fascia oraria -> false
        Prenotazione conflittoAula = new Prenotazione(
                "P-CONFLITTO", aula1, docente2, TipoAttivita.values()[0], "Conflitto",
                inizio.plusMinutes(30), fine.plusMinutes(30), "TOK-2", "RIC-3"
        );
        repo.archivio.put(conflittoAula.getId(), conflittoAula);

        assertFalse(elenco.modificaPrenotazione(
                pren1, aula1, docente1, TipoAttivita.values()[0], "IS", inizio, fine, "TOK-MOD"
        ));
        assertEquals(0, repo.aggiornati.size());
    }

    @Test
    public void testModificaPrenotazioneRifiutaSovrapposizioneDocente() throws DatabaseException {
        elenco.aggiungi(pren1);
        repo.archivio.put(pren1.getId(), pren1);

        // Stesso docente1 su aula2 in fascia sovrapposta -> false
        Prenotazione conflittoDocente = new Prenotazione(
                "P-DOC", aula2, docente1, TipoAttivita.values()[0], "Altra Lezione",
                inizio.plusMinutes(15), fine.plusMinutes(15), "TOK-2", "RIC-4"
        );
        repo.archivio.put(conflittoDocente.getId(), conflittoDocente);

        assertFalse(elenco.modificaPrenotazione(
                pren1, aula1, docente1, TipoAttivita.values()[0], "IS", inizio, fine, "TOK-MOD"
        ));
        assertEquals(0, repo.aggiornati.size());
    }

    @Test
    public void testModificaPrenotazioneNonPresenteENull() throws DatabaseException {
        assertFalse(elenco.modificaPrenotazione(
                pren1, aula1, docente1, TipoAttivita.values()[0], "IS", inizio, fine, "TOK-MOD"
        ));
        assertFalse(elenco.modificaPrenotazione(
                null, aula1, docente1, TipoAttivita.values()[0], "IS", inizio, fine, "TOK-MOD"
        ));
        assertEquals(0, repo.aggiornati.size());
    }

    private static class FakePrenotazioneRepository implements Repository<Prenotazione> {
        final Map<String, Prenotazione> archivio = new LinkedHashMap<>();
        final List<Prenotazione> salvati = new ArrayList<>();
        final List<Prenotazione> eliminati = new ArrayList<>();
        final List<Prenotazione> aggiornati = new ArrayList<>();
        List<Prenotazione> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        @Override
        public void salva(Prenotazione entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getId(), entity);
        }

        @Override
        public void elimina(Prenotazione entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getId());
        }

        @Override
        public void aggiorna(Prenotazione entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getId(), entity);
        }

        @Override
        public List<Prenotazione> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        @Override
        public List<Prenotazione> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}