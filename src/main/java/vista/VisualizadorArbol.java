package vista;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import modelo.ArbolBinarioBusqueda;
import modelo.Nodo;
import util.LayoutArbol;
import vista.NodoVisual.Estado;

/**
 * Visualizador del árbol basado en Scene Graph (no Canvas).
 * Cada Nodo del modelo se mapea a un NodoVisual; las posiciones
 * se calculan con LayoutArbol (Reingold-Tilford) y se animan con
 * FadeTransition + TranslateTransition. Soporta zoom y pan.
 */
public class VisualizadorArbol extends Pane {

    private static final double SEPARACION_HORIZONTAL = 60.0;
    private static final double SEPARACION_VERTICAL = 90.0;
    private static final Duration DURACION_TRANSICION = Duration.millis(350);
    private static final double ZOOM_MIN = 0.4;
    private static final double ZOOM_MAX = 2.5;
    private static final double MARGEN_SUPERIOR = 40.0;

    private final Group contenedor = new Group();
    private final Pane capaAristas = new Pane();
    private final Pane capaNodos = new Pane();
    private final Map<Nodo, NodoVisual> nodosVisuales = new HashMap<>();
    private final LayoutArbol layout =
            new LayoutArbol(SEPARACION_HORIZONTAL, SEPARACION_VERTICAL);
    private final Label mensajeVacio = new Label(
            "Árbol vacío — agrega un dato para comenzar");

    private ArbolBinarioBusqueda arbol;
    private double anclaX;
    private double anclaY;
    private double traslacionInicialX;
    private double traslacionInicialY;

    public VisualizadorArbol() {
        getStyleClass().add("visualizador-arbol");
        contenedor.getChildren().addAll(capaAristas, capaNodos);
        getChildren().addAll(contenedor, mensajeVacio);
        configurarMensajeVacio();
        recortarAlBorde();
        configurarZoom();
        configurarPan();
        widthProperty().addListener((o, v, n) -> {
            centrarHorizontalmente();
            posicionarMensajeVacio();
        });
        heightProperty().addListener((o, v, n) -> posicionarMensajeVacio());
    }

    private void configurarMensajeVacio() {
        mensajeVacio.getStyleClass().add("mensaje-vacio");
        mensajeVacio.setMouseTransparent(true);
    }

    private void posicionarMensajeVacio() {
        mensajeVacio.setLayoutX((getWidth() - mensajeVacio.prefWidth(-1)) / 2);
        mensajeVacio.setLayoutY((getHeight() - mensajeVacio.prefHeight(-1)) / 2);
    }

    public void setArbol(ArbolBinarioBusqueda arbol) {
        this.arbol = arbol;
        actualizar();
    }

    public void centrarVista() {
        contenedor.setScaleX(1.0);
        contenedor.setScaleY(1.0);
        contenedor.setTranslateX(0);
        contenedor.setTranslateY(0);
        actualizar();
    }

    /** Recalcula posiciones, anima transiciones y redibuja aristas. */
    public void actualizar() {
        if (arbol == null) {
            return;
        }
        boolean vacio = arbol.estaVacio();
        mensajeVacio.setVisible(vacio);
        if (vacio) {
            posicionarMensajeVacio();
        }
        layout.calcular(arbol.getRaiz());
        Set<Nodo> vivos = recolectarNodos(arbol.getRaiz());
        eliminarHuerfanos(vivos);
        animarVivos(vivos);
        redibujarAristas();
        centrarHorizontalmente();
    }

    public void resaltar(Set<Integer> datos) {
        for (NodoVisual nv : nodosVisuales.values()) {
            Estado nuevo = datos.contains(nv.getNodo().getDato())
                    ? Estado.RESALTADO : Estado.NORMAL;
            nv.cambiarEstado(nuevo);
        }
    }

    public void marcarExito(Integer dato) {
        cambiarEstadoPorDato(dato, Estado.EXITO);
    }

    public void limpiarResaltados() {
        for (NodoVisual nv : nodosVisuales.values()) {
            nv.cambiarEstado(Estado.NORMAL);
        }
    }

    private void cambiarEstadoPorDato(Integer dato, Estado estado) {
        if (dato == null) {
            return;
        }
        for (NodoVisual nv : nodosVisuales.values()) {
            if (nv.getNodo().getDato() == dato) {
                nv.cambiarEstado(estado);
                return;
            }
        }
    }

    private Set<Nodo> recolectarNodos(Nodo raiz) {
        Set<Nodo> conjunto = new HashSet<>();
        recolectar(raiz, conjunto);
        return conjunto;
    }

    private void recolectar(Nodo nodo, Set<Nodo> conjunto) {
        if (nodo == null) return;
        conjunto.add(nodo);
        recolectar(nodo.getHijoIzquierdo(), conjunto);
        recolectar(nodo.getHijoDerecho(), conjunto);
    }

