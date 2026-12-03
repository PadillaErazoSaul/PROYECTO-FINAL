package comprobantes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Equivalente en JUnit 5 de la suite unittest del Anexo A (11 pruebas). */
class ComprobantesTest {

    private Producto pollo;
    private Producto cuarto;
    private Producto chicha;

    @BeforeEach
    void setUp() {
        pollo = new Producto("Pollo a la brasa entero", "48.00");
        cuarto = new Producto("1/4 de pollo", "14.00");
        chicha = new Producto("Chicha morada 1 L", "8.00");
    }

    /** Compara montos por valor (ignora la escala: 88.14 == 88.140). */
    private static void assertMonto(String esperado, BigDecimal obtenido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtenido),
                () -> "Esperado " + esperado + " pero fue " + obtenido);
    }

    @Test
    void pedidoDeReferenciaFactura() {
        List<ItemVenta> pedido = List.of(new ItemVenta(pollo, 2), new ItemVenta(chicha, 1));
        Factura f = new Factura("20601234567", pedido);
        assertMonto("88.14", f.getBaseImponible());
        assertMonto("15.86", f.getIgv());
        assertMonto("104.00", f.getTotalConIgv());
    }

    @Test
    void pedidoDeReferenciaBoleta() {
        List<ItemVenta> pedido = List.of(new ItemVenta(pollo, 2), new ItemVenta(chicha, 1));
        assertEquals("BOLETA | Total (IGV incluido): S/ 104.00",
                Ventas.procesarVenta(new Boleta(pedido)));
    }

    @Test
    void cuartoMasChicha() {
        List<ItemVenta> pedido = List.of(new ItemVenta(cuarto, 1), new ItemVenta(chicha, 1));
        Factura f = new Factura("20601234567", pedido);
        assertMonto("18.64", f.getBaseImponible());
        assertMonto("3.36", f.getIgv());
    }

    @Test
    void redondeoUnPolloEntero() {
        Factura f = new Factura("20601234567", List.of(new ItemVenta(pollo, 1)));
        assertMonto("40.68", f.getBaseImponible());
        assertMonto("7.32", f.getIgv());
    }

    @Test
    void baseMasIgvIgualTotal() {
        List<ItemVenta> pedido = List.of(new ItemVenta(cuarto, 3), new ItemVenta(chicha, 2));
        Factura f = new Factura("20601234567", pedido);
        assertEquals(0, f.getTotalConIgv().compareTo(
                f.getBaseImponible().add(f.getIgv())));
    }

    @Test
    void rucInvalido() {
        List<ItemVenta> pedido = List.of(new ItemVenta(pollo, 1));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Factura("2060123456", pedido));
        assertEquals("El RUC debe tener 11 dígitos.", ex.getMessage());
    }

    @Test
    void pedidoVacio() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Boleta(List.of()));
        assertEquals("El comprobante debe tener al menos un ítem.", ex.getMessage());
    }

    @Test
    void cantidadNoPositiva() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new ItemVenta(pollo, 0));
        assertEquals("La cantidad debe ser positiva.", ex.getMessage());
    }

    @Test
    void precioNegativo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Producto("Error", "-1"));
        assertEquals("El precio no puede ser negativo.", ex.getMessage());
    }

    /**
     * En Python el caso se prueba en ejecución (TypeError). En Java la
     * abstracción se garantiza en compilación; aquí se verifica que la
     * clase esté marcada como abstracta.
     */
    @Test
    void claseAbstractaNoInstanciable() {
        assertTrue(Modifier.isAbstract(ComprobantePago.class.getModifiers()));
    }

    /** Subclase definida fuera del módulo de ventas, sin modificarlo. */
    static class TicketInterno extends ComprobantePago {
        TicketInterno(List<ItemVenta> items) {
            super(items);
        }

        @Override
        public String emitir() {
            return String.format(java.util.Locale.US,
                    "TICKET | Total: S/ %.2f", getTotalConIgv());
        }
    }

    @Test
    void nuevoComprobanteSinModificarProcesarVenta() {
        List<ItemVenta> pedido = List.of(new ItemVenta(chicha, 1));
        assertEquals("TICKET | Total: S/ 8.00",
                Ventas.procesarVenta(new TicketInterno(pedido)));
    }
}