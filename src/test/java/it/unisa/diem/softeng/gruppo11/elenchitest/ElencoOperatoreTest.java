/**
 * @file ElencoOperatoreTest.java
 * @brief Definisce la suite di test di unità per la classe ElencoOperatore.
 *
 * Questo file contiene l'implementazione della classe di test ElencoOperatoreTest,
 * responsabile della verifica funzionale e strutturale delle operazioni di
 * inserimento, eliminazione, modifica e ricerca per email su ElencoOperatore
 * mediante un repository simulato in memoria.
 *
 * @author Alessio Bruno, Francesco Bonito
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoOperatore;
import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi di ElencoOperatore.
 *
 * La classe ElencoOperatoreTest utilizza il pattern Test Double (tramite la classe
 * interna FakeOperatoreRepository) per isolare la logica applicativa della collezione
 * ElencoOperatore dall'accesso reale al database, verificando sia la coerenza dello
 * stato interno sia le interazioni con lo strato di persistenza.
 *
 * @author Alessio Bruno
 * @see ElencoOperatore
 * @see Operatore
 * @see Repository
 * @see DatabaseException
 */
public class ElencoOperatoreTest {

    private FakeOperatoreRepository repo;
    private ElencoOperatore elenco;
    private Operatore op1;
    private Operatore op2;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo repository fittizio FakeOperatoreRepository, crea un'istanza
     * pulita di ElencoOperatore e prepara due oggetti Operatore di prova.
     *
     * @post repo, elenco, op1 e op2 sono inizializzati e pronti per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        repo = new FakeOperatoreRepository();
        elenco = new ElencoOperatore(repo);

        op1 = new Operatore("TOK-1", "Mario", "Rossi", "m.rossi@unisa.it", "Pass123!");
        op2 = new Operatore("TOK-2", "Luca", "Bianchi", "l.bianchi@unisa.it", "Pass456!");
    }

    /**
     * @brief Verifica l'inserimento di un nuovo operatore e il blocco dei duplicati con lo stesso token.
     *
     * Controlla che l'aggiunta di un operatore valido aggiorni sia la lista in memoria
     * sia il repository, e che un successivo inserimento con lo stesso token univoco
     * venga ignorato senza sovrascrivere l'elemento esistente né invocare nuovamente
     * il salvataggio.
     *
     * @pre  elenco è vuoto e op1 non è presente.
     * @post elenco contiene un solo elemento con i dati originali di op1 e repo.salvati ha dimensione 1.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica la rimozione di un operatore esistente dall'elenco e dal repository.
     *
     * Inserisce un operatore nell'elenco, ne richiede l'eliminazione e verifica che
     * la collezione risulti vuota e che l'operazione di cancellazione sia stata
     * inoltrata al repository.
     *
     * @pre  op1 è presente in elenco.
     * @post elenco risulta vuoto e repo.eliminati contiene esattamente un elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testEliminaOperatore() throws DatabaseException {
        elenco.aggiungi(op1);
        elenco.elimina(op1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    /**
     * @brief Verifica l'aggiornamento corretto dei dati anagrafici e delle credenziali di un operatore esistente.
     *
     * Modifica nome, cognome, email e password di op1 tramite modificaOperatore()
     * e verifica che il metodo restituisca true, che l'oggetto in memoria venga
     * aggiornato mantenendo inalterato il token account e che l'aggiornamento
     * venga propagato al repository.
     *
     * @pre  op1 è presente in elenco.
     * @post modificaOperatore restituisce true, i campi di op1 riflettono i nuovi valori, il token resta "TOK-1" e repo.aggiornati contiene 1 elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica il rifiuto della modifica per operatori non presenti nell'elenco o riferimenti null.
     *
     * Controlla che modificaOperatore() restituisca false e non effettui alcun
     * aggiornamento sul repository quando l'operatore non è presente nell'elenco
     * oppure quando il riferimento passato è null.
     *
     * @pre  elenco è vuoto.
     * @post Tutte le invocazioni non valide restituiscono false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testModificaOperatoreNonPresente() throws DatabaseException {
        assertFalse(elenco.modificaOperatore(op1, "Nome", "Cognome", "mail@unisa.it", "Pass123!"));
        assertFalse(elenco.modificaOperatore(null, "Nome", "Cognome", "mail@unisa.it", "Pass123!"));
        assertEquals(0, repo.aggiornati.size());
    }

    /**
     * @brief Verifica il comportamento di scaricaOperatore nei casi di riscontro singolo, assente e duplicato.
     *
     * Controlla che scaricaOperatore() inoltri il filtro sul campo "email" al
     * repository e restituisca l'operatore corrispondente in caso di risultato
     * univoco, null se non viene trovato alcun record e sollevi
     * IllegalArgumentException qualora vengano restituiti più operatori con la stessa email.
     *
     * @pre  repo è inizializzato e pronto a simulare i diversi esiti di ricerca.
     * @post Vengono verificati l'operatore trovato, il ritorno null per email assente e il lancio di IllegalArgumentException per email duplicata.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Implementazione fittizia in memoria di Repository<Operatore> per i test di unità.
     *
     * Simula le operazioni di persistenza tramite strutture dati in memoria e
     * tiene traccia delle entità salvate, eliminate, aggiornate e degli ultimi
     * filtri ricevuti.
     *
     * @see Repository
     */
    private static class FakeOperatoreRepository implements Repository<Operatore> {
        final Map<String, Operatore> archivio = new LinkedHashMap<>();
        final List<Operatore> salvati = new ArrayList<>();
        final List<Operatore> eliminati = new ArrayList<>();
        final List<Operatore> aggiornati = new ArrayList<>();
        List<Operatore> risultatoFiltro = new ArrayList<>();
        String[] ultimiCampi;
        String[] ultimiValori;

        /**
         * @brief Registra il salvataggio dell'operatore nella lista di audit e nell'archivio in memoria.
         *
         * @param[in] entity l'operatore da salvare
         * @post entity viene aggiunta a salvati e inserita in archivio con chiave entity.getTokenAccount().
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void salva(Operatore entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getTokenAccount(), entity);
        }

        /**
         * @brief Registra l'eliminazione dell'operatore nella lista di audit e lo rimuove dall'archivio in memoria.
         *
         * @param[in] entity l'operatore da eliminare
         * @post entity viene aggiunta a eliminati e rimossa da archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void elimina(Operatore entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getTokenAccount());
        }

        /**
         * @brief Registra l'aggiornamento dell'operatore nella lista di audit e aggiorna l'archivio in memoria.
         *
         * @param[in] entity l'operatore da aggiornare
         * @post entity viene aggiunta a aggiornati e aggiornata in archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void aggiorna(Operatore entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getTokenAccount(), entity);
        }

        /**
         * @brief Restituisce tutti gli operatori attualmente presenti nell'archivio in memoria.
         *
         * @post Lo stato dell'archivio non viene modificato.
         * @return una lista contenente tutti gli operatori salvati in archivio
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Operatore> scaricaTutti() throws DatabaseException {
            return new ArrayList<>(archivio.values());
        }

        /**
         * @brief Memorizza i filtri ricevuti e restituisce la lista preconfigurata risultatoFiltro.
         *
         * @param[in] filtri nomi dei campi su cui filtrare
         * @param[in] valori valori associati ai filtri
         * @post ultimiCampi e ultimiValori memorizzano gli array passati come argomento.
         * @return la lista preimpostata in risultatoFiltro
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Operatore> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiCampi = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}