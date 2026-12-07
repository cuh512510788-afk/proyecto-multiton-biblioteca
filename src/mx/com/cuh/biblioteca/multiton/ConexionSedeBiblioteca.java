package mx.com.cuh.biblioteca.multiton;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patrón Multiton (Instancia por Clave):
 * Administra un registro centralizado donde cada clave válida de sede
 * obtiene exactamente una única instancia reutilizable de configuración y conexión.
 */
public final class ConexionSedeBiblioteca {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Registro Multiton: una única instancia reutilizable por cada clave de sede
    private static final ConcurrentHashMap<String, ConexionSedeBiblioteca> REGISTRO_INSTANCIAS =
            new ConcurrentHashMap<>();

    // Catálogo cerrado de claves válidas del dominio y su configuración inicial
    private static final Map<String, ConfiguracionBase> CATALOGO_SEDES = Map.of(
            "SEDE_CENTRAL", new ConfiguracionBase("jdbc:postgresql://central.biblioteca.cuh.edu.mx:5432/bib_central", 4, 15.00),
            "SEDE_INGENIERIA", new ConfiguracionBase("jdbc:postgresql://ing.biblioteca.cuh.edu.mx:5432/bib_ingenieria", 3, 12.00),
            "SEDE_SALUD", new ConfiguracionBase("jdbc:postgresql://salud.biblioteca.cuh.edu.mx:5432/bib_salud", 2, 20.00)
    );

    private final String claveSede;
    private final String urlConexion;
    private final String marcaCreacion;
    private volatile int limitePrestamosSimultaneos;
    private volatile double tarifaMultaDiariaMxn;
    private final AtomicInteger operacionesEjecutadas;

    private record ConfiguracionBase(String urlConexion, int limitePrestamos, double tarifaMulta) {}

    /**
     * Constructor privado: únicamente invocado internamente por obtenerInstancia(clave).
     */
    private ConexionSedeBiblioteca(String claveSede, ConfiguracionBase config) {
        this.claveSede = claveSede;
        this.urlConexion = config.urlConexion();
        this.limitePrestamosSimultaneos = config.limitePrestamos();
        this.tarifaMultaDiariaMxn = config.tarifaMulta();
        this.operacionesEjecutadas = new AtomicInteger(0);
        this.marcaCreacion = LocalDateTime.now().format(FORMATO_HORA);
        System.out.println("   [Multiton -> Nueva Instancia Creada] Clave: " + claveSede
                + " | Hash: " + System.identityHashCode(this)
                + " | URL: " + urlConexion);
    }

    /**
     * Punto de acceso Multiton:
     * - Si la clave es nula, vacía o inexistente, lanza ClaveSedeInvalidaException.
     * - Si la clave ya tiene instancia en el registro, la reutiliza.
     * - Si es el primer acceso válido para esa clave, crea la instancia de forma atómica.
     */
    public static ConexionSedeBiblioteca obtenerInstancia(String claveSede) {
        Set<String> clavesValidas = CATALOGO_SEDES.keySet();
        if (claveSede == null || claveSede.isBlank()) {
            throw new ClaveSedeInvalidaException(
                    "La clave de sede no puede ser nula ni estar vacía.",
                    String.valueOf(claveSede),
                    clavesValidas
            );
        }

        String claveNormalizada = claveSede.trim().toUpperCase();
        ConfiguracionBase configuracion = CATALOGO_SEDES.get(claveNormalizada);
        if (configuracion == null) {
            throw new ClaveSedeInvalidaException(
                    "La sede solicitada no existe en el catálogo institucional.",
                    claveNormalizada,
                    clavesValidas
            );
        }

        return REGISTRO_INSTANCIAS.computeIfAbsent(
                claveNormalizada,
                clave -> new ConexionSedeBiblioteca(clave, configuracion)
        );
    }

    /**
     * Cierra y libera del registro la instancia asociada a una clave específica.
     */
    public static boolean cerrarInstancia(String claveSede) {
        if (claveSede == null || claveSede.isBlank()) {
            return false;
        }
        String claveNormalizada = claveSede.trim().toUpperCase();
        ConexionSedeBiblioteca removida = REGISTRO_INSTANCIAS.remove(claveNormalizada);
        if (removida != null) {
            System.out.println("   [Multiton -> Instancia Liberada] Clave: " + claveNormalizada
                    + " (operaciones totales realizadas: " + removida.obtenerOperacionesEjecutadas() + ")");
            return true;
        }
        return false;
    }

    public static Set<String> obtenerClavesActivasEnMemoria() {
        return Collections.unmodifiableSet(REGISTRO_INSTANCIAS.keySet());
    }

    public static int obtenerCantidadInstanciasActivas() {
        return REGISTRO_INSTANCIAS.size();
    }

    public int registrarOperacion(String descripcionOperacion) {
        int total = operacionesEjecutadas.incrementAndGet();
        System.out.println("   [" + claveSede + " | Hash: " + System.identityHashCode(this)
                + " | Op #" + total + "] " + descripcionOperacion);
        return total;
    }

    public void actualizarPoliticaSede(int nuevoLimitePrestamos, double nuevaMultaDiaria) {
        if (nuevoLimitePrestamos <= 0 || nuevaMultaDiaria < 0) {
            throw new IllegalArgumentException("Los parámetros de configuración deben ser positivos.");
        }
        this.limitePrestamosSimultaneos = nuevoLimitePrestamos;
        this.tarifaMultaDiariaMxn = nuevaMultaDiaria;
    }

    public String obtenerClaveSede() {
        return claveSede;
    }

    public String obtenerUrlConexion() {
        return urlConexion;
    }

    public String obtenerMarcaCreacion() {
        return marcaCreacion;
    }

    public int obtenerLimitePrestamosSimultaneos() {
        return limitePrestamosSimultaneos;
    }

    public double obtenerTarifaMultaDiariaMxn() {
        return tarifaMultaDiariaMxn;
    }

    public int obtenerOperacionesEjecutadas() {
        return operacionesEjecutadas.get();
    }
}
