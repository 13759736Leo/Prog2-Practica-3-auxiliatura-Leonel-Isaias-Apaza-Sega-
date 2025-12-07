import java.io.*;
import java.util.ArrayList;

class Libro implements Serializable {
    private String codigo;
    private String titulo;
    private String autor;
    private double precio;
    private boolean vendido;

    public Libro(String codigo, String titulo, String autor, double precio) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.precio = precio;
        this.vendido = false;
    }

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public double getPrecio() { return precio; }
    public boolean isVendido() { return vendido; }
    public void setVendido(boolean vendido) { this.vendido = vendido; }

    @Override
    public String toString() {
        return String.format("Libro [Código: %s, Título: %s, Autor: %s, Precio: Bs.%.2f, Vendido: %s]",
                           codigo, titulo, autor, precio, vendido ? "Sí" : "No");
    }
}

class Cliente implements Serializable {
    private String ci;
    private String nombre;
    private String direccion;

    public Cliente(String ci, String nombre, String direccion) {
        this.ci = ci;
        this.nombre = nombre;
        this.direccion = direccion;
    }

    // Getters
    public String getCi() { return ci; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() {
        return String.format("Cliente [CI: %s, Nombre: %s, Dirección: %s]", ci, nombre, direccion);
    }
}

class Prestamo implements Serializable {
    private Libro libro;
    private Cliente cliente;
    private String fechaPrestamo;
    private boolean devuelto;

    public Prestamo(Libro libro, Cliente cliente, String fechaPrestamo) {
        this.libro = libro;
        this.cliente = cliente;
        this.fechaPrestamo = fechaPrestamo;
        this.devuelto = false;
    }

    // Getters y Setters
    public Libro getLibro() { return libro; }
    public Cliente getCliente() { return cliente; }
    public boolean isDevuelto() { return devuelto; }
    public void setDevuelto(boolean devuelto) { this.devuelto = devuelto; }

    @Override
    public String toString() {
        return String.format("Préstamo [Libro: %s, Cliente: %s, Fecha: %s, Devuelto: %s]",
                           libro.getTitulo(), cliente.getNombre(), fechaPrestamo, devuelto ? "Sí" : "No");
    }
}

class ArchivoBiblioteca {
    private String nombreArchivo;
    private ArrayList<Libro> libros;
    private ArrayList<Cliente> clientes;
    private ArrayList<Prestamo> prestamos;

    public ArchivoBiblioteca(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.libros = new ArrayList<>();
        this.clientes = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    public void guardarDatos() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            ArrayList<Object> datos = new ArrayList<>();
            datos.add(libros);
            datos.add(clientes);
            datos.add(prestamos);
            oos.writeObject(datos);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDatos() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            ArrayList<Object> datos = (ArrayList<Object>) ois.readObject();
            libros = (ArrayList<Libro>) datos.get(0);
            clientes = (ArrayList<Cliente>) datos.get(1);
            prestamos = (ArrayList<Prestamo>) datos.get(2);
        } catch (IOException | ClassNotFoundException e) {
            libros = new ArrayList<>();
            clientes = new ArrayList<>();
            prestamos = new ArrayList<>();
        }
    }

    public void agregarLibro(Libro libro) {
        libros.add(libro);
        guardarDatos();
    }

    public void agregarCliente(Cliente cliente) {
        clientes.add(cliente);
        guardarDatos();
    }

    public void agregarPrestamo(Prestamo prestamo) {
        prestamos.add(prestamo);
        guardarDatos();
    }

    public void listarLibrosPorPrecio(double min, double max) {
        cargarDatos();
        System.out.printf("Libros con precio entre Bs.%.2f y Bs.%.2f:\n", min, max);
        for (Libro l : libros) {
            if (l.getPrecio() >= min && l.getPrecio() <= max) {
                System.out.println("  " + l);
            }
        }
    }

    public double calcularIngresoLibro(String codigo) {
        cargarDatos();
        int ventas = 0;
        for (Libro l : libros) {
            if (l.getCodigo().equals(codigo) && l.isVendido()) {
                ventas++;
            }
        }
        for (Libro l : libros) {
            if (l.getCodigo().equals(codigo)) {
                return ventas * l.getPrecio();
            }
        }
        return 0;
    }

    public void mostrarLibrosNoVendidos() {
        cargarDatos();
        System.out.println("Libros nunca vendidos:");
        for (Libro l : libros) {
            if (!l.isVendido()) {
                System.out.println("  " + l);
            }
        }
    }

    public void mostrarClientesPorLibro(String codigo) {
        cargarDatos();
        System.out.println("Clientes que compraron el libro " + codigo + ":");
        for (Prestamo p : prestamos) {
            if (p.getLibro().getCodigo().equals(codigo) && p.getLibro().isVendido()) {
                System.out.println("  " + p.getCliente());
            }
        }
    }

