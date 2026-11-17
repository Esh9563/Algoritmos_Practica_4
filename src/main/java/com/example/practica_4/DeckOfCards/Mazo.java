package com.example.practica_4.DeckOfCards;
/**
 * Write a description of class Mazo here.
 *
 * @author (Cecilia Curlango Rosas)
 * @version (2025-2)
 */
import com.example.practica_4.Estructuras.ListaCircularDoble;

import java.util.Random;

public class Mazo {
    private ListaCircularDoble<CartaInglesa> cartas;
    private Random random;;

    public Mazo() {
        this.cartas = new ListaCircularDoble<>();
        this.random = new Random();
        llenar();
    }

    public CartaInglesa obtenerUnaCarta() {
        if (cartas.estaVacia())
        {
            return null;
        }

        int indiceAleatorio = random.nextInt(cartas.getTamano());

        return cartas.eliminaPosicion(indiceAleatorio);
    }

    private void llenar() {
        for (int i = 2; i <=14 ; i++) {
            for (Palo palo : Palo.values()) {
                CartaInglesa c = new CartaInglesa(i,palo, palo.getColor());
                c.makeFaceUp();
                cartas.insertaFinal(c);
            }
        }
    }

    @Override
    public String toString() {
        return cartas.toString();
    }
}
