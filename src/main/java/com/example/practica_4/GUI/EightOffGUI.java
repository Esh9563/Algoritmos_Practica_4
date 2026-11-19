package com.example.practica_4.GUI;

import com.example.practica_4.EightOff.EightOffGame;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class EightOffGUI extends Application
{
    private EightOffGame juego;

    private VBox panelFundacionesIzquierda;
    private HBox panelReservasArriba;
    private HBox panelTableausCentro;
    private Label lblEstado;


    @Override
    public void start(Stage primaryStage)
    {
        juego = new EightOffGame();

        BorderPane raiz = new BorderPane();
        raiz.setStyle("-fx-background-color: linear-gradient(to right, #cfb28d, #e3cead, #cfb28d); -fx-padding: 12px;");

        HBox barraAcciones = new HBox(12);
        barraAcciones.setAlignment(Pos.CENTER_LEFT);
        barraAcciones.setPadding(new Insets(0, 0, 10, 0));

        Button btnNuevo = new Button("Nuevo Juego");
        btnNuevo.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-border-color: #8d6e63; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand; -fx-font-size: 12px;");

        Button btnDeshacer = new Button("Deshacer");
        btnDeshacer.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-border-color: #8d6e63; " +
            "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand; -fx-font-size: 12px;");

        Button btnPista = new Button("Pista");
        btnPista.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-border-color: #8d6e63; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand; -fx-font-size: 12px;");
        btnPista.setStyle(btnPista.getStyle() + "-fx-background-color: #fff3cd; -fx-font-weight: bold;");


        lblEstado = new Label("Selecciona una carta libre.");
        lblEstado.setStyle("-fx-text-fill: #3e2723; -fx-font-size: 13px; -fx-font-weight: bold;");

        barraAcciones.getChildren().addAll(btnNuevo, btnDeshacer, btnPista, lblEstado);
        raiz.setTop(barraAcciones);

        VBox contIzquierda = new VBox(6);
        contIzquierda.setPadding(new Insets(0, 14, 0, 0));
        contIzquierda.setAlignment(Pos.TOP_CENTER);

        panelFundacionesIzquierda = new VBox(10);
        panelFundacionesIzquierda.setAlignment(Pos.TOP_CENTER);
        contIzquierda.getChildren().add(panelFundacionesIzquierda);
        raiz.setLeft(contIzquierda);

        VBox contCentro = new VBox(12);
        contCentro.setAlignment(Pos.TOP_LEFT);

        panelReservasArriba = new HBox(8);
        panelReservasArriba.setAlignment(Pos.TOP_LEFT);

        panelTableausCentro = new HBox(8);
        panelTableausCentro.setAlignment(Pos.TOP_LEFT);

        contCentro.getChildren().addAll(panelReservasArriba, panelTableausCentro);
        raiz.setCenter(contCentro);

        Scene escena = new Scene(raiz, 980, 720);
        primaryStage.setTitle("Eight Off Solitaire");
        primaryStage.setScene(escena);
        primaryStage.show();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
