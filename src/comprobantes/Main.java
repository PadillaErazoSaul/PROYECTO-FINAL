package comprobantes;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Producto pollo = new Producto("Pollo a la brasa entero", "48.00");
        Producto chicha = new Producto("Chicha morada 1 L", "8.00");

        List<ItemVenta> pedido = List.of(
                new ItemVenta(pollo, 2),
                new ItemVenta(chicha, 1)
        );

        imprimirComprobante(Ventas.procesarVenta(new Factura("20601234567", pedido)));
        imprimirComprobante(Ventas.procesarVenta(new Boleta(pedido)));
    }

    private static void imprimirComprobante(String salida) {
        System.out.println();
        for (String campo : salida.split("\\s*\\|\\s*")) {
            System.out.println("  " + campo);
        }
        System.out.println();
    }
}
