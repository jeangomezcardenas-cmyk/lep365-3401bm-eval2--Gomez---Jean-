import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca(Datos.cargarMateriales(), Datos.cargarPrestamos());
        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());

        int opcion;
        do {
            System.out.println("==== REPORTES BIBLIOTECA LEP365 ====");
            System.out.println("1. Filtrar por tipo y rango de años");
            System.out.println("2. Top autores (libros)");
            System.out.println("3. Promedio de páginas por década");
            System.out.println("4. Resumen de disponibilidad");
            System.out.println("5. Buscar por título o autor");
            System.out.println("6. Material más largo y total de páginas");
            System.out.println("7. Top usuarios con más préstamos");
            System.out.println("8. Exportar catálogo completo");
            System.out.println("0. Salir");
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> {
                    String tipo = leerTexto("Tipo (Libro/Revista): ");
                    int desde = leerEntero("Año desde: ");
                    int hasta = leerEntero("Año hasta: ");
                    List<Material> lista = reportes.porTipoYAnio(tipo, desde, hasta);
                    lista.forEach(m -> System.out.println(m.ficha()));
                    System.out.printf("Total encontrados: %d%n", lista.size());
                }
                case 2 -> {
                    int n = leerEntero("Cantidad de autores (n): ");
                    reportes.topAutores(n)
                            .forEach(a -> System.out.printf("%s: %d%n", a.autor(), a.cantidad()));
                }
                case 3 -> {
                    Map<Integer, Double> mapa = reportes.promedioPaginasPorDecada();
                    mapa.forEach((decada, promedio) ->
                            System.out.printf("Década %d: %.2f páginas%n", decada, promedio));
                }
                case 4 -> {
                    ResumenDisponibilidad r = reportes.resumenDisponibilidad();
                    System.out.printf("Disponibles: %d | Prestados: %d | No prestables: %d | %.1f%% prestados%n",
                            r.disponibles(), r.prestados(), r.noPrestables(), r.porcentajePrestados());
                }
                case 5 -> {
                    String texto = leerTexto("Texto a buscar: ");
                    List<Material> encontrados = reportes.buscar(texto);
                    if (encontrados.isEmpty()) {
                        System.out.println("Sin coincidencias.");
                    } else {
                        encontrados.forEach(m -> System.out.println(m.ficha()));
                    }
                }
                case 6 -> {
                    reportes.masLargo().ifPresentOrElse(
                            m -> System.out.printf("Más largo: %s (%d páginas)%n", m.getTitulo(), m.getPaginas()),
                            () -> System.out.println("No hay materiales.")
                    );
                    System.out.printf("Total de páginas en la biblioteca: %d%n", reportes.totalPaginas());
                }
                case 7 -> {
                    int n = leerEntero("Cantidad de usuarios (n): ");
                    reportes.topUsuarios(n)
                            .forEach(u -> System.out.printf("%s: %d préstamos%n", u.usuario(), u.cantidad()));
                }
                case 8 -> System.out.println(reportes.exportarReporte());
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida.");
            }
            System.out.println();
        } while (opcion != 0);
        scanner.close();
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero.");
            }
        }
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo no puede quedar vacío.");
        }
    }
}