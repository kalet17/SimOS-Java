import java.util.*;

class Cpu {
    record Proceso(String nombre, int llegada, int rafaga) {}
    record Tramo(long inicio, long fin, String nombre) {}
    record Resultado(List<Tramo> gantt, Map<Proceso, Long> finales) {}

    private static final List<Proceso> CASO = List.of(
        new Proceso("P1", 0, 8), new Proceso("P2", 1, 4), new Proceso("P3", 2, 9),
        new Proceso("P4", 3, 5), new Proceso("P5", 6, 2)
    );

    static void ejecutar(Scanner entrada) {
        int opcion = SimOS.entero(entrada, "1. Caso del profesor | 2. Datos propios | 0. Volver: ", 0, 2);
        if (opcion == 0) return;
        List<Proceso> procesos = opcion == 1 ? CASO : leerProcesos(entrada);
        int quantum = SimOS.entero(entrada, "Quantum de Round Robin (3 para la prueba): ", 1, Integer.MAX_VALUE);

        long esperaFcfs = mostrar("FCFS", procesos, fcfs(procesos));
        long esperaRr = mostrar("Round Robin", procesos, roundRobin(procesos, quantum));
        if (esperaFcfs == esperaRr) {
            System.out.println("Empate en espera promedio.");
        } else {
            System.out.println("Menor espera promedio: " + (esperaFcfs < esperaRr ? "FCFS" : "Round Robin"));
        }
    }

    private static List<Proceso> leerProcesos(Scanner entrada) {
        int cantidad = SimOS.entero(entrada, "Cantidad de procesos: ", 1, Integer.MAX_VALUE);
        List<Proceso> procesos = new ArrayList<>();
        Set<String> nombres = new HashSet<>();
        for (int i = 0; i < cantidad; i++) {
            String nombre = SimOS.texto(entrada, "Nombre: ");
            while (!nombres.add(nombre)) nombre = SimOS.texto(entrada, "Nombre repetido. Escribe otro: ");
            int llegada = SimOS.entero(entrada, "Llegada: ", 0, Integer.MAX_VALUE);
            int rafaga = SimOS.entero(entrada, "Ráfaga: ", 1, Integer.MAX_VALUE);
            procesos.add(new Proceso(nombre, llegada, rafaga));
        }
        return procesos;
    }

    static Resultado fcfs(List<Proceso> procesos) {
        List<Proceso> ordenados = new ArrayList<>(procesos);
        ordenados.sort(Comparator.comparingInt(Proceso::llegada));
        List<Tramo> gantt = new ArrayList<>();
        Map<Proceso, Long> finales = new HashMap<>();
        long reloj = 0;
        for (Proceso proceso : ordenados) {
            if (reloj < proceso.llegada()) {
                gantt.add(new Tramo(reloj, proceso.llegada(), "[Inactivo]"));
                reloj = proceso.llegada();
            }
            long fin = reloj + proceso.rafaga();
            gantt.add(new Tramo(reloj, fin, proceso.nombre()));
            finales.put(proceso, fin);
            reloj = fin;
        }
        return new Resultado(gantt, finales);
    }

    static Resultado roundRobin(List<Proceso> procesos, int quantum) {
        if (quantum < 1) throw new IllegalArgumentException("Quantum inválido");
        List<Proceso> ordenados = new ArrayList<>(procesos);
        ordenados.sort(Comparator.comparingInt(Proceso::llegada));
        Deque<Proceso> listos = new ArrayDeque<>();
        Map<Proceso, Integer> restante = new HashMap<>();
        for (Proceso proceso : procesos) restante.put(proceso, proceso.rafaga());
        List<Tramo> gantt = new ArrayList<>();
        Map<Proceso, Long> finales = new HashMap<>();
        int siguiente = 0;
        long reloj = 0;

        while (siguiente < ordenados.size() || !listos.isEmpty()) {
            if (listos.isEmpty() && reloj < ordenados.get(siguiente).llegada()) {
                long llegada = ordenados.get(siguiente).llegada();
                gantt.add(new Tramo(reloj, llegada, "[Inactivo]"));
                reloj = llegada;
            }
            while (siguiente < ordenados.size() && ordenados.get(siguiente).llegada() <= reloj) {
                listos.addLast(ordenados.get(siguiente++));
            }
            Proceso proceso = listos.removeFirst();
            int pendiente = restante.get(proceso);
            int turno = Math.min(quantum, pendiente);
            gantt.add(new Tramo(reloj, reloj + turno, proceso.nombre()));
            reloj += turno;
            pendiente -= turno;
            restante.put(proceso, pendiente);
            // Las llegadas hasta el final del turno preceden al proceso que vuelve a la cola.
            while (siguiente < ordenados.size() && ordenados.get(siguiente).llegada() <= reloj) {
                listos.addLast(ordenados.get(siguiente++));
            }
            if (pendiente == 0) finales.put(proceso, reloj);
            else listos.addLast(proceso);
        }
        return new Resultado(gantt, finales);
    }

    private static long mostrar(String nombre, List<Proceso> procesos, Resultado resultado) {
        System.out.println("\n" + nombre);
        StringJoiner linea = new StringJoiner(" | ");
        for (Tramo tramo : resultado.gantt()) {
            linea.add(tramo.inicio() + "-" + tramo.fin() + " " + tramo.nombre());
        }
        System.out.println("Gantt: " + linea);
        System.out.printf("%-15s %8s %8s %12s %8s %8s%n",
            "Proceso", "Llegada", "Ráfaga", "Finalización", "Retorno", "Espera");
        long total = 0;
        for (Proceso proceso : procesos) {
            long fin = resultado.finales().get(proceso);
            long retorno = fin - proceso.llegada();
            long espera = retorno - proceso.rafaga();
            total += espera;
            System.out.printf("%-15s %8d %8d %12d %8d %8d%n",
                proceso.nombre(), proceso.llegada(), proceso.rafaga(), fin, retorno, espera);
        }
        System.out.printf("Espera promedio: %.2f%n", (double) total / procesos.size());
        return total;
    }
}
