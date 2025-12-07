import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

class Charango implements Serializable {
    private String material;
    private int nroCuerdas;
    private boolean[] cuerdas; // true = buena, false = mala

    public Charango(String material, int nroCuerdas, boolean[] cuerdas) {
        this.material = material;
        this.nroCuerdas = nroCuerdas;
        this.cuerdas = cuerdas;
    }

    // Getters
    public String getMaterial() { return material; }
    public int getNroCuerdas() { return nroCuerdas; }
    public boolean[] getCuerdas() { return cuerdas; }

    public int contarCuerdasMalas() {
        int count = 0;
        for (boolean cuerda : cuerdas) {
            if (!cuerda) count++;
        }
        return count;
    }

    @Override
    public String toString() {
        return String.format("Charango [Material: %s, Cuerdas: %d, Malas: %d]", 
                           material, nroCuerdas, contarCuerdasMalas());
    }
}

class ArchivoCharango {
    private String nombreArchivo;
    private ArrayList<Charango> charangos;

    public ArchivoCharango(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.charangos = new ArrayList<>();
    }

    public void guardarCharango(Charango charango) {
        charangos.add(charango);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(charangos);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            charangos = (ArrayList<Charango>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            charangos = new ArrayList<>();
        }
    }

    public void listarCharangos() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE CHARANGOS ===");
        for (Charango c : charangos) {
            System.out.println(c);
        }
    }

    public void eliminarCharangosMalEstado() {
        cargarDesdeArchivo();
        ArrayList<Charango> paraEliminar = new ArrayList<>();
        for (Charango c : charangos) {
            if (c.contarCuerdasMalas() > 6) {
                paraEliminar.add(c);
            }
        }
        charangos.removeAll(paraEliminar);
        guardarEnArchivo();
        System.out.println("Eliminados " + paraEliminar.size() + " charangos en mal estado");
    }

    public void listarPorMaterial(String material) {
        cargarDesdeArchivo();
        System.out.println("Charangos de material " + material + ":");
        for (Charango c : charangos) {
            if (c.getMaterial().equalsIgnoreCase(material)) {
                System.out.println(c);
            }
        }
    }

    public void buscarCharangos10Cuerdas() {
        cargarDesdeArchivo();
        System.out.println("Charangos con 10 cuerdas:");
        for (Charango c : charangos) {
            if (c.getNroCuerdas() == 10) {
                System.out.println(c);
            }
        }
    }

    public void ordenarPorMaterial() {
        cargarDesdeArchivo();
        Collections.sort(charangos, Comparator.comparing(Charango::getMaterial));
        guardarEnArchivo();
        System.out.println("Charangos ordenados por material");
    }
}

public class Ejercicio1_Charango {
    public static void main(String[] args) {
        ArchivoCharango archivo = new ArchivoCharango("charangos.dat");

        // Crear algunos charangos
        boolean[] cuerdas1 = {true, true, false, false, true, false, false, false, true, false};
        boolean[] cuerdas2 = {true, true, true, true, false, false, false, true, true, true};
        boolean[] cuerdas3 = {false, false, false, false, false, false, true, true, true, true};
        
        Charango c1 = new Charango("Madera", 10, cuerdas1);
        Charango c2 = new Charango("Metal", 10, cuerdas2);
        Charango c3 = new Charango("Madera", 8, cuerdas3);
        Charango c4 = new Charango("Plástico", 10, new boolean[]{true, true, true, true, true, true, true, true, true, true});

        // Guardar charangos
        archivo.guardarCharango(c1);
        archivo.guardarCharango(c2);
        archivo.guardarCharango(c3);
        archivo.guardarCharango(c4);

        // Listar todos
        archivo.listarCharangos();

        // Eliminar charangos en mal estado (más de 6 cuerdas malas)
        archivo.eliminarCharangosMalEstado();
        archivo.listarCharangos();

        // Listar por material
        archivo.listarPorMaterial("Madera");

        // Buscar charangos con 10 cuerdas
        archivo.buscarCharangos10Cuerdas();

        // Ordenar por material
        archivo.ordenarPorMaterial();
        archivo.listarCharangos();
    }
}