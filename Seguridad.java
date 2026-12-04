import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;

class Seguridad {
    record Usuario(String nombre, String rol) {}
    private record Cuenta(String clave, String rol) {}

    private final Map<String, Cuenta> cuentas = new HashMap<>();
    private static final Map<String, List<Integer>> PERMISOS = Map.of(
        "Administrador", List.of(1, 2, 3, 4, 5),
        "Usuario", List.of(1, 2, 3, 4)
    );
    private static final Path CONFIGURACION = Path.of("usuarios.properties");
    private static final Path BITACORA = Path.of("bitacora.txt");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    Seguridad() throws IOException {
        Properties propiedades = new Properties();
        try (var lector = Files.newBufferedReader(CONFIGURACION)) {
            propiedades.load(lector);
        } catch (IOException | IllegalArgumentException error) {
            throw new IOException("No se pudo leer " + CONFIGURACION.toAbsolutePath()
                + ". Ejecuta SimOS desde la carpeta del proyecto.", error);
        }

        for (String propiedad : propiedades.stringPropertyNames()) {
            int separador = propiedad.lastIndexOf('.');
            if (separador < 1) throw new IOException("Propiedad inválida en usuarios.properties: " + propiedad);
            String nombre = propiedad.substring(0, separador);
            String clave = propiedades.getProperty(nombre + ".clave", "");
            String rol = propiedades.getProperty(nombre + ".rol", "");
            if (nombre.equals("0") || clave.isBlank() || !PERMISOS.containsKey(rol)) {
                throw new IOException("Revisa la clave y el rol de " + nombre + " en usuarios.properties.");
            }
            cuentas.put(nombre, new Cuenta(clave, rol));
        }
        if (cuentas.isEmpty()) throw new IOException("usuarios.properties no contiene cuentas.");
    }


    Usuario iniciarSesion(Scanner entrada) throws IOException {
        System.out.println("=== Iniciar sesión en SimOS (0 para salir) ===");
        while (true) {
            String nombre = SimOS.texto(entrada, "Usuario: ");
            if (nombre.equals("0")) return null;
            String clave = SimOS.texto(entrada, "Contraseña: ");
            Cuenta cuenta = cuentas.get(nombre);
            boolean valido = cuenta != null && cuenta.clave().equals(clave);
            registrar(nombre, "Inicio de sesión", valido);
            if (valido) return new Usuario(nombre, cuenta.rol());
            System.out.println("Credenciales incorrectas.");
        }
    }

    boolean autorizar(Usuario usuario, int modulo) throws IOException {
        boolean permitido = PERMISOS.get(usuario.rol()).contains(modulo);
        registrar(usuario.nombre(), "Acceso al módulo " + modulo, permitido);
        return permitido;
    }

    void registrar(String nombre, String accion, boolean permitido) throws IOException {
        String linea = "%s | %s | %s | %s%n".formatted(
            LocalDateTime.now().format(FECHA), nombre.replace('|', '_'), accion,
            permitido ? "PERMITIDA" : "DENEGADA");
        Files.writeString(BITACORA, linea, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    void mostrar() throws IOException {
        System.out.println("\nUsuarios de demostración:");
        cuentas.keySet().stream().sorted().forEach(nombre ->
            System.out.println(nombre + " — " + cuentas.get(nombre).rol()));
        System.out.println("Administrador: " + PERMISOS.get("Administrador"));
        System.out.println("Usuario: " + PERMISOS.get("Usuario"));
        System.out.println("\nBitácora:");
        try (var lineas = Files.lines(BITACORA)) {
            lineas.forEachOrdered(System.out::println);
        }
    }
}
