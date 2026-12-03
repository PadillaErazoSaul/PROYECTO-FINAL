package comprobantes;

import java.util.List;
import java.util.Locale;

/** Comprobante para consumidor final; muestra el total con IGV incluido. */
public final class Boleta extends ComprobantePago {

    public Boleta(List<ItemVenta> items) {
        super(items);
    }

    @Override
    public String emitir() {
        return String.format(Locale.US,
                "BOLETA | Total (IGV incluido): S/ %.2f", getTotalConIgv());
    }
}
