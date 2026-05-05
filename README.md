# Árbol Binario de Búsqueda

App Java + JavaFX para visualizar paso a paso los métodos de un ABB,
con pseudocódigo lateral resaltado y mensajes de comparación en cada paso.

Universidad del Quindío — Estructura de Datos. Profesor: Robinson Arias Muñoz.

## Requisitos

- JDK 21
- Maven 3.8+

## Ejecutar

```bash
mvn clean javafx:run
```

La primera vez Maven descarga JavaFX (~50 MB).

En Windows existe `ejecutar.bat` (no incluido en el repo) que descarga
JDK y Maven a carpetas locales si no están instalados.

## Operaciones

Las 14 de la diapositiva *"Operaciones del árbol binario"*:

`estaVacio`, `agregar`, `recorrerInorden`, `recorrerPreorden`,
`recorrerPostorden`, `existe`, `obtenerPeso`, `obtenerAltura`,
`obtenerNivel`, `contarHojas`, `obtenerMenor`, `obtenerMayor`,
`obtenerNodoMenor`, `obtenerNodoMayor`, `imprimirAmplitud`,
`eliminar`, `borrarArbol`.

Convenciones del PDF: altura del árbol vacío = 0, de un solo nodo = 1
(camino más largo + 1). Nivel de la raíz = 0. Eliminación con dos hijos
usa el sucesor inorden.

## Interfaz

- Animación paso a paso para búsqueda, inserción, recorridos y amplitud.
- Pseudocódigo lateral con la línea actual resaltada.
- Comparaciones visibles (`30 < 50 → ir a la izquierda`).
- Layout Reingold-Tilford (sin solapamientos, subárboles centrados).
- Zoom con la rueda (0.4× a 2.5×), pan arrastrando, slider de velocidad
  (100–1500 ms/paso), botón para centrar.
- Enter en cualquier campo numérico ejecuta la acción.

## Estructura

```
src/main/
├── java/
│   ├── App.java                           Punto de entrada
│   ├── modelo/
│   │   ├── Nodo.java
│   │   └── ArbolBinarioBusqueda.java      Lógica del ABB
│   ├── vista/
│   │   ├── VisualizadorArbol.java         Scene Graph + animaciones
│   │   ├── NodoVisual.java
│   │   ├── PanelControles.java
│   │   ├── PanelPseudocodigo.java
│   │   └── PanelLog.java
│   ├── controlador/
│   │   ├── AccionesArbol.java             Interfaz vista→controlador
│   │   ├── PasoAnimacion.java
│   │   ├── GuionesAnimacion.java          Construye los pasos
│   │   └── ControladorPrincipal.java
│   └── util/
│       └── LayoutArbol.java               Reingold-Tilford
└── resources/
    └── estilos.css
```
