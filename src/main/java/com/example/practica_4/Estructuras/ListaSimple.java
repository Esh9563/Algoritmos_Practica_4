package com.example.practica_4.Estructuras;

public class ListaSimple<T>
{
    private Nodo<T> inicio;
    private int tamano;

    public ListaSimple()
    {
        inicio = null;
    }

    public void insertaInicio(T dato)
    {
        Nodo<T> n = new Nodo<>(dato);

        n.setSig(inicio);
        inicio = n;
    }

    public void insertaFin(T dato)
    {
        Nodo<T> n = new Nodo<>(dato);

        if(inicio == null)
        {
            n.setSig(inicio);
            inicio = n;
        }
        else
        {
            Nodo<T> r = inicio;
            while(r.getSig() != null)
            {
                r = r.getSig();
            }
            r.setSig(n);
            n.setSig(null);
        }
    }

    public T eliminaInicio()
    {
        if(inicio == null)
        {
            System.out.println("Lista vacia");
            return null;
        }

        T dato = inicio.getInfo();
        inicio = inicio.getSig();
        return dato;
    }

    public T eliminaFinal()
    {
        if(inicio == null)
        {
            System.out.println("La lista está vacía");
            return null;
        }

        if(inicio.getSig() == null)
        {
            T dato = inicio.getInfo();
            inicio = null;

            return dato;
        }

        Nodo<T> r = inicio;

        while(r.getSig().getSig() != null)
        {
            r = r.getSig();
        }

        T dato = r.getSig().getInfo();

        r.setSig(null);

        return dato;
    }

    public int getTamano()
    {
        int cont = 0;

        Nodo<T> r = inicio;

        while (r != null)
        {
            cont++;
            r = r.getSig();
        }
        return cont;
    }

    public boolean estaVacia()
    {
        return inicio == null;
    }

    public void limpiar()
    {
        inicio = null;
    }

    public T getUltimo()
    {
        if (estaVacia())
        {
            return null;
        }

        Nodo<T> r = inicio;

        while (r.getSig() != null)
        {
            r = r.getSig();
        }
        return r.getInfo();
    }

    public T obtener(int pos)
    {
        if (inicio == null || pos < 0)
        {
            return null;
        }

        int indice = 0;
        Nodo<T> r = inicio;

        while (r != null)
        {
            if (indice == pos)
            {
                return r.getInfo();
            }

            r = r.getSig();
            indice++;
        }

        return null;
    }
}
