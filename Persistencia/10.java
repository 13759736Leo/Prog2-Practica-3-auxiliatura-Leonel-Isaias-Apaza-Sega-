import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

class Jugador implements Serializable {
    private String nombre;
    private int nivel;
    private int puntaje;

    public Jugador(String nombre, int nivel, int puntaje) {
        this.nombre = nombre;
        this.nivel = nivel;
        this.puntaje = puntaje;
    }

    // Getters
    public String getNombre() { return nombre; }
    public int getNivel() { return nivel; }
    public int getPuntaje() { return puntaje; }

    @Override
    public String toString() {
        return String.format("Jugador [Nombre: %s, Nivel: %d, Puntaje: %d]", 
                           nombre, nivel, puntaje);
    }
}

class ArchivoJugadores {
    private String nombreArchivo;

    public ArchivoJugadores(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public void guardarJugador(Jugador jugador) {
        ArrayList<Jugador> jugadores = cargarJugadores();
        jugadores.add(jugador);
        guardarEnArchivo(jugadores);
        System.out.println("Jugador guardado: " + jugador.getNombre());
    }

    private ArrayList<Jugador> cargarJugadores() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            return (ArrayList<Jugador>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    private void guardarEnArchivo(ArrayList<Jugador> jugadores) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(jugadores);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    public void mostrarJugadores() {
        ArrayList<Jugador> jugadores = cargarJugadores();
        System.out.println("=== LISTA DE JUGADORES ===");
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }
        for (Jugador j : jugadores) {
            System.out.println(j);
        }
    }

    public void buscarJugador(String nombre) {
        ArrayList<Jugador> jugadores = cargarJugadores();
        boolean encontrado = false;
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                System.out.println("Jugador encontrado:");
                System.out.println(j);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            System.out.println("Jugador no encontrado: " + nombre);
        }
    }
}

public class Ejercicio10_Videojuego {
    public static void main(String[] args) {
        ArchivoJugadores archivo = new ArchivoJugadores("jugadores.dat");
        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n=== SISTEMA DE VIDEOJUEGO ===");
            System.out.println("1. Agregar nuevo jugador");
            System.out.println("2. Mostrar todos los jugadores");
            System.out.println("3. Buscar jugador por nombre");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = scanner.nextInt();
            scanner.nextLine(); // Consumir nueva línea

            switch (opcion) {
                case 1:
                    System.out.print("Nombre del jugador: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Nivel: ");
                    int nivel = scanner.nextInt();
                    System.out.print("Puntaje: ");
                    int puntaje = scanner.nextInt();
                    scanner.nextLine(); // Consumir nueva línea
                    
                    Jugador nuevoJugador = new Jugador(nombre, nivel, puntaje);
                    archivo.guardarJugador(nuevoJugador);
                    break;

                case 2:
                    archivo.mostrarJugadores();
                    break;

                case 3:
                    System.out.print("Nombre a buscar: ");
                    String nombreBuscar = scanner.nextLine();
                    archivo.buscarJugador(nombreBuscar);
                    break;

                case 4:
                    System.out.println("¡Hasta luego!");
                    break;

                default:
                    System.out.println("Opción inválida");
            }
        } while (opcion != 4);

        scanner.close();
    }
}