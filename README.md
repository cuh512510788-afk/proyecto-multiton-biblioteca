# Sistema de Gestión de Biblioteca — Caso de Uso con Patrón Multiton (Instancia por Clave)

## 1. Problema y Caso de Uso
En un sistema de gestión de biblioteca universitaria con múltiples sedes o campus —como la **Sede Central**, la **Sede Ingeniería** y la **Sede Ciencias de la Salud**—, distintos módulos operativos (circulación en mostrador, consultas de catálogo y auditoría de préstamos) necesitan administrar una **conexión y configuración operativa dedicada por sede** (`ConexionSedeBiblioteca`).

Cada sede posee parámetros propios (cadena de conexión de base de datos, puerto, cuota máxima de préstamos simultáneos y tarifa de multa diaria) y mantiene un estado acumulado independiente (total de consultas ejecutadas y folios emitidos en esa sede).
* Si se creara una nueva conexión en cada operación (`new ConexionSedeBiblioteca(...)`), se desperdiciarían recursos de red y se perdería el estado operativo acumulado de cada sede.
* Si se usara un **Singleton** tradicional (una sola instancia para toda la aplicación), todas las sedes compartirían el mismo objeto y se sobrescribirían sus configuraciones independientes.

El caso de uso **Administrar Conexiones y Configuraciones por Sede de Biblioteca** aplica el patrón creacional **Multiton** para mantener un registro controlado donde **cada clave de sede válida obtiene exactamente una única instancia reutilizable**, mientras que **claves distintas producen instancias separadas**.

---

## 2. Patrón Aplicado: Multiton (Instancia por Clave)
Se implementó el patrón creacional **Multiton** con los siguientes roles:
* **Multiton (`ConexionSedeBiblioteca`):**
  * **Constructor privado (`private ConexionSedeBiblioteca(...)`):** Bloquea la instanciación libre con `new` desde el exterior.
  * **Registro centralizado por clave (`ConcurrentHashMap<String, ConexionSedeBiblioteca> REGISTRO_INSTANCIAS`):** Almacena y reutiliza exactamente una instancia por cada clave normalizada (`"SEDE_CENTRAL"`, `"SEDE_INGENIERIA"`, `"SEDE_SALUD"`).
  * **Catálogo de claves válidas (`Map<String, ConfiguracionBaseSede> CATALOGO_SEDES_VALIDAS`):** Define explícitamente las claves permitidas en el dominio y sus parámetros de inicialización.
  * **Punto de acceso controlado (`public static ConexionSedeBiblioteca obtenerInstancia(String claveSede)`):** Normaliza la clave (`trim().toUpperCase()`), valida su existencia y devuelve la instancia existente o la crea de forma atómica con `computeIfAbsent` si es el primer acceso.
* **Excepción de Dominio (`ClaveSedeInvalidaException`):** Maneja de forma explícita y controlada las solicitudes con claves nulas, vacías o inexistentes.
* **Módulos Consumidores / Clientes (`ModuloMostradorSede`, `ModuloConsultasSede` y `Main`):** Solicitan la conexión por clave de sede y demuestran que solicitudes repetidas con la misma clave reutilizan exactamente el mismo objeto y estado.

---

## 3. Comportamiento para Claves Inválidas o Inexistentes y Ciclo de Vida

### Comportamiento ante Claves Inválidas o Inexistentes
1. **Normalización previa:** Toda clave recibida se limpia y estandariza con `clave.trim().toUpperCase()` (por ejemplo, `" sede_central "` se resuelve como `"SEDE_CENTRAL"`).
2. **Claves nulas o en blanco (`null`, `""`, `"   "`):** Se rechazan inmediatamente lanzando `ClaveSedeInvalidaException`, informando que la clave no puede estar vacía y listando las claves válidas permitidas.
3. **Claves no registradas en el dominio (por ejemplo, `"SEDE_NORTE"`):** No se crean instancias "fantasma" ni se devuelve `null`; en su lugar, el Multiton lanza `ClaveSedeInvalidaException` indicando la clave solicitada y el conjunto cerrado de claves válidas (`[SEDE_CENTRAL, SEDE_INGENIERIA, SEDE_SALUD]`).

