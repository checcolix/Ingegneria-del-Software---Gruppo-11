/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.database;
import java.util.*;
/**
 *
 * @author francescob
 * @param <T>
 */
public interface Repository<T> {
    
    List<T> caricaTutti();

    void salva(T elemento);

    void elimina(String id);
}
