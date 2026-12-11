/**
 * @file Database.java
 * @brief Gestisce la connessione al database PostgreSQL.
 *
 * Questa classe si occupa di stabilire, mantenere e chiudere
 * la connessione al database utilizzato dall'applicazione
 * per la gestione e la visualizzazione degli elementi.
 *
 * La classe implementa il pattern Singleton, garantendo
 * l'esistenza di una sola istanza condivisa.
 *
 * @author Francesco Bonito
 * @date 27 November 2026
 * @version 1.1
 *
 */
package it.unisa.diem.softeng.gruppo11.database;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @brief Gestisce la connessione al database PostgreSQL.
 *
 * La classe implementa il pattern Singleton, impedendo
 * la creazione di più istanze e centralizzando la gestione
 * della connessione al database.
 *
 * @invariant Esiste una sola istanza condivisa della classe Database.
 *
 * @see java.sql.Connection
 * @see java.sql.DriverManager
 */
public class Database {

    /**
     * @brief URL di connessione al database PostgreSQL.
     */
    private static String URL;

    /**
     * @brief Nome dell'utente PostgreSQL utilizzato per autenticarsi al database.
     */
    private static  String USER;

    /**
     * @brief Password dell'utente PostgreSQL utilizzata per l'autenticazione.
     */
    private static String PASSWORD;

    private static final String fileName = "src/main/java/it/unisa/diem/softeng/gruppo11/database/credenziali.csv";
    /**
     * @brief Unica istanza della classe Database.
     *
     * Viene creata internamente alla classe e condivisa
     * attraverso il metodo getInstance().
     *
     * @see #getInstance()
     */
    private static final Database istanza = new Database(fileName);
    

    /**
     * @brief Riferimento alla connessione JDBC con PostgreSQL.
     *
     * Mantiene il riferimento all'oggetto Connection utilizzato
     * dall'applicazione per comunicare con il database.
     *
     * Il valore è null quando non è stata ancora stabilita
     * una connessione oppure quando questa è stata chiusa.
     *
     * @see java.sql.Connection
     * @see #initDatabase()
     * @see #chiudiConnessione()
     */
    private Connection connection;

    /**
     * @brief Costruttore privato della classe Database.
     *
     * Impedisce la creazione diretta di istanze dall'esterno,
     * consentendo l'implementazione del pattern Singleton.
     *
     * Durante la costruzione viene inizializzata la connessione
     * al database PostgreSQL tramite il metodo initDatabase().
     *
     * @post Viene inizializzata l'unica istanza della classe Database
     *       e viene tentata l'apertura della connessione al database.
     *
     * @throws RuntimeException Se si verifica un errore durante
     *         l'inizializzazione della connessione.
     *
     * @see #istanza
     * @see #getInstance()
     * @see #initDatabase()
     */
    
    
    /**
     * Crea l'unica istanza del database
     * @pre le credenziali sono inserite in un file CSV nello stesso percorso di questa classe
     * @pre il file csv contiene nell'ordine URL;USER;PASSWORD del database Postgres su piattaforma NEON
     * @post il database è autenticato sull'url dato con il token dato
     */
    private Database(String fileName) {
        try(Scanner sc = new Scanner(new BufferedInputStream(new FileInputStream(fileName)))){
            sc.useDelimiter(";");
            while(sc.hasNext()){
                URL = sc.next();
                USER = sc.next();
                PASSWORD = sc.next();
                System.out.println(URL);
                System.out.println(USER);
                System.out.println(PASSWORD);
            }
        }catch (IOException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * @brief Restituisce l'unica istanza della classe Database.
     *
     * Permette di accedere all'istanza condivisa della classe,
     * senza crearne di nuove.
     *
     * @post Viene restituita l'unica istanza della classe Database.
     * @return L'unica istanza della classe Database.
     *
     * @see #istanza
     * @see #Database()
     */
    public static Database getInstance() {
        return istanza;
    }

    /**
     * @brief Restituisce il riferimento alla connessione JDBC.
     *
     * Controlla che la connessione al database PostgreSQL sia
     * inizializzata e attiva. Se la connessione non esiste oppure
     * risulta chiusa, tenta di ristabilirla tramite initDatabase().
     *
     * Se si verifica un errore durante il controllo o il ripristino
     * della connessione, l'eccezione viene intercettata e viene
     * restituito null.
     *
     * @post Se l'operazione termina correttamente, viene restituito
     *       il riferimento a una connessione JDBC attiva.
     *       In caso di errore, viene restituito null.
     *
     * @return Il riferimento alla connessione JDBC attiva,
     *         oppure null se non è stato possibile stabilirla.
     *
     * @see #connection
     * @see #initDatabase()
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                initDatabase();
            }
            return connection;

        } catch (SQLException e) {
            System.out.println("Errore durante il recupero della connessione: " + e.getMessage());
            return null;
        }
    }

    /**
     * @brief Inizializza la connessione al database PostgreSQL.
     *
     * Utilizza DriverManager e JDBC per stabilire una connessione
     * con il database, utilizzando URL, USER e PASSWORD.
     *
     * La connessione stabilita viene memorizzata nell'attributo
     * connection e può essere successivamente recuperata tramite
     * il metodo getConnection().
     *
     * Se la connessione esiste già ed è attiva, non viene
     * aperta una nuova connessione.
     *
     * @pre URL, USER e PASSWORD devono essere configurati correttamente.
     * @post Se l'operazione termina correttamente, connection
     *       contiene il riferimento alla connessione attiva.
     *
     * @throws SQLException Se si verifica un errore durante
     *         l'apertura o il controllo della connessione.
     *
     * @see java.sql.DriverManager#getConnection(String, String, String)
     * @see java.sql.Connection
     * @see #connection
     * @see #getConnection()
     * @see #chiudiConnessione()
     */
    private void initDatabase() throws SQLException { 
        try {
            // Controlla se la connessione non esiste oppure è stata chiusa.
            if (connection == null || connection.isClosed()) {
                // Tenta di stabilire una connessione utilizzando URL,
                // USER e PASSWORD. Il risultato viene salvato in connection.
                connection = DriverManager.getConnection(URL,USER,PASSWORD);
                System.out.println("Connessione al database riuscita!");
            }
        // Intercetta eventuali errori durante la connessione o il controllo.
        } catch (SQLException e) {
            System.out.println("Errore SQL: " + e.getMessage());
        }

    }

    /**
     * @brief Chiude la connessione al database PostgreSQL.
     *
     * Utilizza il metodo close() dell'oggetto Connection
     * per terminare la connessione JDBC con il database.
     *
     * Dopo la chiusura, il riferimento connection viene
     * impostato a null.
     *
     * @pre La connessione deve essere inizializzata e aperta.
     * @post La connessione viene chiusa e connection viene
     *       impostato a null.
     *
     * @throws SQLException Se si verifica un errore durante
     *         la chiusura della connessione.
     *
     * @see java.sql.Connection#close()
     * @see #connection
     * @see #initDatabase()
     */
    public void chiudiConnessione() throws SQLException {
        try {
            // Controlla che la connessione esista e che sia ancora aperta.
            if (connection != null && !connection.isClosed()) {
                // Chiude la connessione e libera le risorse utilizzate.
                connection.close();
                System.out.println("Connessione chiusa correttamente!");
            }
        } catch (SQLException e) {
            System.out.println("Errore SQL: " + e.getMessage());
        }
    }
}