### Ciclo de Vida de las Instancias Multiton
1. **Creación Perezosa por Clave (*Lazy Creation per Key*):** Ninguna instancia de `ConexionSedeBiblioteca` existe al iniciar la JVM. Cada instancia se crea únicamente la **primera vez** que se invoca `obtenerInstancia(clave)` para esa sede específica (de forma atómica y *thread-safe* mediante `ConcurrentHashMap.computeIfAbsent`).
2. **Reutilización y Permanencia en Memoria:** A partir de su creación, la instancia permanece activa en el registro estático `REGISTRO_INSTANCIAS` durante la ejecución del programa, conservando su estado operativo (consultas atendidas, préstamos registrados y política vigente) ante cualquier llamada posterior con la misma clave.
3. **Liberación / Cierre Controlado (`cerrarInstancia(clave)` y `cerrarTodasLasInstancias()`):** El Multiton proporciona operaciones administrativas explícitas para cerrar y remover una instancia específica del registro (permitiendo recrearla limpia si vuelve a solicitarse) o liberar todas las conexiones al apagar el sistema.

---

## 4. Diferencia frente a Singleton

Aunque ambos patrones controlan la creación de objetos mediante constructor privado y un método estático `obtenerInstancia(...)`, difieren en su cardinalidad y alcance:

| Característica | Singleton | Multiton (Instancia por Clave) |
| :--- | :--- | :--- |
| **Cantidad de instancias** | **Exactamente 1 instancia** en toda la aplicación. | **1 instancia por cada clave distinta** registrada o permitida (`N` instancias controladas). |
| **Firma del punto de acceso** | `obtenerInstancia()` (sin parámetros). | `obtenerInstancia(String clave)` (indexada por clave). |
| **Almacenamiento interno** | Una única referencia estática (`INSTANCIA`). | Un mapa/diccionario estático (`Map<Clave, Instancia>`). |
| **Manejo de claves inválidas** | No aplica (no recibe clave). | Debe validar y definir política explícita para claves nulas o inexistentes. |
| **Caso de uso en Biblioteca** | Un único coordinador global compartido por toda la institución. | Una conexión/configuración dedicada y reutilizable por cada campus o sede (`SEDE_CENTRAL`, `SEDE_INGENIERIA`). |

---

## 5. Estructura de Carpetas
```text
proyecto-multiton-biblioteca/
├── README.md
├── .gitignore
├── src/
│   └── mx/com/cuh/biblioteca/
│       ├── Main.java
│       ├── multiton/
│       │   ├── ClaveSedeInvalidaException.java
│       │   └── ConexionSedeBiblioteca.java
│       └── modulos/
│           ├── ModuloMostradorSede.java
│           └── ModuloConsultasSede.java
└── docs/
    ├── flujo_agentico.md
    ├── infografia_patron.pdf
    └── uml/
        ├── diagrama_clases.svg
        └── diagrama_secuencia.svg
```

## 6. Requisitos
* **Java Development Kit (JDK):** Versión 17 o superior.
* Terminal o consola de comandos (Windows PowerShell, CMD, Linux o macOS).

## 7. Instrucciones para Compilar y Ejecutar
Desde la carpeta raíz del repositorio (`proyecto-multiton-biblioteca/`):

1. **Compilar el proyecto:**
   ```bash
   javac -encoding UTF-8 -d out src/mx/com/cuh/biblioteca/multiton/*.java src/mx/com/cuh/biblioteca/modulos/*.java src/mx/com/cuh/biblioteca/Main.java
   ```

2. **Ejecutar el programa:**
   ```bash
   java -cp out mx.com.cuh.biblioteca.Main
   ```
