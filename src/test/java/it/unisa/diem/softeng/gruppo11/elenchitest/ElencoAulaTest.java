/**
 * @file ElencoAulaTest.java
 * @brief Definisce la suite di test di unità per la classe ElencoAula.
 *
 * Questo file contiene l'implementazione della classe di test ElencoAulaTest,
 * responsabile della verifica funzionale e strutturale delle operazioni di
 * inserimento, eliminazione, recupero completo, modifica, ricerca filtrata e
 * gestione delle eccezioni su ElencoAula mediante un repository simulato in memoria.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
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

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi di ElencoAula.
 *
 * La classe ElencoAulaTest utilizza il pattern Test Double (tramite la classe
 * interna FakeAulaRepository) per isolare la logica applicativa della collezione
 * ElencoAula dall'accesso reale al database, verificando sia la coerenza dello
 * stato interno sia le interazioni con lo strato di persistenza.
 *
 * @see ElencoAula
 * @see Aula
 * @see Repository
 * @see DatabaseException
 */
public class ElencoAulaTest {

    private FakeAulaRepository repo;
    private ElencoAula elenco;
    private Aula aula1;
    private Aula aula2;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo repository fittizio FakeAulaRepository, crea un'istanza
     * pulita di ElencoAula e prepara due oggetti Aula di prova.
     *
     * @post repo, elenco, aula1 e aula2 sono inizializzati e pronti per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        repo = new FakeAulaRepository();
        elenco = new ElencoAula(repo);
        aula1 = new Aula("A1", "Aula 1", "E2", 1, 120, true, true);
        aula2 = new Aula("A2", "Aula 2", "F4", 2, 200, false, true);
    }

    /**
     * @brief Verifica l'inserimento di una nuova aula e il blocco dei duplicati con lo stesso codice.
     *
     * Controlla che l'aggiunta di un'aula valida aggiorni sia la lista in memoria
     * sia il repository, e che un successivo inserimento con lo stesso codice univoco
     * venga ignorato senza sovrascrivere l'elemento esistente né invocare nuovamente
     * il salvataggio.
     *
     * @pre  elenco è vuoto e aula1 non è presente.
     * @post elenco contiene un solo elemento con i dati originali di aula1 e repo.salvati ha dimensione 1.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica la rimozione di un'aula esistente dall'elenco e dal repository.
     *
     * Inserisce un'aula nell'elenco, ne richiede l'eliminazione e verifica che
     * la collezione risulti vuota e che l'operazione di cancellazione sia stata
     * inoltrata al repository.
     *
     * @pre  aula1 è presente in elenco.
     * @post elenco risulta vuoto e repo.eliminati contiene esattamente un elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testEliminaAula() throws DatabaseException {
        elenco.aggiungi(aula1);
        elenco.elimina(aula1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    /**
     * @brief Verifica che il caricamento completo da repository integri gli elementi mancanti senza duplicare quelli già in memoria.
     *
     * Inserisce aula1 in memoria, popola il repository con una versione modificata
     * di aula1 e con aula2, quindi invoca getElementiTutti() controllando che
     * vengano restituite entrambe le aule e che l'istanza di aula1 già presente
     * in memoria non venga sovrascritta.
     *
     * @pre  aula1 è già presente in elenco; repo contiene sia aula1 sia aula2.
     * @post La lista restituita ha dimensione 2 e l'istanza di aula1 in memoria conserva il nome originale.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica l'aggiornamento corretto di tutti gli attributi di un'aula esistente.
     *
     * Modifica nome, edificio, piano, capienza ed elettrificazione di aula1
     * tramite modificaAula() e verifica che il metodo restituisca true, che
     * l'oggetto in memoria venga aggiornato e che l'aggiornamento venga
     * propagato al repository.
     *
     * @pre  aula1 è presente in elenco.
     * @post modificaAula restituisce true, tutti i campi di aula1 riflettono i nuovi valori e repo.aggiornati contiene 1 elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica che la modifica di un'aula con capienza null mantenga invariata la capienza precedente.
     *
     * Invoca modificaAula() passando null come nuova capienza e controlla che
     * gli altri attributi vengano aggiornati mentre la capienza originale
     * rimane inalterata.
     *
     * @pre  aula1 è presente in elenco con capienza iniziale pari a 120.
     * @post modificaAula restituisce true, la capienza di aula1 resta 120 e il repository registra l'aggiornamento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testModificaAulaConCapienzaNull() throws DatabaseException {
        elenco.aggiungi(aula1);

        boolean modificata = elenco.modificaAula(aula1, "Aula Nuova", "E2", 1, null, true);
        assertTrue(modificata);
        assertEquals(120, aula1.getCapienza());
        assertEquals(1, repo.aggiornati.size());
    }

    /**
     * @brief Verifica il rifiuto della modifica per aule assenti, riferimenti null o capienze non valide.
     *
     * Controlla che modificaAula() restituisca false e non effettui alcun
     * aggiornamento sul repository quando l'aula non è presente nell'elenco,
     * quando il riferimento passato è null oppure quando la nuova capienza
     * è minore o uguale a zero.
     *
     * @pre  elenco non contiene aula1 nella prima fase, poi contiene aula1 con stato valido.
     * @post Tutte le invocazioni non valide restituiscono false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testModificaAulaNonPresenteOCapienzaNonValida() throws DatabaseException {
        assertFalse(elenco.modificaAula(aula1, "Nome", "E2", 1, 100, true));
        assertFalse(elenco.modificaAula(null, "Nome", "E2", 1, 100, true));

        elenco.aggiungi(aula1);
        assertFalse(elenco.modificaAula(aula1, "Nome", "E2", 1, 0, true));
        assertEquals(0, repo.aggiornati.size());
    }

    /**
     * @brief Verifica che il metodo cerca inoltri correttamente i parametri e i nomi dei filtri al repository.
     *
     * Configura un risultato atteso nel repository fittizio, esegue cerca()
     * con criteri specifici e verifica che i nomi dei campi e i rispettivi
     * valori serializzati coincidano con quelli attesi.
     *
     * @pre  repo.risultatoFiltro contiene aula2.
     * @post Viene restituita una lista contenente aula2 e gli array ultimiFiltri e ultimiValori corrispondono ai parametri passati.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testCercaInoltraFiltri() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(aula2);
        List<Aula> trovate = elenco.cerca("Aula 2", "A2", 200, false);

        assertEquals(1, trovate.size());
        assertEquals("A2", trovate.get(0).getCodice());
        assertArrayEquals(new String[]{"nome", "codice", "capienza", "elettrificata"}, repo.ultimiFiltri);
        assertArrayEquals(new String[]{"Aula 2", "A2", "200", "false"}, repo.ultimiValori);
    }

    /**
     * @brief Verifica che il metodo cercaDisponibili sollevi UnsupportedOperationException.
     *
     * Invoca cercaDisponibili() con un intervallo temporale valido e accerta
     * tramite assertThrows che venga lanciata l'eccezione prevista.
     *
     * @pre  inizio e fine rappresentano un intervallo temporale valido.
     * @post Viene sollevata UnsupportedOperationException.
     */
    @Test
    public void testCercaDisponibiliNonAncoraSupportato() {
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 11, 9, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 12, 11, 11, 0);

        assertThrows(UnsupportedOperationException.class, () -> {
            elenco.cercaDisponibili(inizio, fine);
        });
    }

    /**
     * @brief Implementazione fittizia in memoria di Repository<Aula> per i test di unità.
     *
     * Simula le operazioni di persistenza tramite strutture dati in memoria e
     * tiene traccia delle entità salvate, eliminate, aggiornate e degli ultimi
     * filtri ricevuti.
     *
     * @see Repository
     */
    private static class FakeAulaRepository implements Repository<Aula> {
        final Map<String, Aula> archivio = new LinkedHashMap<>();
        final List<Aula> salvati = new ArrayList<>();
        final List<Aula> eliminati = new ArrayList<>();
        final List<Aula> aggiornati = new ArrayList<>();
        List<Aula> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        /**
         * @brief Registra il salvataggio dell'aula nella lista di audit e nell'archivio in memoria.
         *
         * @param[in] entity l'aula da salvare
         * @post entity viene aggiunta a salvati e inserita in archivio con chiave entity.getCodice().
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void salva(Aula entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getCodice(), entity);
        }

        /**
         * @brief Registra l'eliminazione dell'aula nella lista di audit e la rimuove dall'archivio in memoria.
         *
         * @param[in] entity l'aula da eliminare
         * @post entity viene aggiunta a eliminati e rimossa da archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void elimina(Aula entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getCodice());
        }

        /**
         * @brief Registra l'aggiornamento dell'aula nella lista di audit e aggiorna l'archivio in memoria.
         *
         * @param[in] entity l'aula da aggiornare
         * @post entity viene aggiunta a aggiornati e aggiornata in archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void aggiorna(Aula entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getCodice(), entity);
        }

        /**
         * @brief Restituisce tutte le aule attualmente presenti nell'archivio in memoria.
         *
         * @post Lo stato dell'archivio non viene modificato.
         * @return una lista contenente tutte le aule salvate in archivio
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Aula> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        /**
         * @brief Memorizza i filtri ricevuti e restituisce la lista preconfigurata risultatoFiltro.
         *
         * @param[in] filtri nomi dei campi su cui filtrare
         * @param[in] valori valori associati ai filtri
         * @post ultimiFiltri e ultimiValori memorizzano gli array passati come argomento.
         * @return la lista preimpostata in risultatoFiltro
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Aula> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}