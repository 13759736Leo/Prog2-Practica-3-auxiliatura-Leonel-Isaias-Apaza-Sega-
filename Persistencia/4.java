import java.io.*;
import java.util.ArrayList;

class Estudiante implements Serializable {
    private String ru;
    private String nombre;
    private String paterno;
    private String materno;
    private int edad;

    public Estudiante(String ru, String nombre, String paterno, String materno, int edad) {
        this.ru = ru;
        this.nombre = nombre;
        this.paterno = paterno;
        this.materno = materno;
        this.edad = edad;
    }

    // Getters
    public String getRu() { return ru; }
    public String getNombreCompleto() {
        return nombre + " " + paterno + " " + materno;
    }

    @Override
    public String toString() {
        return String.format("Estudiante [RU: %s, Nombre: %s, Edad: %d]", 
                           ru, getNombreCompleto(), edad);
    }
}

class Nota implements Serializable {
    private String materia;
    private double notaFinal;
    private Estudiante estudiante;

    public Nota(String materia, double notaFinal, Estudiante estudiante) {
        this.materia = materia;
        this.notaFinal = notaFinal;
        this.estudiante = estudiante;
    }

    // Getters
    public String getMateria() { return materia; }
    public double getNotaFinal() { return notaFinal; }
    public Estudiante getEstudiante() { return estudiante; }

    @Override
    public String toString() {
        return String.format("Nota [Materia: %s, Estudiante: %s, Nota: %.2f]", 
                           materia, estudiante.getNombreCompleto(), notaFinal);
    }
}

class ArchiNota {
    private String nombreArchivo;
    private ArrayList<Nota> notas;

    public ArchiNota(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.notas = new ArrayList<>();
    }

    public void guardarNota(Nota nota) {
        notas.add(nota);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(notas);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            notas = (ArrayList<Nota>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            notas = new ArrayList<>();
        }
    }

    public double promedioNotas() {
        cargarDesdeArchivo();
        if (notas.isEmpty()) return 0;
        
        double suma = 0;
        for (Nota n : notas) {
            suma += n.getNotaFinal();
        }
        return suma / notas.size();
    }

    public ArrayList<Nota> mejoresEstudiantes() {
        cargarDesdeArchivo();
        if (notas.isEmpty()) return new ArrayList<>();
        
        double mejorNota = 0;
        for (Nota n : notas) {
            if (n.getNotaFinal() > mejorNota) {
                mejorNota = n.getNotaFinal();
            }
        }
        
        ArrayList<Nota> mejores = new ArrayList<>();
        for (Nota n : notas) {
            if (n.getNotaFinal() == mejorNota) {
                mejores.add(n);
            }
        }
        return mejores;
    }

    public void eliminarPorMateria(String materia) {
        cargarDesdeArchivo();
        ArrayList<Nota> paraEliminar = new ArrayList<>();
        for (Nota n : notas) {
            if (n.getMateria().equalsIgnoreCase(materia)) {
                paraEliminar.add(n);
            }
        }
        notas.removeAll(paraEliminar);
        guardarEnArchivo();
        System.out.println("Eliminadas " + paraEliminar.size() + " notas de " + materia);
    }

    public void listarNotas() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE NOTAS ===");
        for (Nota n : notas) {
            System.out.println(n);
        }
    }
}

public class Ejercicio4_EstudianteNota {
    public static void main(String[] args) {
        ArchiNota archivo = new ArchiNota("notas.dat");

        // Crear estudiantes
        Estudiante e1 = new Estudiante("1001", "Juan", "Pérez", "García", 20);
        Estudiante e2 = new Estudiante("1002", "María", "López", "Rodríguez", 21);
        Estudiante e3 = new Estudiante("1003", "Carlos", "Gómez", "Martínez", 22);

        // Crear notas
        Nota n1 = new Nota("Programación", 85.5, e1);
        Nota n2 = new Nota("Base de Datos", 90.0, e1);
        Nota n3 = new Nota("Programación", 78.0, e2);
        Nota n4 = new Nota("Base de Datos", 95.0, e3);
        Nota n5 = new Nota("Matemáticas", 90.0, e2);

        // Guardar notas
        archivo.guardarNota(n1);
        archivo.guardarNota(n2);
        archivo.guardarNota(n3);
        archivo.guardarNota(n4);
        archivo.guardarNota(n5);

        // Listar todas las notas
        archivo.listarNotas();

        // Promedio de notas
        System.out.println("\n=== PROMEDIO DE NOTAS ===");
        System.out.printf("Promedio general: %.2f\n", archivo.promedioNotas());

        // Mejores estudiantes
        System.out.println("\n=== MEJORES ESTUDIANTES ===");
        ArrayList<Nota> mejores = archivo.mejoresEstudiantes();
        for (Nota n : mejores) {
            System.out.println(n);
        }

        // Eliminar notas de una materia
        System.out.println("\n=== ELIMINANDO NOTAS DE PROGRAMACIÓN ===");
        archivo.eliminarPorMateria("Programación");
        archivo.listarNotas();
    }
}