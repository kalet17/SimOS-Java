import java.util.Scanner;

public class SimOS {
    public static void main(String[] args) throws Exception {
        try (Scanner entrada = new Scanner(System.in)) {
            Seguridad seguridad = new Seguridad();
            Seguridad.Usuario usuario = seguridad.iniciarSesion(entrada);
            if (usuario == null) return;

            while (true) {
                System.out.printf("%n=== SimOS | %s (%s) ===%n", usuario.nombre(), usuario.rol());
                System.out.println("1. Planificación de CPU");
                System.out.println("2. Concurrencia y sincronización");
                System.out.println("3. Gestión de memoria");
                System.out.println("4. Planificación de disco");
                System.out.println("5. Usuarios, permisos y bitácora");
                System.out.println("0. Cerrar sesión");
                int opcion = entero(entrada, "Opción: ", 0, 5);
                if (opcion == 0) {
                    seguridad.registrar(usuario.nombre(), "Cerrar sesión", true);
                    return;
                }
                if (!seguridad.autorizar(usuario, opcion)) {
                    System.out.println("Acceso denegado.");
                    continue;
                }
                switch (opcion) {
                    case 1 -> Cpu.ejecutar(entrada);
                    case 2 -> Concurrencia.ejecutar();
                    case 3 -> Memoria.ejecutar(entrada);
                    case 4 -> Disco.ejecutar(entrada);
                    case 5 -> seguridad.mostrar();
                }
            }
        } catch (java.util.NoSuchElementException finDeEntrada) {
            System.out.println("\nFin de la entrada.");
        } catch (java.io.IOException error) {
            System.err.println("Error de SimOS: " + error.getMessage());
        }
    }

    static int entero(Scanner entrada, String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(entrada.nextLine().trim());
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException ignorado) {
                // Se solicita el dato otra vez.
            }
            if (maximo == Integer.MAX_VALUE) {
                System.out.println("Escribe un entero mayor o igual que " + minimo + ".");
            } else {
                System.out.printf("Escribe un entero entre %d y %d.%n", minimo, maximo);
            }
        }
    }

    static String texto(Scanner entrada, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = entrada.nextLine().trim();
            if (!valor.isEmpty()) return valor;
            System.out.println("Escribe un valor.");
        }
    }

    static int[] secuencia(Scanner entrada, String mensaje, int minimo, int maximo) {
        while (true) {
            String linea = texto(entrada, mensaje);
            try {
                String[] partes = linea.split("[,\\s]+");
                if (partes.length == 0) throw new NumberFormatException();
                int[] valores = new int[partes.length];
                for (int i = 0; i < partes.length; i++) {
                    valores[i] = Integer.parseInt(partes[i]);
                    if (valores[i] < minimo || valores[i] > maximo) throw new NumberFormatException();
                }
                return valores;
            } catch (NumberFormatException error) {
                System.out.printf("Escribe números entre %d y %d separados por comas o espacios.%n", minimo, maximo);
            }
        }
    }
}
