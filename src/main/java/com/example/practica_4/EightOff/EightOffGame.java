package com.example.practica_4.EightOff;

import com.example.practica_4.DeckOfCards.*;
import com.example.practica_4.Estructuras.ListaSimple;

public class EightOffGame
{
    private ListaSimple<CartaInglesa>[] tableaus;
    private CartaInglesa[] reservas;
    private ListaSimple<CartaInglesa>[] fundaciones;
    private ListaSimple<Movimiento> historial;

    public EightOffGame()
    {
        tableaus = new ListaSimple[8];

        for (int i = 0; i < 8; i++)
        {
            tableaus[i] = new ListaSimple<>();
        }

        reservas = new CartaInglesa[8];

        fundaciones = new ListaSimple[4];

        for (int i = 0; i < 4; i++)
        {
            fundaciones[i] = new ListaSimple<>();
        }

        historial = new ListaSimple<>();
    }
}
