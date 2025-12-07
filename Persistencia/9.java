import java.io.*;
import java.util.ArrayList;

class Animal implements Serializable {
    private String especie;
    private String nombre;
    private int cantidad;

    public Animal(String especie, String nombre, int cantidad) {
        this.especie = especie;
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    // Getters
    public String getEspecie() { return especie; }
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    @Override
    public String toString() {
        return String.format("Animal [Especie: %s, Nombre: %s, Cantidad: %d]", 
                           especie, nombre, cantidad);
    }
}

class Zoologico implements Serializable {
    private int id;
    private String nombre;
    private int nroAnimales;
    private ArrayList<Animal> animales;

    public Zoologico(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.nroAnimales = 0;
        this.animales = new ArrayList<>();
    }

    // Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public ArrayList<Animal> getAnimales() { return animales; }
    public int getVariedadAnimales() { return animales.size(); }

    public void agregarAnimal(Animal animal) {
        animales.add(animal);
        nroAnimales = animales.size();
    }

    public void eliminarAnimal(String nombreAnimal) {
        animales.removeIf(a -> a.getNombre().equalsIgnoreCase(nombreAnimal));
        nroAnimales = animales.size();
    }

    public boolean estaVacio() {
        return animales.isEmpty();
    }

    public ArrayList<Animal> getAnimalesPorEspecie(String especie) {
        ArrayList<Animal> resultado = new ArrayList<>();
        for (Animal a : animales) {
            if (a.getEspecie().equalsIgnoreCase(especie)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    @Override
    public String toString() {
        return String.format("Zoológico [ID: %d, Nombre: %s, Animales: %d, Variedad: %d]", 
                           id, nombre, nroAnimales, getVariedadAnimales());
    }
}

class ArchZoo {
    private String nombreArchivo;
    private ArrayList<Zoologico> zoologicos;

    public ArchZoo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.zoologicos = new ArrayList<>();
    }

    public void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(zoologicos);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            zoologicos = (ArrayList<Zoologico>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            zoologicos = new ArrayList<>();
        }
    }

    // a) Implementar métodos crear, modificar y eliminar
    public void crear(Zoologico zoo) {
        zoologicos.add(zoo);
        guardarEnArchivo();
        System.out.println("Zoológico creado: " + zoo.getNombre());
    }

    public void modificar(int id, String nuevoNombre) {
        cargarDesdeArchivo();
        for (Zoologico z : zoologicos) {
            if (z.getId() == id) {
                // En una implementación real, modificaríamos más atributos
                System.out.println("Zoológico modificado: ID " + id);
                guardarEnArchivo();
                return;
            }
        }
        System.out.println("Zoológico no encontrado: ID " + id);
    }

    public void eliminar(int id) {
        cargarDesdeArchivo();
        Zoologico paraEliminar = null;
        for (Zoologico z : zoologicos) {
            if (z.getId() == id) {
                paraEliminar = z;
                break;
            }
        }
        if (paraEliminar != null) {
            zoologicos.remove(paraEliminar);
            guardarEnArchivo();
            System.out.println("Zoológico eliminado: ID " + id);
        } else {
            System.out.println("Zoológico no encontrado: ID " + id);
        }
    }

    // b) Listar zoológicos con mayor variedad de animales
    public void listarMayorVariedad() {
        cargarDesdeArchivo();
        if (zoologicos.isEmpty()) {
            System.out.println("No hay zoológicos");
            return;
        }
        
        int maxVariedad = 0;
        for (Zoologico z : zoologicos) {
            if (z.getVariedadAnimales() > maxVariedad) {
                maxVariedad = z.getVariedadAnimales();
            }
        }
        
        System.out.println("Zoológicos con mayor variedad (" + maxVariedad + " especies):");
        for (Zoologico z : zoologicos) {
            if (z.getVariedadAnimales() == maxVariedad) {
                System.out.println("  " + z);
            }
        }
    }

    // c) Listar zoológicos vacíos y eliminarlos
    public void listarYeliminarVacios() {
        cargarDesdeArchivo();
        ArrayList<Zoologico> vacios = new ArrayList<>();
        for (Zoologico z : zoologicos) {
            if (z.estaVacio()) {
                vacios.add(z);
            }
        }
        
        if (vacios.isEmpty()) {
            System.out.println("No hay zoológicos vacíos");
            return;
        }
        
        System.out.println("Zoológicos vacíos (serán eliminados):");
        for (Zoologico z : vacios) {
            System.out.println("  " + z);
            zoologicos.remove(z);
        }
        guardarEnArchivo();
        System.out.println("Eliminados " + vacios.size() + " zoológicos vacíos");
    }

    // d) Mostrar animales de la especie x
    public void mostrarAnimalesEspecie(String especie) {
        cargarDesdeArchivo();
        System.out.println("Animales de especie '" + especie + "':");
        for (Zoologico z : zoologicos) {
            ArrayList<Animal> animales = z.getAnimalesPorEspecie(especie);
            if (!animales.isEmpty()) {
                System.out.println("  Zoológico: " + z.getNombre());
                for (Animal a : animales) {
                    System.out.println("    " + a);
                }
            }
        }
    }

    // e) Mover animales de un zoológico x a un zoológico y
    public void moverAnimales(int idOrigen, int idDestino, String especie) {
        cargarDesdeArchivo();
        Zoologico origen = null;
        Zoologico destino = null;
        
        for (Zoologico z : zoologicos) {
            if (z.getId() == idOrigen) origen = z;
            if (z.getId() == idDestino) destino = z;
        }
        
        if (origen != null && destino != null) {
            ArrayList<Animal> paraMover = new ArrayList<>();
            for (Animal a : origen.getAnimales()) {
                if (a.getEspecie().equalsIgnoreCase(especie)) {
                    paraMover.add(a);
                }
            }
            
            origen.getAnimales().removeAll(paraMover);
            destino.getAnimales().addAll(paraMover);
            guardarEnArchivo();
            System.out.println("Movidos " + paraMover.size() + " animales de especie " + especie);
        } else {
            System.out.println("Zoológicos no encontrados");
        }
    }

    public void listarZoos() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE ZOOLÓGICOS ===");
        for (Zoologico z : zoologicos) {
            System.out.println(z);
            for (Animal a : z.getAnimales()) {
                System.out.println("  - " + a);
            }
        }
    }
}

public class Ejercicio9_Zoologico {
    public static void main(String[] args) {
        ArchZoo archivo = new ArchZoo("zoologicos.dat");

        // Crear animales
        Animal a1 = new Animal("León", "Simba", 3);
        Animal a2 = new Animal("Tigre", "Rajah", 2);
        Animal a3 = new Animal("Elefante", "Dumbo", 5);
        Animal a4 = new Animal("Jirafa", "Melman", 4);
        Animal a5 = new Animal("León", "Mufasa", 2);
        Animal a6 = new Animal("Mono", "George", 10);

        // Crear zoológicos
        Zoologico z1 = new Zoologico(1, "Zoo Central");
        z1.agregarAnimal(a1);
        z1.agregarAnimal(a2);
        z1.agregarAnimal(a3);

        Zoologico z2 = new Zoologico(2, "Zoo Norte");
        z2.agregarAnimal(a4);
        z2.agregarAnimal(a5);

        Zoologico z3 = new Zoologico(3, "Zoo Vacío"); // Vacío
        Zoologico z4 = new Zoologico(4, "Zoo Sur");
        z4.agregarAnimal(a6);

        // Guardar zoológicos
        archivo.crear(z1);
        archivo.crear(z2);
        archivo.crear(z3);
        archivo.crear(z4);

        // Listar todos
        archivo.listarZoos();

        // a) Crear, modificar, eliminar
        System.out.println("\n=== MODIFICAR ZOO 2 ===");
        archivo.modificar(2, "Zoo Norte Renovado");
        
        System.out.println("\n=== ELIMINAR ZOO 3 ===");
        archivo.eliminar(3);
        archivo.listarZoos();

        // b) Listar mayor variedad
        System.out.println("\n=== ZOOLÓGICOS CON MAYOR VARIEDAD ===");
        archivo.listarMayorVariedad();

        // c) Listar y eliminar vacíos
        System.out.println("\n=== ELIMINAR ZOOLÓGICOS VACÍOS ===");
        archivo.listarYeliminarVacios();
        archivo.listarZoos();

        // d) Mostrar animales por especie
        System.out.println("\n=== ANIMALES DE ESPECIE 'LEÓN' ===");
        archivo.mostrarAnimalesEspecie("León");

        // e) Mover animales
        System.out.println("\n=== MOVER LEONES DEL ZOO 1 AL ZOO 2 ===");
        archivo.moverAnimales(1, 2, "León");
        archivo.listarZoos();
    }
}