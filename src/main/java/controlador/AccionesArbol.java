package controlador;

/**
 * Acciones disponibles en la interfaz gráfica.
 * El panel de controles las invoca; el controlador principal las
 * implementa contra el modelo y la vista.
 */
public interface AccionesArbol {

    // Modificación
    void agregar(int dato);
    void eliminar(int dato);
    void borrarArbol();

    // Consultas con parámetro
    void existe(int dato);
    void obtenerNivel(int dato);

    // Consultas sin parámetro
    void estaVacio();
    void obtenerPeso();
    void obtenerAltura();
    void contarHojas();
    void obtenerMenor();
    void obtenerMayor();
    void obtenerNodoMenor();
    void obtenerNodoMayor();

    // Recorridos
    void recorrerInorden();
    void recorrerPreorden();
    void recorrerPostorden();
    void imprimirAmplitud();
}
