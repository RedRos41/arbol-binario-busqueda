package modelo;

/**
 * Representa un nodo del árbol binario de búsqueda.
 * Cada nodo almacena un dato entero, referencias a sus hijos
 * izquierdo y derecho, y coordenadas (x, y) para el dibujo
 * en pantalla. Las coordenadas son responsabilidad de la vista,
 * pero se guardan en el nodo para evitar mapas auxiliares.
 */
public class Nodo {

    private int dato;
    private Nodo hijoIzquierdo;
    private Nodo hijoDerecho;

    // Coordenadas para el dibujo (las asigna la vista).
    private double x;
    private double y;

    // Campos auxiliares para el algoritmo de layout Reingold-Tilford.
    // No forman parte de la lógica del ABB; solo los usa LayoutArbol.
    private double prelim;
    private double mod;

    public Nodo(int dato) {
        this.dato = dato;
        this.hijoIzquierdo = null;
        this.hijoDerecho = null;
    }

    public int getDato() {
        return dato;
    }

    public void setDato(int dato) {
        this.dato = dato;
    }

    public Nodo getHijoIzquierdo() {
        return hijoIzquierdo;
    }

    public void setHijoIzquierdo(Nodo hijoIzquierdo) {
        this.hijoIzquierdo = hijoIzquierdo;
    }

    public Nodo getHijoDerecho() {
        return hijoDerecho;
    }

    public void setHijoDerecho(Nodo hijoDerecho) {
        this.hijoDerecho = hijoDerecho;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getPrelim() {
        return prelim;
    }

    public void setPrelim(double prelim) {
        this.prelim = prelim;
    }

    public double getMod() {
        return mod;
    }

    public void setMod(double mod) {
        this.mod = mod;
    }

    /** Indica si el nodo es una hoja (sin hijos). */
    public boolean esHoja() {
        return hijoIzquierdo == null && hijoDerecho == null;
    }
}
