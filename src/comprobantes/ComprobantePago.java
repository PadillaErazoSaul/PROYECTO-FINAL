package comprobantes;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Clase abstracta que define el contrato de emisión y el cálculo común
 * de la base imponible. Las subclases (Factura, Boleta, ...) solo
 * implementan su forma de emisión.
 */
public abstract class ComprobantePago {

    /** Factor del IGV de 18 % incluido en el precio final. */
    private static final BigDecimal FACTOR_IGV = new BigDecimal("1.18");

    /**
     * Precisión de la división, igual al contexto por defecto de Python
     * (28 dígitos, ROUND_HALF_EVEN), para reproducir los mismos resultados.
     */
    private static final MathContext PRECISION_DIVISION =
            new MathContext(28, RoundingMode.HALF_EVEN);

    private final List<ItemVenta> items;

    protected ComprobantePago(List<ItemVenta> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El comprobante debe tener al menos un ítem.");
        }
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public List<ItemVenta> getItems() {
        return items;
    }

    public BigDecimal getTotalConIgv() {
        return items.stream()
                .map(ItemVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Base = total / 1,18, redondeada a céntimos. */
    public BigDecimal getBaseImponible() {
        return redondear(getTotalConIgv().divide(FACTOR_IGV, PRECISION_DIVISION));
    }

    /** IGV = total con IGV − base imponible. */
    public BigDecimal getIgv() {
        return getTotalConIgv().subtract(getBaseImponible());
    }

    /** Cada subclase define cómo se presenta el comprobante. */
    public abstract String emitir();

    /** Redondeo monetario a dos decimales (ROUND_HALF_UP). */
    static BigDecimal redondear(BigDecimal monto) {
        return monto.setScale(2, RoundingMode.HALF_UP);
    }
}
