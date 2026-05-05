package controlador;

import java.util.Set;

/**
 * Un paso del guion de animación de una operación.
 *
 * - nodosResaltados: datos que deben quedar pintados de "visitados".
 * - lineaPseudocodigo: número de línea (1-indexada) del pseudocódigo
 *                      a destacar; -1 si no aplica.
 * - mensaje: texto descriptivo que se muestra en el panel
 *            (por ejemplo "30 < 50 → izquierda").
 */
public record PasoAnimacion(
        Set<Integer> nodosResaltados,
        int lineaPseudocodigo,
        String mensaje) {
}
