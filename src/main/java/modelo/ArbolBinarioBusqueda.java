package modelo;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Árbol Binario de Búsqueda (ABB).
 *
 * Implementa todas las operaciones listadas en la diapositiva
 * "Operaciones del árbol binario" del documento del curso:
 * estaVacio, agregar, recorrer (Inorden, Preorden, Postorden),
 * existe, obtenerPeso, obtenerAltura, obtenerNivel, contarHojas,
 * obtenerMenor, obtenerMayor, obtenerNodoMenor, obtenerNodoMayor,
 * imprimirAmplitud, eliminar y borrarArbol.
 *
 * Convención de altura (según el documento):
 *   altura = longitud del camino más largo desde la raíz + 1.
 * Por lo tanto la altura de un árbol vacío es 0 y la de un árbol
 * de un solo nodo es 1.
 *
 * Convención de nivel: la raíz está en el nivel 0.
 */
public class ArbolBinarioBusqueda {

    private Nodo raiz;

    public ArbolBinarioBusqueda() {
        this.raiz = null;
    }

    public Nodo getRaiz() {
        return raiz;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public boolean agregar(int dato) {
        if (existe(dato)) {
            return false;
        }
        raiz = agregarRecursivo(raiz, dato);
        return true;
    }

    private Nodo agregarRecursivo(Nodo nodo, int dato) {
        if (nodo == null) {
            return new Nodo(dato);
        }
        if (dato < nodo.getDato()) {
            nodo.setHijoIzquierdo(agregarRecursivo(nodo.getHijoIzquierdo(), dato));
        } else {
            nodo.setHijoDerecho(agregarRecursivo(nodo.getHijoDerecho(), dato));
        }
        return nodo;
    }

    public List<Integer> recorrerInorden() {
        List<Integer> resultado = new ArrayList<>();
        inorden(raiz, resultado);
        return resultado;
    }

    private void inorden(Nodo nodo, List<Integer> resultado) {
        if (nodo == null) {
            return;
        }
        inorden(nodo.getHijoIzquierdo(), resultado);
        resultado.add(nodo.getDato());
        inorden(nodo.getHijoDerecho(), resultado);
    }

    public List<Integer> recorrerPreorden() {
        List<Integer> resultado = new ArrayList<>();
        preorden(raiz, resultado);
        return resultado;
    }

    private void preorden(Nodo nodo, List<Integer> resultado) {
        if (nodo == null) {
            return;
        }
        resultado.add(nodo.getDato());
        preorden(nodo.getHijoIzquierdo(), resultado);
        preorden(nodo.getHijoDerecho(), resultado);
    }

    public List<Integer> recorrerPostorden() {
        List<Integer> resultado = new ArrayList<>();
        postorden(raiz, resultado);
        return resultado;
    }

    private void postorden(Nodo nodo, List<Integer> resultado) {
        if (nodo == null) {
            return;
        }
        postorden(nodo.getHijoIzquierdo(), resultado);
        postorden(nodo.getHijoDerecho(), resultado);
        resultado.add(nodo.getDato());
    }

    public boolean existe(int dato) {
        return buscar(raiz, dato) != null;
    }

    private Nodo buscar(Nodo nodo, int dato) {
        if (nodo == null || nodo.getDato() == dato) {
            return nodo;
        }
        if (dato < nodo.getDato()) {
            return buscar(nodo.getHijoIzquierdo(), dato);
        }
        return buscar(nodo.getHijoDerecho(), dato);
    }

    public int obtenerPeso() {
        return contarNodos(raiz);
    }

    private int contarNodos(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + contarNodos(nodo.getHijoIzquierdo())
                 + contarNodos(nodo.getHijoDerecho());
    }

    public int obtenerAltura() {
        return calcularAltura(raiz);
    }

    private int calcularAltura(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }
        int alturaIzquierda = calcularAltura(nodo.getHijoIzquierdo());
        int alturaDerecha = calcularAltura(nodo.getHijoDerecho());
        return 1 + Math.max(alturaIzquierda, alturaDerecha);
    }

