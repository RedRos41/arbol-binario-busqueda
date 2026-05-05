package vista;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * Panel lateral que muestra el pseudocódigo de la operación que
 * se está animando, resaltando la línea activa en cada paso, y
 * un texto de estado en la parte inferior con la comparación o
 * acción que se acaba de ejecutar (por ejemplo "30 < 50 → izq").
 *
 * Los pseudocódigos están en español, escritos en un estilo
 * cercano al que usaría el profesor en clase.
 */
public class PanelPseudocodigo extends VBox {

    private static final Map<String, List<String>> CODIGOS = construirCodigos();

    private final Label tituloOperacion;
    private final VBox contenedorLineas;
    private final Label estado;
    private final List<Label> etiquetasLineas = new ArrayList<>();
    private int lineaResaltada = -1;

    public PanelPseudocodigo() {
        getStyleClass().add("panel-pseudocodigo");
        setPadding(new Insets(12));
        setSpacing(8);

        Label encabezado = new Label("Pseudocódigo");
        encabezado.getStyleClass().add("titulo-panel");

        tituloOperacion = new Label("—");
        tituloOperacion.getStyleClass().add("subtitulo-pseudocodigo");

        contenedorLineas = new VBox(2);
        contenedorLineas.getStyleClass().add("contenedor-lineas");

        ScrollPane scroll = new ScrollPane(contenedorLineas);
        scroll.getStyleClass().add("scroll-pseudo");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);

        Label etiquetaEstado = new Label("Estado");
        etiquetaEstado.getStyleClass().add("titulo-panel");

        estado = new Label("Sin operación en curso.");
        estado.getStyleClass().add("texto-estado");
        estado.setWrapText(true);

        getChildren().addAll(encabezado, tituloOperacion, scroll,
                etiquetaEstado, estado);
    }

    /** Carga el pseudocódigo de la operación indicada. */
    public void mostrarOperacion(String nombre) {
        tituloOperacion.setText(nombre);
        contenedorLineas.getChildren().clear();
        etiquetasLineas.clear();
        lineaResaltada = -1;

        List<String> lineas = CODIGOS.getOrDefault(nombre, List.of());
        for (int i = 0; i < lineas.size(); i++) {
            Label linea = crearLinea(i + 1, lineas.get(i));
            etiquetasLineas.add(linea);
            contenedorLineas.getChildren().add(linea);
        }
    }

    /** Resalta la línea indicada (1-indexada). */
    public void resaltarLinea(int numero) {
        if (lineaResaltada >= 1 && lineaResaltada <= etiquetasLineas.size()) {
            etiquetasLineas.get(lineaResaltada - 1)
                    .getStyleClass().remove("linea-activa");
        }
        if (numero >= 1 && numero <= etiquetasLineas.size()) {
            etiquetasLineas.get(numero - 1)
                    .getStyleClass().add("linea-activa");
            lineaResaltada = numero;
        }
    }

    public void actualizarEstado(String mensaje) {
        estado.setText(mensaje == null ? "" : mensaje);
    }

    public void limpiar() {
        tituloOperacion.setText("—");
        contenedorLineas.getChildren().clear();
        etiquetasLineas.clear();
        lineaResaltada = -1;
        estado.setText("Sin operación en curso.");
    }

    private Label crearLinea(int numero, String contenido) {
        String prefijo = String.format("%2d  ", numero);
        Label etiqueta = new Label(prefijo + contenido);
        etiqueta.getStyleClass().add("linea-pseudo");
        return etiqueta;
    }

    private static Map<String, List<String>> construirCodigos() {
        Map<String, List<String>> mapa = new HashMap<>();
        mapa.put("existe", codigoExiste());
        mapa.put("agregar", codigoAgregar());
        mapa.put("recorrerInorden", codigoInorden());
        mapa.put("recorrerPreorden", codigoPreorden());
        mapa.put("recorrerPostorden", codigoPostorden());
        mapa.put("imprimirAmplitud", codigoAmplitud());
        return mapa;
    }

    private static List<String> codigoExiste() {
        return List.of(
                "si raíz es null:",
                "    retornar false",
                "actual ← raíz",
                "mientras actual no sea null:",
                "    si dato == actual.dato:",
                "        retornar true",
                "    si dato < actual.dato:",
                "        actual ← actual.izquierdo",
                "    sino:",
                "        actual ← actual.derecho",
                "retornar false");
    }

    private static List<String> codigoAgregar() {
        return List.of(
                "si raíz es null:",
                "    raíz ← nuevoNodo(dato)",
                "    retornar",
                "actual ← raíz",
                "mientras true:",
                "    si dato == actual.dato:",
                "        retornar (duplicado)",
                "    si dato < actual.dato:",
                "        si actual.izq es null:",
                "            actual.izq ← nuevoNodo(dato)",
                "            retornar",
                "        actual ← actual.izq",
                "    sino:",
                "        si actual.der es null:",
                "            actual.der ← nuevoNodo(dato)",
                "            retornar",
                "        actual ← actual.der");
    }

    private static List<String> codigoInorden() {
        return List.of(
                "inorden(nodo):",
                "    si nodo es null: retornar",
                "    inorden(nodo.izq)",
                "    visitar(nodo.dato)",
                "    inorden(nodo.der)");
    }

    private static List<String> codigoPreorden() {
        return List.of(
                "preorden(nodo):",
                "    si nodo es null: retornar",
                "    visitar(nodo.dato)",
                "    preorden(nodo.izq)",
                "    preorden(nodo.der)");
    }

    private static List<String> codigoPostorden() {
        return List.of(
                "postorden(nodo):",
                "    si nodo es null: retornar",
                "    postorden(nodo.izq)",
                "    postorden(nodo.der)",
                "    visitar(nodo.dato)");
    }

    private static List<String> codigoAmplitud() {
        return List.of(
                "si raíz es null: retornar",
                "cola ← nueva Cola",
                "cola.encolar(raíz)",
                "mientras cola no esté vacía:",
                "    actual ← cola.desencolar()",
                "    visitar(actual.dato)",
                "    si actual.izq no es null:",
                "        cola.encolar(actual.izq)",
                "    si actual.der no es null:",
                "        cola.encolar(actual.der)");
    }
}
