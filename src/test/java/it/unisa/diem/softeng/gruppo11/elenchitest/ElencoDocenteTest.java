/**
 * @file ElencoDocenteTest.java
 * @brief Definisce la suite di test di unità per la classe ElencoDocente.
 *
 * Questo file contiene l'implementazione della classe di test ElencoDocenteTest,
 * responsabile della verifica funzionale e strutturale delle operazioni di
 * inserimento, eliminazione, recupero completo, modifica e ricerca filtrata su
 * ElencoDocente mediante un repository simulato in memoria.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.elenchitest;

import it.unisa.diem.softeng.gruppo11.database.Repository;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.ElencoDocente;
import it.unisa.diem.softeng.gruppo11.persone.Docente;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi di ElencoDocente.
 *
 * La classe ElencoDocenteTest utilizza il pattern Test Double (tramite la classe
 * interna FakeDocenteRepository) per isolare la logica applicativa della collezione
 * ElencoDocente dall'accesso reale al database, verificando sia la coerenza dello
 * stato interno sia le interazioni con lo strato di persistenza.
 *
 * @see ElencoDocente
 * @see Docente
 * @see Repository
 * @see DatabaseException
 */
public class ElencoDocenteTest {

    private FakeDocenteRepository repo;
    private ElencoDocente elenco;
    private Docente docente1;
    private Docente docente2;

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo repository fittizio FakeDocenteRepository, crea un'istanza
     * pulita di ElencoDocente e prepara due oggetti Docente di prova.
     *
     * @post repo, elenco, docente1 e docente2 sono inizializzati e pronti per l'esecuzione del test.
     */
    @BeforeEach
    public void setUp() {
        repo = new FakeDocenteRepository();
        elenco = new ElencoDocente(repo);
        docente1 = new Docente("Paolo", "Bruno", "p.bruno@unisa.it", "DIEM", new ArrayList<>());
        docente2 = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIIN", new ArrayList<>());
    }

