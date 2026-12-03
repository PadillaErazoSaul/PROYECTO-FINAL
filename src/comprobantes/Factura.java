package comprobantes;

import java.util.List;
import java.util.Locale;

/** Comprobante dirigido a un cliente con RUC; desglosa la base imponible y el IGV. */
public final class Factura extends ComprobantePago {

    private final String rucCliente;

    public Factura(String rucCliente, List<ItemVenta> items) {
        super(items);
        if (rucCliente == null || !rucCliente.matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe tener 11 dígitos.");
        }
        this.rucCliente = rucCliente;
    }

    public String getRucCliente() {
        return rucCliente;
    }

    @Override
    public String emitir() {
        return String.format(Locale.US,
                "FACTURA | RUC: %s | Base imponible: S/ %.2f | IGV: S/ %.2f | Total: S/ %.2f",
                rucCliente, getBaseImponible(), getIgv(), getTotalConIgv());
    }
}
