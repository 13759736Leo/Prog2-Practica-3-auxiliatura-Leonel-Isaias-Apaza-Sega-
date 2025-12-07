import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

class Medicamento implements Serializable {
    private String nombre;
    private String tipo;
    private double precio;

    public Medicamento(String nombre, String tipo, double precio) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() {
        return String.format("Medicamento [Nombre: %s, Tipo: %s, Precio: Bs.%.2f]", 
                           nombre, tipo, precio);
    }
}

class Farmacia implements Serializable {
    private int nroSucursal;
    private String direccion;
    private ArrayList<Medicamento> medicamentos;

    public Farmacia(int nroSucursal, String direccion) {
        this.nroSucursal = nroSucursal;
        this.direccion = direccion;
        this.medicamentos = new ArrayList<>();
    }

    // Getters
    public int getNroSucursal() { return nroSucursal; }
    public String getDireccion() { return direccion; }
    public ArrayList<Medicamento> getMedicamentos() { return medicamentos; }

    public void agregarMedicamento(Medicamento medicamento) {
        medicamentos.add(medicamento);
    }

    @Override
    public String toString() {
        return String.format("Farmacia [Sucursal: %d, Dirección: %s, Medicamentos: %d]", 
                           nroSucursal, direccion, medicamentos.size());
    }
}

class ArchivoFarmacia {
    private String nombreArchivo;
    private ArrayList<Farmacia> farmacias;

    public ArchivoFarmacia(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
        this.farmacias = new ArrayList<>();
    }

    public void guardarFarmacia(Farmacia farmacia) {
        farmacias.add(farmacia);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(nombreArchivo))) {
            oos.writeObject(farmacias);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarDesdeArchivo() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(nombreArchivo))) {
            farmacias = (ArrayList<Farmacia>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            farmacias = new ArrayList<>();
        }
    }

    public void mostrarMedicamentosTos(int nroSucursal) {
        cargarDesdeArchivo();
        System.out.println("Medicamentos para la tos en sucursal " + nroSucursal + ":");
        for (Farmacia f : farmacias) {
            if (f.getNroSucursal() == nroSucursal) {
                for (Medicamento m : f.getMedicamentos()) {
                    if (m.getTipo().equalsIgnoreCase("tos")) {
                        System.out.println("  " + m);
                    }
                }
            }
        }
    }

    public void buscarFarmaciasConMedicamento(String nombreMedicamento) {
        cargarDesdeArchivo();
        System.out.println("Farmacias con medicamento '" + nombreMedicamento + "':");
        for (Farmacia f : farmacias) {
            for (Medicamento m : f.getMedicamentos()) {
                if (m.getNombre().equalsIgnoreCase(nombreMedicamento)) {
                    System.out.println("  Sucursal " + f.getNroSucursal() + ": " + f.getDireccion());
                    break;
                }
            }
        }
    }

    public void buscarMedicamentosPorTipo(String tipo) {
        cargarDesdeArchivo();
        System.out.println("Medicamentos de tipo '" + tipo + "':");
        for (Farmacia f : farmacias) {
            for (Medicamento m : f.getMedicamentos()) {
                if (m.getTipo().equalsIgnoreCase(tipo)) {
                    System.out.println("  " + m + " (Sucursal: " + f.getNroSucursal() + ")");
                }
            }
        }
    }

    public void ordenarFarmaciasPorDireccion() {
        cargarDesdeArchivo();
        Collections.sort(farmacias, Comparator.comparing(Farmacia::getDireccion));
        guardarEnArchivo();
        System.out.println("Farmacias ordenadas por dirección");
    }

    public void moverMedicamentos(int farmaciaOrigen, int farmaciaDestino, String tipo) {
        cargarDesdeArchivo();
        Farmacia origen = null;
        Farmacia destino = null;
        
        for (Farmacia f : farmacias) {
            if (f.getNroSucursal() == farmaciaOrigen) origen = f;
            if (f.getNroSucursal() == farmaciaDestino) destino = f;
        }
        
        if (origen != null && destino != null) {
            ArrayList<Medicamento> paraMover = new ArrayList<>();
            for (Medicamento m : origen.getMedicamentos()) {
                if (m.getTipo().equalsIgnoreCase(tipo)) {
                    paraMover.add(m);
                }
            }
            origen.getMedicamentos().removeAll(paraMover);
            destino.getMedicamentos().addAll(paraMover);
            guardarEnArchivo();
            System.out.println("Movidos " + paraMover.size() + " medicamentos de tipo " + tipo);
        }
    }

    public void listarFarmacias() {
        cargarDesdeArchivo();
        System.out.println("=== LISTA DE FARMACIAS ===");
        for (Farmacia f : farmacias) {
            System.out.println(f);
            for (Medicamento m : f.getMedicamentos()) {
                System.out.println("  - " + m);
            }
        }
    }
}

public class Ejercicio5_Farmacia {
    public static void main(String[] args) {
        ArchivoFarmacia archivo = new ArchivoFarmacia("farmacias.dat");

        // Crear medicamentos
        Medicamento m1 = new Medicamento("Jarabe para la tos", "tos", 25.50);
        Medicamento m2 = new Medicamento("Pastillas para la tos", "tos", 15.00);
        Medicamento m3 = new Medicamento("Ibuprofeno", "dolor", 12.00);
        Medicamento m4 = new Medicamento("Paracetamol", "fiebre", 8.50);
        Medicamento m5 = new Medicamento("Tapsin", "dolor", 18.00);

        // Crear farmacias y agregar medicamentos
        Farmacia f1 = new Farmacia(1, "Av. Principal 123");
        f1.agregarMedicamento(m1);
        f1.agregarMedicamento(m3);
        f1.agregarMedicamento(m5);

        Farmacia f2 = new Farmacia(2, "Calle Secundaria 456");
        f2.agregarMedicamento(m2);
        f2.agregarMedicamento(m4);
        f2.agregarMedicamento(m5);

        // Guardar farmacias
        archivo.guardarFarmacia(f1);
        archivo.guardarFarmacia(f2);

        // Listar todas
        archivo.listarFarmacias();

        // Mostrar medicamentos para la tos en sucursal 1
        System.out.println("\n=== MEDICAMENTOS PARA LA TOS (Sucursal 1) ===");
        archivo.mostrarMedicamentosTos(1);

        // Buscar farmacias con Tapsin
        System.out.println("\n=== FARMACIAS CON TAPSIN ===");
        archivo.buscarFarmaciasConMedicamento("Tapsin");

        // Buscar medicamentos por tipo
        System.out.println("\n=== MEDICAMENTOS PARA DOLOR ===");
        archivo.buscarMedicamentosPorTipo("dolor");

        // Ordenar farmacias por dirección
        System.out.println("\n=== ORDENANDO FARMACIAS ===");
        archivo.ordenarFarmaciasPorDireccion();
        archivo.listarFarmacias();

        // Mover medicamentos
        System.out.println("\n=== MOVIENDO MEDICAMENTOS ===");
        archivo.moverMedicamentos(1, 2, "dolor");
        archivo.listarFarmacias();
    }
}