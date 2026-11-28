/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.elenchi;
import java.util.*;
import it.unisa.diem.softeng.gruppo11.database.*;
/**
 *
 * @author sebastiano
 */
public abstract class Elenco<T> {
    protected final Repository<T> repository;
    protected Map<String,T> elementi;

    public Elenco(Repository<T> repository){
        this.repository=repository;
        this.elementi = new HashMap<>();
    }

    public abstract void popolaFiltri();

    public abstract void aggiungi(T elemento);

    public abstract void elimina(T elemento);

    public abstract List<T> getElementi(); //shallow copy

    protected abstract String getId(T elemento);
    
    
}
