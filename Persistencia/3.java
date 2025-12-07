import java.io.*;
import java.util.ArrayList;

class Producto implements Serializable {
    private int codigo;
    private String nombre;
    private float precio;

    public Producto(int codigo, String nombre, float precio) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
    }

    // Getters
    public int getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public float getPrecio() { return precio; }

    @Override
    public String toString() {
        return String.format("Producto [Código: %d, Nombre: %s, Precio: Bs.%.2f]", 
                           codigo, nombre, precio);
    }
}

class ArchivoProducto {
    private String nombreArchivo;
    private ArrayList<Producto> productos;

    public ArchivoProducto(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.productos = new ArrayList<>();
        crearArchivo();
    }

    public void crearArchivo() {
        try {
            File archivo = new File(nombreArchivo);
            if (!archivo.exists()) {
                archivo.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Error al crear archivo: " + e.getMessage());
        }
    }

    public void guardarProducto(Producto p) {
        productos.add(p);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(productos);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            productos = (ArrayList<Producto>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            productos = new ArrayList<>();
        }
    }

    public Producto buscarProducto(int codigo) {
        cargarDesdeArchivo();
        for (Producto p : productos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    public double promedioPrecios() {
        cargarDesdeArchivo();
        if (productos.isEmpty()) return 0;
        
        float suma = 0;
        for (Producto p : productos) {
            suma += p.getPrecio();
        }
        return suma / productos.size();
    }

    public Producto productoMasCaro() {
        cargarDesdeArchivo();
        if (productos.isEmpty()) return null;
        
        Producto masCaro = productos.get(0);
        for (Producto p : productos) {
            if (p.getPrecio() > masCaro.getPrecio()) {
                masCaro = p;
            }
        }
        return masCaro;
    }

    public void listarProductos() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE PRODUCTOS ===");
        for (Producto p : productos) {
            System.out.println(p);
        }
    }
}

public class Ejercicio3_Producto {
    public static void main(String[] args) {
        ArchivoProducto archivo = new ArchivoProducto("productos.dat");

        // Crear productos
        Producto p1 = new Producto(1, "Laptop", 5000.50f);
        Producto p2 = new Producto(2, "Mouse", 25.75f);
        Producto p3 = new Producto(3, "Teclado", 45.00f);
        Producto p4 = new Producto(4, "Monitor", 1200.00f);

        // Guardar productos
        archivo.guardarProducto(p1);
        archivo.guardarProducto(p2);
        archivo.guardarProducto(p3);
        archivo.guardarProducto(p4);

        // Listar todos
        archivo.listarProductos();

        // Buscar producto
        System.out.println("\n=== BUSCAR PRODUCTO ===");
        Producto encontrado = archivo.buscarProducto(2);
        if (encontrado != null) {
            System.out.println("Producto encontrado: " + encontrado);
        } else {
            System.out.println("Producto no encontrado");
        }

        // Promedio de precios
        System.out.println("\n=== PROMEDIO DE PRECIOS ===");
        System.out.printf("Promedio de precios: Bs.%.2f\n", archivo.promedioPrecios());

        // Producto más caro
        System.out.println("\n=== PRODUCTO MÁS CARO ===");
        Producto masCaro = archivo.productoMasCaro();
        if (masCaro != null) {
            System.out.println("Producto más caro: " + masCaro);
        }
    }
}