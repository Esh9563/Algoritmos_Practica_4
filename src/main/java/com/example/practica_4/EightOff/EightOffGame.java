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

        iniciarJuego();
    }

    public void iniciarJuego()
    {
        for (int i = 0; i < 8; i++)
        {
            tableaus[i].limpiar();
            reservas[i] = null;
        }

        for (int i = 0; i < 4; i++)
        {
            fundaciones[i].limpiar();
        }

        historial.limpiar();

        Mazo mazo = new Mazo();

        // 48 cartas repartidas en los 8 tableaus (6 cartas cada uno)
        for (int i = 0; i < 6; i++)
        {
            for (int j = 0; j < 8; j++)
            {
                CartaInglesa carta = mazo.obtenerUnaCarta();
                if (carta != null)
                {
                    tableaus[j].insertaFin(carta);
                }
            }
        }

        // 4 cartas restantes van a las primeras 4 reservas
        for (int i = 0; i < 4; i++)
        {
            reservas[i] = mazo.obtenerUnaCarta();
        }
    }

    public boolean moverTableauATableau(int origen, int destino)
    {
        return moverSecuencia(origen, destino, 1);
    }

    public boolean moverTableauAReserva(int tIdx, int rIdx)
    {
        CartaInglesa carta = tableaus[tIdx].eliminaFinal();
        reservas[rIdx] = carta;
        historial.insertaFin(new Movimiento(TipoZona.TABLEAU, tIdx, TipoZona.RESERVA, rIdx, carta));
        return true;
    }

    public boolean moverTableauAFundacion(int tIdx, int fIdx)
    {
        CartaInglesa carta = tableaus[tIdx].getUltimo();

        if (puedeIrAFundacion(carta, fIdx))
        {
            tableaus[tIdx].eliminaFinal();
            fundaciones[fIdx].insertaFin(carta);
            historial.insertaFin(new Movimiento(TipoZona.TABLEAU, tIdx, TipoZona.FUNDACION, fIdx, carta));
            return true;
        }
        return false;
    }

    public boolean moverReservaATableau(int rIdx, int tIdx)
    {
        CartaInglesa carta = reservas[rIdx];

        if (tableaus[tIdx].estaVacia())
        {
            reservas[rIdx] = null;
            tableaus[tIdx].insertaFin(carta);
            historial.insertaFin(new Movimiento(TipoZona.RESERVA, rIdx, TipoZona.TABLEAU, tIdx, carta));
            return true;
        }

        CartaInglesa dest = tableaus[tIdx].getUltimo();

        if (dest.tieneElMismoPalo(carta.getPalo()) && dest.getValorBajo() == carta.getValorBajo() + 1)
        {
            reservas[rIdx] = null;
            tableaus[tIdx].insertaFin(carta);
            historial.insertaFin(new Movimiento(TipoZona.RESERVA, rIdx, TipoZona.TABLEAU, tIdx, carta));
            return true;
        }
        return false;
    }

    public boolean moverReservaAFundacion(int rIdx, int fIdx)
    {
        CartaInglesa carta = reservas[rIdx];

        if (puedeIrAFundacion(carta, fIdx))
        {
            reservas[rIdx] = null;
            fundaciones[fIdx].insertaFin(carta);
            historial.insertaFin(new Movimiento(TipoZona.RESERVA, rIdx, TipoZona.FUNDACION, fIdx, carta));
            return true;
        }
        return false;
    }

    private boolean puedeIrAFundacion(CartaInglesa carta, int fIdx)
    {
        if (fundaciones[fIdx].estaVacia())
        {
            return carta.getValorBajo() == 1;
        }

        CartaInglesa cima = fundaciones[fIdx].getUltimo();

        return cima.tieneElMismoPalo(carta.getPalo()) && carta.getValorBajo() == cima.getValorBajo() + 1;
    }

    // Cuántas cartas desde la cima se pueden mover juntas (mismo palo, descendentes)
    public int cartasMovibles(int origen)
    {
        ListaSimple<CartaInglesa> col = tableaus[origen];
        int total = col.getTamano();

        if (total == 0)
        {
            return 0;
        }

        int n = 1;
        while (n < total)
        {
            CartaInglesa encima = col.obtener(total - n);
            CartaInglesa debajo = col.obtener(total - 1 - n);

            if (debajo.tieneElMismoPalo(encima.getPalo()) && debajo.getValorBajo() == encima.getValorBajo() + 1)
            {
                n++;
            }
            else
            {
                break;
            }
        }
        return Math.min(n, reservasLibres() + 1);
    }

    private int reservasLibres()
    {
        int libres = 0;
        for (int i = 0; i < 8; i++)
        {
            if (reservas[i] == null)
            {
                libres++;
            }
        }
        return libres;
    }

    public boolean moverSecuencia(int origen, int destino, int cantidad)
    {
        if (origen == destino || cantidad < 1 || cantidad > cartasMovibles(origen))
        {
            return false;
        }

        // Carta de la base del grupo: es la que se apoya sobre el destino
        CartaInglesa base = tableaus[origen].obtener(tableaus[origen].getTamano() - cantidad);

        if (!tableaus[destino].estaVacia())
        {
            CartaInglesa dest = tableaus[destino].getUltimo();

            if (!(dest.tieneElMismoPalo(base.getPalo()) && dest.getValorBajo() == base.getValorBajo() + 1))
            {
                return false;
            }
        }

        CartaInglesa[] temp = new CartaInglesa[cantidad];
        for (int i = 0; i < cantidad; i++)
        {
            temp[i] = tableaus[origen].eliminaFinal();   // sale primero la de arriba
        }
        for (int i = cantidad - 1; i >= 0; i--)
        {
            tableaus[destino].insertaFin(temp[i]);       // se reinsertan en el mismo orden
        }

        historial.insertaFin(new Movimiento(TipoZona.TABLEAU, origen, TipoZona.TABLEAU, destino, base, cantidad));
        return true;
    }

    public boolean deshacer()
    {
        if (historial.estaVacia())
        {
            return false;
        }

        Movimiento mov = historial.eliminaFinal();
        int n = mov.getCantidad();

        // Movimiento de varias cartas entre tableaus
        if (n > 1)
        {
            CartaInglesa[] temp = new CartaInglesa[n];
            for (int i = 0; i < n; i++)
            {
                temp[i] = tableaus[mov.getDestinoIndice()].eliminaFinal();
            }
            for (int i = n - 1; i >= 0; i--)
            {
                tableaus[mov.getOrigenIndice()].insertaFin(temp[i]);
            }
            return true;
        }

        CartaInglesa carta = (CartaInglesa) mov.getCarta();

        // 1. Quitar de destino
        if (mov.getDestinoTipo() == TipoZona.TABLEAU)
        {
            tableaus[mov.getDestinoIndice()].eliminaFinal();
        }
        else if (mov.getDestinoTipo() == TipoZona.RESERVA)
        {
            reservas[mov.getDestinoIndice()] = null;
        }
        else if (mov.getDestinoTipo() == TipoZona.FUNDACION)
        {
            fundaciones[mov.getDestinoIndice()].eliminaFinal();
        }

        // 2. Reingresar en origen
        if (mov.getOrigenTipo() == TipoZona.TABLEAU)
        {
            tableaus[mov.getOrigenIndice()].insertaFin(carta);
        }
        else if (mov.getOrigenTipo() == TipoZona.RESERVA)
        {
            reservas[mov.getOrigenIndice()] = carta;
        }
        return true;
    }

    public Movimiento obtenerPista()
    {
        // Prioridad 1: A Fundaciones
        for (int t = 0; t < 8; t++)
        {
            if (!tableaus[t].estaVacia())
            {
                CartaInglesa c = tableaus[t].getUltimo();

                for (int f = 0; f < 4; f++)
                {
                    if (puedeIrAFundacion(c, f))
                    {
                        return new Movimiento(TipoZona.TABLEAU, t, TipoZona.FUNDACION, f, c);
                    }
                }
            }
        }

        for (int r = 0; r < 8; r++)
        {
            if (reservas[r] != null)
            {
                CartaInglesa c = reservas[r];

                for (int f = 0; f < 4; f++)
                {
                    if (puedeIrAFundacion(c, f))
                    {
                        return new Movimiento(TipoZona.RESERVA, r, TipoZona.FUNDACION, f, c);
                    }
                }
            }
        }

        // Prioridad 2: Entre Tableaus
        for (int o = 0; o < 8; o++)
        {
            if (tableaus[o].estaVacia())
            {
                continue;
            }
            CartaInglesa c = tableaus[o].getUltimo();

            for (int d = 0; d < 8; d++)
            {
                if (o == d)
                {
                    continue;
                }

                if (tableaus[d].estaVacia())
                {
                    return new Movimiento(TipoZona.TABLEAU, o, TipoZona.TABLEAU, d, c);
                }

                CartaInglesa topDest = tableaus[d].getUltimo();

                if (topDest.tieneElMismoPalo(c.getPalo()) && topDest.getValorBajo() == c.getValorBajo() + 1)
                {
                    return new Movimiento(TipoZona.TABLEAU, o, TipoZona.TABLEAU, d, c);
                }
            }
        }
        return null;
    }

    public boolean hayMovimientosDisponibles()
    {
        if (obtenerPista() != null)
        {
            return true;
        }

        boolean hayReservaLibre = false;

        for (int i = 0; i < 8; i++)
        {
            if (reservas[i] == null)
            {
                hayReservaLibre = true;
                break;
            }
        }

        if (hayReservaLibre)
        {
            for (int i = 0; i < 8; i++)
            {
                if (!tableaus[i].estaVacia())
                {
                    return true;
                }
            }
        }

        for (int r = 0; r < 8; r++)
        {
            CartaInglesa cr = reservas[r];
            if (cr != null)
            {
                for (int t = 0; t < 8; t++)
                {
                    if (tableaus[t].estaVacia())
                    {
                        return true;
                    }

                    CartaInglesa ct = tableaus[t].getUltimo();

                    if (ct.tieneElMismoPalo(cr.getPalo()) && ct.getValorBajo() == cr.getValorBajo() + 1)
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean esVictoria()
    {
        for (int f = 0; f < 4; f++)
        {
            if (fundaciones[f].getTamano() != 13)
            {
                return false;
            }
        }

        return true;
    }

    public ListaSimple<CartaInglesa> getTableau(int idx)
    {
        return tableaus[idx];
    }

    public CartaInglesa getReserva(int idx)
    {
        return reservas[idx];
    }

    public ListaSimple<CartaInglesa> getFundacion(int idx)
    {
        return fundaciones[idx];
    }
}