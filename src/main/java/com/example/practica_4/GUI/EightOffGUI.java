package com.example.practica_4.GUI;

import com.example.practica_4.DeckOfCards.CartaInglesa;
import com.example.practica_4.Estructuras.ListaSimple;
import com.example.practica_4.EightOff.EightOffGame;
import com.example.practica_4.EightOff.Movimiento;
import com.example.practica_4.EightOff.TipoZona;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class EightOffGUI extends Application
{
    private EightOffGame juego;

    private int zonaSeleccionada = -1;
    private int indiceSeleccionado = -1;
    private int cantidadSeleccionada = 1;

    private VBox panelFundacionesIzquierda;
    private HBox panelReservasArriba;
    private HBox panelTableausCentro;
    private Label lblEstado;

    private Movimiento pistaActual = null;

    private final double CARTA_ANCHO = 88;
    private final double CARTA_ALTO = 118;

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
        estilizarBotonMenu(btnNuevo);
        btnNuevo.setOnAction(e -> {
            juego.iniciarJuego();
            limpiarSeleccion();
            pistaActual = null;
            lblEstado.setText("Nueva partida iniciada.");
            actualizarTablero();
        });

        Button btnDeshacer = new Button("Deshacer");
        estilizarBotonMenu(btnDeshacer);
        btnDeshacer.setOnAction(e -> {
            if (juego.deshacer())
            {
                limpiarSeleccion();
                pistaActual = null;
                lblEstado.setText("Movimiento deshecho.");
                actualizarTablero();
            }
            else
            {
                lblEstado.setText("No hay movimientos para deshacer.");
            }
        });

        Button btnPista = new Button("Pista");
        estilizarBotonMenu(btnPista);
        btnPista.setStyle(btnPista.getStyle() + "-fx-background-color: #fff3cd; -fx-font-weight: bold;");
        btnPista.setOnAction(e -> {
            pistaActual = juego.obtenerPista();
            if (pistaActual != null)
            {
                lblEstado.setText("Pista activa: Carta resaltada en amarillo, destino en verde");
                actualizarTablero();
            }
            else
            {
                lblEstado.setText("No hay pistas disponibles.");
            }
        });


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

        renderizarFundaciones();
        renderizarReservas();
        renderizarTableaus();

        Scene escena = new Scene(raiz, 980, 720);
        primaryStage.setTitle("Eight Off Solitaire");
        primaryStage.setScene(escena);
        primaryStage.show();
    }

    private void estilizarBotonMenu(Button b)
    {
        b.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-border-color: #8d6e63; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand; -fx-font-size: 12px;");
    }

    private void actualizarTablero()
    {
        renderizarFundaciones();
        renderizarReservas();
        renderizarTableaus();
        validarEstadoFinJuego();
    }

    private void renderizarFundaciones()
    {
        panelFundacionesIzquierda.getChildren().clear();

        for (int i = 0; i < 4; i++)
        {
            int idx = i;
            ListaSimple<CartaInglesa> fund = juego.getFundacion(i);
            Button btn = new Button();
            btn.setPrefSize(CARTA_ANCHO, CARTA_ALTO);

            boolean destinoPista = (pistaActual != null &&
                    pistaActual.getDestinoTipo() == TipoZona.FUNDACION &&
                    pistaActual.getDestinoIndice() == idx);

            if (fund.estaVacia())
            {
                btn.setText("♥ ♠\n♦ ♣");
                btn.setStyle(estiloHuecoFundacionVacia(destinoPista));
            }
            else
            {
                CartaInglesa cima = fund.getUltimo();
                btn.setText(formatoTextoCarta(cima));
                btn.setStyle(estiloCarta(cima, false, destinoPista));
            }

            btn.setOnAction(e -> manejarClick(TipoZona.FUNDACION, idx));
            panelFundacionesIzquierda.getChildren().add(btn);
        }
    }

    private void renderizarReservas()
    {
        panelReservasArriba.getChildren().clear();

        for (int i = 0; i < 8; i++)
        {
            final int idx = i;
            CartaInglesa c = juego.getReserva(i);
            Button btn = new Button();
            btn.setPrefSize(CARTA_ANCHO, CARTA_ALTO);

            boolean seleccionada = (zonaSeleccionada == TipoZona.RESERVA && indiceSeleccionado == idx);
            boolean esPista = (pistaActual != null &&
                    pistaActual.getOrigenTipo() == TipoZona.RESERVA &&
                    pistaActual.getOrigenIndice() == idx);

            if (c == null)
            {
                btn.setText("");
                btn.setStyle(estiloCasillaReservaVacia(seleccionada));
            }
            else
            {
                btn.setText(formatoTextoCarta(c));
                btn.setStyle(estiloCarta(c, seleccionada, esPista));
            }

            btn.setOnAction(e -> manejarClick(TipoZona.RESERVA, idx));
            panelReservasArriba.getChildren().add(btn);
        }
    }

    private void renderizarTableaus()
    {
        panelTableausCentro.getChildren().clear();
        for (int col = 0; col < 8; col++)
        {
            final int tIdx = col;
            VBox colVisual = new VBox(-75);
            colVisual.setAlignment(Pos.TOP_CENTER);
            colVisual.setPrefWidth(CARTA_ANCHO);

            ListaSimple<CartaInglesa> columna = juego.getTableau(col);

            if (columna.estaVacia())
            {
                Button btnVacio = new Button("");
                btnVacio.setPrefSize(CARTA_ANCHO, CARTA_ALTO);
                boolean seleccionada = (zonaSeleccionada == TipoZona.TABLEAU && indiceSeleccionado == tIdx);
                boolean esDestino = (pistaActual != null && pistaActual.getDestinoTipo() == TipoZona.TABLEAU &&
                        pistaActual.getDestinoIndice() == tIdx);

                if (esDestino)
                {
                    btnVacio.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-background-radius: 8px; " +
                            "-fx-border-radius: 8px; -fx-border-color: #4caf50; -fx-border-width: 3.5px;");
                }
                else
                {
                    btnVacio.setStyle(estiloCasillaReservaVacia(seleccionada));
                }

                btnVacio.setOnAction(e -> manejarClick(TipoZona.TABLEAU, tIdx));
                colVisual.getChildren().add(btnVacio);
            }
            else
            {
                int total = columna.getTamano();
                int movibles = juego.cartasMovibles(tIdx);

                for (int pos = 0; pos < total; pos++)
                {
                    CartaInglesa carta = columna.obtener(pos);
                    if (carta == null) continue;

                    int cantidad = total - pos;
                    boolean esCima = (pos == total - 1);
                    boolean enSecuencia = (cantidad <= movibles);

                    Button btnCarta = new Button(formatoTextoCarta(carta));
                    btnCarta.setPrefSize(CARTA_ANCHO, CARTA_ALTO);
                    btnCarta.setMinSize(CARTA_ANCHO, CARTA_ALTO);
                    btnCarta.setAlignment(Pos.TOP_LEFT);

                    boolean seleccionada = (zonaSeleccionada == TipoZona.TABLEAU
                            && indiceSeleccionado == tIdx
                            && cantidad <= cantidadSeleccionada);
                    boolean esPista = (esCima && pistaActual != null &&
                            pistaActual.getOrigenTipo() == TipoZona.TABLEAU &&
                            pistaActual.getOrigenIndice() == tIdx);

                    boolean esDestino = (esCima && pistaActual != null &&
                            pistaActual.getDestinoTipo() == TipoZona.TABLEAU &&
                            pistaActual.getDestinoIndice() == tIdx);

                    btnCarta.setStyle(estiloCarta(carta, seleccionada, esPista, esDestino));

                    if (enSecuencia)
                    {
                        btnCarta.setOnAction(e -> manejarClick(TipoZona.TABLEAU, tIdx, cantidad));
                    }
                    else
                    {
                        btnCarta.setDisable(true);
                    }
                    colVisual.getChildren().add(btnCarta);
                }
            }
            panelTableausCentro.getChildren().add(colVisual);
        }
    }

    private void manejarClick(int zona, int indice)
    {
        manejarClick(zona, indice, 1);
    }

    private void manejarClick(int zona, int indice, int cantidad)
    {
        pistaActual = null;

        // Selección del Origen
        if (zonaSeleccionada == -1)
        {
            if (zona == TipoZona.FUNDACION)
            {
                lblEstado.setText("Las cartas en fundaciones no se pueden mover.");
                return;
            }

            if (zona == TipoZona.TABLEAU && juego.getTableau(indice).estaVacia())
            {
                lblEstado.setText("Columna vacía.");
                return;
            }

            if (zona == TipoZona.RESERVA && juego.getReserva(indice) == null)
            {
                lblEstado.setText("Celda de reserva vacía.");
                return;
            }

            zonaSeleccionada = zona;
            indiceSeleccionado = indice;
            cantidadSeleccionada = cantidad;
            lblEstado.setText(cantidad > 1 ? "Seleccionadas " + cantidad + " cartas. Elige la columna de destino."
                    : "Carta seleccionada. Elige la casilla de destino.");
            actualizarTablero();
            return;
        }

        if (zonaSeleccionada == zona && indiceSeleccionado == indice)
        {
            if (zona == TipoZona.TABLEAU && cantidad != cantidadSeleccionada)
            {
                cantidadSeleccionada = cantidad;
                lblEstado.setText(cantidad > 1 ? "Seleccionadas " + cantidad + " cartas. Elige la columna de destino."
                        : "Carta seleccionada. Elige la casilla de destino.");
            }
            else
            {
                limpiarSeleccion();
                lblEstado.setText("Selección cancelada.");
            }
            actualizarTablero();
            return;
        }

        // Ejecutar movimiento
        boolean exito = false;
        String error = "Movimiento no permitido.";

        if (zonaSeleccionada == TipoZona.TABLEAU)
        {
            if (zona == TipoZona.TABLEAU)
            {
                exito = juego.moverSecuencia(indiceSeleccionado, indice, cantidadSeleccionada);
            }
            else if (cantidadSeleccionada > 1)
            {
                error = "Solo puedes mover una carta a reservas o fundaciones.";
            }
            else if (zona == TipoZona.RESERVA)
            {
                exito = juego.moverTableauAReserva(indiceSeleccionado, indice);
            }
            else if (zona == TipoZona.FUNDACION)
            {
                exito = juego.moverTableauAFundacion(indiceSeleccionado, indice);
            }
        }
        else if (zonaSeleccionada == TipoZona.RESERVA)
        {
            if (zona == TipoZona.TABLEAU)
            {
                exito = juego.moverReservaATableau(indiceSeleccionado, indice);
            }
            else if (zona == TipoZona.FUNDACION)
            {
                exito = juego.moverReservaAFundacion(indiceSeleccionado, indice);
            }
            else
            {
                error = "No se pueden mover cartas entre reservas.";
            }
        }

        lblEstado.setText(exito ? "Movimiento correcto." : error);
        limpiarSeleccion();
        actualizarTablero();
    }

    private void limpiarSeleccion()
    {
        zonaSeleccionada = -1;
        indiceSeleccionado = -1;
        cantidadSeleccionada = 1;
    }

    private void validarEstadoFinJuego()
    {
        if (juego.esVictoria())
        {
            mostrarMensaje("¡Victoria!", "¡Felicidades! Completaste todas las fundaciones.");
            lblEstado.setText("¡Partida Ganada!");
        }
        else if (!juego.hayMovimientosDisponibles())
        {
            mostrarMensaje("Partida Bloqueada", "No hay más movimientos legales disponibles.");
            lblEstado.setText("Fin del juego: Bloqueado.");
        }
    }

    private void mostrarMensaje(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    private String formatoTextoCarta(CartaInglesa c)
    {
        String val;
        switch (c.getValor())
        {
            case 14:
                val = "A";
                break;
            case 11:
                val = "J";
                break;
            case 12:
                val = "Q";
                break;
            case 13:
                val = "K";
                break;
            default:
                val = String.valueOf(c.getValor());
                break;
        }

        return val + " " + c.getPalo().getFigura();
    }

    private String estiloCarta(CartaInglesa c, boolean seleccionada, boolean esPista)
    {
        return estiloCarta(c, seleccionada, esPista, false);
    }

    private String estiloCarta(CartaInglesa c, boolean seleccionada, boolean esPista, boolean esDestino)
    {
        String colorTexto = c.getColor().equalsIgnoreCase("rojo") ? "#d32f2f" : "#1a1a1a";
        String borde = "-fx-border-color: #8c8c8c; -fx-border-width: 1.5px;";

        if (seleccionada)
        {
            borde = "-fx-border-color: #00bcd4; -fx-border-width: 3.5px;"; // Resaltado azul cian
        }
        else if (esPista)
        {
            borde = "-fx-border-color: #ffeb3b; -fx-border-width: 3.5px;"; // amarillo: origen de la pista
        }
        else if (esDestino)
        {
            borde = "-fx-border-color: #4caf50; -fx-border-width: 3.5px;"; // verde: destino de la pista
        }

        return "-fx-opacity: 1; -fx-padding: 6 8 6 8; " +
                "-fx-background-color: #ffffff; -fx-text-fill: " + colorTexto + "; " +
                "-fx-font-weight: bold; -fx-font-size: 20px; -fx-background-radius: 8px; " +
                "-fx-border-radius: 8px; " + borde +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 3, 0, 1, 2);";
    }

    private String estiloCasillaReservaVacia(boolean seleccionada)
    {
        String borde = seleccionada ? "-fx-border-color: #00bcd4; -fx-border-width: 2.5px;"
                : "-fx-border-color: rgba(255,255,255,0.7); -fx-border-width: 2px;";

        return "-fx-background-color: rgba(255, 255, 255, 0.08); -fx-background-radius: 8px; " + "-fx-border-radius: 8px; "
                + borde;
    }

    private String estiloHuecoFundacionVacia(boolean esPista)
    {
        String borde = esPista ? "-fx-border-color: #ffeb3b; -fx-border-width: 2.5px;"
                : "-fx-border-color: rgba(255, 255, 255, 0.7); -fx-border-width: 2px;";

        return "-fx-background-color: rgba(255, 255, 255, 0.2); -fx-text-fill: rgba(100, 70, 50, 0.7); " +
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8px; " + "-fx-border-radius: 8px; " + borde;
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
