/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.java.gimnacio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Clase principal: inicia JavaFX y carga la ventana definida en FXML.
public class App extends Application {

    // JavaFX llama este método al iniciar la aplicación.
    @Override
    public void start(Stage stage) throws Exception {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main_view.fxml")
            );

        // La escena contiene la interfaz y define su tamaño inicial.
        Scene scene = new Scene(loader.load(), 1000, 650);

        stage.setTitle("Activafit - Gestión de Membresías");
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.show();
    }

    // Punto de entrada que delega el inicio al ciclo de vida de JavaFX.
    public static void main(String[] args) {
        launch(args);
    }
}
