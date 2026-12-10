package it.unisa.diem.softeng.gruppo11.interfacciagrafica;

import it.unisa.diem.softeng.gruppo11.persone.Operatore;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class LogoutService extends Service<Boolean> {

    private final OperatoreModel model;
    private final Operatore operatore;

    public LogoutService(OperatoreModel model, Operatore operatore) {
        this.model = model;
        this.operatore = operatore;
    }

    @Override
    protected Task<Boolean> createTask() {
        return new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                updateMessage("Chiusura sessione...");
                if (model == null || operatore == null) {
                    return false;
                }
                // Eventuali operazioni di pulizia/audit in background
                return true;
            }
        };
    }
}
