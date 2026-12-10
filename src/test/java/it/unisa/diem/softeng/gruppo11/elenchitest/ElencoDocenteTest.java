package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoDocente;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoDocenteTest {

    private FakeDocenteRepository repo;
    private ElencoDocente elenco;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() {
        repo = new FakeDocenteRepository();
        elenco = new ElencoDocente(repo);
        docente1 = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
        docente2 = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIIN", new ArrayList<>());
    }

    @Test
    public void testAggiungiNuovoDocenteEBloccaDuplicato() throws DatabaseException {
        elenco.aggiungi(docente1);
        assertEquals(1, elenco.getElementi().size());
        assertEquals(1, repo.salvati.size());

        // Stessa email: putIfAbsent non deve sovrascrivere né salvare di nuovo
        Docente duplicato = new Docente("Altro", "Nome", "p.bruno@unisa.it", "DIIN", new ArrayList<>());
        elenco.aggiungi(duplicato);
        assertEquals(1, elenco.getElementi().size());
        assertEquals("Paolo", elenco.getElementi().get(0).getNome());
        assertEquals(1, repo.salvati.size());
    }

    @Test
    public void testEliminaDocente() throws DatabaseException {
        elenco.aggiungi(docente1);
        elenco.elimina(docente1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    @Test
    public void testGetElementiTuttiPopolaSenzaDuplicati() throws DatabaseException {
        elenco.aggiungi(docente1);
        repo.archivio.put(docente1.getEmail(), new Docente("VersioneDB", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>()));
        repo.archivio.put(docente2.getEmail(), docente2);

        List<Docente> tutti = elenco.getElementiTutti();
        assertEquals(2, tutti.size());

        Docente trovata = null;
        for (Docente d : elenco.getElementi()) {
            if ("p.bruno@unisa.it".equals(d.getEmail())) {
                trovata = d;
                break;
            }
        }
        assertNotNull(trovata);
        // putIfAbsent mantiene l'istanza già presente in runtime
        assertEquals("Paolo", trovata.getNome());
    }

    @Test
    public void testModificaDocenteValida() throws DatabaseException {
        elenco.aggiungi(docente1);

        boolean modificato = elenco.modificaDocente(docente1, "Paolo Maria", "Bruno Rossi", "DIPINF");
        assertTrue(modificato);
        assertEquals("Paolo Maria", docente1.getNome());
        assertEquals("Bruno Rossi", docente1.getCognome());
        assertEquals("DIPINF", docente1.getDipartimento());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaDocenteIgnoraCampiBlank() throws DatabaseException {
        elenco.aggiungi(docente1);

        boolean modificato = elenco.modificaDocente(docente1, "   ", "", "DIIN");
        assertTrue(modificato);
        assertEquals("Paolo", docente1.getNome());
        assertEquals("Bruno", docente1.getCognome());
        assertEquals("DIIN", docente1.getDipartimento());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaDocenteNonPresente() throws DatabaseException {
        assertFalse(elenco.modificaDocente(docente1, "Nuovo", "Cognome", "DIEM"));
        assertFalse(elenco.modificaDocente(null, "Nuovo", "Cognome", "DIEM"));
        assertEquals(0, repo.aggiornati.size());
    }

    @Test
    public void testCercaInoltraFiltri() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(docente2);
        List<Docente> trovati = elenco.cerca("Verdi", "l.verdi@unisa.it", "DIIN");

        assertEquals(1, trovati.size());
        assertEquals("l.verdi@unisa.it", trovati.get(0).getEmail());
        assertArrayEquals(new String[]{"cognome", "email", "dipartimento"}, repo.ultimiFiltri);
        assertArrayEquals(new String[]{"Verdi", "l.verdi@unisa.it", "DIIN"}, repo.ultimiValori);
    }

    private static class FakeDocenteRepository implements Repository<Docente> {
        final Map<String, Docente> archivio = new LinkedHashMap<>();
        final List<Docente> salvati = new ArrayList<>();
        final List<Docente> eliminati = new ArrayList<>();
        final List<Docente> aggiornati = new ArrayList<>();
        List<Docente> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        @Override
        public void salva(Docente entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getEmail(), entity);
        }

        @Override
        public void elimina(Docente entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getEmail());
        }

        @Override
        public void aggiorna(Docente entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getEmail(), entity);
        }

        @Override
        public List<Docente> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        @Override
        public List<Docente> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}