import java.io.*;
import java.util.ArrayList;

class Persona implements Serializable {
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private int ci;

    public Persona(String nombre, String apellidoPaterno, String apellidoMaterno, int ci) {
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.ci = ci;
    }

    // Getters
    public String getNombreCompleto() {
        return nombre + " " + apellidoPaterno + " " + apellidoMaterno;
    }
    public int getCi() { return ci; }

    @Override
    public String toString() {
        return String.format("Persona [Nombre: %s, CI: %d]", getNombreCompleto(), ci);
    }
}

class Niño extends Persona implements Serializable {
    private int edad;
    private String peso; // en kg
    private String talla; // en cm

    public Niño(String nombre, String apellidoPaterno, String apellidoMaterno, 
                int ci, int edad, String peso, String talla) {
        super(nombre, apellidoPaterno, apellidoMaterno, ci);
        this.edad = edad;
        this.peso = peso;
        this.talla = talla;
    }

    // Getters
    public int getEdad() { return edad; }
    public String getPeso() { return peso; }
    public String getTalla() { return talla; }

    public boolean pesoAdecuado() {
        // Lógica simple para determinar si el peso es adecuado
        int pesoNum = Integer.parseInt(peso);
        int tallaNum = Integer.parseInt(talla);
        
        // Fórmula simplificada: peso ideal ≈ (talla - 100) * 0.9
        double pesoIdeal = (tallaNum - 100) * 0.9;
        return Math.abs(pesoNum - pesoIdeal) <= 5; // Margen de 5kg
    }

    public boolean tallaAdecuada() {
        // Talla promedio para edad (simplificado)
        int tallaNum = Integer.parseInt(talla);
        int tallaMinima = 80 + (edad * 5); // Fórmula simplificada
        return tallaNum >= tallaMinima;
    }

    @Override
    public String toString() {
        return String.format("Niño [Nombre: %s, Edad: %d, Peso: %skg, Talla: %scm, CI: %d]",
                           getNombreCompleto(), edad, peso, talla, getCi());
    }
}

class ArchivoNiños {
    private String nombreArchivo;
    private ArrayList<Niño> niños;

    public ArchivoNiños(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.niños = new ArrayList<>();
    }

    public void guardarNiño(Niño niño) {
        niños.add(niño);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(niños);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            niños = (ArrayList<Niño>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            niños = new ArrayList<>();
        }
    }

    public void crearNiño(Niño niño) {
        guardarNiño(niño);
    }

    public void leerNiños() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE NIÑOS ===");
        for (Niño n : niños) {
            System.out.println(n);
        }
    }

    public int contarPesoAdecuado() {
        cargarDesdeArchivo();
        int count = 0;
        for (Niño n : niños) {
            if (n.pesoAdecuado() && n.tallaAdecuada()) {
                count++;
            }
        }
        return count;
    }

    public void mostrarNiñosInadecuados() {
        cargarDesdeArchivo();
        System.out.println("Niños con peso o talla inadecuada:");
        for (Niño n : niños) {
            if (!n.pesoAdecuado() || !n.tallaAdecuada()) {
                System.out.println("  " + n);
            }
        }
    }

    public double promedioEdad() {
        cargarDesdeArchivo();
        if (niños.isEmpty()) return 0;
        
        int suma = 0;
        for (Niño n : niños) {
            suma += n.getEdad();
        }
        return (double) suma / niños.size();
    }

    public Niño buscarPorCi(int ci) {
        cargarDesdeArchivo();
        for (Niño n : niños) {
            if (n.getCi() == ci) {
                return n;
            }
        }
        return null;
    }

    public ArrayList<Niño> niñosTallaMasAlta() {
        cargarDesdeArchivo();
        if (niños.isEmpty()) return new ArrayList<>();
        
        ArrayList<Niño> masAltos = new ArrayList<>();
        int maxTalla = 0;
        
        // Encontrar la talla máxima
        for (Niño n : niños) {
            int talla = Integer.parseInt(n.getTalla());
            if (talla > maxTalla) {
                maxTalla = talla;
            }
        }
        
        // Encontrar todos los niños con esa talla
        for (Niño n : niños) {
            if (Integer.parseInt(n.getTalla()) == maxTalla) {
                masAltos.add(n);
            }
        }
        return masAltos;
    }
}

public class Ejercicio7_Niños {
    public static void main(String[] args) {
        ArchivoNiños archivo = new ArchivoNiños("niños.dat");

        // Crear niños
        Niño n1 = new Niño("Juan", "Pérez", "García", 1001, 8, "30", "130");
        Niño n2 = new Niño("María", "López", "Rodríguez", 1002, 10, "40", "145");
        Niño n3 = new Niño("Carlos", "Gómez", "Martínez", 1003, 6, "20", "110");
        Niño n4 = new Niño("Ana", "Fernández", "Sánchez", 1004, 12, "50", "155");
        Niño n5 = new Niño("Pedro", "Díaz", "Ruiz", 1005, 9, "25", "125"); // Peso bajo

        // Guardar niños
        archivo.crearNiño(n1);
        archivo.crearNiño(n2);
        archivo.crearNiño(n3);
        archivo.crearNiño(n4);
        archivo.crearNiño(n5);

        // Leer y listar
        archivo.leerNiños();

        // a) Crear, leer, listar y mostrar
        System.out.println("\n=== OPERACIONES COMPLETAS ===");
        archivo.leerNiños();

        // b) Contar niños con peso adecuado
        System.out.println("\n=== NIÑOS CON PESO ADECUADO ===");
        int adecuados = archivo.contarPesoAdecuado();
        System.out.println("Niños con peso y talla adecuados: " + adecuados);

        // c) Mostrar niños inadecuados
        System.out.println("\n=== NIÑOS INADECUADOS ===");
        archivo.mostrarNiñosInadecuados();

        // d) Promedio de edad
        System.out.println("\n=== PROMEDIO DE EDAD ===");
        System.out.printf("Promedio de edad: %.1f años\n", archivo.promedioEdad());

        // e) Buscar por CI
        System.out.println("\n=== BUSCAR POR CI 1003 ===");
        Niño encontrado = archivo.buscarPorCi(1003);
        if (encontrado != null) {
            System.out.println("Niño encontrado: " + encontrado);
        } else {
            System.out.println("Niño no encontrado");
        }

        // f) Niños con talla más alta
        System.out.println("\n=== NIÑOS CON TALLA MÁS ALTA ===");
        ArrayList<Niño> masAltos = archivo.niñosTallaMasAlta();
        for (Niño n : masAltos) {
            System.out.println(n);
        }
    }
}