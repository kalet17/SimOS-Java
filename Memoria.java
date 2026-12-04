import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Memoria {
    private static final int[] CASO = {7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2, 1, 2, 0, 1, 7, 0, 1};

    static void ejecutar(Scanner entrada) {
        int opcion = SimOS.entero(entrada, "1. Caso del profesor | 2. Datos propios | 0. Volver: ", 0, 2);
        if (opcion == 1) {
            comparar(CASO, 3);
            comparar(CASO, 4);
        } else if (opcion == 2) {
            int marcos = SimOS.entero(entrada, "Número de marcos: ", 1, Integer.MAX_VALUE);
            int[] paginas = SimOS.secuencia(entrada, "Referencias a páginas: ", 0, Integer.MAX_VALUE);
            comparar(paginas, marcos);
        }
    }

    private static void comparar(int[] paginas, int capacidad) {
        System.out.println("\nMarcos disponibles: " + capacidad);
        int fifo = simular(paginas, capacidad, false);
        int lru = simular(paginas, capacidad, true);
        System.out.printf("Resumen con %d marcos: FIFO=%d, LRU=%d%n", capacidad, fifo, lru);
        if (fifo == lru) System.out.println("Empate en fallos.");
        else System.out.println("Menos fallos: " + (fifo < lru ? "FIFO" : "LRU"));
    }

    private static int simular(int[] paginas, int capacidad, boolean lru) {
        List<Integer> marcos = new ArrayList<>();
        int fallos = 0;
        System.out.println(lru ? "LRU (de menos a más reciente)" : "FIFO (de más antigua a más nueva)");
        System.out.printf("%-8s %-8s %s%n", "Página", "Evento", "Marcos ocupados");
        for (int pagina : paginas) {
            int indice = marcos.indexOf(pagina);
            boolean fallo = indice < 0;
            if (fallo) {
                fallos++;
                if (marcos.size() == capacidad) marcos.remove(0);
                marcos.add(pagina);
            } else if (lru) {
                marcos.remove(indice);
                marcos.add(pagina);
            }
            System.out.printf("%-8d %-8s %s%n", pagina, fallo ? "Fallo" : "Acierto", marcos);
        }
        System.out.println("Fallos: " + fallos);
        return fallos;
    }
}
