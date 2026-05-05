package vista;

import java.util.function.Consumer;

import controlador.AccionesArbol;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Panel lateral con todos los controles para invocar las
 * operaciones del árbol. Incluye un slider para regular la
 * velocidad de las animaciones y un botón para centrar la vista.
 */
public class PanelControles extends VBox {

    private static final double ESPACIADO_SECCION = 14.0;
    private static final double ESPACIADO_INTERNO = 8.0;
    private static final double VELOCIDAD_MIN_MS = 100.0;
    private static final double VELOCIDAD_MAX_MS = 1500.0;
    private static final double VELOCIDAD_INICIAL_MS = 450.0;

    private final AccionesArbol acciones;
    private final Slider sliderVelocidad;
    private Runnable accionCentrar = () -> {};

    public PanelControles(AccionesArbol acciones) {
        this.acciones = acciones;
        this.sliderVelocidad = construirSlider();
        getStyleClass().add("panel-controles");
        setPadding(new Insets(16));
        setSpacing(ESPACIADO_SECCION);
        setPrefWidth(320);

        getChildren().addAll(
                construirEncabezado(),
                construirSeccionModificacion(),
                construirSeccionConsultas(),
                construirSeccionRecorridos(),
                construirSeccionVista());
    }

    /** Velocidad actual de animación en milisegundos por paso. */
    public double getVelocidadAnimacionMs() {
        return sliderVelocidad.getValue();
    }

    /** Conecta el botón "Centrar vista" con el visualizador. */
    public void setAccionCentrar(Runnable accion) {
        this.accionCentrar = accion;
    }

    private Label construirEncabezado() {
        Label titulo = new Label("Árbol Binario de Búsqueda");
        titulo.getStyleClass().add("titulo-aplicacion");
        return titulo;
    }

    private VBox construirSeccionModificacion() {
        TextField campoAgregar = crearCampoNumerico("Dato a agregar");
        Runnable accionAgregar = () -> conEntero(campoAgregar, acciones::agregar);
        Button botonAgregar = crearBotonPrimario("Agregar", accionAgregar);
        vincularEnter(campoAgregar, accionAgregar);

        TextField campoEliminar = crearCampoNumerico("Dato a eliminar");
        Runnable accionEliminar = () -> conEntero(campoEliminar, acciones::eliminar);
        Button botonEliminar = crearBotonPeligro("Eliminar", accionEliminar);
        vincularEnter(campoEliminar, accionEliminar);

        Button botonBorrar = crearBotonPeligro("Borrar árbol",
                acciones::borrarArbol);

        return seccion("Modificación",
                fila(campoAgregar, botonAgregar),
                fila(campoEliminar, botonEliminar),
                botonBorrar);
    }

    private VBox construirSeccionConsultas() {
        TextField campoExiste = crearCampoNumerico("Dato a buscar");
        Runnable accionExiste = () -> conEntero(campoExiste, acciones::existe);
        Button botonExiste = crearBotonSecundario("¿Existe?", accionExiste);
        vincularEnter(campoExiste, accionExiste);

        TextField campoNivel = crearCampoNumerico("Dato");
        Runnable accionNivel = () -> conEntero(campoNivel, acciones::obtenerNivel);
        Button botonNivel = crearBotonSecundario("Obtener nivel", accionNivel);
        vincularEnter(campoNivel, accionNivel);

        return seccion("Consultas",
                fila(campoExiste, botonExiste),
                fila(campoNivel, botonNivel),
                gridConsultasSinParametro());
    }

    private VBox gridConsultasSinParametro() {
        VBox contenedor = new VBox(ESPACIADO_INTERNO);
        contenedor.getChildren().addAll(
                fila(crearBotonSecundario("¿Está vacío?", acciones::estaVacio),
                        crearBotonSecundario("Peso", acciones::obtenerPeso)),
                fila(crearBotonSecundario("Altura", acciones::obtenerAltura),
                        crearBotonSecundario("Hojas", acciones::contarHojas)),
                fila(crearBotonSecundario("Menor", acciones::obtenerMenor),
                        crearBotonSecundario("Mayor", acciones::obtenerMayor)),
                fila(crearBotonSecundario("Nodo menor", acciones::obtenerNodoMenor),
                        crearBotonSecundario("Nodo mayor", acciones::obtenerNodoMayor)));
        return contenedor;
    }