    public Libro libroMasPrestado() {
        cargarDatos();
        if (prestamos.isEmpty()) return null;
        
        // Contar préstamos por libro
        java.util.HashMap<String, Integer> conteo = new java.util.HashMap<>();
        for (Prestamo p : prestamos) {
            String codigo = p.getLibro().getCodigo();
            conteo.put(codigo, conteo.getOrDefault(codigo, 0) + 1);
        }
        
        // Encontrar el más prestado
        String masPrestadoCodigo = null;
        int maxPrestamos = 0;
        for (java.util.Map.Entry<String, Integer> entry : conteo.entrySet()) {
            if (entry.getValue() > maxPrestamos) {
                maxPrestamos = entry.getValue();
                masPrestadoCodigo = entry.getKey();
            }
        }
        
        for (Libro l : libros) {
            if (l.getCodigo().equals(masPrestadoCodigo)) {
                return l;
            }
        }
        return null;
    }

    public Cliente clienteMasPrestamos() {
        cargarDatos();
        if (prestamos.isEmpty()) return null;
        
        // Contar préstamos por cliente
        java.util.HashMap<String, Integer> conteo = new java.util.HashMap<>();
        for (Prestamo p : prestamos) {
            String ci = p.getCliente().getCi();
            conteo.put(ci, conteo.getOrDefault(ci, 0) + 1);
        }
        
        // Encontrar el cliente con más préstamos
        String clienteMasCI = null;
        int maxPrestamos = 0;
        for (java.util.Map.Entry<String, Integer> entry : conteo.entrySet()) {
            if (entry.getValue() > maxPrestamos) {
                maxPrestamos = entry.getValue();
                clienteMasCI = entry.getKey();
            }
        }
        
        for (Cliente c : clientes) {
            if (c.getCi().equals(clienteMasCI)) {
                return c;
            }
        }
        return null;
    }

    public void listarTodo() {
        cargarDatos();
        System.out.println("=== LIBROS ===");
        for (Libro l : libros) System.out.println(l);
        System.out.println("\n=== CLIENTES ===");
        for (Cliente c : clientes) System.out.println(c);
        System.out.println("\n=== PRÉSTAMOS ===");
        for (Prestamo p : prestamos) System.out.println(p);
    }
}

public class Ejercicio6_Biblioteca {
    public static void main(String[] args) {
        ArchivoBiblioteca archivo = new ArchivoBiblioteca("biblioteca.dat");

        // Crear libros
        Libro l1 = new Libro("L001", "Cien años de soledad", "Gabriel García Márquez", 120);
        Libro l2 = new Libro("L002", "Don Quijote", "Miguel de Cervantes", 80);
        Libro l3 = new Libro("L003", "Rayuela", "Julio Cortázar", 90);
        Libro l4 = new Libro("L004", "Ficciones", "Jorge Luis Borges", 110);

        // Crear clientes
        Cliente c1 = new Cliente("1234567", "Juan Pérez", "Av. Principal 123");
        Cliente c2 = new Cliente("7654321", "María García", "Calle Secundaria 456");

        // Marcar algunos libros como vendidos
        l1.setVendido(true);
        l3.setVendido(true);

        // Agregar datos
        archivo.agregarLibro(l1);
        archivo.agregarLibro(l2);
        archivo.agregarLibro(l3);
        archivo.agregarLibro(l4);
        archivo.agregarCliente(c1);
        archivo.agregarCliente(c2);

        // Crear préstamos
        Prestamo p1 = new Prestamo(l1, c1, "2024-10-01");
        Prestamo p2 = new Prestamo(l2, c1, "2024-10-05");
        Prestamo p3 = new Prestamo(l3, c2, "2024-10-10");
        Prestamo p4 = new Prestamo(l1, c2, "2024-10-15");
        
        archivo.agregarPrestamo(p1);
        archivo.agregarPrestamo(p2);
        archivo.agregarPrestamo(p3);
        archivo.agregarPrestamo(p4);

        // Listar todo
        archivo.listarTodo();

        // a) Listar libros por precio
        System.out.println("\n=== LIBROS POR PRECIO (80-100) ===");
        archivo.listarLibrosPorPrecio(80, 100);

        // b) Calcular ingreso de libro específico
        System.out.println("\n=== INGRESO POR LIBRO L001 ===");
        double ingreso = archivo.calcularIngresoLibro("L001");
        System.out.printf("Ingreso total: Bs.%.2f\n", ingreso);

        // c) Mostrar libros no vendidos
        System.out.println("\n=== LIBROS NO VENDIDOS ===");
        archivo.mostrarLibrosNoVendidos();

        // d) Mostrar clientes que compraron libro específico
        System.out.println("\n=== CLIENTES QUE COMPRARON L001 ===");
        archivo.mostrarClientesPorLibro("L001");

        // e) Libro más prestado
        System.out.println("\n=== LIBRO MÁS PRESTADO ===");
        Libro masPrestado = archivo.libroMasPrestado();
        if (masPrestado != null) {
            System.out.println(masPrestado);
        }

        // f) Cliente con más préstamos
        System.out.println("\n=== CLIENTE CON MÁS PRÉSTAMOS ===");
        Cliente clienteMas = archivo.clienteMasPrestamos();
        if (clienteMas != null) {
            System.out.println(clienteMas);
        }
    }
}