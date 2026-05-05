# Árbol Binario de Búsqueda

Aplicación gráfica en **Java + JavaFX** para visualizar la ejecución
de los métodos de un Árbol Binario de Búsqueda con animaciones nodo
a nodo, pseudocódigo lateral resaltado y mensajes de comparación
visibles en cada paso.

> Universidad del Quindío — Estructura de Datos
> Profesor: Robinson Arias Muñoz
> Estudiante: Derek (RedRos41)

---

## Requisitos

- **JDK 21** (o superior)
- **Maven 3.8+**

Verificación rápida:

```bash
java -version    # debe mostrar 21.x.x
mvn -version     # debe mostrar 3.8+ y Java version 21
```

## Ejecución

Desde la raíz del proyecto:

```bash
mvn clean javafx:run
```

Maven descarga JavaFX 21 automáticamente la primera vez (~50 MB).
Las siguientes ejecuciones arrancan en pocos segundos.

---

## Operaciones implementadas

Todos los métodos de la diapositiva *"Operaciones del árbol binario"*
del documento del curso, con los nombres exactos en español:

- `estaVacio()`
- `agregar(int dato)` *— con animación del descenso hasta el hueco*
- `recorrerInorden()`, `recorrerPreorden()`, `recorrerPostorden()`
- `existe(int dato)` *— con animación del camino y comparaciones visibles*
- `obtenerPeso()`
- `obtenerAltura()` *— longitud del camino más largo + 1, según el PDF*
- `obtenerNivel(int dato)` *— la raíz está en el nivel 0*
- `contarHojas()`
- `obtenerMenor()`, `obtenerMayor()`
- `obtenerNodoMenor()`, `obtenerNodoMayor()`
- `imprimirAmplitud()`
- `eliminar(int dato)` *— usa el sucesor inorden, según el PDF*
- `borrarArbol()`

---

## Capacidades de la interfaz

- Cada nodo es un objeto JavaFX individual; al insertar/eliminar,
  los nodos se deslizan animados a su nueva posición.
- Layout **Reingold-Tilford**: distribución sin solapamientos, con
  hermanos equidistantes del padre y subárboles centrados.
- **Animaciones paso a paso** para búsqueda, inserción, recorridos
  y amplitud.
- **Pseudocódigo lateral** con la línea actual resaltada en cada paso.
- **Comparaciones visibles**: textos como `30 < 50 → ir a la izquierda`
  durante la ejecución del algoritmo.
- **Zoom** con la rueda del ratón (0.4× a 2.5×) y **pan** arrastrando
  el fondo del visualizador.
- **Slider** de velocidad de animación (100–1500 ms por paso).
- Botón **Centrar vista** para resetear zoom y posición.
- **Enter** en cualquier campo numérico ejecuta la acción asociada.
- Ventana **adaptativa**: arranca maximizada y el panel de controles
  tiene scroll vertical si el alto no alcanza.

---

## Estructura del proyecto

```
arbol-binario-busqueda/
├── pom.xml                                   # Configuración Maven
├── README.md
└── src/main/
    ├── java/
    │   ├── App.java                          # Punto de entrada
    │   ├── modelo/
    │   │   ├── Nodo.java
    │   │   └── ArbolBinarioBusqueda.java     # Lógica del ABB
    │   ├── vista/
    │   │   ├── VisualizadorArbol.java        # Scene Graph + animaciones
    │   │   ├── NodoVisual.java               # Cada nodo como objeto JavaFX
    │   │   ├── PanelControles.java           # Botones, inputs y slider
    │   │   ├── PanelPseudocodigo.java        # Código + línea + estado
    │   │   └── PanelLog.java                 # Historial de operaciones
    │   ├── controlador/
    │   │   ├── AccionesArbol.java            # Interfaz de acciones
    │   │   ├── PasoAnimacion.java            # Record (nodos + línea + mensaje)
    │   │   ├── GuionesAnimacion.java         # Genera el guion de cada operación
    │   │   └── ControladorPrincipal.java     # Orquesta modelo, vista y log
    │   └── util/
    │       └── LayoutArbol.java              # Reingold-Tilford
    └── resources/
        └── estilos.css                       # Tema oscuro moderno
```

---

## Notas de implementación

- **Altura** según convención del PDF: árbol vacío = 0, un solo nodo = 1,
  longitud del camino más largo + 1.
- **Nivel** de la raíz = 0.
- **Eliminación con dos hijos**: se usa el menor del subárbol derecho
  (sucesor inorden), tal como se describe en la sección 7 del documento.
- **Inserción de duplicados**: rechazada; queda registrada en el log
  como error.
- El **modelo está separado** del layout y de la vista; los campos
  `prelim` y `mod` del nodo solo los usa `LayoutArbol`.
- Arquitectura **MVC** con `controlador.AccionesArbol` como interfaz
  entre vista y controlador.
