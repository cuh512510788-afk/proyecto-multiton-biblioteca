package mx.com.cuh.biblioteca.multiton;

import java.util.Set;

/**
 * Excepción de dominio que define el comportamiento explícito y controlado
 * cuando se solicita al Multiton una clave nula, vacía o inexistente.
 */
public class ClaveSedeInvalidaException extends RuntimeException {
    private final String claveRecibida;
    private final Set<String> clavesPermitidas;

    public ClaveSedeInvalidaException(String mensaje, String claveRecibida, Set<String> clavesPermitidas) {
        super(mensaje + " | Clave recibida: '" + claveRecibida + "' | Claves válidas: " + clavesPermitidas);
        this.claveRecibida = claveRecibida;
        this.clavesPermitidas = Set.copyOf(clavesPermitidas);
    }

    public String getClaveRecibida() {
        return claveRecibida;
    }

    public Set<String> getClavesPermitidas() {
        return clavesPermitidas;
    }
}
