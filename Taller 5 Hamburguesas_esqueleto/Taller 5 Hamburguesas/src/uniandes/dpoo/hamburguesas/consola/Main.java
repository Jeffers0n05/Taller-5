package uniandes.dpoo.hamburguesas.consola;

import uniandes.dpoo.hamburguesas.mundo.*;
import uniandes.dpoo.hamburguesas.excepciones.*;

import java.io.File;
import java.util.*;

public class Main {

    private final Restaurante r = new Restaurante();
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        try {
            cargarArchivos();
            loop();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cargarArchivos() throws Exception {
        r.cargarInformacionRestaurante(
            new File("data/ingredientes.txt"),
            new File("data/menu.txt"),
            new File("data/combos.txt")
        );
    }

    private void loop() {
        while (true) {
            System.out.println("\n-_-_-_-HAMBURGUESAS-_-_-_-");
            System.out.println("1-->  Mostrar menú ");
            System.out.println("2 -->  Iniciar nuevo pedido");
            System.out.println("3 -->  Agregar elemento al pedido");
            System.out.println("4 -->  Cerrar pedido y guardar factura");
            System.out.println("5 -->  Consultar pedido por ID");
            System.out.println("0 -->  Salir");
            System.out.print("Opción: ");
            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1": mostrarMenu(); break;
                    case "2": iniciarPedido(); break;
                    case "3": agregarElemento(); break;
                    case "4": cerrarPedido(); break;
                    case "5": consultarPedidoPorId(); break;
                    case "0": return;
                    default: System.out.println("esta opcion no es valida");
                }
            } catch (Exception e) {
                System.out.println("error " + e.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n-_-_-_-PRODUCTOS BASE-_-_-_-");
        int i = 1;
        for (ProductoMenu p : r.getMenuBase()) {
            System.out.println(i++ + ". " + p.getNombre() + " - $" + p.getPrecio());
        }
        System.out.println("\n-_-_-_-COMBOS-_-_-_-");
        i = 1;
        for (Combo c : r.getMenuCombos()) {
            System.out.println(i++ + ". " + c.getNombre() + " - $" + c.getPrecio());
        }
    }


    private void iniciarPedido() throws YaHayUnPedidoEnCursoException {
        System.out.print("Nombre del  ciente: ");
        String nombre = in.nextLine();
        System.out.print("dirección: ");
        String dir = in.nextLine();
        r.iniciarPedido(nombre, dir);
        System.out.println("el pedido fue iniciado.");
    }

    private void agregarElemento() throws NoHayPedidoEnCursoException {
        if (r.getPedidoEnCurso() == null) throw new NoHayPedidoEnCursoException();

        System.out.println("Agregar:");
        System.out.println("1) --> Producto del menú");
        System.out.println("2) -->  Producto ajustado");
        System.out.println("3) --> Combo");
        System.out.print("Tipo: ");
        String tipo = in.nextLine().trim();

        switch (tipo) {
            case "1": agregarProductoMenu(); break;
            case "2": agregarProductoAjustado(); break;
            case "3": agregarCombo(); break;
            default: System.out.println("Tipo no válido, vuelvelo a ingresar.");
        }
    }

    private void agregarProductoMenu() {
        ProductoMenu p = elegirProductoBase();
        if (p != null) {
            r.getPedidoEnCurso().agregarProducto(p);
            System.out.println("Agregado: " + p.getNombre());
        }
    }

    private void agregarProductoAjustado() {
        ProductoMenu base = elegirProductoBase();
        if (base == null) return;
        ProductoAjustado pa = new ProductoAjustado(base);

        while (true) {
            System.out.println("Ajustes: 1) Agregar ingrediente  2) Eliminar ingrediente  0) Listo");
            String op = in.nextLine().trim();
            if ("0".equals(op)) break;
            if ("1".equals(op)) {
                Ingrediente ing = elegirIngrediente();
                if (ing != null) {
                    pa.agregarIngrediente(ing);
                    System.out.println(" + " + ing.getNombre());
                }
            } else if ("2".equals(op)) {
                Ingrediente ing = elegirIngrediente();
                if (ing != null) {
                    pa.eliminarIngrediente(ing);
                    System.out.println(" - " + ing.getNombre());
                }
            }
        }
        r.getPedidoEnCurso().agregarProducto(pa);
        System.out.println("Agregado (ajustado): " + pa.getNombre() + "  Precio: $" + pa.getPrecio());
    }

    private void agregarCombo() {
        Combo c = elegirCombo();
        if (c != null) {
            r.getPedidoEnCurso().agregarProducto(c);
            System.out.println("Agregado combo: " + c.getNombre());
        }
    }

    private void cerrarPedido() throws Exception {
        r.cerrarYGuardarPedido();
    	System.out.println("Pedido cerrado. Factura: " ); 
    }

    private void consultarPedidoPorId() {
        System.out.print("ID pedido: ");
        String s = in.nextLine().trim();
        try {
            int id = Integer.parseInt(s);
            Optional<Pedido> o = r.getPedidos().stream().filter(p -> p.getIdPedido() == id).findFirst();
            if (o.isPresent()) {
                System.out.println("\n---FACTURA ---");
                System.out.println(o.get().generarTextoFactura());
            } else {
                System.out.println("no se logro encontrar el pedido con ese ID, no existe");
            }
        } catch (NumberFormatException e) {
            System.out.println("el ID no es valido");
        }
    }


    private ProductoMenu elegirProductoBase() {
        List<ProductoMenu> mb = r.getMenuBase();
        for (int i = 0; i < mb.size(); i++) System.out.println((i+1)+") "+mb.get(i).getNombre()+" - $"+mb.get(i).getPrecio());
        System.out.print("Número de producto: ");
        try {
            int idx = Integer.parseInt(in.nextLine()) - 1;
            return (idx>=0 && idx<mb.size()) ? mb.get(idx) : null;
        } catch (Exception e) { return null; }
    }

    private Ingrediente elegirIngrediente() {
        List<Ingrediente> ings = r.getIngredientes();
        for (int i = 0; i < ings.size(); i++) System.out.println((i+1)+") "+ings.get(i).getNombre()+" (+$"+ings.get(i).getCostoAdicional()+")");
        System.out.print("numero de ingredientess ");
        try {
            int idx = Integer.parseInt(in.nextLine()) - 1;
            return (idx>=0 && idx<ings.size()) ? ings.get(idx) : null;
        } catch (Exception e) { return null; }
    }

    private Combo elegirCombo() {
        List<Combo> cs = r.getMenuCombos();
        for (int i = 0; i < cs.size(); i++) System.out.println((i+1)+") "+cs.get(i).getNombre()+" - $"+cs.get(i).getPrecio());
        System.out.print("Número de combo: ");
        try {
            int idx = Integer.parseInt(in.nextLine()) - 1;
            return (idx>=0 && idx<cs.size()) ? cs.get(idx) : null;
        } catch (Exception e) { return null; }
    }
}