    public int obtenerNivel(int dato) {
        return calcularNivel(raiz, dato, 0);
    }

    private int calcularNivel(Nodo nodo, int dato, int nivel) {
        if (nodo == null) {
            return -1;
        }
        if (nodo.getDato() == dato) {
            return nivel;
        }
        if (dato < nodo.getDato()) {
            return calcularNivel(nodo.getHijoIzquierdo(), dato, nivel + 1);
        }
        return calcularNivel(nodo.getHijoDerecho(), dato, nivel + 1);
    }

    public int contarHojas() {
        return contarHojasRecursivo(raiz);
    }

    private int contarHojasRecursivo(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }
        if (nodo.esHoja()) {
            return 1;
        }
        return contarHojasRecursivo(nodo.getHijoIzquierdo())
             + contarHojasRecursivo(nodo.getHijoDerecho());
    }

    public Integer obtenerMenor() {
        Nodo nodo = obtenerNodoMenor();
        return (nodo == null) ? null : nodo.getDato();
    }

    public Integer obtenerMayor() {
        Nodo nodo = obtenerNodoMayor();
        return (nodo == null) ? null : nodo.getDato();
    }

    public Nodo obtenerNodoMenor() {
        if (raiz == null) {
            return null;
        }
        Nodo actual = raiz;
        while (actual.getHijoIzquierdo() != null) {
            actual = actual.getHijoIzquierdo();
        }
        return actual;
    }

    public Nodo obtenerNodoMayor() {
        if (raiz == null) {
            return null;
        }
        Nodo actual = raiz;
        while (actual.getHijoDerecho() != null) {
            actual = actual.getHijoDerecho();
        }
        return actual;
    }

    public List<Integer> imprimirAmplitud() {
        List<Integer> resultado = new ArrayList<>();
        if (raiz == null) {
            return resultado;
        }
        Queue<Nodo> cola = new LinkedList<>();
        cola.offer(raiz);
        while (!cola.isEmpty()) {
            Nodo actual = cola.poll();
            resultado.add(actual.getDato());
            if (actual.getHijoIzquierdo() != null) {
                cola.offer(actual.getHijoIzquierdo());
            }
            if (actual.getHijoDerecho() != null) {
                cola.offer(actual.getHijoDerecho());
            }
        }
        return resultado;
    }

    public boolean eliminar(int dato) {
        if (!existe(dato)) {
            return false;
        }
        raiz = eliminarRecursivo(raiz, dato);
        return true;
    }

    private Nodo eliminarRecursivo(Nodo nodo, int dato) {
        if (nodo == null) {
            return null;
        }
        if (dato < nodo.getDato()) {
            nodo.setHijoIzquierdo(eliminarRecursivo(nodo.getHijoIzquierdo(), dato));
            return nodo;
        }
        if (dato > nodo.getDato()) {
            nodo.setHijoDerecho(eliminarRecursivo(nodo.getHijoDerecho(), dato));
            return nodo;
        }
        return reemplazar(nodo);
    }

    /**
     * Reemplaza el nodo a eliminar según el número de hijos.
     * Para el caso de dos hijos se usa el menor del subárbol
     * derecho (sucesor inorden), tal como se describe en el PDF.
     */
    private Nodo reemplazar(Nodo nodo) {
        if (nodo.getHijoIzquierdo() == null) {
            return nodo.getHijoDerecho();
        }
        if (nodo.getHijoDerecho() == null) {
            return nodo.getHijoIzquierdo();
        }
        Nodo sucesor = obtenerMinimo(nodo.getHijoDerecho());
        nodo.setDato(sucesor.getDato());
        nodo.setHijoDerecho(eliminarRecursivo(nodo.getHijoDerecho(), sucesor.getDato()));
        return nodo;
    }

    private Nodo obtenerMinimo(Nodo nodo) {
        Nodo actual = nodo;
        while (actual.getHijoIzquierdo() != null) {
            actual = actual.getHijoIzquierdo();
        }
        return actual;
    }

    public void borrarArbol() {
        raiz = null;
    }
}