    private void eliminarHuerfanos(Set<Nodo> vivos) {
        List<Nodo> aRemover = new ArrayList<>();
        for (Nodo n : nodosVisuales.keySet()) {
            if (!vivos.contains(n)) {
                aRemover.add(n);
            }
        }
        for (Nodo n : aRemover) {
            NodoVisual nv = nodosVisuales.remove(n);
            animarSalida(nv);
        }
    }

    private void animarSalida(NodoVisual nv) {
        FadeTransition fade = crearFade(nv, 1.0, 0.0);
        fade.setOnFinished(e -> capaNodos.getChildren().remove(nv));
        fade.play();
    }

    private void animarVivos(Set<Nodo> vivos) {
        for (Nodo n : vivos) {
            NodoVisual nv = nodosVisuales.get(n);
            if (nv == null) {
                crearYAgregar(n);
            } else {
                nv.sincronizarTexto();
                animarTraslacion(nv, n.getX(), n.getY());
            }
        }
    }

    private void crearYAgregar(Nodo n) {
        NodoVisual nv = new NodoVisual(n);
        nv.setLayoutX(n.getX());
        nv.setLayoutY(n.getY());
        nv.setOpacity(0.0);
        nodosVisuales.put(n, nv);
        capaNodos.getChildren().add(nv);
        crearFade(nv, 0.0, 1.0).play();
    }

    private FadeTransition crearFade(NodoVisual nv, double desde, double hasta) {
        FadeTransition fade = new FadeTransition(DURACION_TRANSICION, nv);
        fade.setFromValue(desde);
        fade.setToValue(hasta);
        return fade;
    }

    private void animarTraslacion(NodoVisual nv, double xDestino, double yDestino) {
        double xActual = nv.getLayoutX() + nv.getTranslateX();
        double yActual = nv.getLayoutY() + nv.getTranslateY();
        double dx = xDestino - xActual;
        double dy = yDestino - yActual;
        if (Math.abs(dx) < 0.1 && Math.abs(dy) < 0.1) {
            return;
        }
        // Fijamos la posición final de inmediato y compensamos con
        // translate, así si la animación se interrumpe el layout
        // sigue siendo correcto y la siguiente arranca desde donde
        // quedó visualmente (no desde una posición fantasma).
        nv.setLayoutX(xDestino);
        nv.setLayoutY(yDestino);
        nv.setTranslateX(-dx);
        nv.setTranslateY(-dy);

        TranslateTransition mover = new TranslateTransition(DURACION_TRANSICION, nv);
        mover.setToX(0);
        mover.setToY(0);
        mover.play();
    }

    private void redibujarAristas() {
        capaAristas.getChildren().clear();
        agregarAristas(arbol.getRaiz());
    }

    private void agregarAristas(Nodo nodo) {
        if (nodo == null) {
            return;
        }
        if (nodo.getHijoIzquierdo() != null) {
            capaAristas.getChildren().add(crearLinea(nodo, nodo.getHijoIzquierdo()));
            agregarAristas(nodo.getHijoIzquierdo());
        }
        if (nodo.getHijoDerecho() != null) {
            capaAristas.getChildren().add(crearLinea(nodo, nodo.getHijoDerecho()));
            agregarAristas(nodo.getHijoDerecho());
        }
    }

    private Line crearLinea(Nodo padre, Nodo hijo) {
        Line linea = new Line(padre.getX(), padre.getY(), hijo.getX(), hijo.getY());
        linea.setStroke(Color.web("#585b70"));
        linea.setStrokeWidth(2.0);
        return linea;
    }

    private void centrarHorizontalmente() {
        if (arbol == null || arbol.estaVacio()) return;
        double offsetX = Math.max(40, (getWidth() - anchoArbolActual()) / 2);
        capaNodos.setLayoutX(offsetX);
        capaAristas.setLayoutX(offsetX);
        capaNodos.setLayoutY(MARGEN_SUPERIOR);
        capaAristas.setLayoutY(MARGEN_SUPERIOR);
    }

    private double anchoArbolActual() {
        double maxX = 0;
        for (Nodo n : nodosVisuales.keySet()) {
            if (n.getX() > maxX) maxX = n.getX();
        }
        return maxX;
    }

    private void recortarAlBorde() {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
    }

    private void configurarZoom() {
        setOnScroll(evento -> {
            double factor = (evento.getDeltaY() > 0) ? 1.1 : 1 / 1.1;
            double nuevaEscala = contenedor.getScaleX() * factor;
            nuevaEscala = Math.max(ZOOM_MIN, Math.min(ZOOM_MAX, nuevaEscala));
            contenedor.setScaleX(nuevaEscala);
            contenedor.setScaleY(nuevaEscala);
        });
    }

    private void configurarPan() {
        setOnMousePressed(evento -> {
            anclaX = evento.getSceneX();
            anclaY = evento.getSceneY();
            traslacionInicialX = contenedor.getTranslateX();
            traslacionInicialY = contenedor.getTranslateY();
        });
        setOnMouseDragged(evento -> {
            contenedor.setTranslateX(traslacionInicialX + evento.getSceneX() - anclaX);
            contenedor.setTranslateY(traslacionInicialY + evento.getSceneY() - anclaY);
        });
    }
}
