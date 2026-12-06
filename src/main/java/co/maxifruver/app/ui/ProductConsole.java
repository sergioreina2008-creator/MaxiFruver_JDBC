package co.maxifruver.app.ui;

import co.maxifruver.app.dao.ProductDao;
import co.maxifruver.app.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Menú de consola para administrar el catálogo de productos. */
public class ProductConsole {
    private final ProductDao productDao = new ProductDao();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== MaxiFruver Express | Productos ===\n1. Registrar\n2. Listar\n3. Buscar por ID\n4. Actualizar\n5. Eliminar\n0. Salir");
            String option = read("Opción: ");
            try {
                switch (option) {
                    case "1" -> createProduct();
                    case "2" -> listProducts();
                    case "3" -> findProduct();
                    case "4" -> updateProduct();
                    case "5" -> deleteProduct();
                    case "0" -> running = false;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (SQLException exception) {
                System.out.println("Error de base de datos: " + exception.getMessage());
                if (exception.getSQLState() != null && exception.getSQLState().startsWith("23"))
                    System.out.println("Verifica la categoría, el precio y las relaciones con pedidos.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Dato inválido: " + exception.getMessage());
            }
        }
        System.out.println("Sesión finalizada.");
    }

    private void createProduct() throws SQLException {
        Product product = readProduct();
        System.out.println("Producto registrado con ID " + productDao.create(product) + ".");
    }
    private void listProducts() throws SQLException { printProducts(productDao.findAll()); }
    private void findProduct() throws SQLException {
        int id = readInt("ID del producto: ");
        productDao.findById(id).ifPresentOrElse(p -> printProducts(List.of(p)), () -> System.out.println("No se encontró el producto."));
    }
    private void updateProduct() throws SQLException {
        int id = readInt("ID a actualizar: ");
        if (productDao.findById(id).isEmpty()) { System.out.println("No se encontró el producto."); return; }
        System.out.println(productDao.update(id, readProduct()) ? "Producto actualizado." : "No se aplicaron cambios.");
    }
    private void deleteProduct() throws SQLException {
        int id = readInt("ID a eliminar: ");
        System.out.println(productDao.delete(id) ? "Producto eliminado." : "No se encontró el producto.");
    }
    private Product readProduct() {
        int categoryId = readInt("ID de categoría existente: ");
        String name = readRequired("Nombre: ");
        String description = read("Descripción (opcional): ");
        String unit = readRequired("Unidad (kg, unidad, bandeja): ").toLowerCase();
        if (!List.of("kg", "unidad", "bandeja").contains(unit)) throw new IllegalArgumentException("unidad permitida: kg, unidad o bandeja.");
        BigDecimal price;
        try { price = new BigDecimal(readRequired("Precio (use punto decimal): ")); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("el precio debe ser numérico."); }
        if (price.signum() < 0) throw new IllegalArgumentException("el precio no puede ser negativo.");
        String availability = readRequired("¿Disponible? (s/n): ").toLowerCase();
        if (!availability.equals("s") && !availability.equals("n")) throw new IllegalArgumentException("responde s o n.");
        return new Product(0, categoryId, null, name, description, unit, price, availability.equals("s"));
    }
    private void printProducts(List<Product> products) {
        if (products.isEmpty()) { System.out.println("No hay productos registrados."); return; }
        System.out.printf("%-5s %-22s %-16s %-12s %-12s %s%n", "ID", "Producto", "Categoría", "Unidad", "Precio", "Disponible");
        for (Product p : products) System.out.printf("%-5d %-22s %-16s %-12s %-12s %s%n", p.getId(), p.getName(), p.getCategoryName(), p.getSaleUnit(), p.getPrice(), p.isAvailable() ? "Sí" : "No");
    }
    private String read(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
    private String readRequired(String prompt) { String value = read(prompt); if (value.isBlank()) throw new IllegalArgumentException("el campo es obligatorio."); return value; }
    private int readInt(String prompt) { try { return Integer.parseInt(readRequired(prompt)); } catch (NumberFormatException exception) { throw new IllegalArgumentException("ingresa un número entero."); } }
}
