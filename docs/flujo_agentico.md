# Documentación del Flujo de Trabajo Asistido (Agéntico)

## 1. Objetivo
Diseñar, implementar, documentar y validar el caso de uso **Administrar Conexiones y Configuraciones por Sede de Biblioteca** aplicando el patrón creacional **Multiton (Instancia por Clave)** en Java, garantizando reutilización de instancia por clave válida, aislamiento entre claves distintas, manejo explícito de claves inválidas o inexistentes, ciclo de vida controlado y entrega de código en español, diagramas UML en SVG e infografía.

## 2. Entradas
* **Especificación funcional:** Registro centralizado (`ConexionSedeBiblioteca`) que administra conexiones y parámetros operativos indexados por clave de sede (`"SEDE_CENTRAL"`, `"SEDE_INGENIERIA"`, `"SEDE_SALUD"`).
* **Criterios de aceptación:**
  * Mantenimiento de un registro de instancias por clave: la misma clave reutiliza el mismo objeto (`==`) y claves distintas crean objetos independientes.
  * Definición y documentación del comportamiento ante claves nulas, vacías o inexistentes (`ClaveSedeInvalidaException`) y del ciclo de vida completo (creación perezosa por clave, reutilización y liberación).
  * Demostración ejecutable en `Main.java` y explicación comparativa frente a **Singleton** en `README.md`.
* **Entregables obligatorios:** Código Java organizado en carpetas en español, `README.md`, `docs/flujo_agentico.md`, diagramas UML en `.svg` dentro de `docs/uml/` y `docs/infografia_patron.pdf`.

## 3. Pasos del Flujo de Trabajo
1. **Diseño del registro Multiton y catálogo de claves:** Implementación de `ConexionSedeBiblioteca` con `ConcurrentHashMap.computeIfAbsent` para garantizar creación atómica por clave y constructor privado.
2. **Definición de políticas para claves inválidas y ciclo de vida:** Creación de `ClaveSedeInvalidaException` para entradas nulas, vacías o fuera de catálogo, y métodos `cerrarInstancia(clave)` para gestión explícita del ciclo de vida.
3. **Implementación de módulos consumidores y pruebas en `Main.java`:** Codificación de `ModuloMostradorSede`, `ModuloConsultasSede` y las 4 fases de demostración en `Main.java`.
4. **Generación de diagramas UML en SVG:** Creación de `diagrama_clases.svg` y `diagrama_secuencia.svg` con los roles del patrón Multiton y la secuencia de reutilización por clave y rechazo de claves inválidas.
5. **Redacción de documentación e infografía:** Documentación detallada del ciclo de vida, manejo de claves inválidas y comparativa frente a Singleton en `README.md`, registro del flujo en `docs/flujo_agentico.md` y diseño de `docs/infografia_patron.pdf`.

## 4. Agentes y Herramientas Utilizadas
* **Asistente de IA / Agente de Codificación (LLM):** Utilizado para estructurar los paquetes Java, diseñar el Multiton *thread-safe*, generar los diagramas UML en SVG y redactar la documentación técnica.
* **Compilador y Entorno Java (JDK):** `javac` y `java` para compilar los paquetes y verificar los escenarios de ejecución.
* **Generador de Documentos PDF (ReportLab / Python):** Creación de la infografía `docs/infografia_patron.pdf`.
* **Control de Versiones (Git) y Navegador Web:** Gestión del repositorio e inspección visual de los diagramas `.svg`.

## 5. Archivos Generados
* `src/mx/com/cuh/biblioteca/multiton/ClaveSedeInvalidaException.java`
* `src/mx/com/cuh/biblioteca/multiton/ConexionSedeBiblioteca.java`
* `src/mx/com/cuh/biblioteca/modulos/ModuloMostradorSede.java`
* `src/mx/com/cuh/biblioteca/modulos/ModuloConsultasSede.java`
* `src/mx/com/cuh/biblioteca/Main.java`
* `README.md`
* `docs/flujo_agentico.md`
* `docs/uml/diagrama_clases.svg`
* `docs/uml/diagrama_secuencia.svg`
* `docs/infografia_patron.pdf`

## 6. Validación Humana del Flujo Asistido
* **Verificación de identidad por clave:** Se comprobó que `obtenerInstancia("SEDE_CENTRAL")` y `obtenerInstancia("  sede_central ")` retornan exactamente la misma referencia (`==` es `true`) y comparten contador de operaciones y tarifas.
* **Validación de aislamiento entre claves:** Se verificó que `SEDE_INGENIERIA` mantiene su propia instancia, contador independiente y configuración sin verse afectada por mutaciones en `SEDE_CENTRAL`.
* **Revisión de manejo de claves inválidas y ciclo de vida:** Se validó que claves vacías o inexistentes (`"SEDE_NORTE"`) lancen `ClaveSedeInvalidaException` con información clara y que `cerrarInstancia(...)` permita liberar y recrear una clave bajo demanda.
* **Inspección visual de UML e Infografía:** Se revisó la claridad tipográfica y estructural de `diagrama_clases.svg`, `diagrama_secuencia.svg` y `docs/infografia_patron.pdf`.
