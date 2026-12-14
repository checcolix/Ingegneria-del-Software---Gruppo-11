/**
 * @file ElencoPrenotazioneTest.java
 * @brief Definisce la suite di test di unità per la classe ElencoPrenotazione.
 *
 * Questo file contiene l'implementazione della classe di test ElencoPrenotazioneTest,
 * responsabile della verifica funzionale e strutturale delle operazioni di
 * inserimento, eliminazione, recupero completo, ricerca filtrata e modifica con
 * controllo dei vincoli temporali e di sovrapposizione su ElencoPrenotazione
 * mediante un repository simulato in memoria.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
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

/**
 * @brief Suite di test JUnit 5 per la verifica dei metodi di ElencoPrenotazione.
 *
 * La classe ElencoPrenotazioneTest utilizza il pattern Test Double (tramite la
 * classe interna FakePrenotazioneRepository) per isolare la logica applicativa
 * della collezione ElencoPrenotazione dall'accesso reale al database, verificando
 * sia la coerenza dello stato interno sia il rispetto dei vincoli di disponibilità
 * di aule e docenti in fase di modifica.
 *
 * @see ElencoPrenotazione
 * @see Prenotazione
 * @see Aula
 * @see Docente
 * @see Repository
 * @see DatabaseException
 */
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

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia un nuovo repository fittizio FakePrenotazioneRepository, crea
     * un'istanza pulita di ElencoPrenotazione e prepara aule, docenti, intervalli
     * temporali e prenotazioni di prova.
     *
     * @post repo, elenco, le entità di dominio e le prenotazioni di test sono inizializzati.
     */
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

    /**
     * @brief Verifica l'inserimento di una nuova prenotazione e il blocco dei duplicati con lo stesso ID.
     *
     * Controlla che l'aggiunta di una prenotazione valida aggiorni sia la lista
     * in memoria sia il repository, e che un successivo inserimento con lo stesso
     * identificativo univoco venga ignorato senza salvare nuovamente.
     *
     * @pre  elenco è vuoto e pren1 non è presente.
     * @post elenco contiene un solo elemento e repo.salvati ha dimensione 1.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica la rimozione di una prenotazione esistente dall'elenco e dal repository.
     *
     * Inserisce una prenotazione nell'elenco, ne richiede l'eliminazione e
     * verifica che la collezione risulti vuota e che la cancellazione sia stata
     * inoltrata al repository.
     *
     * @pre  pren1 è presente in elenco.
     * @post elenco risulta vuoto e repo.eliminati contiene esattamente un elemento.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testElimina() throws DatabaseException {
        elenco.aggiungi(pren1);
        elenco.elimina(pren1);

        assertTrue(elenco.getElementi().isEmpty());
        assertEquals(1, repo.eliminati.size());
    }

    /**
     * @brief Verifica il recupero completo delle prenotazioni combinando memoria e repository.
     *
     * Inserisce pren1 in memoria e pren2 nel repository fittizio, quindi invoca
     * getElementiTutti() controllando che la lista restituita contenga entrambe
     * le prenotazioni.
     *
     * @pre  pren1 è presente in elenco e pren2 è presente in repo.archivio.
     * @post getElementiTutti() restituisce una lista di dimensione 2.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
    @Test
    public void testGetElementiTutti() throws DatabaseException {
        elenco.aggiungi(pren1);
        repo.archivio.put(pren2.getId(), pren2);

        List<Prenotazione> tutte = elenco.getElementiTutti();
        assertEquals(2, tutte.size());
    }

    /**
     * @brief Verifica che il metodo cerca inoltri correttamente tutti i filtri e i valori serializzati al repository.
     *
     * Configura un risultato atteso nel repository fittizio, esegue cerca()
     * specificando tutti i criteri di ricerca e verifica la corrispondenza dei
     * nomi delle colonne e dei valori passati.
     *
     * @pre  repo.risultatoFiltro contiene pren1.
     * @post Viene restituita una lista contenente pren1 e gli array ultimiFiltri e ultimiValori corrispondono ai criteri forniti.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica l'aggiornamento corretto di una prenotazione in assenza di conflitti.
     *
     * Modifica aula, docente, tipo attività, denominazione, fascia oraria e token
     * operatore di pren1 tramite modificaPrenotazione(), accertando che il metodo
     * restituisca true, normalizzi le stringhe con trim() e propaghi l'aggiornamento
     * al repository.
     *
     * @pre  pren1 è presente in elenco e in repo.archivio e non esistono prenotazioni conflittuali.
     * @post modificaPrenotazione restituisce true, tutti gli attributi di pren1 sono aggiornati e repo.aggiornati ha dimensione 1.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica il rifiuto della modifica in caso di intervallo orario non valido o sovrapposizione sull'aula.
     *
     * Controlla che modificaPrenotazione() restituisca false e non aggiorni il
     * repository quando l'ora di fine precede quella di inizio oppure quando
     * l'aula scelta risulta già occupata da un'altra prenotazione nella fascia richiesta.
     *
     * @pre  pren1 è presente in elenco e in repo.archivio.
     * @post Entrambe le modifiche non valide restituiscono false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica il rifiuto della modifica quando il docente è già impegnato in un'altra prenotazione sovrapposta.
     *
     * Inserisce nel repository un'altra prenotazione per docente1 su un'aula diversa
     * in una fascia oraria sovrapposta e verifica che modificaPrenotazione()
     * restituisca false senza applicare aggiornamenti.
     *
     * @pre  pren1 e conflittoDocente sono presenti in repo.archivio con fasce orarie sovrapposte.
     * @post modificaPrenotazione restituisce false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Verifica il rifiuto della modifica per prenotazioni non presenti nell'elenco o riferimenti null.
     *
     * Controlla che modificaPrenotazione() restituisca false e non effettui
     * alcuna operazione sul repository quando la prenotazione non è presente in
     * elenco oppure quando il parametro passato è null.
     *
     * @pre  elenco è vuoto.
     * @post Tutte le invocazioni non valide restituiscono false e repo.aggiornati rimane vuoto.
     * @throws DatabaseException se si verifica un errore simulato nel repository
     */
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

    /**
     * @brief Implementazione fittizia in memoria di Repository<Prenotazione> per i test di unità.
     *
     * Simula le operazioni di persistenza tramite strutture dati in memoria e
     * tiene traccia delle entità salvate, eliminate, aggiornate e degli ultimi
     * filtri ricevuti.
     *
     * @see Repository
     */
    private static class FakePrenotazioneRepository implements Repository<Prenotazione> {
        final Map<String, Prenotazione> archivio = new LinkedHashMap<>();
        final List<Prenotazione> salvati = new ArrayList<>();
        final List<Prenotazione> eliminati = new ArrayList<>();
        final List<Prenotazione> aggiornati = new ArrayList<>();
        List<Prenotazione> risultatoFiltro = new ArrayList<>();
        String[] ultimiFiltri;
        String[] ultimiValori;

        /**
         * @brief Registra il salvataggio della prenotazione nella lista di audit e nell'archivio in memoria.
         *
         * @param[in] entity la prenotazione da salvare
         * @post entity viene aggiunta a salvati e inserita in archivio con chiave entity.getId().
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void salva(Prenotazione entity) throws DatabaseException {
            salvati.add(entity);
            archivio.put(entity.getId(), entity);
        }

        /**
         * @brief Registra l'eliminazione della prenotazione nella lista di audit e la rimuove dall'archivio in memoria.
         *
         * @param[in] entity la prenotazione da eliminare
         * @post entity viene aggiunta a eliminati e rimossa da archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void elimina(Prenotazione entity) throws DatabaseException {
            eliminati.add(entity);
            archivio.remove(entity.getId());
        }

        /**
         * @brief Registra l'aggiornamento della prenotazione nella lista di audit e aggiorna l'archivio in memoria.
         *
         * @param[in] entity la prenotazione da aggiornare
         * @post entity viene aggiunta a aggiornati e aggiornata in archivio.
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public void aggiorna(Prenotazione entity) throws DatabaseException {
            aggiornati.add(entity);
            archivio.put(entity.getId(), entity);
        }

        /**
         * @brief Restituisce tutte le prenotazioni attualmente presenti nell'archivio in memoria.
         *
         * @post Lo stato dell'archivio non viene modificato.
         * @return una lista contenente tutte le prenotazioni salvate in archivio
         * @throws DatabaseException mai sollevata nell'implementazione fittizia
         */
        @Override
        public List<Prenotazione> scaricaTutti() throws DatabaseException {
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
        public List<Prenotazione> scaricaConFiltro(String[] filtri, String[] valori) throws DatabaseException {
            this.ultimiFiltri = filtri;
            this.ultimiValori = valori;
            return risultatoFiltro;
        }
    }
}