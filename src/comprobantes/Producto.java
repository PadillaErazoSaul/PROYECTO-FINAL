package comprobantes;

import java.math.BigDecimal;

/**
 * Artículo de la carta de la pollería.
 * El precio unitario se registra con IGV incluido.
 */
public final class Producto {

    private final String nombre;
    private final BigDecimal precioUnitario;

    public Producto(String nombre, BigDecimal precioUnitario) {
        if (precioUnitario == null) {
            throw new IllegalArgumentException("El precio es obligatorio.");
        }
        if (precioUnitario.signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
    }

    /** Constructor de conveniencia: Decimal(str(precio)) del documento. */
    public Producto(String nombre, String precioUnitario) {
        this(nombre, new BigDecimal(precioUnitario));
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
}
