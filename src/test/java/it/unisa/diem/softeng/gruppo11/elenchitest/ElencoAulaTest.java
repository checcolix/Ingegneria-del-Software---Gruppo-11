package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoAula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoAulaTest {

    private FakeAulaRepository repo;
    private ElencoAula elenco;
    private Aula aula1;
    private Aula aula2;

    @BeforeEach
    public void setUp() {
        repo = new FakeAulaRepository();
        elenco = new ElencoAula(repo);
        aula1 = new Aula("A1", "Aula 1", "E2", 1, 120, true, true);
        aula2 = new Aula("A2", "Aula 2", "F4", 2, 200, false, true);
    }

    @Test
    public void testAggiungiNuovaAulaEBloccaDuplicato() throws DatabaseException {
        elenco.aggiungi(aula1);
        assertEquals(1, elenco.getElementi().size());
        assertEquals(1, repo.salvati.size());

        Aula duplicato = new Aula("A1", "Altro Nome", "E2", 1, 120, true, true);
        elenco.aggiungi(duplicato);
        assertEquals(1, elenco.getElementi().size());
        assertEquals("Aula 1", elenco.getElementi().get(0).getNome());
        assertEquals(1, repo.salvati.size());
    }

    @Test
    public void testEliminaAula() throws DatabaseException {
        elenco.aggiungi(aula1);
        elenco.elimina(aula1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    @Test
    public void testGetElementiTuttiPopolaSenzaDuplicati() throws DatabaseException {
        elenco.aggiungi(aula1);
        repo.archivio.put(aula1.getCodice(), new Aula("A1", "VersioneDB", "E2", 1, 120, true, true));
        repo.archivio.put(aula2.getCodice(), aula2);

        List<Aula> tutti = elenco.getElementiTutti();
        assertEquals(2, tutti.size());

        Aula trovata = null;
        for (Aula a : elenco.getElementi()) {
            if ("A1".equals(a.getCodice())) {
                trovata = a;
                break;
            }
        }
        assertNotNull(trovata);
        assertEquals("Aula 1", trovata.getNome());
    }

    @Test
    public void testModificaAulaValida() throws DatabaseException {
        elenco.aggiungi(aula1);

        boolean modificata = elenco.modificaAula(aula1, "Aula Magna", "E1", 0, 250, false);
        assertTrue(modificata);
        assertEquals("Aula Magna", aula1.getNome());
        assertEquals("E1", aula1.getEdificio());
        assertEquals(0, aula1.getPiano());
        assertEquals(250, aula1.getCapienza());
        assertFalse(aula1.isElettrificata());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaAulaConCapienzaNull() throws DatabaseException {
        elenco.aggiungi(aula1);

        boolean modificata = elenco.modificaAula(aula1, "Aula Nuova", "E2", 1, null, true);
        assertTrue(modificata);
        assertEquals(120, aula1.getCapienza());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaAulaNonPresenteOCapienzaNonValida() throws DatabaseException {
        assertFalse(elenco.modificaAula(aula1, "Nome", "E2", 1, 100, true));
        assertFalse(elenco.modificaAula(null, "Nome", "E2", 1, 100, true));

        elenco.aggiungi(aula1);
        assertFalse(elenco.modificaAula(aula1, "Nome", "E2", 1, 0, true));
        assertEquals(0, repo.aggiornati.size());
    }

    @Test
    public void testCercaInoltraFiltri() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(aula2);
        List<Aula> trovate = elenco.cerca("Aula 2", "A2", 200, false);

        assertEquals(1, trovate.size());
        assertEquals("A2", trovate.get(0).getCodice());
        assertArrayEquals(new String[]{"nome", "codice", "capienza", "elettrificata"}, repo.ultimiFiltri);
        assertArrayEquals(new String[]{"Aula 2", "A2", "200", "false"}, repo.ultimiValori);
    }

    @Test
    public void testCercaDisponibiliNonAncoraSupportato() {
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 11, 9, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 12, 11, 11, 0);
        try {
            elenco.cercaDisponibili(inizio, fine);
            fail("Era attesa UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertNotNull(e);
        }
    }

    private static class FakeAulaRepository implements Repository<Aula> {
        final Map<String, Aula> archivio = new LinkedHashMap<>();
        final List<Aula> salvati = new ArrayList<>();
        final List<Aula> eliminati = new ArrayList<>();
        final List<Aula> aggiornati = new ArrayList<>();
        List<Aula> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        @Override
        public void salva(Aula entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getCodice(), entity);
        }

        @Override
        public void elimina(Aula entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getCodice());
        }

        @Override
        public void aggiorna(Aula entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getCodice(), entity);
        }

        @Override
        public List<Aula> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        @Override
        public List<Aula> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}