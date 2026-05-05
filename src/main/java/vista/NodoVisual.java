package vista;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import modelo.Nodo;

/**
 * Representación visual de un nodo del árbol como objeto del
 * Scene Graph (a diferencia de la versión con Canvas, donde se
 * dibujaba sobre píxeles).
 *
 * Cada NodoVisual está asociado al Nodo del modelo. Esto permite
 * animar transiciones individuales (translate, fade, scale) y
 * recibir eventos por nodo (hover, click).
 */
public class NodoVisual extends Group {

    public enum Estado { NORMAL, RESALTADO, EXITO, ERROR }

    private static final double RADIO = 24.0;

    private final Nodo nodo;
    private final Circle circulo;
    private final Text texto;
    private Estado estadoActual = Estado.NORMAL;

    public NodoVisual(Nodo nodo) {
        this.nodo = nodo;
        this.circulo = new Circle(RADIO);
        this.texto = new Text(String.valueOf(nodo.getDato()));
        configurar();
        getChildren().addAll(circulo, texto);
    }

    private void configurar() {
        getStyleClass().add("nodo-visual");
        circulo.setStroke(Color.web("#11111b"));
        circulo.setStrokeWidth(1.5);
        aplicarColor(colorPorEstado(Estado.NORMAL));

        texto.setFont(Font.font("Inter", FontWeight.BOLD, 14));
        texto.setFill(Color.web("#1e1e2e"));
        centrarTexto();
    }

    private void centrarTexto() {
        double anchoTexto = texto.getLayoutBounds().getWidth();
        double altoTexto = texto.getLayoutBounds().getHeight();
        texto.setX(-anchoTexto / 2);
        texto.setY(altoTexto / 4);
    }

    public Nodo getNodo() {
        return nodo;
    }

    /** Sincroniza el texto con el dato actual del Nodo. */
    public void sincronizarTexto() {
        texto.setText(String.valueOf(nodo.getDato()));
        centrarTexto();
    }

    public void cambiarEstado(Estado estado) {
        if (estado == estadoActual) {
            return;
        }
        estadoActual = estado;
        aplicarColor(colorPorEstado(estado));
    }

    private Color colorPorEstado(Estado estado) {
        return switch (estado) {
            case RESALTADO -> Color.web("#f9e2af");
            case EXITO -> Color.web("#a6e3a1");
            case ERROR -> Color.web("#f38ba8");
            case NORMAL -> Color.web("#89b4fa");
        };
    }

    private void aplicarColor(Color base) {
        LinearGradient gradiente = new LinearGradient(
                0, 0, 0, 1, true, null,
                new Stop(0, base.brighter()),
                new Stop(1, base.darker()));
        circulo.setFill(gradiente);
    }
}
