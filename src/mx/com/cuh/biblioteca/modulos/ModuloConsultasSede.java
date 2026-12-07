package mx.com.cuh.biblioteca.modulos;

import mx.com.cuh.biblioteca.multiton.ConexionSedeBiblioteca;

/**
 * Módulo consumidor 2: consulta disponibilidad y políticas de una sede,
 * reutilizando exactamente la misma instancia que ModuloMostradorSede
 * cuando ambos apuntan a la misma clave.
 */
public class ModuloConsultasSede {
    private final String claveSede;

    public ModuloConsultasSede(String claveSede) {
        this.claveSede = claveSede;
    }

    public void consultarEstadoSede(String tituloBuscado) {
        ConexionSedeBiblioteca conexion = ConexionSedeBiblioteca.obtenerInstancia(claveSede);
        conexion.registrarOperacion("Consulta catálogo \"" + tituloBuscado + "\""
                + " | Multa vigente en sede: $" + String.format("%.2f", conexion.obtenerTarifaMultaDiariaMxn()) + " MXN");
    }
}
