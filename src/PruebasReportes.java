import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PruebasReportes {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca(Datos.cargarMateriales(), Datos.cargarPrestamos());
        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());
        Reportes reportesVacios = new Reportes(List.of(), List.of());

        List<Material> filtrados = reportes.porTipoYAnio("Libro", 1960, 1989);
        assertEquals(7, filtrados.size(), "porTipoYAnio cantidad");
        assertEquals("Cien años de soledad", filtrados.getFirst().getTitulo(), "porTipoYAnio orden");

        List<AutorConteo> topAutores = reportes.topAutores(3);
        assertEquals(3, topAutores.size(), "topAutores tamaño");
        assertEquals(new AutorConteo("Gabriel García Márquez", 3), topAutores.get(0), "topAutores 1");
        assertEquals(new AutorConteo("Isabel Allende", 2), topAutores.get(1), "topAutores 2");
        assertEquals(new AutorConteo("Jorge Luis Borges", 2), topAutores.get(2), "topAutores 3");

        Map<Integer, Double> porDecada = reportes.promedioPaginasPorDecada();
        assertEquals(160.0, porDecada.get(1940), "decada 1940");
        assertEquals(320.0, porDecada.get(1950), "decada 1950");
        assertEquals(437.0, porDecada.get(1960), "decada 1960");
        assertEquals(320.25, porDecada.get(1980), "decada 1980");
        assertEquals(92.0, porDecada.get(2020), "decada 2020");

        ResumenDisponibilidad resumen = reportes.resumenDisponibilidad();
        assertEquals(new ResumenDisponibilidad(7, 3, 5, 30.0), resumen, "resumenDisponibilidad");

        List<Material> buscados = reportes.buscar("garcía");
        assertEquals(3, buscados.size(), "buscar garcía");
        assertEquals(0, reportes.buscar("zzzz-no-existe").size(), "buscar sin resultados");

        Optional<Material> masLargo = reportes.masLargo();
        assertTrue(masLargo.isPresent(), "masLargo presente");
        assertEquals("Rayuela", masLargo.get().getTitulo(), "masLargo titulo");
        assertEquals(600, masLargo.get().getPaginas(), "masLargo paginas");
        assertTrue(reportesVacios.masLargo().isEmpty(), "masLargo vacio");

        assertEquals(3692, reportes.totalPaginas(), "totalPaginas");

        List<UsuarioConteo> topUsuarios = reportes.topUsuarios(2);
        assertEquals(new UsuarioConteo("Luis", 3), topUsuarios.get(0), "topUsuarios 1");
        assertEquals(new UsuarioConteo("Marta", 3), topUsuarios.get(1), "topUsuarios 2");

        String catalogoExportado = reportes.exportarReporte();
        assertTrue(catalogoExportado.contains("Cien años de soledad"), "exportarReporte contiene libro");
        assertTrue(catalogoExportado.contains("Revista Semana"), "exportarReporte contiene revista");

     System.out.println("TODAS LAS PRUEBAS PASARON CORRECTAMENTE.");
    }

    private static void assertEquals(Object esperado, Object actual, String nombre) {
        if (!esperado.equals(actual)) {
            throw new AssertionError(nombre + " -> esperado: " + esperado + ", actual: " + actual);
        }
    }

    private static void assertTrue(boolean condicion, String nombre) {
        if (!condicion) {
            throw new AssertionError(nombre + " -> condición falsa");
        }
    }
}