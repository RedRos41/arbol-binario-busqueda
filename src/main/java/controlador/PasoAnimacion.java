package controlador;

import java.util.Set;

// lineaPseudocodigo es 1-indexada; -1 si no aplica.
public record PasoAnimacion(
        Set<Integer> nodosResaltados,
        int lineaPseudocodigo,
        String mensaje) {
}
