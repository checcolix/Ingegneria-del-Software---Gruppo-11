/**
 * @file ElencoPrenotazione.java
 * @brief Gestisce una collezione di prenotazioni sincronizzata con il meccanismo di persistenza.
 *
 * Questo file contiene la definizione di una classe specializzata
 * per la gestione degli oggetti Prenotazione, che consente di organizzare
 * le prenotazioni localmente e di interagire con il database.
 *
 * @author sebastiano
 * @date 30 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.gestionespazi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.commons.lang3.StringUtils;


/**
 * @brief Modella una collezione di prenotazioni gestita attraverso un repository.
 *
 * @author sebastiano
 * @brief Specializzazione di Elenco che modella una collezione di prenotazioni.
 *
 * Interagisce con il meccanismo di persistenza solo attraverso il riferimento
 * all'interfaccia Repository<Prenotazione>.
 * La classe in oggetto dipende solo da quest'ultima, rilanciando la responsabilità
 * dell'implementazione alle classi che la implementano .
 *
 * @invariant L'elenco di RunTime e quello memorizzato nella Repository restano coerenti
 *            dopo ogni operazione di aggiunta e di eliminazione.
 */
public class ElencoPrenotazione extends Elenco<Prenotazione> {
    
    
    /**
    * @brief Costruisce un elenco di aule collegato alla repository indicata.
    *
    * @pre  repository non è null.
    * @post L'elenco è collegato alla repository e interagisce con la persistenza esclusivamente attraverso di essa.
    *
    * @param[in] repository interfaccia verso il meccanismo di persistenza delle aule
    */
    public ElencoPrenotazione(Repository<Prenotazione> repository){
        super(repository);
    }

    /**
     * @brief Cerca le prenotazioni che soddisfano tutti i criteri indicati; un criterio null viene ignorato.
     * @param[in] aula            aula prenotata
     * @param[in] docente         docente responsabile
     * @param[in] tipoAttivita    tipo di attività
     * @param[in] denominazione   testo da cercare nella denominazione
     * @param[in] dataOraInizio   data e ora di inizio
     * @param[in] dataOraFine     data e ora di fine
     * @post gli elementi trovati vengono inseriti anche nell'elenco su cui è invocato il metodo
     * @return le prenotazioni trovate, ordinate per data e ora; lista vuota se nessuna
     */
    public List<Prenotazione> cerca(Aula aula, Docente docente, TipoAttivita tipoAttivita,
            String denominazione, LocalDateTime dataOraInizio, LocalDateTime dataOraFine) throws DatabaseException{
        
        List<Prenotazione> risultati = new ArrayList<>();
        List<Prenotazione> tutte = super.repository.scaricaTutti();
        
        for (Prenotazione p : tutte) {
            if (aula != null && !p.getAula().equals(aula)) {
                continue;
            }
            if (docente != null && !p.getDocente().equals(docente)) {
                continue;
            }
            if (tipoAttivita != null && !p.getTipoAttivita().equals(tipoAttivita)) {
                continue;
            }
            if (!StringUtils.isBlank(denominazione)) {
                String den = p.getDenominazioneAttivita();
                if (den == null || !den.toLowerCase().contains(denominazione.trim().toLowerCase())) {
                    continue;
                }
            }
            if (dataOraInizio != null && p.getDataOraInizio().isBefore(dataOraInizio)) {
                continue;
            }
            if (dataOraFine != null && p.getDataOraFine().isAfter(dataOraFine)) {
                continue;
            }
            
            risultati.add(p);
            super.elementi.putIfAbsent(p.getId(), p);
        }
        
        return risultati;
    }
    
    
    /**
     * @brief Aggiunge una prenotazione all'elenco di RunTime e alla repository.
     *
     * @pre  elemento non è null e non è già presente nell'elenco.
     * @post La prenotazione è presente sia nell'elenco di RunTime sia nella repository.
     *
     * @param[in] elemento prenotazione da aggiungere
     */
    @Override
    public void aggiungi(Prenotazione elemento) throws DatabaseException {
        if (super.elementi.putIfAbsent(elemento.getId(), elemento) == null) {
            super.repository.salva(elemento);
        }
    }
    
    /**
     * @brief Elimina una prenotazione dall'elenco di RunTime e dalla repository.
     *
     * @pre  elemento non è null.
     * @post La prenotazione non è più presente né nell'elenco di RunTime né nella repository.
     *
     * @param[in] elemento prenotazione da eliminare
     */
    @Override
    public void elimina(Prenotazione elemento) throws DatabaseException {
        super.elementi.remove(elemento.getId());
        super.repository.elimina(elemento);
    }
    
