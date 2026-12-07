package mx.com.cuh.biblioteca;

import mx.com.cuh.biblioteca.modulos.ModuloConsultasSede;
import mx.com.cuh.biblioteca.modulos.ModuloMostradorSede;
import mx.com.cuh.biblioteca.multiton.ClaveSedeInvalidaException;
import mx.com.cuh.biblioteca.multiton.ConexionSedeBiblioteca;

/**
 * Demostración ejecutiva del patrón Multiton (Instancia por Clave):
 * 1. Verifica que solicitudes con la misma clave reutilizan exactamente el mismo objeto y estado.
 * 2. Verifica que claves distintas obtienen instancias separadas con configuraciones propias.
 * 3. Demuestra el manejo explícito y controlado para claves inválidas o inexistentes.
 * 4. Demuestra el ciclo de vida de liberación y recreación bajo demanda por clave.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println(" DEMOSTRACIÓN DE MULTITON: CONEXIONES Y CONFIGURACIÓN POR SEDE BIBLIOTECA");
        System.out.println("=========================================================================\n");

        // 1. REUTILIZACIÓN POR CLAVE E INSTANCIAS DISTINTAS POR SEDE
        System.out.println("[Fase 1] Solicitando instancias por clave de sede...");
        ConexionSedeBiblioteca centralRef1 = ConexionSedeBiblioteca.obtenerInstancia("SEDE_CENTRAL");
        ConexionSedeBiblioteca centralRef2 = ConexionSedeBiblioteca.obtenerInstancia("  sede_central ");
        ConexionSedeBiblioteca ingenieriaRef1 = ConexionSedeBiblioteca.obtenerInstancia("SEDE_INGENIERIA");

        System.out.println("   * ¿centralRef1 == centralRef2?        " + (centralRef1 == centralRef2)
                + " (Hash: " + System.identityHashCode(centralRef1) + ")");
        System.out.println("   * ¿centralRef1 == ingenieriaRef1?     " + (centralRef1 == ingenieriaRef1)
                + " (Hash Ingeniería: " + System.identityHashCode(ingenieriaRef1) + ")");
        System.out.println("   * Instancias activas en registro:     "
                + ConexionSedeBiblioteca.obtenerCantidadInstanciasActivas()
                + " -> " + ConexionSedeBiblioteca.obtenerClavesActivasEnMemoria());
        System.out.println();

        // 2. ESTADO REUTILIZADO ENTRE MÓDULOS DE LA MISMA SEDE VS. SEDE DISTINTA
        System.out.println("[Fase 2] Ejecutando operaciones en módulos de SEDE_CENTRAL y SEDE_INGENIERIA...");
        ModuloMostradorSede mostradorCentral = new ModuloMostradorSede("SEDE_CENTRAL");
        ModuloConsultasSede consultasCentral = new ModuloConsultasSede("SEDE_CENTRAL");
        ModuloMostradorSede mostradorIngenieria = new ModuloMostradorSede("SEDE_INGENIERIA");

        mostradorCentral.registrarPrestamo("MAT-101", "Patrones de Diseño en Java");
        mostradorCentral.actualizarMultaSede(22.50);
        // El módulo de consultas de SEDE_CENTRAL reutiliza la misma instancia y ve la multa actualizada ($22.50) y Op #3
        consultasCentral.consultarEstadoSede("Patrones de Diseño en Java");

        // SEDE_INGENIERIA mantiene su propia instancia independiente (Op #1 y tarifa original $12.00)
        mostradorIngenieria.registrarPrestamo("MAT-202", "Sistemas Operativos Modernos");
        System.out.println();

        // 3. MANEJO EXPLÍCITO DE CLAVES INVÁLIDAS O INEXISTENTES
        System.out.println("[Fase 3] Probando claves inválidas e inexistentes...");
        for (String clavePrueba : new String[]{"", "   ", "SEDE_NORTE"}) {
            try {
                ConexionSedeBiblioteca.obtenerInstancia(clavePrueba);
            } catch (ClaveSedeInvalidaException ex) {
                System.out.println("   [Excepción Controlada] " + ex.getMessage());
            }
        }
        System.out.println();

        // 4. CICLO DE VIDA: LIBERACIÓN Y RECREACIÓN CONTROLADA DE UNA CLAVE
        System.out.println("[Fase 4] Probando ciclo de vida (liberación y recreación de SEDE_INGENIERIA)...");
        ConexionSedeBiblioteca.cerrarInstancia("SEDE_INGENIERIA");
        System.out.println("   * Instancias activas tras liberar SEDE_INGENIERIA: "
                + ConexionSedeBiblioteca.obtenerClavesActivasEnMemoria());

        ConexionSedeBiblioteca ingenieriaNueva = ConexionSedeBiblioteca.obtenerInstancia("SEDE_INGENIERIA");
        System.out.println("   * ¿ingenieriaRef1 == ingenieriaNueva? " + (ingenieriaRef1 == ingenieriaNueva)
                + " (Nuevo Hash: " + System.identityHashCode(ingenieriaNueva)
                + ", Operaciones reiniciadas: " + ingenieriaNueva.obtenerOperacionesEjecutadas() + ")");
    }
}
