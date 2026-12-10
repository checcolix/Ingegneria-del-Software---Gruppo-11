package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoOperatore;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoOperatoreTest {

    private FakeOperatoreRepository repo;
    private ElencoOperatore elenco;
    private Operatore op1;
    private Operatore op2;

    @BeforeEach
    public void setUp() {
        repo = new FakeOperatoreRepository();
        elenco = new ElencoOperatore(repo);

        op1 = new Operatore("TOK-1", "Mario", "Rossi", "m.rossi@unisa.it", "Pass123!");
        op2 = new Operatore("TOK-2", "Luca", "Bianchi", "l.bianchi@unisa.it", "Pass456!");
    }

    @Test
    public void testAggiungiNuovoOperatoreEBloccaDuplicatoToken() throws DatabaseException {
        elenco.aggiungi(op1);
        assertEquals(1, elenco.getElementi().size());
        assertEquals(1, repo.salvati.size());

        Operatore duplicato = new Operatore("TOK-1", "Altro", "Nome", "altro@unisa.it", "AltraPass1!");
        elenco.aggiungi(duplicato);
        assertEquals(1, elenco.getElementi().size());
        assertEquals("Mario", elenco.getElementi().get(0).getNome());
        assertEquals(1, repo.salvati.size());
    }

    @Test
    public void testEliminaOperatore() throws DatabaseException {
        elenco.aggiungi(op1);
        elenco.elimina(op1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    @Test
    public void testModificaOperatoreValida() throws DatabaseException {
        elenco.aggiungi(op1);

        boolean modificato = elenco.modificaOperatore(
                op1,
                "Mario Luigi",
                "Rossi Verdi",
                "m.rossi.nuovo@unisa.it",
                "NuovaPass99!"
        );

        assertTrue(modificato);
        assertEquals("Mario Luigi", op1.getNome());
        assertEquals("Rossi Verdi", op1.getCognome());
        assertEquals("m.rossi.nuovo@unisa.it", op1.getEmail());
        assertEquals("TOK-1", op1.getTokenAccount());
        assertEquals(1, repo.aggiornati.size());
    }

    @Test
    public void testModificaOperatoreNonPresente() throws DatabaseException {
        assertFalse(elenco.modificaOperatore(op1, "Nome", "Cognome", "mail@unisa.it", "Pass123!"));
        assertFalse(elenco.modificaOperatore(null, "Nome", "Cognome", "mail@unisa.it", "Pass123!"));
        assertEquals(0, repo.aggiornati.size());
    }

    @Test
    public void testScaricaOperatoreTrovatoVuotoEDuplicato() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(op2);
        Operatore trovato = elenco.scaricaOperatore("l.bianchi@unisa.it");
        assertNotNull(trovato);
        assertEquals("TOK-2", trovato.getTokenAccount());
        assertArrayEquals(new String[]{"email"}, repo.ultimiCampi);
        assertArrayEquals(new String[]{"l.bianchi@unisa.it"}, repo.ultimiValori);

        repo.risultatoFiltro = Collections.emptyList();
        assertNull(elenco.scaricaOperatore("inesistente@unisa.it"));

        repo.risultatoFiltro = Arrays.asList(op1, op2);
        try {
            elenco.scaricaOperatore("dup@unisa.it");
            fail("Era attesa IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    private static class FakeOperatoreRepository implements Repository<Operatore> {
        final Map<String, Operatore> archivio = new LinkedHashMap<>();
        final List<Operatore> salvati = new ArrayList<>();
        final List<Operatore> eliminati = new ArrayList<>();
        final List<Operatore> aggiornati = new ArrayList<>();
        List<Operatore> risultatoFiltro = new ArrayList<>();
        String[] ultimiCampi;
        String[] ultimiValori;

        @Override
        public void salva(Operatore entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getTokenAccount(), entity);
        }

        @Override
        public void elimina(Operatore entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getTokenAccount());
        }

        @Override
        public void aggiorna(Operatore entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getTokenAccount(), entity);
        }

        @Override
        public List<Operatore> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        @Override
        public List<Operatore> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiCampi = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}