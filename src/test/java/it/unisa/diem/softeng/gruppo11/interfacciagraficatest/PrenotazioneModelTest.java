/**
 * @file PrenotazioneModelTest.java
 * @brief Definisce la suite di test di unità per la classe PrenotazioneModel.
 *
 * Questo file contiene l'implementazione della classe di test PrenotazioneModelTest,
 * responsabile della verifica funzionale e strutturale delle operazioni di ricerca
 * delle aule disponibili, verifica dei conflitti orari del docente, eliminazione
 * selettiva di prenotazioni ricorrenti, aggiornamento delle ricorrenze future e
 * generazione degli intervalli settimanali mediante Test Double in memoria.
 *
 * @author Alessio Bruno
 * @date 14 December 2026
 * @version 1.0
 */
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
 * @brief Suite di test JUnit 5 per la verifica dei metodi di PrenotazioneModel.
 *
 * La classe PrenotazioneModelTest utilizza gli stub in memoria
 * RepositoryPrenotazioniFake e SearcherFake per isolare la logica applicativa
 * del modello MVC dall'accesso reale al database, testando sia i flussi nominali
 * sia la gestione dei conflitti e delle eccezioni.
 *
 * @see PrenotazioneModel
 * @see ElencoPrenotazione
 * @see Prenotazione
 * @see AuleDisponibiliSearcher
 * @see Repository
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

    /**
     * @brief Inizializza l'ambiente di test prima dell'esecuzione di ciascun caso di test.
     *
     * Istanzia il repository fittizio, l'elenco delle prenotazioni, lo stub di
     * ricerca delle aule disponibili e l'istanza di PrenotazioneModel, preparando
     * inoltre due aule e due docenti di prova.
     *
     * @post instance, elenco, repositoryFake, searcherFake, le aule e i docenti di test sono inizializzati.
     * @throws DatabaseException se si verifica un errore in fase di inizializzazione del modello
     */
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

    // 1. TEST getAuleLibere

    /**
     * @brief Verifica il recupero delle aule disponibili per gli intervalli temporali richiesti.
     *
     * Configura searcherFake affinché restituisca aula1 e aula2, invoca
     * getAuleLibere() con una fascia oraria e verifica che entrambe le aule
     * siano presenti nella lista restituita.
     *
     * @pre  searcherFake è configurato per restituire aula1 e aula2.
     * @post getAuleLibere() restituisce una lista di dimensione 2 contenente aula1 e aula2.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica la propagazione di DatabaseException in caso di errore durante la ricerca delle aule libere.
     *
     * Imposta searcherFake affinché sollevi un'eccezione simulata e accerta che
     * getAuleLibere() propaghi DatabaseException al chiamante.
     *
     * @pre  searcherFake è configurato per lanciare DatabaseException.
     * @post Viene sollevata DatabaseException.
     */
    @Test
    public void testGetAuleLibereDatabaseException() {
        searcherFake.setLanciaEccezione(true);

        List<LocalDateTime[]> occorrenze = Collections.emptyList();

        assertThrows(DatabaseException.class, () -> instance.getAuleLibere(occorrenze));
    }

    // 2. TEST verificaDisponibilitaDocente

    /**
     * @brief Verifica che due fasce orarie strettamente adiacenti non generino un conflitto di disponibilità per il docente.
     *
     * Registra per docente1 una prenotazione dalle 11:00 alle 13:00 e verifica
     * la disponibilità nella fascia immediatamente precedente 09:00 - 11:00,
     * accertando che venga restituito null.
     *
     * @pre  docente1 ha una prenotazione esistente dalle 11:00 alle 13:00.
     * @post verificaDisponibilitaDocente() restituisce null.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica il rilevamento di un conflitto orario quando il docente è già impegnato in una fascia sovrapposta.
     *
     * Registra per docente1 una prenotazione dalle 10:00 alle 12:00 e richiede
     * la verifica per la fascia 09:00 - 11:00, controllando che venga restituito
     * un messaggio descrittivo contenente il nome del docente e la fascia in conflitto.
     *
     * @pre  docente1 ha una prenotazione dalle 10:00 alle 12:00 nel repository.
     * @post verificaDisponibilitaDocente() restituisce una stringa non null con i dettagli del conflitto.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica che un'eccezione del database durante il controllo del docente venga gestita restituendo un messaggio di errore.
     *
     * Configura repositoryFake per sollevare DatabaseException e verifica che
     * verificaDisponibilitaDocente() restituisca un messaggio informativo anziché
     * propagare l'eccezione non gestita.
     *
     * @pre  repositoryFake è configurato per lanciare DatabaseException.
     * @post verificaDisponibilitaDocente() restituisce un messaggio contenente "Impossibile verificare la disponibilità del docente".
     */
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

    // 3. TEST eliminaPrenotazioneRicorrente

    /**
     * @brief Verifica l'eliminazione selettiva delle occorrenze di una ricorrenza comprese in un intervallo di date.
     *
     * Inserisce tre occorrenze della stessa serie ricorrente e una quarta di
     * una serie diversa, quindi richiede la cancellazione tra il 05/12/2026 e il
     * 15/12/2026 (estremi inclusi), accertando che vengano eliminate solo le
     * occorrenze della serie selezionata ricadenti nell'intervallo.
     *
     * @pre  p1, p2, p3 (con ID ricorrenza "RIC-100") e pAltraRic ("RIC-999") sono presenti nel modello.
     * @post p2 e p3 sono rimosse sia dalla lista osservabile sia dal repository; p1 e pAltraRic restano presenti.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica che eliminaPrenotazioneRicorrente non alteri lo stato se la prenotazione non è ricorrente.
     *
     * Invoca eliminaPrenotazioneRicorrente() su una prenotazione singola con
     * idRicorrenza null e verifica che la lista delle prenotazioni rimanga invariata.
     *
     * @pre  singola ha idRicorrenza pari a null ed è presente nel modello.
     * @post La lista delle prenotazioni mantiene dimensione 1.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
    @Test
    public void testEliminaPrenotazioneNonRicorrenteNonFaNulla() throws Exception {
        Prenotazione singola = new Prenotazione("P1", aula1, docente1, TipoAttivita.Seminario, "Seminario",
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 11, 0), "OP1", null);
        instance.aggiungi(singola);

        instance.eliminaPrenotazioneRicorrente(singola, null, null);

        assertEquals(1, instance.getLista().size());
    }

    // 4. TEST modificaRicorrenzeFuture

    /**
     * @brief Verifica l'aggiornamento di tutte le occorrenze future di una ricorrenza lasciando inalterate quelle passate.
     *
     * Crea una prenotazione passata e due future appartenenti alla stessa serie,
     * invoca modificaRicorrenzeFuture() senza conflitti e controlla che il metodo
     * restituisca true, che l'occorrenza passata resti invariata e che entrambe
     * le occorrenze future vengano aggiornate.
     *
     * @pre  passata, futura1 e futura2 appartengono alla ricorrenza "RIC-200".
     * @post modificaRicorrenzeFuture() restituisce true, passata non cambia e futura1/futura2 ricevono i nuovi valori.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica l'aggiornamento parziale delle ricorrenze future quando una delle date presenta un conflitto.
     *
     * Inserisce due occorrenze future e una prenotazione ostacolo che occupa
     * aula2 nella stessa data della seconda occorrenza, accertando che
     * modificaRicorrenzeFuture() aggiorni futura1, lasci invariata futura2 e
     * restituisca false.
     *
     * @pre  futura1 è libera su aula2 mentre futura2 entra in conflitto con ostacolo su aula2.
     * @post modificaRicorrenzeFuture() restituisce false, futura1 è aggiornata e futura2 mantiene l'aula originale.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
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

    /**
     * @brief Verifica che modificaRicorrenzeFuture restituisca false per una prenotazione non ricorrente.
     *
     * Invoca modificaRicorrenzeFuture() su una prenotazione con idRicorrenza null
     * e verifica che venga restituito false.
     *
     * @pre  singola ha idRicorrenza pari a null.
     * @post modificaRicorrenzeFuture() restituisce false.
     * @throws Exception se si verifica un errore imprevisto durante il test
     */
    @Test
    public void testModificaRicorrenzeFutureNonRicorrente() throws Exception {
        Prenotazione singola = new Prenotazione("P_SING", aula1, docente1, TipoAttivita.Altro, "Riunione",
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(1), "OP1", null);

        assertFalse(instance.modificaRicorrenzeFuture(singola, aula2, docente2, TipoAttivita.Esame, "Test"));
    }

    // 5. TEST generaIntervalliRicorrenti

    /**
     * @brief Verifica la generazione settimanale degli intervalli ricorrenti tra due date inclusive.
     *
     * Genera gli slot per il lunedì dal 14/12/2026 al 28/12/2026 con passo
     * settimanale pari a 1, controllando che vengano prodotte esattamente tre
     * coppie [inizio, fine] corrispondenti ai tre lunedì dell'intervallo.
     *
     * @pre  dataInizio e dataFine delimitano un arco temporale di tre settimane e orariPerGiorno contiene MONDAY.
     * @post La lista restituita contiene 3 coppie LocalDateTime[] con date e orari esatti.
     */
    @Test
    public void testGeneraIntervalliRicorrenti() {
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

    /**
     * @brief Verifica la generazione degli intervalli ricorrenti con cadenza bisettimanale.
     *
     * Invoca generaIntervalliRicorrenti() con passoSettimane pari a 2 tra il
     * 14/12/2026 e il 28/12/2026, accertando che vengano generate solo due
     * occorrenze (14 e 28 Dicembre).
     *
     * @pre  dataInizio e dataFine distano due settimane e passoSettimane è pari a 2.
     * @post La lista restituita ha dimensione 2.
     */
    @Test
    public void testGeneraIntervalliRicorrentiPassoBisettimanale() {
        LocalDate dataInizio = LocalDate.of(2026, 12, 14);
        LocalDate dataFine = LocalDate.of(2026, 12, 28);

        Map<DayOfWeek, LocalTime[]> orariPerGiorno = new HashMap<>();
        orariPerGiorno.put(DayOfWeek.MONDAY, new LocalTime[]{LocalTime.of(14, 0), LocalTime.of(16, 0)});

        List<LocalDateTime[]> result = PrenotazioneModel.generaIntervalliRicorrenti(
                dataInizio, dataFine, 2, orariPerGiorno);

        // Solo 14 Dicembre e 28 Dicembre
        assertEquals(2, result.size());
    }

    // Stub in memoria per i test

    /**
     * @brief Implementazione fittizia in memoria di Repository<Prenotazione> per i test di unità.
     *
     * Simula le operazioni CRUD e di filtraggio su una mappa in memoria e
     * consente di simulare il lancio di DatabaseException su richiesta.
     *
     * @see Repository
     */
    private static class RepositoryPrenotazioniFake implements Repository<Prenotazione> {

        private final Map<String, Prenotazione> storage = new LinkedHashMap<>();
        private boolean lanciaEccezione = false;

        /**
         * @brief Abilita o disabilita il lancio simulato di DatabaseException nelle operazioni del repository.
         *
         * @param[in] lanciaEccezione true per forzare il lancio di DatabaseException, false per operare normalmente
         * @post Il flag interno lanciaEccezione assume il valore specificato.
         */
        public void setLanciaEccezione(boolean lanciaEccezione) {
            this.lanciaEccezione = lanciaEccezione;
        }

        /**
         * @brief Verifica se è attiva la simulazione di errore e solleva DatabaseException in caso affermativo.
         *
         * @throws DatabaseException se lanciaEccezione è impostato a true
         */
        private void checkErrore() throws DatabaseException {
            if (lanciaEccezione) {
                throw new DatabaseException("Errore simulato dal repository di test");
            }
        }

        /**
         * @brief Restituisce tutte le prenotazioni attualmente salvate nello storage in memoria.
         *
         * @post Lo stato dello storage non viene modificato.
         * @return una lista contenente tutte le prenotazioni memorizzate
         * @throws DatabaseException se la simulazione di errore è attiva
         */
        @Override
        public List<Prenotazione> scaricaTutti() throws DatabaseException {
            checkErrore();
            return new ArrayList<>(storage.values());
        }

        /**
         * @brief Filtra le prenotazioni in memoria in base ai criteri "docente_email" e "aula_codice".
         *
         * @param[in] campi  nomi dei campi su cui applicare il filtro
         * @param[in] valori valori corrispondenti ai filtri richiesti
         * @post Lo stato dello storage non viene modificato.
         * @return la lista delle prenotazioni che soddisfano tutti i filtri non null
         * @throws DatabaseException se la simulazione di errore è attiva
         */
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

        /**
         * @brief Salva o sovrascrive una prenotazione nello storage in memoria.
         *
         * @param[in] elemento la prenotazione da salvare
         * @post elemento viene inserito in storage con chiave elemento.getId().
         * @throws DatabaseException se la simulazione di errore è attiva
         */
        @Override
        public void salva(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.put(elemento.getId(), elemento);
        }

        /**
         * @brief Rimuove una prenotazione dallo storage in memoria.
         *
         * @param[in] elemento la prenotazione da eliminare
         * @post elemento viene rimosso da storage.
         * @throws DatabaseException se la simulazione di errore è attiva
         */
        @Override
        public void elimina(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.remove(elemento.getId());
        }

        /**
         * @brief Aggiorna una prenotazione esistente nello storage in memoria.
         *
         * @param[in] elemento la prenotazione aggiornata
         * @post storage contiene la versione aggiornata di elemento.
         * @throws DatabaseException se la simulazione di errore è attiva
         */
        @Override
        public void aggiorna(Prenotazione elemento) throws DatabaseException {
            checkErrore();
            storage.put(elemento.getId(), elemento);
        }
    }

    /**
     * @brief Stub in memoria di AuleDisponibiliSearcher per i test di unità.
     *
     * Consente di preconfigurare l'elenco delle aule disponibili da restituire
     * oppure di simulare il lancio di DatabaseException durante la ricerca.
     *
     * @see AuleDisponibiliSearcher
     */
    private static class SearcherFake implements AuleDisponibiliSearcher {

        private List<Aula> auleDaRestituire = new ArrayList<>();
        private boolean lanciaEccezione = false;

        /**
         * @brief Imposta la lista di aule che verrà restituita da trovaAuleDisponibili().
         *
         * @param[in] auleDaRestituire lista di aule da restituire al chiamante
         * @post auleDaRestituire memorizza la lista fornita.
         */
        public void setAuleDaRestituire(List<Aula> auleDaRestituire) {
            this.auleDaRestituire = auleDaRestituire;
        }

        /**
         * @brief Abilita o disabilita il lancio simulato di DatabaseException nella ricerca aule.
         *
         * @param[in] lanciaEccezione true per sollevare DatabaseException, false per restituire la lista configurata
         * @post Il flag interno lanciaEccezione assume il valore specificato.
         */
        public void setLanciaEccezione(boolean lanciaEccezione) {
            this.lanciaEccezione = lanciaEccezione;
        }

        /**
         * @brief Restituisce la lista preconfigurata delle aule disponibili oppure solleva DatabaseException.
         *
         * @param[in] occorrenze lista di intervalli temporali [inizio, fine] da verificare
         * @post Lo stato dello stub non viene modificato.
         * @return la lista preimpostata in auleDaRestituire
         * @throws DatabaseException se lanciaEccezione è impostato a true
         */
        @Override
        public List<Aula> trovaAuleDisponibili(List<LocalDateTime[]> occorrenze) throws DatabaseException {
            if (lanciaEccezione) {
                throw new DatabaseException("Errore simulato nella ricerca aule");
            }
            return auleDaRestituire;
        }
    }
}