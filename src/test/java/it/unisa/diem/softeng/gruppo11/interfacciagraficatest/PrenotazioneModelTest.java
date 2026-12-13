package it.unisa.diem.softeng.gruppo11.interfacciagraficatest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoPrenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Aula;
import it.unisa.diem.softeng.gruppo11.gestionespazi.AuleDisponibiliSearcher;
import it.unisa.diem.softeng.gruppo11.gestionespazi.Prenotazione;
import it.unisa.diem.softeng.gruppo11.gestionespazi.TipoAttivita;
import it.unisa.diem.softeng.gruppo11.interfacciagrafica.PrenotazioneModel;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità per la classe PrenotazioneModel.
 * @author ALESSIO BRUNO
 */
public class PrenotazioneModelTest {

    private PrenotazioneModel instance;
    private ElencoPrenotazione elenco;
    private RepositoryPrenotazioniFake repositoryFake;
    private SearcherFake searcherFake;

    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() throws DatabaseException {
        repositoryFake = new RepositoryPrenotazioniFake();
        elenco = new ElencoPrenotazione(repositoryFake);
        searcherFake = new SearcherFake();
        instance = new PrenotazioneModel(elenco, searcherFake);

        aula1 = new Aula("A01", "Aula P1", "Edificio F", 0, 120, true, true);
        aula2 = new Aula("A02", "Aula P2", "Edificio F", 1, 80, true, true);

        docente1 = new Docente("Mario", "Rossi", "m.rossi@unisa.it", "DIEM", new ArrayList<>());
        docente2 = new Docente("Luigi", "Bianchi", "l.bianchi@unisa.it", "DIEM", new ArrayList<>());
    }

    // =========================================================================
    // 1. TEST getAuleLibere
    // =========================================================================

