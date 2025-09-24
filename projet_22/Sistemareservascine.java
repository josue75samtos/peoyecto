/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package sistemareservascine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 *
 * @author Lenovo
 */
public class Sistemareservascine {

    /**
     * @param args the command line arguments
     */
   public class SistemaReservasCine {
    static final int FILAS = 5;
    static final int COLUMNAS = 5;

    static String[] peliculas = {
        "La Aventura del Código",
        "Viaje a las Estrellas",
        "Risas en la Ciudad"
    };

    static String[] horarios = {
        "11:00 AM",
        "3:00 PM",
        "7:00 PM"
    };

    // precios[peliculaIndex][horarioIndex]
    static double[][] precios = {
        {50.0, 60.0, 70.0},
        {55.0, 65.0, 75.0},
        {45.0, 55.0, 65.0}
    };

    // Map key: "pelicula-horario" (1-based indices)
    static Map<String, boolean[][]> mapaAsientos = new HashMap<>();
    static Map<String, boolean[][]> mapaAsientosPremium = new HashMap<>(); // marca VIP
    static Map<String, String[][]> mapaUsuarios = new HashMap<>(); // quien reservó cada asiento
    static List<Reservation> registroReservas = new ArrayList<>();
    static Map<String, Integer> puntosCliente = new HashMap<>();

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        inicializarMapaAsientos();

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione opción: ");
            switch (opcion) {
                case 1 -> mostrarCartelera();
                case 2 -> reservarAsiento();
                case 3 -> cancelarReserva();
                case 4 -> mostrarResumenReservas();
                case 5 -> mostrarMapaAsientosFuncion();
                case 6 -> reporteOcupacion();
                case 7 -> mostrarPuntosCliente();
                case 8 -> limpiarTodasReservas();
                case 9 -> System.out.println("Gracias por usar el sistema.");
                default -> System.out.println("Opción inválida.");
            }
        } while (opcion != 9);
    }

    static void inicializarMapaAsientos() {
        for (int p = 1; p <= peliculas.length; p++) {
            for (int h = 1; h <= horarios.length; h++) {
                String clave = claveFuncion(p, h);
                mapaAsientos.put(clave, new boolean[FILAS][COLUMNAS]);
                mapaAsientosPremium.put(clave, new boolean[FILAS][COLUMNAS]);
                mapaUsuarios.put(clave, new String[FILAS][COLUMNAS]);

                // ejemplo: marcar toda la fila A (i=0) como VIP
                for (int c = 0; c < COLUMNAS; c++) {
                    mapaAsientosPremium.get(clave)[0][c] = true;
                }
            }
        }
    }

    static String claveFuncion(int pelicula, int horario) {
        return pelicula + "-" + horario;
    }

    static void mostrarMenu() {
        System.out.println("\n=== SISTEMA DE RESERVAS DE CINE ===");
        System.out.println("1. Mostrar cartelera");
        System.out.println("2. Reservar asiento");
        System.out.println("3. Cancelar reserva");
        System.out.println("4. Mostrar resumen de reservas");
        System.out.println("5. Mostrar mapa de asientos por función");
        System.out.println("6. Reporte de ocupación por función");
        System.out.println("7. Mostrar puntos de un cliente");
        System.out.println("8. Limpiar todas las reservas (reset)");
        System.out.println("9. Salir");
    }

    static void mostrarCartelera() {
        System.out.println("\n--- CARTELERA ---");
        for (int i = 0; i < peliculas.length; i++) {
            System.out.printf("%d) %s\n", i + 1, peliculas[i]);
        }
        System.out.println("\n--- HORARIOS ---");
        for (int i = 0; i < horarios.length; i++) {
            System.out.printf("%d) %s\n", i + 1, horarios[i]);
        }
    }

    static void reservarAsiento() {
        mostrarCartelera();
        int peli = leerEntero("Seleccione película (1-" + peliculas.length + "): ");
        if (peli < 1 || peli > peliculas.length) {
            System.out.println("Película inválida.");
            return;
        }

        int hora = seleccionarHorario();
        String clave = claveFuncion(peli, hora);

        boolean[][] asientos = mapaAsientos.get(clave);
        String[][] usuarios = mapaUsuarios.get(clave);
        boolean[][] premium = mapaAsientosPremium.get(clave);

        mostrarMapaAsientos(asientos);

        String cliente = leerString("Ingrese nombre del cliente: ").trim();
        if (cliente.isEmpty()) {
            System.out.println("Nombre inválido.");
            return;
        }

        String filaStr = leerString("Ingrese fila (A-" + (char)('A' + FILAS - 1) + "): ").toUpperCase();
        if (filaStr.isEmpty() || filaStr.charAt(0) < 'A' || filaStr.charAt(0) >= 'A' + FILAS) {
            System.out.println("Fila inválida.");
            return;
        }
        int fila = filaStr.charAt(0) - 'A';

        int col = leerEntero("Ingrese columna (1-" + COLUMNAS + "): ") - 1;
        if (col < 0 || col >= COLUMNAS) {
            System.out.println("Columna inválida.");
            return;
        }

        if (asientos[fila][col]) {
            System.out.println("Ese asiento ya está ocupado, elija otro.");
            sugerirAsientosLibres(asientos, fila, col);
            return;
        }

        // calcular precio y aplicar descuento por puntos
        double precioBase = precios[peli - 1][hora - 1];
        if (premium[fila][col]) precioBase *= 1.20; // recargo VIP 20%
        double precioConDescuento = aplicarDescuentoPorPuntos(cliente, precioBase);

        System.out.printf("Confirma reserva para '%s' a las %s, asiento %c%d? (S/N): ",
                peliculas[peli - 1], horarios[hora - 1], (char)('A' + fila), col + 1);
        String confirma = sc.nextLine().trim().toUpperCase();
        if (!confirma.equals("S")) {
            System.out.println("Reserva cancelada por el usuario.");
            return;
        }

        // realizar reserva
        asientos[fila][col] = true;
        usuarios[fila][col] = cliente;
        Reservation r = new Reservation(peli, hora, fila, col, cliente, precioConDescuento);
        registroReservas.add(r);

        // sumar puntos (regla simple: 1 punto por asiento)
        sumarPuntos(cliente, 1);

        System.out.printf("Reserva confirmada: %s - %s | Asiento: %c%d | Precio: $%.2f\n",
                peliculas[peli - 1], horarios[hora - 1], (char)('A' + fila), col + 1, precioConDescuento);
    }

    static void cancelarReserva() {
        mostrarCartelera();
        int peli = leerEntero("Seleccione película para cancelar (1-" + peliculas.length + "): ");
        int hora = seleccionarHorario();
        String clave = claveFuncion(peli, hora);

        boolean[][] asientos = mapaAsientos.get(clave);
        String[][] usuarios = mapaUsuarios.get(clave);

        mostrarMapaAsientos(asientos);

        String filaStr = leerString("Ingrese fila a cancelar (A-" + (char)('A' + FILAS - 1) + "): ").toUpperCase();
        if (filaStr.isEmpty()) {
            System.out.println("Fila inválida.");
            return;
        }
        int fila = filaStr.charAt(0) - 'A';
        int col = leerEntero("Ingrese columna a cancelar (1-" + COLUMNAS + "): ") - 1;

        if (fila < 0 || fila >= FILAS || col < 0 || col >= COLUMNAS) {
            System.out.println("Asiento inválido.");
            return;
        }

        if (!asientos[fila][col]) {
            System.out.println("Ese asiento no está reservado.");
            return;
        }

        String cliente = usuarios[fila][col];

        System.out.printf("Confirma cancelar reserva para '%s' a las %s, asiento %c%d? (S/N): ",
                peliculas[peli - 1], horarios[hora - 1], (char)('A' + fila), col + 1);
        String confirma = sc.nextLine().trim().toUpperCase();
        if (!confirma.equals("S")) {
            System.out.println("Cancelación abortada.");
            return;
        }

        // cancelar
        asientos[fila][col] = false;
        usuarios[fila][col] = null;

        // eliminar de registroReservas la reserva correspondiente (buscar por campos)
        Iterator<Reservation> it = registroReservas.iterator();
        boolean removed = false;
        while (it.hasNext()) {
            Reservation r = it.next();
            if (r.peli == peli && r.hora == hora && r.fila == fila && r.col == col && r.cliente.equalsIgnoreCase(cliente)) {
                it.remove();
                removed = true;
                break;
            }
        }

        // ajustar puntos (ejemplo: restar 1 punto por cancelación)
        restarPuntos(cliente, 1);

        System.out.println("Reserva cancelada correctamente." + (removed ? "" : " (registro no encontrado, pero asiento liberado)"));
    }

    static void mostrarResumenReservas() {
        System.out.println("\n--- RESUMEN DE RESERVAS (ACTUALES) ---");
        if (registroReservas.isEmpty()) {
            System.out.println("No hay reservas registradas.");
            return;
        }
        for (Reservation r : registroReservas) {
            System.out.printf("Cliente: %s | Película: %s | Horario: %s | Asiento: %c%d | Precio: $%.2f\n",
                    r.cliente, peliculas[r.peli - 1], horarios[r.hora - 1], (char)('A' + r.fila), r.col + 1, r.precio);
        }
    }

    static void mostrarMapaAsientosFuncion() {
        mostrarCartelera();
        int peli = leerEntero("Seleccione película para ver mapa (1-" + peliculas.length + "): ");
        int hora = seleccionarHorario();
        String clave = claveFuncion(peli, hora);
        boolean[][] asientos = mapaAsientos.get(clave);
        System.out.printf("\nMapa de asientos para '%s' a las %s\n", peliculas[peli - 1], horarios[hora - 1]);
        mostrarMapaAsientos(asientos);
    }

    static double aplicarDescuentoPorPuntos(String cliente, double total) {
        int puntos = puntosCliente.getOrDefault(cliente.toLowerCase(), 0);
        // regla: cada 10 puntos -> $5 descuento (máx 50% del total)
        int bloques = puntos / 10;
        double descuento = bloques * 5.0;
        double maxDescuento = total * 0.5;
        if (descuento > maxDescuento) descuento = maxDescuento;
        double totalCon = Math.max(0.0, total - descuento);
        // opcional: consumir puntos usados? aquí no los consumimos automáticamente
        return totalCon;
    }

    static void sumarPuntos(String cliente, int puntos) {
        int actual = puntosCliente.getOrDefault(cliente.toLowerCase(), 0);
        puntosCliente.put(cliente.toLowerCase(), actual + puntos);
    }

    static void restarPuntos(String cliente, int puntos) {
        String key = cliente.toLowerCase();
        int actual = puntosCliente.getOrDefault(key, 0);
        int nuevo = Math.max(0, actual - puntos);
        puntosCliente.put(key, nuevo);
    }

    static void mostrarPuntosCliente() {
        System.out.println("\n--- SISTEMA DE PUNTOS ---");
        String cliente = leerString("Ingrese nombre del cliente para ver puntos: ").trim();
        if (cliente.isEmpty()) {
            System.out.println("Nombre inválido.");
            return;
        }
        int puntos = puntosCliente.getOrDefault(cliente.toLowerCase(), 0);
        System.out.printf("Cliente: %s | Puntos acumulados: %d\n", cliente, puntos);
        if (puntos >= 10) {
            System.out.println("¡Tienes suficientes puntos para un descuento en tu próxima compra!");
        } else {
            System.out.printf("Faltan %d puntos para el primer beneficio (10 puntos).\n", Math.max(0, 10 - puntos));
        }
    }

    static void limpiarTodasReservas() {
        // Confirmación con do-while
        String respuesta;
        do {
            respuesta = leerString("¿Está seguro de eliminar todas las reservas? (S/N): ").trim().toUpperCase();
            if (respuesta.equals("S")) {
                registroReservas.clear();
                mapaAsientos.clear();
                mapaAsientosPremium.clear();
                mapaUsuarios.clear();
                puntosCliente.clear();
                inicializarMapaAsientos();
                System.out.println("Sistema reiniciado: todas las reservas eliminadas.");
                break;
            } else if (respuesta.equals("N")) {
                System.out.println("Operación cancelada.");
                break;
            } else {
                System.out.println("Entrada inválida. Ingrese S o N.");
            }
        } while (!respuesta.equals("S") && !respuesta.equals("N"));
    }

    static int contarReservas(boolean[][] asientos) {
        int cont = 0;
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (asientos[i][j]) cont++;
            }
        }
        return cont;
    }

    static double calcularPrecioConDescuento(int peli, int hora, int cantidadAsientos) {
        double precioBase = precios[peli - 1][hora - 1] * cantidadAsientos;
        double descuento = 0.0;

        // Descuento por cantidad de asientos
        if (cantidadAsientos > 3) {
            descuento += 0.10; // 10%
        }

        // Descuento por horario temprano
        if (hora == 1) { // Asumiendo que 11:00 AM es el horario 1
            descuento += 0.05; // 5%
        }

        double precioFinal = precioBase * (1 - descuento);
        return precioFinal;
    }

    static void mostrarMapaAsientos(boolean[][] asientos) {
        System.out.println("\nMapa de Asientos (O=Libre, X=Ocupado)");
        System.out.print("    ");
        for (int c = 1; c <= COLUMNAS; c++)
            System.out.printf(" %2d", c);
        System.out.println();
        for (int i = 0; i < FILAS; i++) {
            System.out.printf(" %c  ", (char)('A' + i));
            for (int j = 0; j < COLUMNAS; j++)
                System.out.printf("  %c", asientos[i][j] ? 'X' : 'O');
            System.out.println();
        }
    }

    static void mostrarPuntosGenerales() {
        System.out.println("\n--- Puntos registrados por cliente ---");
        for (Map.Entry<String, Integer> e : puntosCliente.entrySet()) {
            System.out.printf("%s -> %d\n", e.getKey(), e.getValue());
        }
    }

    static void buscarAsientoPorUsuario() {
        System.out.print("Ingrese su nombre para buscar sus reservas: ");
        String usuario = sc.nextLine().trim();

        boolean encontrado = false;
        System.out.println("\n--- RESERVAS DE " + usuario + " ---");

        for (int p = 1; p <= peliculas.length; p++) {
            for (int h = 1; h <= horarios.length; h++) {
                String[][] usuarios = mapaUsuarios.get(claveFuncion(p, h));
                for (int i = 0; i < FILAS; i++) {
                    for (int j = 0; j < COLUMNAS; j++) {
                        if (usuarios[i][j] != null && usuarios[i][j].equalsIgnoreCase(usuario)) {
                            System.out.printf("Película: %s | Horario: %s | Asiento: %c%d\n",
                                    peliculas[p - 1], horarios[h - 1], (char)('A' + i), j + 1);
                            encontrado = true;
                        }
                    }
                }
            }
        }

        if (!encontrado) {
            System.out.println("No se encontraron reservas para este usuario.");
        }
    }

    // seleccionarHorario() ya valida el input en bucle
    static int seleccionarHorario() {
        System.out.println("\n--- HORARIOS DISPONIBLES ---");
        for (int i = 0; i < horarios.length; i++) {
            System.out.printf("%d) %s\n", i + 1, horarios[i]);
        }

        int hora;
        while (true) {
            hora = leerEntero("Seleccione horario (1-" + horarios.length + "): ");
            if (hora >= 1 && hora <= horarios.length) {
                break; // horario válido
            } else {
                System.out.println("Horario inválido, intente de nuevo.");
            }
        }
        return hora; // devuelve el número de horario (1-based)
    }

    static void reporteOcupacion() {
        System.out.println("\n--- REPORTE DE OCUPACIÓN POR FUNCIÓN ---");

        for (int p = 1; p <= peliculas.length; p++) {
            for (int h = 1; h <= horarios.length; h++) {
                boolean[][] asientos = mapaAsientos.get(claveFuncion(p, h));
                int ocupados = 0;
                int totalAsientos = FILAS * COLUMNAS;

                for (int i = 0; i < FILAS; i++) {
                    for (int j = 0; j < COLUMNAS; j++) {
                        if (asientos[i][j]) {
                            ocupados++;
                        }
                    }
                }

                double porcentaje = ((double) ocupados / totalAsientos) * 100;
                System.out.printf("Película: %s | Horario: %s | Ocupación: %.2f%% (%d/%d)\n",
                        peliculas[p - 1], horarios[h - 1], porcentaje, ocupados, totalAsientos);
            }
        }
    }

    static void sugerirAsientosLibres(boolean[][] asientos, int fila, int col) {
        System.out.println("Asientos libres cercanos:");
        boolean encontrado = false;
        for (int i = Math.max(0, fila - 1); i <= Math.min(FILAS - 1, fila + 1); i++) {
            for (int j = Math.max(0, col - 1); j <= Math.min(COLUMNAS - 1, col + 1); j++) {
                if (!asientos[i][j]) {
                    System.out.printf("Asiento %c%d está libre.\n", (char)('A' + i), j + 1);
                    encontrado = true;
                }
            }
        }
        if (!encontrado) System.out.println("No hay asientos libres cercanos.");
    }

    static List<int[]> buscarAsientosLibres(boolean[][] asientos, int cantidad) {
        List<int[]> encontrados = new ArrayList<>();
        outer:
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (!asientos[i][j]) {
                    encontrados.add(new int[]{i, j});
                    if (encontrados.size() == cantidad) break outer;
                }
            }
        }
        return encontrados;
    }

    static int leerEntero(String mensaje) {
        int numero = -1;
        boolean valido = false;
        while (!valido) {
            try {
                System.out.print(mensaje);
                numero = Integer.parseInt(sc.nextLine());
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida, ingrese un número.");
            }
        }

        return numero;
    }

    static String leerString(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine();
    }

    // Clase auxiliar para registrar reservas
    static class Reservation {
        int peli; // 1-based
        int hora; // 1-based
        int fila;
        int col;
        String cliente;
        double precio;

        Reservation(int peli, int hora, int fila, int col, String cliente, double precio) {
            this.peli = peli;
            this.hora = hora;
            this.fila = fila;
            this.col = col;
            this.cliente = cliente;
            this.precio = precio;
        }
    }
    }
    
}
