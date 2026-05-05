import controlador.ControladorPrincipal;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import modelo.ArbolBinarioBusqueda;
import vista.PanelControles;
import vista.PanelLog;
import vista.PanelPseudocodigo;
import vista.VisualizadorArbol;

/**
 * Punto de entrada de la aplicación.
 *
 * Layout:
 *   [Controles scrolleable] [ Visualizador ] [ Pseudocódigo / Log (split) ]
 *
 * La ventana arranca maximizada y respeta el tamaño de la pantalla
 * disponible. El panel de controles tiene scroll vertical para
 * adaptarse a pantallas pequeñas sin que el contenido se corte.
 */
public class App extends Application {

    private static final double ANCHO_PREFERIDO = 1600;
    private static final double ALTO_PREFERIDO = 850;
    private static final double FRACCION_PANTALLA = 0.92;
    private static final double DIVISOR_PSEUDO_LOG = 0.62;

    @Override
    public void start(Stage escenarioPrincipal) {
        ArbolBinarioBusqueda arbol = new ArbolBinarioBusqueda();
        VisualizadorArbol visualizador = new VisualizadorArbol();
        PanelLog panelLog = new PanelLog();
        PanelPseudocodigo panelPseudocodigo = new PanelPseudocodigo();

        ControladorPrincipal controlador = new ControladorPrincipal(
                arbol, visualizador, panelLog, panelPseudocodigo);
        PanelControles panelControles = new PanelControles(controlador);

        controlador.setProveedorVelocidad(panelControles::getVelocidadAnimacionMs);
        panelControles.setAccionCentrar(visualizador::centrarVista);
        visualizador.setArbol(arbol);

        BorderPane raiz = construirRaiz(panelControles, visualizador,
                construirLateral(panelPseudocodigo, panelLog));
        Scene escena = construirEscena(raiz);

        escenarioPrincipal.setTitle("Árbol Binario de Búsqueda — Estructura de Datos");
        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.setMinWidth(900);
        escenarioPrincipal.setMinHeight(550);
        escenarioPrincipal.setMaximized(true);
        escenarioPrincipal.show();
    }

    private Scene construirEscena(BorderPane raiz) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(ANCHO_PREFERIDO, bounds.getWidth() * FRACCION_PANTALLA);
        double alto = Math.min(ALTO_PREFERIDO, bounds.getHeight() * FRACCION_PANTALLA);
        Scene escena = new Scene(raiz, ancho, alto);
        escena.getStylesheets().add(
                getClass().getResource("/estilos.css").toExternalForm());
        return escena;
    }

    private SplitPane construirLateral(PanelPseudocodigo pseudo, PanelLog log) {
        SplitPane lateral = new SplitPane(pseudo, log);
        lateral.setOrientation(Orientation.VERTICAL);
        lateral.setDividerPositions(DIVISOR_PSEUDO_LOG);
        lateral.setPrefWidth(330);
        lateral.setMinWidth(280);
        lateral.getStyleClass().add("split-lateral");
        return lateral;
    }

    private BorderPane construirRaiz(PanelControles controles,
                                      VisualizadorArbol visualizador,
                                      SplitPane lateral) {
        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("contenedor-raiz");
        raiz.setLeft(envolverEnScroll(controles));
        raiz.setCenter(visualizador);
        raiz.setRight(lateral);
        return raiz;
    }

    /**
     * Envuelve el panel de controles en un ScrollPane vertical
     * para que el contenido nunca se corte aunque la altura de
     * la ventana sea pequeña. El ancho queda fijo al del panel.
     */
    private ScrollPane envolverEnScroll(PanelControles controles) {
        ScrollPane scroll = new ScrollPane(controles);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefViewportWidth(controles.getPrefWidth());
        scroll.setMinWidth(controles.getPrefWidth());
        scroll.getStyleClass().add("scroll-controles");
        return scroll;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
