package controlador;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.DoubleSupplier;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import modelo.ArbolBinarioBusqueda;
import modelo.Nodo;
import vista.PanelLog;
import vista.PanelLog.Tipo;
import vista.PanelPseudocodigo;
import vista.VisualizadorArbol;

/**
 * Controlador principal. Recibe acciones, las traduce a operaciones
 * sobre el modelo y las anima en la vista. Para cada operación
 * "didáctica" (búsqueda, inserción, recorridos, amplitud) pide a
 * GuionesAnimacion la lista de pasos y los reproduce con un
 * Timeline; cada paso resalta nodos, una línea del pseudocódigo
 * y un mensaje de estado.
 */
public class ControladorPrincipal implements AccionesArbol {

    private static final double VELOCIDAD_FALLBACK_MS = 450.0;

    private final ArbolBinarioBusqueda arbol;
    private final VisualizadorArbol visualizador;
    private final PanelLog panelLog;
    private final PanelPseudocodigo panelPseudocodigo;
    private final GuionesAnimacion guiones;
    private DoubleSupplier proveedorVelocidad = () -> VELOCIDAD_FALLBACK_MS;
    private Timeline animacionActiva;

    public ControladorPrincipal(ArbolBinarioBusqueda arbol,
                                 VisualizadorArbol visualizador,
                                 PanelLog panelLog,
                                 PanelPseudocodigo panelPseudocodigo) {
        this.arbol = arbol;
        this.visualizador = visualizador;
        this.panelLog = panelLog;
        this.panelPseudocodigo = panelPseudocodigo;
        this.guiones = new GuionesAnimacion(arbol);
    }

    public void setProveedorVelocidad(DoubleSupplier proveedor) {
        this.proveedorVelocidad = proveedor;
    }

    @Override
    public void agregar(int dato) {
        detenerAnimacion();
        if (arbol.existe(dato)) {
            registrar("agregar(" + dato + ") → el dato ya existía, no se insertó.",
                    Tipo.ERROR);
            return;
        }
        panelPseudocodigo.mostrarOperacion("agregar");
        List<PasoAnimacion> pasos = guiones.agregar(dato);
        reproducir(pasos, () -> finalizarInsercion(dato));
    }

    private void finalizarInsercion(int dato) {
        arbol.agregar(dato);
        visualizador.actualizar();
        visualizador.marcarExito(dato);
        registrar("agregar(" + dato + ") → insertado correctamente.", Tipo.EXITO);
        panelPseudocodigo.actualizarEstado("Nodo " + dato + " insertado.");
    }

    @Override
    public void eliminar(int dato) {
        detenerAnimacion();
        boolean eliminado = arbol.eliminar(dato);
        visualizador.actualizar();
        if (eliminado) {
            registrar("eliminar(" + dato + ") → nodo eliminado.", Tipo.EXITO);
        } else {
            registrar("eliminar(" + dato + ") → el dato no existe en el árbol.",
                    Tipo.ERROR);
        }
        panelPseudocodigo.limpiar();
    }

    @Override
    public void borrarArbol() {
        detenerAnimacion();
        arbol.borrarArbol();
        visualizador.actualizar();
        registrar("borrarArbol() → el árbol fue vaciado.", Tipo.INFO);
        panelPseudocodigo.limpiar();
    }

    @Override
    public void existe(int dato) {
        detenerAnimacion();
        panelPseudocodigo.mostrarOperacion("existe");
        boolean encontrado = arbol.existe(dato);
        List<PasoAnimacion> pasos = guiones.existe(dato);
        reproducir(pasos, () -> finalizarBusqueda(dato, encontrado));
    }

    private void finalizarBusqueda(int dato, boolean encontrado) {
        if (encontrado) {
            visualizador.marcarExito(dato);
            registrar("existe(" + dato + ") → true (nodo encontrado).", Tipo.EXITO);
        } else {
            registrar("existe(" + dato + ") → false (no está en el árbol).", Tipo.ERROR);
        }
    }

    @Override
    public void obtenerNivel(int dato) {
        detenerAnimacion();
        int nivel = arbol.obtenerNivel(dato);
        if (nivel < 0) {
            registrar("obtenerNivel(" + dato + ") → el dato no existe.", Tipo.ERROR);
            return;
        }
        visualizador.marcarExito(dato);
        registrar("obtenerNivel(" + dato + ") → nivel " + nivel + ".", Tipo.EXITO);
    }

    @Override
    public void estaVacio() {
        boolean vacio = arbol.estaVacio();
        registrar("estaVacio() → " + vacio + ".", vacio ? Tipo.INFO : Tipo.EXITO);
    }