    /**
     * @brief Verifica l'inserimento di un nuovo docente e il blocco dei duplicati con la stessa email.
     *
     * Controlla che l'aggiunta di un docente valido aggiorni sia la mappa interna
     * in memoria sia il repository, e che un successivo inserimento con la stessa
     * email istituzionale venga ignorato senza sovrascrivere l'elemento esistente
     * né invocare nuovamente il salvataggio.
     *
     * @pre  elenco è vuoto e docente1 non è presente.
     * @post elenco contiene un solo elemento con i dati originali di docente1 e repo.salvati ha dimensione 1.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica la rimozione di un docente esistente dall'elenco e dal repository.
     *
     * Inserisce un docente nell'elenco, ne richiede l'eliminazione e verifica che
     * la collezione risulti vuota e che l'operazione di cancellazione sia stata
     * inoltrata al repository.
     *
     * @pre  docente1 è presente in elenco.
     * @post elenco risulta vuoto e repo.eliminati contiene esattamente un elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testEliminaDocente() throws DatabaseException {
        elenco.aggiungi(docente1);
        elenco.elimina(docente1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    /**
     * @brief Verifica che il caricamento completo da repository integri gli elementi mancanti senza duplicare quelli già in memoria.
     *
     * Inserisce docente1 in memoria, popola il repository con una versione modificata
     * di docente1 e con docente2, quindi invoca getElementiTutti() controllando che
     * vengano restituite entrambe le istanze e che il docente già presente in runtime
     * non venga sovrascritto.
     *
     * @pre  docente1 è già presente in elenco; repo contiene sia docente1 sia docente2.
     * @post La lista restituita ha dimensione 2 e l'istanza di docente1 in memoria conserva il nome originale.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica l'aggiornamento corretto di tutti i campi modificabili di un docente esistente.
     *
     * Modifica nome, cognome e dipartimento di docente1 tramite modificaDocente()
     * e verifica che il metodo restituisca true, che l'oggetto in memoria venga
     * aggiornato e che l'aggiornamento venga propagato al repository.
     *
     * @pre  docente1 è presente in elenco.
     * @post modificaDocente restituisce true, tutti i campi modificabili di docente1 riflettono i nuovi valori e repo.aggiornati contiene 1 elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica che la modifica di un docente ignori i parametri testuali vuoti o composti solo da spazi.
     *
     * Invoca modificaDocente() passando valori blank per nome e cognome e un
     * nuovo dipartimento valido, controllando che nome e cognome originali restino
     * invariati mentre il dipartimento venga aggiornato.
     *
     * @pre  docente1 è presente in elenco con nome "Paolo" e cognome "Bruno".
     * @post modificaDocente restituisce true, nome e cognome restano invariati, il dipartimento diventa "DIIN" e il repository registra l'aggiornamento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica il rifiuto della modifica per docenti non presenti nell'elenco o riferimenti null.
     *
     * Controlla che modificaDocente() restituisca false e non effettui alcun
     * aggiornamento sul repository quando il docente non è presente nell'elenco
     * oppure quando il riferimento passato è null.
     *
     * @pre  elenco è vuoto.
     * @post Tutte le invocazioni non valide restituiscono false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testModificaDocenteNonPresente() throws DatabaseException {
        assertFalse(elenco.modificaDocente(docente1, "Nuovo", "Cognome", "DIEM"));
        assertFalse(elenco.modificaDocente(null, "Nuovo", "Cognome", "DIEM"));
        assertEquals(0, repo.aggiornati.size());
    }

    /**
     * @brief Verifica che il metodo cerca inoltri correttamente i parametri e i nomi dei filtri al repository.
     *
     * Configura un risultato atteso nel repository fittizio, esegue cerca()
     * con criteri specifici e verifica che i nomi dei campi e i rispettivi
     * valori passati coincidano con quelli attesi.
     *
     * @pre  repo.risultatoFiltro contiene docente2.
     * @post Viene restituita una lista contenente docente2 e gli array ultimiFiltri e ultimiValori corrispondono ai parametri passati.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testCercaInoltraFiltri() throws DatabaseException {
        repo.risultatoFiltro = Collections.singletonList(docente2);
        List<Docente> trovati = elenco.cerca("Verdi", "l.verdi@unisa.it", "DIIN");

        assertEquals(1, trovati.size());
        assertEquals("l.verdi@unisa.it", trovati.get(0).getEmail());
        assertArrayEquals(new String[]{"cognome", "email", "dipartimento"}, repo.ultimiFiltri);
        assertArrayEquals(new String[]{"Verdi", "l.verdi@unisa.it", "DIIN"}, repo.ultimiValori);
    }

    /**
     * @brief Implementazione fittizia in memoria di Repository<Docente> per i test di unità.
     *
     * Simula le operazioni di persistenza tramite strutture dati in memoria e
     * tiene traccia delle entità salvate, eliminate, aggiornate e degli ultimi
     * filtri ricevuti.
     *
     * @see Repository
     */
    private static class FakeDocenteRepository implements Repository<Docente> {
        final Map<String, Docente> archivio = new LinkedHashMap<>();
        final List<Docente> salvati = new ArrayList<>();
        final List<Docente> eliminati = new ArrayList<>();
        final List<Docente> aggiornati = new ArrayList<>();
        List<Docente> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        /**
         * @brief Registra il salvataggio del docente nella lista di audit e nell'archivio in memoria.
         *
         * @param[in] entity il docente da salvare
         * @post entity viene aggiunta a salvati e inserita in archivio con chiave entity.getEmail().
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void salva(Docente entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getEmail(), entity);
        }

        /**
         * @brief Registra l'eliminazione del docente nella lista di audit e lo rimuove dall'archivio in memoria.
         *
         * @param[in] entity il docente da eliminare
         * @post entity viene aggiunta a eliminati e rimossa da archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void elimina(Docente entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getEmail());
        }

        /**
         * @brief Registra l'aggiornamento del docente nella lista di audit e aggiorna l'archivio in memoria.
         *
         * @param[in] entity il docente da aggiornare
         * @post entity viene aggiunta a aggiornati e aggiornata in archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void aggiorna(Docente entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getEmail(), entity);
        }

        /**
         * @brief Restituisce tutti i docenti attualmente presenti nell'archivio in memoria.
         *
         * @post Lo stato dell'archivio non viene modificato.
         * @return una lista contenente tutti i docenti salvati in archivio
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Docente> scaricaTutti() throws DatabaseException {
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
        public List<Docente> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}