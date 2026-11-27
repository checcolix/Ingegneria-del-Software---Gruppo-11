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
    
    private static Database istanza;
    private Connection connection;
}
