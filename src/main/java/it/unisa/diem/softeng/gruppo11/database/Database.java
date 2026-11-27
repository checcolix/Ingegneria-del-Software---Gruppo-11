/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @file Database.java
 * @brief Questa classe si occupa dell'implementazione di un database per la gestione e la visualizzazione degli elementi
 * 
 * Essa è progettata come un singleton, al fine di istanziare dall'interno un solo oggetto. Ha lo scopo di aprire e chiudere la connessione con un database
 * 
 * @author francescob
 * @date November 27, 2026
 * @version 1.0
 */
public class Database {
    private static final String URL =
        "";
    private static final String USER = "";
    private static final String PASSWORD = "";
    
    private final static Database istanza;
    private final Connection connection;
    
    /**
    * @brief Costrutture di default della classe
    * 
    * Tale costruttore è dichiarato private, così da poter realizzare un singleton. Al suo interno si invoca il metodo che inizializza la connessione al database
    * 
    * @return l'oggetto di tipo database
    */
    private Database() {
	}
    
    public static Database getInstance() {
        return istanza;
    }
    public Connection getConnection() {
        return connection;
    }
    public void initDatabase() {
        return;
    }
    public void chiudiConnessione() {
        return;
    }
    
}
