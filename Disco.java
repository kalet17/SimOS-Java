import java.util.*;

class Disco {
    private static final int[] CASO = {130, 25, 160, 45, 90, 10, 185, 75};

    static void ejecutar(Scanner entrada) {
        int opcion = SimOS.entero(entrada, "1. Caso del profesor | 2. Datos propios | 0. Volver: ", 0, 2);
        if (opcion == 1) {
            comparar(70, 0, 199, true, CASO);
        } else if (opcion == 2) {
            int minimo = SimOS.entero(entrada, "Cilindro mínimo: ", 0, Integer.MAX_VALUE);
            int maximo = SimOS.entero(entrada, "Cilindro máximo: ", minimo, Integer.MAX_VALUE);
            int inicio = SimOS.entero(entrada, "Posición inicial: ", minimo, maximo);
            int direccion = SimOS.entero(entrada, "Dirección SCAN (1: mayores, 2: menores): ", 1, 2);
            int[] solicitudes = SimOS.secuencia(entrada, "Solicitudes: ", minimo, maximo);
            comparar(inicio, minimo, maximo, direccion == 1, solicitudes);
        }
    }

    private static void comparar(int inicio, int minimo, int maximo, boolean subir, int[] solicitudes) {
        List<Integer> fifo = Arrays.stream(solicitudes).boxed().toList();
        List<Integer> sstf = sstf(inicio, fifo);
        List<Integer> scan = new ArrayList<>();
        List<Integer> retorno = new ArrayList<>();
        for (int cilindro : fifo) {
            if (subir ? cilindro >= inicio : cilindro <= inicio) scan.add(cilindro);
            else retorno.add(cilindro);
        }
        scan.sort(subir ? Comparator.naturalOrder() : Comparator.reverseOrder());
        retorno.sort(subir ? Comparator.reverseOrder() : Comparator.naturalOrder());
        List<Integer> ordenScan = new ArrayList<>(scan);
        ordenScan.addAll(retorno);

        // El giro en el extremo suma recorrido aunque allí no haya una solicitud.
        int limite = subir ? maximo : minimo;
        if (!retorno.isEmpty() && (scan.isEmpty() || scan.get(scan.size() - 1) != limite)) {
            scan.add(limite);
        }
        scan.addAll(retorno);

        Map<String, Long> totales = new LinkedHashMap<>();
        totales.put("FCFS", mostrar("FCFS", inicio, fifo, fifo));
        totales.put("SSTF", mostrar("SSTF", inicio, sstf, sstf));
        totales.put("SCAN", mostrar("SCAN", inicio, ordenScan, scan));
        long menor = Collections.min(totales.values());
        StringJoiner ganadores = new StringJoiner(", ");
        totales.forEach((algoritmo, total) -> {
            if (total == menor) ganadores.add(algoritmo);
        });
        System.out.println("Menor desplazamiento: " + ganadores);
    }

    private static List<Integer> sstf(int inicio, List<Integer> solicitudes) {
        int cabezal = inicio;
        List<Integer> pendientes = new ArrayList<>(solicitudes);
        List<Integer> orden = new ArrayList<>();
        while (!pendientes.isEmpty()) {
            int mejor = 0;
            for (int i = 1; i < pendientes.size(); i++) {
                if (distancia(cabezal, pendientes.get(i)) < distancia(cabezal, pendientes.get(mejor))) mejor = i;
            }
            cabezal = pendientes.remove(mejor);
            orden.add(cabezal);
        }
        return orden;
    }

    private static long distancia(int origen, int destino) {
        return Math.abs((long) destino - origen);
    }

    private static long mostrar(String algoritmo, int inicio, List<Integer> orden, List<Integer> recorrido) {
        int cabezal = inicio;
        long total = 0;
        for (int cilindro : recorrido) {
            total += distancia(cabezal, cilindro);
            cabezal = cilindro;
        }
        System.out.printf("%s | Atención: %s | Recorrido: %d → %s | Total: %d cilindros%n",
            algoritmo, orden, inicio, recorrido, total);
        return total;
    }
}
