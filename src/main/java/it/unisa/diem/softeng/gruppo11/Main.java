/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gruppo11;
import it.unisa.diem.softeng.gruppo11.interfacciagrafica.*;
import javafx.application.*;
import static javafx.application.Application.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.stage.*;
/**
 *
 * @author sebastiano
 */
public class Main extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        //*Istanzio Model*//
        
        //*Istanzio Controller*//
        
        
        Parent root = FXMLLoader.load(getClass().getResource("interfacciagrafica/Home.fxml"));
        
        Scene scene = new Scene(root);
        
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}