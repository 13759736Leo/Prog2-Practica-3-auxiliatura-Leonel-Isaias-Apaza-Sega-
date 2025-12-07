import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

class Trabajador implements Serializable {
    private String nombre;
    private int carnet;
    private double salario;

    public Trabajador(String nombre, int carnet, double salario) {
        this.nombre = nombre;
        this.carnet = carnet;
        this.salario = salario;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public int getCarnet() { return carnet; }
    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }

    @Override
    public String toString() {
        return String.format("Trabajador: %s, Carnet: %d, Salario: Bs.%.2f", 
                           nombre, carnet, salario);
    }
}

class ArchivoTrabajador {
    private String nombreArchivo;
    private ArrayList<Trabajador> trabajadores;

    public ArchivoTrabajador(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.trabajadores = new ArrayList<>();
        crearArchivo();
    }

    public void crearArchivo() {
        File archivo = new File(nombreArchivo);
        try {
            if (!archivo.exists()) {
                archivo.createNewFile();
                System.out.println("Archivo creado: " + nombreArchivo);
            }
        } catch (IOException e) {
            System.out.println("Error al crear archivo: " + e.getMessage());
        }
    }

    public void guardarTrabajador(Trabajador t) {
        trabajadores.add(t);
        guardarEnArchivo();
        System.out.println("Trabajador guardado: " + t.getNombre());
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(trabajadores);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            trabajadores = (ArrayList<Trabajador>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            trabajadores = new ArrayList<>();
        }
    }

    public void aumentarSalario(int porcentaje, Trabajador t) {
        cargarDesdeArchivo();
        for (Trabajador trabajador : trabajadores) {
            if (trabajador.getCarnet() == t.getCarnet()) {
                double nuevoSalario = trabajador.getSalario() * (1 + porcentaje/100.0);
                trabajador.setSalario(nuevoSalario);
                System.out.printf("Aumento del %d%% aplicado a %s. Nuevo salario: Bs.%.2f\n",
                                porcentaje, trabajador.getNombre(), nuevoSalario);
                break;
            }
        }
        guardarEnArchivo();
    }

    public Trabajador buscarMayorSalario() {
        cargarDesdeArchivo();
        if (trabajadores.isEmpty()) return null;
        
        Trabajador mayor = trabajadores.get(0);
        for (Trabajador t : trabajadores) {
            if (t.getSalario() > mayor.getSalario()) {
                mayor = t;
            }
        }
        return mayor;
    }

    public void ordenarPorSalario() {
        cargarDesdeArchivo();
        Collections.sort(trabajadores, Comparator.comparingDouble(Trabajador::getSalario));
        guardarEnArchivo();
        System.out.println("Trabajadores ordenados por salario");
    }

    public void listarTrabajadores() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE TRABAJADORES ===");
        for (Trabajador t : trabajadores) {
            System.out.println(t);
        }
    }
}

public class Ejercicio2_Trabajador {
    public static void main(String[] args) {
        ArchivoTrabajador archivo = new ArchivoTrabajador("trabajadores.dat");

        // Crear trabajadores
        Trabajador t1 = new Trabajador("Juan Pérez", 1001, 5000);
        Trabajador t2 = new Trabajador("María García", 1002, 6000);
        Trabajador t3 = new Trabajador("Carlos López", 1003, 4500);
        Trabajador t4 = new Trabajador("Ana Martínez", 1004, 7000);

        // Guardar trabajadores
        archivo.guardarTrabajador(t1);
        archivo.guardarTrabajador(t2);
        archivo.guardarTrabajador(t3);
        archivo.guardarTrabajador(t4);

        // Listar todos
        archivo.listarTrabajadores();

        // Aumentar salario
        System.out.println("\n=== AUMENTO DE SALARIO ===");
        archivo.aumentarSalario(10, t1);
        archivo.listarTrabajadores();

        // Buscar mayor salario
        System.out.println("\n=== TRABAJADOR CON MAYOR SALARIO ===");
        Trabajador mayor = archivo.buscarMayorSalario();
        if (mayor != null) {
            System.out.println("Trabajador con mayor salario: " + mayor);
        }

        // Ordenar por salario
        System.out.println("\n=== ORDENANDO POR SALARIO ===");
        archivo.ordenarPorSalario();
        archivo.listarTrabajadores();
    }
}