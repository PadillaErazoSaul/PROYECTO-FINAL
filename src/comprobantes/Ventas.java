package comprobantes;

import java.util.Objects;

/**
 * Capa de aplicación: coordina la emisión sin conocer el tipo concreto
 * del comprobante (equivale a procesar_venta del documento).
 */
public final class Ventas {

    private Ventas() {
        // Clase de utilidad: no se instancia.
    }

    public static String procesarVenta(ComprobantePago comprobante) {
        Objects.requireNonNull(comprobante, "El comprobante es obligatorio.");
        return comprobante.emitir();
    }
}
