package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.Elenco;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ElencoTest {

    private ElencoImpl<String> elenco;

    @BeforeEach
    public void setUp() {
        elenco = new ElencoImpl<>();
    }

    @Test
    public void testAggiungiEGetElementi() throws DatabaseException {
        elenco.aggiungi("Elemento1");
        List<String> elementi = elenco.getElementi();

        assertNotNull(elementi);
        assertEquals(1, elementi.size());
        assertTrue(elementi.contains("Elemento1"));
    }

    @Test
    public void testEliminaElemento() throws DatabaseException {
        elenco.aggiungi("Elemento1");
        elenco.elimina("Elemento1");

        assertTrue(elenco.getElementi().isEmpty());
    }

    public static class ElencoImpl<T> extends Elenco<T> {
        private final List<T> archivio = new ArrayList<>();

        public ElencoImpl() {
            super(null); // adatta solo se il costruttore di Elenco richiede un argomento non nullo
        }

        @Override
        public void aggiungi(T elemento) throws DatabaseException {
            archivio.add(elemento);
        }

        @Override
        public void elimina(T elemento) throws DatabaseException {
            archivio.remove(elemento);
        }

        @Override
        public List<T> getElementi() throws DatabaseException {
            return new ArrayList<>(archivio);
        }
    }
}