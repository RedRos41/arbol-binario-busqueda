package util;

import java.util.ArrayList;
import java.util.List;

import modelo.Nodo;

// Reingold-Tilford con contornos: tres pasadas (prelim/mod, x absoluto, normalizar).
public class LayoutArbol {

    private final double separacionMinima;
    private final double separacionVertical;

    public LayoutArbol(double separacionMinima, double separacionVertical) {
        this.separacionMinima = separacionMinima;
        this.separacionVertical = separacionVertical;
    }

    public void calcular(Nodo raiz) {
        if (raiz == null) {
            return;
        }
        primeraPasada(raiz);
        segundaPasada(raiz, 0.0);
        asignarY(raiz, 0);
        normalizar(raiz);
    }

    // Postorden: asigna prelim y mod.
    private void primeraPasada(Nodo nodo) {
        if (nodo == null) {
            return;
        }
        primeraPasada(nodo.getHijoIzquierdo());
        primeraPasada(nodo.getHijoDerecho());
        Nodo izq = nodo.getHijoIzquierdo();
        Nodo der = nodo.getHijoDerecho();
        nodo.setMod(0);
        if (izq == null && der == null) {
            nodo.setPrelim(0);
        } else if (izq == null) {
            nodo.setPrelim(der.getPrelim());
        } else if (der == null) {
            nodo.setPrelim(izq.getPrelim());
        } else {
            ajustarHijos(nodo, izq, der);
        }
    }

    private void ajustarHijos(Nodo padre, Nodo izq, Nodo der) {
        double offset = calcularOffsetMinimo(izq, der);
        if (offset > 0) {
            der.setPrelim(der.getPrelim() + offset);
            der.setMod(der.getMod() + offset);
        }
        padre.setPrelim((izq.getPrelim() + der.getPrelim()) / 2.0);
    }

    // Desplazamiento del subárbol derecho para respetar separacionMinima en todos los niveles.
    private double calcularOffsetMinimo(Nodo izq, Nodo der) {
        List<Double> contornoIzq = new ArrayList<>();
        List<Double> contornoDer = new ArrayList<>();
        recolectarContorno(izq, true, 0, 0, contornoIzq);
        recolectarContorno(der, false, 0, 0, contornoDer);

        double offsetMaximo = 0;
        int niveles = Math.min(contornoIzq.size(), contornoDer.size());
        for (int i = 0; i < niveles; i++) {
            double separacion = contornoDer.get(i) - contornoIzq.get(i);
            double necesario = separacionMinima - separacion;
            if (necesario > offsetMaximo) {
                offsetMaximo = necesario;
            }
        }
        return offsetMaximo;
    }

    private void recolectarContorno(Nodo nodo, boolean lateralDerecho,
                                     double modAcumulado, int nivel,
                                     List<Double> contorno) {
        if (nodo == null) {
            return;
        }
        double posicion = nodo.getPrelim() + modAcumulado;
        if (nivel >= contorno.size()) {
            contorno.add(posicion);
        } else if (lateralDerecho && posicion > contorno.get(nivel)) {
            contorno.set(nivel, posicion);
        } else if (!lateralDerecho && posicion < contorno.get(nivel)) {
            contorno.set(nivel, posicion);
        }
        double siguienteMod = modAcumulado + nodo.getMod();
        recolectarContorno(nodo.getHijoIzquierdo(), lateralDerecho,
                siguienteMod, nivel + 1, contorno);
        recolectarContorno(nodo.getHijoDerecho(), lateralDerecho,
                siguienteMod, nivel + 1, contorno);
    }

    // Preorden: convierte prelim + mod acumulado en x absoluto.
    private void segundaPasada(Nodo nodo, double modAcumulado) {
        if (nodo == null) {
            return;
        }
        nodo.setX(nodo.getPrelim() + modAcumulado);
        double siguienteMod = modAcumulado + nodo.getMod();
        segundaPasada(nodo.getHijoIzquierdo(), siguienteMod);
        segundaPasada(nodo.getHijoDerecho(), siguienteMod);
    }

    private void asignarY(Nodo nodo, int nivel) {
        if (nodo == null) {
            return;
        }
        nodo.setY(nivel * separacionVertical);
        asignarY(nodo.getHijoIzquierdo(), nivel + 1);
        asignarY(nodo.getHijoDerecho(), nivel + 1);
    }

    private void normalizar(Nodo raiz) {
        double minX = obtenerMinX(raiz, Double.MAX_VALUE);
        if (minX >= 0) {
            return;
        }
        desplazarX(raiz, -minX);
    }

    private double obtenerMinX(Nodo nodo, double actual) {
        if (nodo == null) {
            return actual;
        }
        double minimo = Math.min(actual, nodo.getX());
        minimo = obtenerMinX(nodo.getHijoIzquierdo(), minimo);
        return obtenerMinX(nodo.getHijoDerecho(), minimo);
    }

    private void desplazarX(Nodo nodo, double delta) {
        if (nodo == null) {
            return;
        }
        nodo.setX(nodo.getX() + delta);
        desplazarX(nodo.getHijoIzquierdo(), delta);
        desplazarX(nodo.getHijoDerecho(), delta);
    }
}
