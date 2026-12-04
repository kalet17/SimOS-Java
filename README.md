# SimOS en Java

Simulador de Sistemas Operativos con cinco módulos y menú de consola. Requiere un **JDK 17 o posterior**. Usa la biblioteca estándar de Java.

## Ejecutar en VS Code

Abre la carpeta `SimOS-Java` y luego abre una terminal. Si usas PowerShell:

```powershell
cd 'C:\dev\Sistemas Operativos\SimOS-Java'
javac --release 17 -encoding UTF-8 -d out *.java
java -cp out SimOS
```

En Git Bash puedes llegar a la carpeta con `cd '/c/dev/Sistemas Operativos/SimOS-Java'` y ejecutar los mismos comandos de Java. La carpeta `out` contiene los archivos compilados.

## Usuarios de demostración

| Usuario | Contraseña de prueba | Rol | Acceso |
| --- | --- | --- | --- |
| admin | admin123 | Administrador | Módulos 1 a 5 |
| ana | ana123 | Usuario | Módulos 1 a 4 |
| luis | luis123 | Usuario | Módulos 1 a 4 |

Las cuentas ficticias se cargan de `usuarios.properties` al iniciar el programa. Para agregar una cuenta, escribe dos líneas, por ejemplo `maria.clave=demo123` y `maria.rol=Usuario`, y vuelve a iniciar SimOS. El rol Usuario ve el menú completo, pero el acceso al módulo 5 queda bloqueado y se registra en la bitácora.

## Casos obligatorios

| Módulo | Cómo probarlo | Resultado |
| --- | --- | --- |
| 1. CPU | Entra como admin, elige módulo 1, caso 1 y quantum 3. | Espera promedio FCFS 11,00 y Round Robin 14,20. |
| 2. Concurrencia | Elige módulo 2. | 10 hilos por 1.000 incrementos. La carrera provocada da 1.000 y con mutex da 10.000. El buffer de 5 posiciones entrega los elementos 1 a 20. |
| 3. Memoria | Elige módulo 3 y caso 1. | Con 3 marcos, 15 fallos FIFO y 12 LRU. Con 4, 10 FIFO y 8 LRU. |
| 4. Disco | Elige módulo 4 y caso 1. | FCFS 825, SSTF 290 y SCAN 318 cilindros. |
| 5. Seguridad | Cierra sesión con 0 y vuelve a ejecutar. Entra como ana e intenta abrir el módulo 5. Luego entra como admin y abre el módulo 5. | El menú bloquea a ana y la bitácora muestra `ana | Acceso al módulo 5 | DENEGADA`. |

Los módulos 1, 3 y 4 también aceptan datos propios. El programa crea `bitacora.txt` en el directorio desde el que lo ejecutas.

## Cómo explicar el código

- **SimOS.java** abre la sesión, presenta el menú y verifica el permiso antes de llamar al módulo.
- **Cpu.java** usa un reloj simulado. FCFS ejecuta por orden de llegada. Round Robin usa una cola de procesos listos y encola las nuevas llegadas antes de devolver a la cola un proceso que agotó su turno. Retorno = finalización − llegada. Espera = retorno − ráfaga. Por ejemplo, P2 en FCFS finaliza en 12, retorna en 11 y espera 7.
- **Concurrencia.java** usa `Thread` para ejecutar los trabajadores. En la primera prueba, las barreras fuerzan que todos lean el mismo valor antes de escribir. Así se pueden observar incrementos perdidos de manera reproducible. En la segunda, `ReentrantLock` protege cada incremento completo. El productor usa `put` y el consumidor usa `take` en una `ArrayBlockingQueue`. Si el buffer está lleno, `put` espera. Si está vacío, `take` espera.
- **Memoria.java** guarda las páginas residentes en una lista. FIFO conserva el orden de entrada. LRU mueve al final la página usada. El primer elemento es el candidato a reemplazo. Con tres marcos y las primeras cinco referencias 7, 0, 1, 2, 0, ambos algoritmos tienen cuatro fallos y un acierto. La lista se muestra en orden de reemplazo.
- **Disco.java** suma la diferencia absoluta entre posiciones sucesivas. FCFS conserva el orden original y SSTF busca la solicitud más cercana, con orden de llegada como desempate. SCAN llega al extremo antes de invertir la dirección si quedan solicitudes del otro lado. En el caso del profesor, SCAN recorre 70 → 199 → 10 y suma 129 + 189 = 318.
- **Seguridad.java** valida usuario y contraseña, consulta los permisos del rol y registra fecha, hora, usuario, acción y resultado.

Para justificar Java en la propuesta, pueden mencionar el uso de `Thread`, `ReentrantLock` y `ArrayBlockingQueue` para concurrencia. Java también ofrece `Socket` y `ServerSocket` si más adelante trabajan el modo distribuido. En el informe indiquen que usaron IA como apoyo para generar esta primera versión y detallen qué código revisaron, probaron o modificaron.
