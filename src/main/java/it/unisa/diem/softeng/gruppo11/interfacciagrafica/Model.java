/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.elenchi.*;
import javafx.collections.*;

/**
 *
 * @author sebastiano
 */
public abstract class Model<T, E extends Elenco<T>> {
    private ObservableList<T> lista;
    private E elenco;

    public Model(E elenco) {
        this.elenco = elenco;
        this.lista = FXCollections.observableArrayList();
    }

    public ObservableList<T> getLista() {
        return lista;
    }

    public E getElenco() {
        return elenco;
    }
}
