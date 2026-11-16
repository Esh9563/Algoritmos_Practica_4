package com.example.practica_4.Estructuras;

public class ListaCircularDoble<T>
{
    private NodoDoble<T> inicio;
    private NodoDoble<T> fin;

    public ListaCircularDoble()
    {
        inicio = null;
        fin = null;
    }

    public void insertaInicio(T dato)
    {
        NodoDoble<T> n = new NodoDoble<>(dato);

        if (inicio == null)
        {                 // lista vacía
            inicio = fin = n;
            n.setSig(inicio);
            n.setAnt(inicio);
        }
        else
        {
            n.setSig(inicio);
            inicio.setAnt(n);
            inicio = n;
            fin.setSig(inicio);
            n.setAnt(fin);
        }
    }

    public void insertaFinal(T dato)
    {
        NodoDoble<T> n = new NodoDoble<>(dato);

        if (inicio == null)  // lista vacía
        {
            inicio = fin = n;
            n.setSig(inicio);
            n.setAnt(inicio);
        }
        else
        {
            n.setSig(inicio);
            inicio.setAnt(n);
            fin.setSig(n);
            n.setAnt(fin);
            fin = n;
        }
    }

    public T eliminaInicio() {
        if (inicio == null)
        {
            System.out.println("Lista vacía");
            return null;
        }

        T dato = inicio.getDato();

        if (inicio == fin) // solo un nodo
        {
            inicio = fin = null;
        }
        else
        {
            fin.setSig(inicio.getSig());
            inicio = inicio.getSig();
            inicio.setAnt(fin);
        }
        return dato;
    }

    public T eliminaFinal()
    {
        if (inicio == null)
        {
            System.out.println("Lista vacía");
            return null;
        }

        T dato = fin.getDato();

        if (inicio == fin)      // solo un nodo
        {
            inicio = fin = null;
        }
        else
        {
            NodoDoble<T> r = fin.getAnt();
            r.setSig(inicio);
            inicio.setAnt(r);
            fin = r;
        }
        return dato;
    }

    public String mostrar()
    {
        if (inicio == null)
        {
            return "Lista vacía";
        }

        StringBuilder sb = new StringBuilder();
        NodoDoble<T> r = inicio;
        do
        {
            sb.append(r.getDato()).append(" ");
            r = r.getSig();
        } while (r != inicio);

        return sb.toString().trim();
    }

    // mostrarRecursivo
    public String mostrarRecursivo()
    {
        if (inicio == null)
        {
            return "Lista vacía";
        }
        return mostrarRecursivo(inicio, inicio).trim();
    }

    private String mostrarRecursivo(NodoDoble<T> actual, NodoDoble<T> primero)
    {
        if (actual.getSig() == primero)
        {
            return actual.getDato() + " ";
        }
        return actual.getDato() + " " + mostrarRecursivo(actual.getSig(), primero);
    }

    public T eliminaX(T x)
    {
        if (inicio == null) return null;

        // Caso: está en el inicio
        if (inicio.getDato().equals(x))
        {
            return eliminaInicio();
        }

        if (fin.getDato().equals(x))
        {
            return eliminaFinal();
        }

        NodoDoble<T> r = inicio.getSig();
        while (r != inicio)
        {
            if (r.getDato().equals(x))
            {
                r.getAnt().setSig(r.getSig());
                r.getSig().setAnt(r.getAnt());
                return r.getDato();
            }
            r = r.getSig();
        }
        return null; // no se encontró
    }

    public int buscar(T x)
    {
        if (inicio == null)
        {
            return -1;
        }

        int pos = 0;
        NodoDoble<T> r = inicio;
        do
        {
            if (r.getDato().equals(x))
            {
                return pos;
            }

            r = r.getSig();
            pos++;

        } while (r != inicio);

        return -1;
    }

    // buscar recursivo
    public int buscarRecursivo(T x)
    {
        if (inicio == null)
        {
            return -1;
        }

        return buscarRecursivo(inicio, x, 0, inicio);
    }

    private int buscarRecursivo(NodoDoble<T> actual, T x, int pos, NodoDoble<T> primero)
    {
        if (actual.getDato().equals(x))
        {
            return pos;
        }

        if (actual.getSig() == primero)
        {
            return -1;
        }
        return buscarRecursivo(actual.getSig(), x, pos + 1, primero);
    }

    public T eliminaPosicion(int posicion) {
        if (inicio == null || posicion < 0) return null;

        // Contar nodos
        int tam = 0;
        NodoDoble<T> aux = inicio;
        do
        {
            tam++;
            aux = aux.getSig();
        } while (aux != inicio);

        if (posicion >= tam) return null;

        if (posicion == 0)
        {
            return eliminaInicio();
        }

        if (posicion == tam - 1)
        {
            return eliminaFinal();
        }

        NodoDoble<T> r = inicio;
        for (int i = 0; i < posicion; i++)
        {
            r = r.getSig();
        }

        r.getAnt().setSig(r.getSig());
        r.getSig().setAnt(r.getAnt());
        return r.getDato();
    }

    // insertaenPosicion
    public void insertaenPosicion(T dato, int posicion)
    {
        if (inicio == null || posicion <= 0)
        {
            insertaInicio(dato);
            return;
        }

        // Contar nodos
        int tam = 0;
        NodoDoble<T> aux = inicio;

        do
        {
            tam++;
            aux = aux.getSig();
        }while (aux != inicio);

        if (posicion >= tam)
        {
            insertaFinal(dato);
            return;
        }

        // Ir al nodo anterior a la posición
        NodoDoble<T> r = inicio;
        for (int i = 0; i < posicion - 1; i++)
        {
            r = r.getSig();
        }

        NodoDoble<T> n = new NodoDoble<>(dato);
        n.setSig(r.getSig());
        n.setAnt(r);
        r.getSig().setAnt(n);
        r.setSig(n);
    }

    public void ordenarLista()
    {
        if (inicio == null || inicio == fin) return;

        boolean cambiado;
        do
        {
            cambiado = false;
            NodoDoble<T> actual = inicio;

            do
            {
                NodoDoble<T> siguiente = actual.getSig();

                if (siguiente != inicio)
                {
                    Comparable<T> a = (Comparable<T>) actual.getDato();
                    if (a.compareTo(siguiente.getDato()) > 0)
                    {
                        T temp = actual.getDato();
                        actual.setDato(siguiente.getDato());
                        siguiente.setDato(temp);
                        cambiado = true;
                    }
                }
                actual = actual.getSig();

            } while (actual != inicio);

        } while (cambiado);
    }

    public void eliminarPares()
    {
        if (inicio == null) return;

        // Contamos los nodos para no entrar en bucle infinito
        int n = 0;
        NodoDoble<T> aux = inicio;
        do
        {
            n++;
            aux = aux.getSig();
        } while (aux != inicio);

        for (int i = 0; i < n; i++)
        {
            if (inicio != null && inicio.getDato() instanceof Integer)
            {
                Integer val = (Integer) inicio.getDato();

                if (val % 2 == 0)
                {
                    eliminaInicio();
                }
                else
                {
                    if (inicio != fin)
                    {
                        fin = inicio;
                        inicio = inicio.getSig();
                    }
                }
            }
        }
    }

    public boolean estaVacia()
    {
        return inicio == null;
    }

    public int getTamano()
    {
        if (inicio == null)
        {
            return 0;
        }

        int cont = 0;

        NodoDoble<T> r = inicio;
        do
        {
            cont++;
            r = r.getSig();
        } while (r != inicio);

        return cont;
    }
}