    private VBox construirSeccionRecorridos() {
        return seccion("Recorridos",
                fila(crearBotonAcento("Inorden", acciones::recorrerInorden),
                        crearBotonAcento("Preorden", acciones::recorrerPreorden)),
                fila(crearBotonAcento("Postorden", acciones::recorrerPostorden),
                        crearBotonAcento("Amplitud", acciones::imprimirAmplitud)));
    }

    private VBox construirSeccionVista() {
        Label etiquetaVelocidad = new Label("Velocidad de animación");
        etiquetaVelocidad.getStyleClass().add("etiqueta-control");
        Button botonCentrar = crearBotonSecundario("Centrar vista",
                () -> accionCentrar.run());
        return seccion("Vista", etiquetaVelocidad, sliderVelocidad, botonCentrar);
    }

    private Slider construirSlider() {
        Slider slider = new Slider(VELOCIDAD_MIN_MS, VELOCIDAD_MAX_MS, VELOCIDAD_INICIAL_MS);
        slider.getStyleClass().add("slider-velocidad");
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(350);
        slider.setBlockIncrement(50);
        return slider;
    }

    private VBox seccion(String titulo, javafx.scene.Node... nodos) {
        VBox caja = new VBox(ESPACIADO_INTERNO);
        caja.getStyleClass().add("seccion");
        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("titulo-seccion");
        caja.getChildren().add(etiqueta);
        caja.getChildren().addAll(nodos);
        return caja;
    }

    private HBox fila(javafx.scene.Node... nodos) {
        HBox hbox = new HBox(ESPACIADO_INTERNO);
        hbox.setAlignment(Pos.CENTER_LEFT);
        for (javafx.scene.Node n : nodos) {
            hbox.getChildren().add(n);
            HBox.setHgrow(n, Priority.ALWAYS);
            if (n instanceof javafx.scene.layout.Region region) {
                region.setMaxWidth(Double.MAX_VALUE);
            }
        }
        return hbox;
    }

    private TextField crearCampoNumerico(String placeholder) {
        TextField campo = new TextField();
        campo.setPromptText(placeholder);
        campo.getStyleClass().add("campo-texto");
        return campo;
    }

    /** Asocia un campo a una acción para que Enter la dispare. */
    private TextField vincularEnter(TextField campo, Runnable accion) {
        campo.setOnAction(evento -> accion.run());
        return campo;
    }

    private Button crearBotonPrimario(String texto, Runnable accion) {
        return crearBoton(texto, accion, "boton-primario");
    }

    private Button crearBotonSecundario(String texto, Runnable accion) {
        return crearBoton(texto, accion, "boton-secundario");
    }

    private Button crearBotonAcento(String texto, Runnable accion) {
        return crearBoton(texto, accion, "boton-acento");
    }

    private Button crearBotonPeligro(String texto, Runnable accion) {
        return crearBoton(texto, accion, "boton-peligro");
    }

    private Button crearBoton(String texto, Runnable accion, String clase) {
        Button boton = new Button(texto);
        boton.getStyleClass().addAll("boton", clase);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setOnAction(evento -> accion.run());
        return boton;
    }

    private void conEntero(TextField campo, Consumer<Integer> accion) {
        String texto = campo.getText().trim();
        try {
            accion.accept(Integer.parseInt(texto));
            campo.clear();
        } catch (NumberFormatException ex) {
            mostrarError("Debes ingresar un número entero válido.");
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setHeaderText(null);
        alerta.setTitle("Entrada inválida");
        alerta.showAndWait();
    }
}