    /**
     * @brief Restituisce le prenotazioni dell'elenco.
     *
     * @post L'elenco non viene modificato.
     *
     * @return una copia (shallow copy) della lista delle prenotazioni presenti nell'elenco
     */
    @Override
    public List<Prenotazione> getElementi() {
        return new ArrayList<>(super.elementi.values());
    }
    
    /**
     * @brief popola la lista con TUTTE le prenotazioni memorizzate, mediante l'interfaccia repository
     * @return la lista popolata con le prenotazioni ottenute dall'interfaccia repository
     *
     */
    public List<Prenotazione> getElementiTutti() throws DatabaseException {
        for (Prenotazione d : repository.scaricaTutti()){
           super.elementi.putIfAbsent(d.getId(), d);
        }
        return getElementi();
    }
    
    /**
    * @brief Modifica i dati di una prenotazione presente nell'elenco.
    *
    * Valgono gli stessi vincoli dell'inserimento: l'aula e il docente devono essere liberi
    * per tutta la nuova fascia oraria, e la data e ora di fine devono essere successive
    * a quelle di inizio. L'id della prenotazione non viene modificato.
    *
    * @pre  p non è null e i nuovi valori non sono null.
    * @post Se la prenotazione appartiene all'elenco e i vincoli sono rispettati, i suoi dati
    *       sono aggiornati sia nell'elenco di RunTime sia nella Repository, e l'operatore
    *       prenotante diventa quello che ha effettuato la modifica.
    *       Altrimenti nessun dato viene modificato.
    *
    * @param[in] p                         prenotazione da modificare, già presente nell'elenco
    * @param[in] newAula                   nuova aula prenotata
    * @param[in] newDocente                nuovo docente responsabile
    * @param[in] newTipoAttivita           nuovo tipo di attività
    * @param[in] newDenominazioneAttivita  nuova denominazione dell'attività
    * @param[in] newDataOraInizio          nuova data e ora di inizio
    * @param[in] newDataOraFine            nuova data e ora di fine
    * @param[in] tokenOperatoreModificante token dell'operatore che effettua la modifica
    *
    * @return true se la prenotazione esiste nell'elenco ed è stata modificata,
    *         false se non esiste oppure se i nuovi dati violano i vincoli
    */
   public boolean modificaPrenotazione(Prenotazione p, Aula newAula, Docente newDocente,
           TipoAttivita newTipoAttivita, String newDenominazioneAttivita,
           LocalDateTime newDataOraInizio, LocalDateTime newDataOraFine,
           String tokenOperatoreModificante) throws DatabaseException{
       if(p == null || !super.elementi.containsKey(p.getId())){
           return false;
       }
       
        Prenotazione newPrenotazione = super.elementi.get(p.getId());
        
        Aula aulaEffettiva = (newAula != null) ? newAula : newPrenotazione.getAula();
        Docente docenteEffettivo = (newDocente != null) ? newDocente : newPrenotazione.getDocente();
        LocalDateTime inizioEffettivo = (newDataOraInizio != null) ? newDataOraInizio : newPrenotazione.getDataOraInizio();
        LocalDateTime fineEffettiva = (newDataOraFine != null) ? newDataOraFine : newPrenotazione.getDataOraFine();

        if (!fineEffettiva.isAfter(inizioEffettivo)) {
            return false;
        }

        List<Prenotazione> esistenti = super.repository.scaricaTutti();
        for (Prenotazione prenotazione : esistenti) {
            if (prenotazione.getId().equals(p.getId())) {
                continue;
            }

            boolean sovrapposta = inizioEffettivo.isBefore(prenotazione.getDataOraFine())
                    && fineEffettiva.isAfter(prenotazione.getDataOraInizio());

            if (sovrapposta) {
                if (prenotazione.getAula().equals(aulaEffettiva) || prenotazione.getDocente().equals(docenteEffettivo)) {
                    return false;
                }
            }
        }
        
        if (newAula != null) {
            newPrenotazione.setAula(newAula);
        }
        if (newDocente != null) {
            newPrenotazione.setDocente(newDocente);
        }
        if (newTipoAttivita != null) {
            newPrenotazione.setTipoAttivita(newTipoAttivita);
        }
        if (!StringUtils.isEmpty(newDenominazioneAttivita)) {
            newPrenotazione.setDenominazioneAttivita(newDenominazioneAttivita.trim());
        }
        if (newDataOraInizio != null) {
            newPrenotazione.setDataOraInizio(newDataOraInizio);
        }
        if (newDataOraFine != null) {
            newPrenotazione.setDataOraFine(newDataOraFine);
        }
        if (!StringUtils.isEmpty(tokenOperatoreModificante)) {
            newPrenotazione.setTokenOperatore(tokenOperatoreModificante.trim());
        }
        
        super.repository.aggiorna(newPrenotazione);
        return true;
   }

}
