/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.database.*;
import it.unisa.diem.softeng.gruppo11.eccezioni.DatabaseException;
import it.unisa.diem.softeng.gruppo11.elenchi.*;
import it.unisa.diem.softeng.gruppo11.persone.*;
import javafx.beans.property.*;
import javafx.collections.*;

/**
 *
 * @author sebastiano
 */
public final class DocenteModel extends Model<Docente, ElencoDocente> {
    public DocenteModel(ElencoDocente elenco) throws DatabaseException {
        super(elenco);
    }
}
