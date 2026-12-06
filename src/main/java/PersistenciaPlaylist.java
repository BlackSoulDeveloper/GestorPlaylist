import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/** Guarda y recupera los datos de la playlist en el directorio del proyecto. */
public class PersistenciaPlaylist {
    private final Path raiz = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
    private final Path archivoDatos = raiz.resolve("data").resolve("playlist.tsv");

    public void prepararCarpetas() throws IOException {
        Files.createDirectories(raiz.resolve("musica"));
        Files.createDirectories(raiz.resolve("portadas"));
        Files.createDirectories(archivoDatos.getParent());
    }

    public void cargarEn(ListaReproduccion playlist) throws IOException {
        if (!Files.exists(archivoDatos)) return;
        for (String linea : Files.readAllLines(archivoDatos, StandardCharsets.UTF_8)) {
            if (linea.isBlank()) continue;
            try {
                String[] campos = linea.split("\\t", -1);
                if (campos.length != 6) continue;
                int id = Integer.parseInt(campos[0]);
                String titulo = decodificar(campos[1]);
                String artista = decodificar(campos[2]);
                int duracion = Integer.parseInt(campos[3]);
                String audio = resolverRuta(decodificar(campos[4]));
                String imagen = resolverRuta(decodificar(campos[5]));
                playlist.agregarAlFinal(new Cancion(id, titulo, artista, duracion, audio, imagen));
            } catch (IllegalArgumentException ex) {
                // Omite registros dañados sin impedir que se carguen las demás canciones.
            }
        }
    }

    public void guardar(ListaReproduccion playlist) throws IOException {
        prepararCarpetas();
        StringBuilder contenido = new StringBuilder();
        for (Cancion cancion : playlist.obtenerCanciones()) {
            contenido.append(cancion.getId()).append('\t')
                    .append(codificar(cancion.getTitulo())).append('\t')
                    .append(codificar(cancion.getArtista())).append('\t')
                    .append(cancion.getDuracionSegundos()).append('\t')
                    .append(codificar(guardarRuta(cancion.getRutaArchivo()))).append('\t')
                    .append(codificar(guardarRuta(cancion.getRutaImagen()))).append('\n');
        }
        Files.writeString(archivoDatos, contenido, StandardCharsets.UTF_8);
    }

    public Path carpetaMusica() { return raiz.resolve("musica"); }
    public Path carpetaPortadas() { return raiz.resolve("portadas"); }

    private String guardarRuta(String ruta) {
        if (ruta == null || ruta.isBlank()) return "";
        Path archivo = Path.of(ruta).toAbsolutePath().normalize();
        if (archivo.startsWith(raiz)) return raiz.relativize(archivo).toString();
        return archivo.toString();
    }

    private String resolverRuta(String rutaGuardada) {
        if (rutaGuardada == null || rutaGuardada.isBlank()) return null;
        Path ruta = Path.of(rutaGuardada);
        if (!ruta.isAbsolute()) ruta = raiz.resolve(ruta);
        return ruta.normalize().toString();
    }

    private String codificar(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        return Base64.getUrlEncoder().withoutPadding().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    private String decodificar(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        return new String(Base64.getUrlDecoder().decode(texto), StandardCharsets.UTF_8);
    }
}