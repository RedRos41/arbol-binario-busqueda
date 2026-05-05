package controlador;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import modelo.ArbolBinarioBusqueda;
import modelo.Nodo;

/**
 * Construye la secuencia de pasos (PasoAnimacion) que la vista
 * debe reproducir para cada operación.
 *
 * Cada método retorna una lista que el controlador anima paso a
 * paso: en cada paso se actualiza el conjunto de nodos resaltados,
 * la línea del pseudocódigo y el mensaje de estado mostrado.
 */
public class GuionesAnimacion {

    private final ArbolBinarioBusqueda arbol;

    public GuionesAnimacion(ArbolBinarioBusqueda arbol) {
        this.arbol = arbol;
    }

    public List<PasoAnimacion> existe(int dato) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        Set<Integer> visitados = new HashSet<>();
        Nodo actual = arbol.getRaiz();
        if (actual == null) {
            pasos.add(new PasoAnimacion(visitados, 1, "Árbol vacío."));
            pasos.add(new PasoAnimacion(visitados, 2, "Retornar false."));
            return pasos;
        }
        pasos.add(new PasoAnimacion(visitados, 3, "Inicio en la raíz."));
        actual = avanzarBusqueda(actual, dato, visitados, pasos);
        if (actual == null) {
            pasos.add(new PasoAnimacion(new HashSet<>(visitados), 11,
                    "Llegamos a null sin encontrar " + dato + ". Retornar false."));
        }
        return pasos;
    }

    private Nodo avanzarBusqueda(Nodo desde, int dato,
                                  Set<Integer> visitados, List<PasoAnimacion> pasos) {
        Nodo actual = desde;
        while (actual != null) {
            visitados.add(actual.getDato());
            Set<Integer> snapshot = new HashSet<>(visitados);
            if (dato == actual.getDato()) {
                pasos.add(new PasoAnimacion(snapshot, 5,
                        dato + " == " + actual.getDato() + " → encontrado."));
                pasos.add(new PasoAnimacion(snapshot, 6, "Retornar true."));
                return actual;
            }
            actual = bajarBusqueda(actual, dato, snapshot, pasos);
        }
        return null;
    }

    private Nodo bajarBusqueda(Nodo actual, int dato,
                                Set<Integer> snapshot, List<PasoAnimacion> pasos) {
        if (dato < actual.getDato()) {
            pasos.add(new PasoAnimacion(snapshot, 7,
                    dato + " < " + actual.getDato() + " → ir a la izquierda."));
            return actual.getHijoIzquierdo();
        }
        pasos.add(new PasoAnimacion(snapshot, 9,
                dato + " > " + actual.getDato() + " → ir a la derecha."));
        return actual.getHijoDerecho();
    }

    public List<PasoAnimacion> agregar(int dato) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        Set<Integer> visitados = new HashSet<>();
        Nodo actual = arbol.getRaiz();
        if (actual == null) {
            pasos.add(new PasoAnimacion(visitados, 2,
                    "Árbol vacío: " + dato + " será la raíz."));
            return pasos;
        }
        pasos.add(new PasoAnimacion(visitados, 4, "Inicio en la raíz."));
        avanzarInsercion(actual, dato, visitados, pasos);
        return pasos;
    }

    private void avanzarInsercion(Nodo desde, int dato,
                                   Set<Integer> visitados, List<PasoAnimacion> pasos) {
        Nodo actual = desde;
        while (actual != null) {
            visitados.add(actual.getDato());
            Set<Integer> snapshot = new HashSet<>(visitados);
            if (dato == actual.getDato()) {
                pasos.add(new PasoAnimacion(snapshot, 6,
                        dato + " == " + actual.getDato() + " → duplicado, no se inserta."));
                return;
            }
            actual = bajarInsercion(actual, dato, snapshot, pasos);
        }
    }

    private Nodo bajarInsercion(Nodo actual, int dato,
                                 Set<Integer> snapshot, List<PasoAnimacion> pasos) {
        if (dato < actual.getDato()) {
            if (actual.getHijoIzquierdo() == null) {
                pasos.add(new PasoAnimacion(snapshot, 9,
                        dato + " < " + actual.getDato()
                                + " y la izquierda está vacía → insertar aquí."));
                return null;
            }
            pasos.add(new PasoAnimacion(snapshot, 12,
                    dato + " < " + actual.getDato() + " → bajar por la izquierda."));
            return actual.getHijoIzquierdo();
        }
        if (actual.getHijoDerecho() == null) {
            pasos.add(new PasoAnimacion(snapshot, 14,
                    dato + " > " + actual.getDato()
                            + " y la derecha está vacía → insertar aquí."));
            return null;
        }
        pasos.add(new PasoAnimacion(snapshot, 17,
                dato + " > " + actual.getDato() + " → bajar por la derecha."));
        return actual.getHijoDerecho();
    }

    public List<PasoAnimacion> recorrerInorden() {
        return guionRecursivo(arbol.recorrerInorden(),
                "recorrerInorden", "Recorrido inorden.");
    }

    public List<PasoAnimacion> recorrerPreorden() {
        return guionRecursivo(arbol.recorrerPreorden(),
                "recorrerPreorden", "Recorrido preorden.");
    }

    public List<PasoAnimacion> recorrerPostorden() {
        return guionRecursivo(arbol.recorrerPostorden(),
                "recorrerPostorden", "Recorrido postorden.");
    }

    private List<PasoAnimacion> guionRecursivo(List<Integer> orden,
                                                String nombreOperacion,
                                                String descripcion) {
        List<PasoAnimacion> pasos = new ArrayList<>();
        Set<Integer> visitados = new HashSet<>();
        int lineaVisita = lineaVisitaPara(nombreOperacion);
        for (Integer dato : orden) {
            visitados.add(dato);
            pasos.add(new PasoAnimacion(new HashSet<>(visitados),
                    lineaVisita, descripcion + " Visitamos " + dato + "."));
        }
        return pasos;
    }

    private int lineaVisitaPara(String operacion) {
        return switch (operacion) {
            case "recorrerPreorden" -> 3;
            case "recorrerInorden" -> 4;
            case "recorrerPostorden" -> 5;
            default -> -1;
        };
    }

    public List<PasoAnimacion> imprimirAmplitud() {
        List<PasoAnimacion> pasos = new ArrayList<>();
        Set<Integer> visitados = new HashSet<>();
        Nodo raiz = arbol.getRaiz();
        if (raiz == null) {
            pasos.add(new PasoAnimacion(visitados, 1, "Árbol vacío."));
            return pasos;
        }
        Queue<Nodo> cola = new LinkedList<>();
        cola.offer(raiz);
        pasos.add(new PasoAnimacion(new HashSet<>(visitados), 3,
                "Encolar la raíz: " + raiz.getDato() + "."));
        while (!cola.isEmpty()) {
            procesarNodoAmplitud(cola, visitados, pasos);
        }
        return pasos;
    }

    private void procesarNodoAmplitud(Queue<Nodo> cola, Set<Integer> visitados,
                                       List<PasoAnimacion> pasos) {
        Nodo actual = cola.poll();
        visitados.add(actual.getDato());
        pasos.add(new PasoAnimacion(new HashSet<>(visitados), 6,
                "Visitar " + actual.getDato() + "."));
        if (actual.getHijoIzquierdo() != null) {
            cola.offer(actual.getHijoIzquierdo());
            pasos.add(new PasoAnimacion(new HashSet<>(visitados), 8,
                    "Encolar hijo izquierdo: "
                            + actual.getHijoIzquierdo().getDato() + "."));
        }
        if (actual.getHijoDerecho() != null) {
            cola.offer(actual.getHijoDerecho());
            pasos.add(new PasoAnimacion(new HashSet<>(visitados), 10,
                    "Encolar hijo derecho: "
                            + actual.getHijoDerecho().getDato() + "."));
        }
    }
}
