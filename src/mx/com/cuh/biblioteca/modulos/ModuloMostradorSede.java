package mx.com.cuh.biblioteca.modulos;

import mx.com.cuh.biblioteca.multiton.ConexionSedeBiblioteca;

/**
 * Módulo consumidor 1: gestiona préstamos presenciales en una sede específica
 * reutilizando la instancia correspondiente al identificador de esa sede.
 */
public class ModuloMostradorSede {
    private final String claveSede;

    public ModuloMostradorSede(String claveSede) {
        this.claveSede = claveSede;
    }

    public void registrarPrestamo(String matriculaLector, String tituloLibro) {
        ConexionSedeBiblioteca conexion = ConexionSedeBiblioteca.obtenerInstancia(claveSede);
        conexion.registrarOperacion("Préstamo registrado -> Lector: " + matriculaLector
                + " | Libro: \"" + tituloLibro + "\""
                + " (Límite sede: " + conexion.obtenerLimitePrestamosSimultaneos() + " libros)");
    }

    public void actualizarMultaSede(double nuevaMultaMxn) {
        ConexionSedeBiblioteca conexion = ConexionSedeBiblioteca.obtenerInstancia(claveSede);
        conexion.actualizarPoliticaSede(conexion.obtenerLimitePrestamosSimultaneos(), nuevaMultaMxn);
        conexion.registrarOperacion("Tarifa de multa actualizada a $" + String.format("%.2f", nuevaMultaMxn) + " MXN");
    }
}
