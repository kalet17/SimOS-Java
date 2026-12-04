import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.locks.ReentrantLock;

class Concurrencia {
    private static final int HILOS = 10;
    private static final int INCREMENTOS = 1000;
    private static final int ELEMENTOS = 20;

    private static class Contador {
        int valor;
    }

    static void ejecutar() throws InterruptedException {
        System.out.println("\nContador esperado: " + HILOS * INCREMENTOS);
        System.out.println("Sin mutex (carrera provocada): " + contar(false));
        System.out.println("Con mutex: " + contar(true));
        System.out.println("\nProductor–consumidor (capacidad 5, 20 elementos):");
        producirYConsumir();
    }

    private static int contar(boolean protegido) throws InterruptedException {
        Contador contador = new Contador();
        ReentrantLock mutex = new ReentrantLock();
        CyclicBarrier todosLeyeron = new CyclicBarrier(HILOS);
        CyclicBarrier todosEscribieron = new CyclicBarrier(HILOS);
        Thread[] hilos = new Thread[HILOS];

        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = new Thread(() -> {
                for (int paso = 0; paso < INCREMENTOS; paso++) {
                    if (protegido) {
                        mutex.lock();
                        try {
                            contador.valor++;
                        } finally {
                            mutex.unlock();
                        }
                    } else {
                        // Cada ronda fuerza que todos lean el mismo valor antes de escribir.
                        int visto = contador.valor;
                        esperar(todosLeyeron);
                        contador.valor = visto + 1;
                        esperar(todosEscribieron);
                    }
                }
            }, "Contador-" + (i + 1));
            hilos[i].start();
        }
        for (Thread hilo : hilos) hilo.join();
        return contador.valor;
    }

    private static void esperar(CyclicBarrier barrera) {
        try {
            barrera.await();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Demostración interrumpida", error);
        } catch (BrokenBarrierException error) {
            throw new IllegalStateException("No se pudo completar la ronda", error);
        }
    }

    private static void producirYConsumir() throws InterruptedException {
        ArrayBlockingQueue<Integer> buffer = new ArrayBlockingQueue<>(5);
        Thread productor = new Thread(() -> {
            try {
                for (int elemento = 1; elemento <= ELEMENTOS; elemento++) {
                    System.out.printf("%s produce %d%n", Thread.currentThread().getName(), elemento);
                    buffer.put(elemento);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }, "Productor");
        Thread consumidor = new Thread(() -> {
            try {
                for (int i = 0; i < ELEMENTOS; i++) {
                    int elemento = buffer.take();
                    System.out.printf("%s consume %d%n", Thread.currentThread().getName(), elemento);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }, "Consumidor");
        productor.start();
        consumidor.start();
        try {
            productor.join();
            consumidor.join();
        } catch (InterruptedException error) {
            productor.interrupt();
            consumidor.interrupt();
            throw error;
        }
    }
}
