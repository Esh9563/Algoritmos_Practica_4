package com.example.practica_4.EightOff;

import com.example.practica_4.DeckOfCards.Carta;

public class Movimiento
{
    private int origenTipo;
    private int origenIndice;
    private int destinoTipo;
    private int destinoIndice;
    private Carta carta;

    public Movimiento(int origenTipo, int origenIndice, int destinoTipo, int destinoIndice, Carta carta)
    {
        this.origenTipo = origenTipo;
        this.origenIndice = origenIndice;
        this.destinoTipo = destinoTipo;
        this.destinoIndice = destinoIndice;
        this.carta = carta;
    }

    public int getOrigenTipo()
    {
        return origenTipo;
    }

    public int getOrigenIndice()
    {
        return origenIndice;
    }

    public int getDestinoTipo()
    {
        return destinoTipo;
    }

    public int getDestinoIndice()
    {
        return destinoIndice;
    }

    public Carta getCarta()
    {
        return carta;
    }
}