    @Test
    public void testGetAuleLibere() throws Exception {
        searcherFake.setAuleDaRestituire(Arrays.asList(aula1, aula2));

        List<LocalDateTime[]> occorrenze = Collections.singletonList(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0)}
        );

        List<Aula> result = instance.getAuleLibere(occorrenze);

        assertEquals(2, result.size());
        assertTrue(result.contains(aula1));
        assertTrue(result.contains(aula2));
    }

    @Test
    public void testGetAuleLibereDatabaseException() {
        searcherFake.setLanciaEccezione(true);

        List<LocalDateTime[]> occorrenze = Collections.emptyList();

        assertThrows(DatabaseException.class, () -> instance.getAuleLibere(occorrenze));
    }

    // =========================================================================
    // 2. TEST verificaDisponibilitaDocente
    // =========================================================================

    @Test
    public void testVerificaDisponibilitaDocenteLiberoConFasciaAdiacente() throws Exception {
        // Prenotazione esistente 11:00 - 13:00
        Prenotazione esistente = new Prenotazione(
                "P1", aula1, docente1, TipoAttivita.LezioneFrontale, "Analisi I",
                LocalDateTime.of(2026, 12, 15, 11, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                "OP1", null
        );
        repositoryFake.salva(esistente);

        // Richiesta 09:00 - 11:00 (finisce esattamente quando inizia l'altra -> nessun conflitto)
        List<LocalDateTime[]> intervalli = Collections.singletonList(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0)}
        );

        String result = instance.verificaDisponibilitaDocente(docente1, intervalli);

        assertNull(result, "Due fasce adiacenti non devono essere considerate sovrapposte");
    }

    @Test
    public void testVerificaDisponibilitaDocenteOccupato() throws Exception {
        Prenotazione esistente = new Prenotazione(
                "P1", aula1, docente1, TipoAttivita.LezioneFrontale, "Ingegneria del Software",
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 12, 0),
                "OP1", null
        );
        repositoryFake.salva(esistente);

        // Richiesta 09:00 - 11:00 -> si sovrappone dalle 10:00 alle 11:00
        List<LocalDateTime[]> intervalli = Collections.singletonList(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0)}
        );

        String result = instance.verificaDisponibilitaDocente(docente1, intervalli);

        assertNotNull(result);
        assertTrue(result.contains("Mario Rossi"));
        assertTrue(result.contains("15/12/2026 09:00 - 11:00"));
    }

    @Test
    public void testVerificaDisponibilitaDocenteErroreDatabase() {
        repositoryFake.setLanciaEccezione(true);

        List<LocalDateTime[]> intervalli = Collections.singletonList(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0)}
        );

        String result = instance.verificaDisponibilitaDocente(docente1, intervalli);

        assertNotNull(result);
        assertTrue(result.contains("Impossibile verificare la disponibilità del docente"));
    }

    // =========================================================================
    // 3. TEST eliminaPrenotazioneRicorrente
    // =========================================================================

    @Test
    public void testEliminaPrenotazioneRicorrenteConIntervallo() throws Exception {
        String idRic = "RIC-100";

        Prenotazione p1 = new Prenotazione("P1", aula1, docente1, TipoAttivita.LezioneFrontale, "Corso",
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 11, 0), "OP1", idRic);
        Prenotazione p2 = new Prenotazione("P2", aula1, docente1, TipoAttivita.LezioneFrontale, "Corso",
                LocalDateTime.of(2026, 12, 8, 9, 0), LocalDateTime.of(2026, 12, 8, 11, 0), "OP1", idRic);
        Prenotazione p3 = new Prenotazione("P3", aula1, docente1, TipoAttivita.LezioneFrontale, "Corso",
                LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 11, 0), "OP1", idRic);
        Prenotazione pAltraRic = new Prenotazione("P4", aula2, docente2, TipoAttivita.Esame, "Esame",
                LocalDateTime.of(2026, 12, 8, 9, 0), LocalDateTime.of(2026, 12, 8, 11, 0), "OP1", "RIC-999");

        instance.aggiungi(p1);
        instance.aggiungi(p2);
        instance.aggiungi(p3);
        instance.aggiungi(pAltraRic);

        // Elimina dal 05/12/2026 al 15/12/2026 (estremi inclusi -> elimina p2 e p3, lascia p1 e pAltraRic)
        instance.eliminaPrenotazioneRicorrente(p1, LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 15));

        assertEquals(2, instance.getLista().size());
        assertTrue(instance.getLista().contains(p1));
        assertTrue(instance.getLista().contains(pAltraRic));
        assertFalse(instance.getLista().contains(p2));
        assertFalse(instance.getLista().contains(p3));
        assertEquals(2, repositoryFake.scaricaTutti().size());
    }

    @Test
    public void testEliminaPrenotazioneNonRicorrenteNonFaNulla() throws Exception {
        Prenotazione singola = new Prenotazione("P1", aula1, docente1, TipoAttivita.Seminario, "Seminario",
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 11, 0), "OP1", null);
        instance.aggiungi(singola);

        instance.eliminaPrenotazioneRicorrente(singola, null, null);

        assertEquals(1, instance.getLista().size());
    }

    // =========================================================================
    // 4. TEST modificaRicorrenzeFuture
    // =========================================================================

    @Test
    public void testModificaRicorrenzeFutureTutteOk() throws Exception {
        String idRic = "RIC-200";
        LocalDateTime adesso = LocalDateTime.now();

        Prenotazione passata = new Prenotazione("P_OLD", aula1, docente1, TipoAttivita.LezioneFrontale, "Vecchio Titolo",
                adesso.minusDays(7), adesso.minusDays(7).plusHours(2), "OP1", idRic);
        Prenotazione futura1 = new Prenotazione("P_FUT1", aula1, docente1, TipoAttivita.LezioneFrontale, "Vecchio Titolo",
                adesso.plusDays(1), adesso.plusDays(1).plusHours(2), "OP1", idRic);
        Prenotazione futura2 = new Prenotazione("P_FUT2", aula1, docente1, TipoAttivita.LezioneFrontale, "Vecchio Titolo",
                adesso.plusDays(8), adesso.plusDays(8).plusHours(2), "OP1", idRic);

        instance.aggiungi(passata);
        instance.aggiungi(futura1);
        instance.aggiungi(futura2);

        boolean result = instance.modificaRicorrenzeFuture(
                passata, aula2, docente2, TipoAttivita.Laboratorio, "Nuovo Titolo");

        assertTrue(result);
        // La passata resta invariata
        assertEquals(aula1, passata.getAula());
        assertEquals(docente1, passata.getDocente());
        assertEquals("Vecchio Titolo", passata.getDenominazioneAttivita());

        // Le future sono state aggiornate
        assertEquals(aula2, futura1.getAula());
        assertEquals(docente2, futura1.getDocente());
        assertEquals(TipoAttivita.Laboratorio, futura1.getTipoAttivita());
        assertEquals("Nuovo Titolo", futura1.getDenominazioneAttivita());

        assertEquals(aula2, futura2.getAula());
        assertEquals(docente2, futura2.getDocente());
    }

    @Test
    public void testModificaRicorrenzeFutureConConflittoParziale() throws Exception {
        String idRic = "RIC-300";
        LocalDateTime adesso = LocalDateTime.now();

        Prenotazione futura1 = new Prenotazione("P_FUT1", aula1, docente1, TipoAttivita.LezioneFrontale, "Corso",
                adesso.plusDays(1), adesso.plusDays(1).plusHours(2), "OP1", idRic);
        Prenotazione futura2 = new Prenotazione("P_FUT2", aula1, docente1, TipoAttivita.LezioneFrontale, "Corso",
                adesso.plusDays(8), adesso.plusDays(8).plusHours(2), "OP1", idRic);

        // Prenotazione di un altro corso che occupa già aula2 nello stesso orario di futura2
        Prenotazione ostacolo = new Prenotazione("P_OST", aula2, docente2, TipoAttivita.Esame, "Altro Esame",
                adesso.plusDays(8), adesso.plusDays(8).plusHours(2), "OP1", null);

        instance.aggiungi(futura1);
        instance.aggiungi(futura2);
        instance.aggiungi(ostacolo);

        boolean result = instance.modificaRicorrenzeFuture(
                futura1, aula2, docente1, TipoAttivita.Esercitazione, "Corso Aggiornato");

        assertFalse(result, "Deve restituire false perché futura2 trova aula2 già occupata");
        // futura1 però deve essere stata aggiornata regolarmente
        assertEquals(aula2, futura1.getAula());
        assertEquals("Corso Aggiornato", futura1.getDenominazioneAttivita());
        // futura2 resta nell'aula originale
        assertEquals(aula1, futura2.getAula());
    }

    @Test
    public void testModificaRicorrenzeFutureNonRicorrente() throws Exception {
        System.out.println("modificaRicorrenzeFuture - idRicorrenza null");
        Prenotazione singola = new Prenotazione("P_SING", aula1, docente1, TipoAttivita.Altro, "Riunione",
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(1), "OP1", null);

        assertFalse(instance.modificaRicorrenzeFuture(singola, aula2, docente2, TipoAttivita.Esame, "Test"));
    }

    // =========================================================================
    // 5. TEST generaIntervalliRicorrenti
    // =========================================================================

    @Test
    public void testGeneraIntervalliRicorrenti() {
        System.out.println("generaIntervalliRicorrenti");
        // 14, 21 e 28 Dicembre 2026 sono tutti lunedì
        LocalDate dataInizio = LocalDate.of(2026, 12, 14);
        LocalDate dataFine = LocalDate.of(2026, 12, 28);
        int passoSettimane = 1;

        Map<DayOfWeek, LocalTime[]> orariPerGiorno = new HashMap<>();
        orariPerGiorno.put(DayOfWeek.MONDAY, new LocalTime[]{LocalTime.of(9, 0), LocalTime.of(11, 0)});

        List<LocalDateTime[]> result = PrenotazioneModel.generaIntervalliRicorrenti(
                dataInizio, dataFine, passoSettimane, orariPerGiorno);

        assertEquals(3, result.size());
        assertArrayEquals(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 14, 9, 0), LocalDateTime.of(2026, 12, 14, 11, 0)},
                result.get(0));
        assertArrayEquals(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 21, 9, 0), LocalDateTime.of(2026, 12, 21, 11, 0)},
                result.get(1));
        assertArrayEquals(
                new LocalDateTime[]{LocalDateTime.of(2026, 12, 28, 9, 0), LocalDateTime.of(2026, 12, 28, 11, 0)},
                result.get(2));
    }

    @Test
    public void testGeneraIntervalliRicorrentiPassoBisettimanale() {
        System.out.println("generaIntervalliRicorrenti - passo 2 settimane");
        LocalDate dataInizio = LocalDate.of(2026, 12, 14);
        LocalDate dataFine = LocalDate.of(2026, 12, 28);

        Map<DayOfWeek, LocalTime[]> orariPerGiorno = new HashMap<>();
        orariPerGiorno.put(DayOfWeek.MONDAY, new LocalTime[]{LocalTime.of(14, 0), LocalTime.of(16, 0)});

        List<LocalDateTime[]> result = PrenotazioneModel.generaIntervalliRicorrenti(
                dataInizio, dataFine, 2, orariPerGiorno);

        // Solo 14 Dicembre e 28 Dicembre
        assertEquals(2, result.size());
    }

    // =========================================================================
    // CLASSI STUB IN MEMORIA (sostituiscono il DB senza librerie esterne)
    // =========================================================================

    private static class RepositoryPrenotazioniFake implements Repository<Prenotazione> {

        private final Map<String, Prenotazione> storage = new LinkedHashMap<>();
        private boolean lanciaEccezione = false;

        public void setLanciaEccezione(boolean lanciaEccezione) {
            this.lanciaEccezione = lanciaEccezione;
        }

        private void checkErrore() throws DatabaseException {
            if (lanciaEccezione) {
                throw new DatabaseException("Errore simulato dal repository di test");
            }
        }

        @Override
        public List<Prenotazione> scaricaTutti() throws DatabaseException {
            checkErrore();
            return new ArrayList<>(storage.values());
        }

        @Override
        public List<Prenotazione> scaricaConFiltro(String[] campi, String[] valori) throws DatabaseException {
            checkErrore();
            List<Prenotazione> risultato = new ArrayList<>();
            for (Prenotazione p : storage.values()) {
                boolean match = true;
                for (int i = 0; i < campi.length; i++) {
                    if (valori[i] == null) continue;
                    if ("docente_email".equals(campi[i]) && !p.getDocente().getEmail().equalsIgnoreCase(valori[i])) {
                        match = false;
                    }
                    if ("aula_codice".equals(campi[i]) && !p.getAula().getCodice().equalsIgnoreCase(valori[i])) {
                        match = false;
                    }
                }
                if (match) {
                    risultato.add(p);
                }
            }
            return risultato;
        }

        @Override
        public void salva(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.put(elemento.getId(), elemento);
        }

        @Override
        public void elimina(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.remove(elemento.getId());
        }

        @Override
        public void aggiorna(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.put(elemento.getId(), elemento);
        }
    }

    private static class SearcherFake implements AuleDisponibiliSearcher {

        private List<Aula> auleDaRestituire = new ArrayList<>();
        private boolean lanciaEccezione = false;

        public void setAuleDaRestituire(List<Aula> auleDaRestituire) {
            this.auleDaRestituire = auleDaRestituire;
        }

        public void setLanciaEccezione(boolean lanciaEccezione) {
            this.lanciaEccezione = lanciaEccezione;
        }

        @Override
        public List<Aula> trovaAuleDisponibili(List<LocalDateTime[]> occorrenze) throws DatabaseException {
            if (lanciaEccezione) {
                throw new DatabaseException("Errore simulato nella ricerca aule");
            }
            return auleDaRestituire;
        }
    }
}