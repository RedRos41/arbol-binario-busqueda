package vista;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Panel lateral que registra el resultado de cada operación
 * ejecutada sobre el árbol. Cada entrada lleva una marca de
 * tiempo y un color según el tipo (info, éxito, error).
 */
public class PanelLog extends VBox {

    public enum Tipo { INFO, EXITO, ERROR }

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TextFlow contenido;
    private final ScrollPane contenedor;

    public PanelLog() {
        getStyleClass().add("panel-log");
        setPadding(new Insets(12));
        setSpacing(8);

        Label titulo = new Label("Historial de operaciones");
        titulo.getStyleClass().add("titulo-panel");

        contenido = new TextFlow();
        contenido.getStyleClass().add("contenido-log");
        contenido.setPrefWidth(280);

        contenedor = new ScrollPane(contenido);
        contenedor.getStyleClass().add("scroll-log");
        contenedor.setFitToWidth(true);
        VBox.setVgrow(contenedor, javafx.scene.layout.Priority.ALWAYS);

        getChildren().addAll(titulo, contenedor);
    }

    public void registrar(String mensaje, Tipo tipo) {
        Text marca = new Text(LocalTime.now().format(FORMATO_HORA) + "  ");
        marca.setFill(Color.web("#6c7086"));
        marca.setFont(Font.font("JetBrains Mono", FontWeight.NORMAL, 12));

        Text texto = new Text(mensaje + "\n");
        texto.setFill(colorPorTipo(tipo));
        texto.setFont(Font.font("Inter", FontWeight.NORMAL, 13));

        contenido.getChildren().addAll(marca, texto);
        contenedor.setVvalue(1.0);
    }

    public void limpiar() {
        contenido.getChildren().clear();
    }

    private Color colorPorTipo(Tipo tipo) {
        return switch (tipo) {
            case EXITO -> Color.web("#a6e3a1");
            case ERROR -> Color.web("#f38ba8");
            case INFO -> Color.web("#cdd6f4");
        };
    }
}
