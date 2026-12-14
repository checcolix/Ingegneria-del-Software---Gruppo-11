/**
 * @file OperatoreModel.java
 * @brief Definisce la classe OperatoreModel per la gestione dei dati degli operatori nell'interfaccia grafica.
 *
 * Questo file contiene l'implementazione della classe finale OperatoreModel,
 * che specializza il modello generico Model per l'entità Operatore e la
 * relativa collezione ElencoOperatore secondo il pattern architetturale MVC.
 *
 * @author Sebastiano Centore
 * @date 14 December 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;

/**
 * @brief Modello dati MVC dedicato alla gestione degli operatori di segreteria.
 *
 * La classe OperatoreModel estende Model specializzandolo per oggetti di tipo
 * Operatore gestiti tramite ElencoOperatore, fungendo da intermediario tra la
 * logica di dominio/persistenza e i controller JavaFX. La classe è dichiarata
 * final e non può essere estesa.
 *
 * @see Model
 * @see Operatore
 * @see ElencoOperatore
 */
public final class OperatoreModel extends Model<Operatore, ElencoOperatore> {

    /**
     * @brief Costruisce una nuova istanza di OperatoreModel associandola all'elenco degli operatori.
     *
     * Inizializza il modello delegando al costruttore della superclasse Model
     * la configurazione della lista osservabile a partire dall'istanza di
     * ElencoOperatore fornita.
     *
     * @pre  elenco non è null.
     * @param[in] elenco collezione logica che gestisce le operazioni sugli operatori
     * @post Il modello è inizializzato e collegato all'elenco passato come parametro.
     * @throws DatabaseException se si verifica un errore durante l'accesso al database in fase di inizializzazione
     */
    public OperatoreModel(ElencoOperatore elenco) throws DatabaseException {
        super(elenco);
    }
}