    @Override
    public void obtenerPeso() {
        registrar("obtenerPeso() → " + arbol.obtenerPeso() + " nodos.", Tipo.INFO);
    }

    @Override
    public void obtenerAltura() {
        registrar("obtenerAltura() → " + arbol.obtenerAltura() + ".", Tipo.INFO);
    }

    @Override
    public void contarHojas() {
        registrar("contarHojas() → " + arbol.contarHojas() + " hojas.", Tipo.INFO);
    }

    @Override
    public void obtenerMenor() {
        Integer menor = arbol.obtenerMenor();
        if (menor == null) {
            registrar("obtenerMenor() → árbol vacío.", Tipo.ERROR);
            return;
        }
        visualizador.marcarExito(menor);
        registrar("obtenerMenor() → " + menor + ".", Tipo.EXITO);
    }

    @Override
    public void obtenerMayor() {
        Integer mayor = arbol.obtenerMayor();
        if (mayor == null) {
            registrar("obtenerMayor() → árbol vacío.", Tipo.ERROR);
            return;
        }
        visualizador.marcarExito(mayor);
        registrar("obtenerMayor() → " + mayor + ".", Tipo.EXITO);
    }

    @Override
    public void obtenerNodoMenor() {
        Nodo nodo = arbol.obtenerNodoMenor();
        if (nodo == null) {
            registrar("obtenerNodoMenor() → árbol vacío.", Tipo.ERROR);
            return;
        }
        visualizador.marcarExito(nodo.getDato());
        registrar("obtenerNodoMenor() → nodo con dato " + nodo.getDato() + ".",
                Tipo.EXITO);
    }

    @Override
    public void obtenerNodoMayor() {
        Nodo nodo = arbol.obtenerNodoMayor();
        if (nodo == null) {
            registrar("obtenerNodoMayor() → árbol vacío.", Tipo.ERROR);
            return;
        }
        visualizador.marcarExito(nodo.getDato());
        registrar("obtenerNodoMayor() → nodo con dato " + nodo.getDato() + ".",
                Tipo.EXITO);
    }

    @Override
    public void recorrerInorden() {
        ejecutarRecorrido("recorrerInorden",
                arbol.recorrerInorden(), guiones.recorrerInorden());
    }

    @Override
    public void recorrerPreorden() {
        ejecutarRecorrido("recorrerPreorden",
                arbol.recorrerPreorden(), guiones.recorrerPreorden());
    }

    @Override
    public void recorrerPostorden() {
        ejecutarRecorrido("recorrerPostorden",
                arbol.recorrerPostorden(), guiones.recorrerPostorden());
    }

    @Override
    public void imprimirAmplitud() {
        ejecutarRecorrido("imprimirAmplitud",
                arbol.imprimirAmplitud(), guiones.imprimirAmplitud());
    }

    private void ejecutarRecorrido(String nombre, List<Integer> recorrido,
                                    List<PasoAnimacion> pasos) {
        detenerAnimacion();
        if (recorrido.isEmpty()) {
            registrar(nombre + "() → árbol vacío.", Tipo.ERROR);
            return;
        }
        panelPseudocodigo.mostrarOperacion(nombre);
        reproducir(pasos,
                () -> registrar(nombre + "() → " + formatearLista(recorrido), Tipo.EXITO));
    }

    private void reproducir(List<PasoAnimacion> pasos, Runnable alFinalizar) {
        visualizador.limpiarResaltados();
        Timeline linea = new Timeline();
        Duration paso = Duration.millis(proveedorVelocidad.getAsDouble());
        for (int i = 0; i < pasos.size(); i++) {
            agregarFrame(linea, pasos.get(i), paso, i);
        }
        linea.setOnFinished(evento -> alFinalizar.run());
        animacionActiva = linea;
        linea.play();
    }

    private void agregarFrame(Timeline linea, PasoAnimacion paso,
                              Duration duracionPaso, int indice) {
        Duration tiempo = duracionPaso.multiply(indice + 1);
        linea.getKeyFrames().add(new KeyFrame(tiempo, e -> {
            visualizador.resaltar(paso.nodosResaltados());
            panelPseudocodigo.resaltarLinea(paso.lineaPseudocodigo());
            panelPseudocodigo.actualizarEstado(paso.mensaje());
        }));
    }

    private void detenerAnimacion() {
        if (animacionActiva != null) {
            animacionActiva.stop();
        }
        visualizador.limpiarResaltados();
    }

    private void registrar(String mensaje, Tipo tipo) {
        panelLog.registrar(mensaje, tipo);
    }

    private String formatearLista(List<Integer> lista) {
        List<String> textos = new ArrayList<>();
        for (Integer n : lista) {
            textos.add(n.toString());
        }
        return "[" + String.join(", ", textos) + "]";
    }
}
