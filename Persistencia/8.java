import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

class Alimento implements Serializable {
    private String nombre;
    private String fechaVencimiento; // Formato: dd/MM/yyyy
    private int cantidad;

    public Alimento(String nombre, String fechaVencimiento, int cantidad) {
        this.nombre = nombre;
        this.fechaVencimiento = fechaVencimiento;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public String getFechaVencimiento() { return fechaVencimiento; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setFechaVencimiento(String fecha) { this.fechaVencimiento = fecha; }

    public boolean estaVencido(String fechaReferencia) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        try {
            Date fechaVenc = sdf.parse(fechaVencimiento);
            Date fechaRef = sdf.parse(fechaReferencia);
            return fechaVenc.before(fechaRef);
        } catch (ParseException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return String.format("Alimento [Nombre: %s, Vence: %s, Cantidad: %d]", 
                           nombre, fechaVencimiento, cantidad);
    }
}

class ArchRefri {
    private String nombre;
    private ArrayList<Alimento> alimentos;

    public ArchRefri(String nombre) {
        this.nombre = nombre;
        this.alimentos = new ArrayList<>();
    }

    public void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombre))) {
            oos.writeObject(alimentos);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombre))) {
            alimentos = (ArrayList<Alimento>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            alimentos = new ArrayList<>();
        }
    }

    // a) Métodos para Crear, Modificar por nombre y Eliminar por nombre
    public void crearAlimento(Alimento alimento) {
        alimentos.add(alimento);
        guardarEnArchivo();
        System.out.println("Alimento creado: " + alimento.getNombre());
    }

    public void modificarAlimento(String nombre, String nuevaFecha, int nuevaCantidad) {
        cargarDesdeArchivo();
        for (Alimento a : alimentos) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                a.setFechaVencimiento(nuevaFecha);
                a.setCantidad(nuevaCantidad);
                guardarEnArchivo();
                System.out.println("Alimento modificado: " + nombre);
                return;
            }
        }
        System.out.println("Alimento no encontrado: " + nombre);
    }

    public void eliminarAlimento(String nombre) {
        cargarDesdeArchivo();
        Alimento paraEliminar = null;
        for (Alimento a : alimentos) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                paraEliminar = a;
                break;
            }
        }
        if (paraEliminar != null) {
            alimentos.remove(paraEliminar);
            guardarEnArchivo();
            System.out.println("Alimento eliminado: " + nombre);
        } else {
            System.out.println("Alimento no encontrado: " + nombre);
        }
    }

    // b) Mostrar alimentos que caducaron antes de una fecha dada X
    public void mostrarAlimentosVencidos(String fechaReferencia) {
        cargarDesdeArchivo();
        System.out.println("Alimentos vencidos antes de " + fechaReferencia + ":");
        boolean hayVencidos = false;
        for (Alimento a : alimentos) {
            if (a.estaVencido(fechaReferencia)) {
                System.out.println("  " + a);
                hayVencidos = true;
            }
        }
        if (!hayVencidos) {
            System.out.println("  No hay alimentos vencidos");
        }
    }

    // c) Eliminar los alimentos que tengan cantidad 0
    public void eliminarAlimentosCantidadCero() {
        cargarDesdeArchivo();
        ArrayList<Alimento> paraEliminar = new ArrayList<>();
        for (Alimento a : alimentos) {
            if (a.getCantidad() == 0) {
                paraEliminar.add(a);
            }
        }
        alimentos.removeAll(paraEliminar);
        guardarEnArchivo();
        System.out.println("Eliminados " + paraEliminar.size() + " alimentos con cantidad 0");
    }

    // d) Buscar los alimentos ya vencidos
    public ArrayList<Alimento> buscarAlimentosVencidos(String fechaReferencia) {
        cargarDesdeArchivo();
        ArrayList<Alimento> vencidos = new ArrayList<>();
        for (Alimento a : alimentos) {
            if (a.estaVencido(fechaReferencia)) {
                vencidos.add(a);
            }
        }
        return vencidos;
    }

    // e) Mostrar el alimento que tenga más cantidad en el refri
    public void mostrarAlimentoMasCantidad() {
        cargarDesdeArchivo();
        if (alimentos.isEmpty()) {
            System.out.println("No hay alimentos en el refrigerador");
            return;
        }
        Alimento masCantidad = alimentos.get(0);
        for (Alimento a : alimentos) {
            if (a.getCantidad() > masCantidad.getCantidad()) {
                masCantidad = a;
            }
        }
        System.out.println("Alimento con mayor cantidad: " + masCantidad);
    }

    public void listarAlimentos() {
        cargarDesdeArchivo();
        System.out.println("=== ALIMENTOS EN EL REFRIGERADOR ===");
        for (Alimento a : alimentos) {
            System.out.println("  " + a);
        }
    }
}

public class Ejercicio8_Alimentos {
    public static void main(String[] args) {
        ArchRefri archivo = new ArchRefri("refrigerador.dat");

        // Crear alimentos
        Alimento a1 = new Alimento("Leche", "25/10/2024", 3);
        Alimento a2 = new Alimento("Queso", "15/10/2024", 2);
        Alimento a3 = new Alimento("Yogur", "10/10/2024", 5);
        Alimento a4 = new Alimento("Jamón", "30/10/2024", 1);
        Alimento a5 = new Alimento("Huevos", "05/10/2024", 0); // Cantidad 0

        // a) Crear alimentos
        archivo.crearAlimento(a1);
        archivo.crearAlimento(a2);
        archivo.crearAlimento(a3);
        archivo.crearAlimento(a4);
        archivo.crearAlimento(a5);

        archivo.listarAlimentos();

        // Modificar alimento
        System.out.println("\n=== MODIFICANDO QUESO ===");
        archivo.modificarAlimento("Queso", "20/10/2024", 4);
        archivo.listarAlimentos();

        // b) Mostrar vencidos antes del 20/10/2024
        System.out.println("\n=== ALIMENTOS VENCIDOS (20/10/2024) ===");
        archivo.mostrarAlimentosVencidos("20/10/2024");

        // c) Eliminar cantidad 0
        System.out.println("\n=== ELIMINANDO CANTIDAD 0 ===");
        archivo.eliminarAlimentosCantidadCero();
        archivo.listarAlimentos();

        // d) Buscar vencidos
        System.out.println("\n=== BUSCANDO VENCIDOS (15/10/2024) ===");
        ArrayList<Alimento> vencidos = archivo.buscarAlimentosVencidos("15/10/2024");
        System.out.println("Encontrados " + vencidos.size() + " alimentos vencidos");

        // e) Alimento con más cantidad
        System.out.println("\n=== ALIMENTO CON MÁS CANTIDAD ===");
        archivo.mostrarAlimentoMasCantidad();

        // Eliminar alimento
        System.out.println("\n=== ELIMINANDO JAMÓN ===");
        archivo.eliminarAlimento("Jamón");
        archivo.listarAlimentos();
    }
}