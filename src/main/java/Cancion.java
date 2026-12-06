/** Representa una canción de la playlist. */
public class Cancion {
    private final int id;
    private String titulo;
    private String artista;
    private int duracionSegundos;
    private String rutaArchivo;
    private String rutaImagen;

    public Cancion(int id, String titulo, String artista, int duracionSegundos) {
        this(id, titulo, artista, duracionSegundos, null);
    }

    public Cancion(int id, String titulo, String artista, int duracionSegundos, String rutaArchivo) {
        this(id, titulo, artista, duracionSegundos, rutaArchivo, null);
    }

    public Cancion(int id, String titulo, String artista, int duracionSegundos, String rutaArchivo, String rutaImagen) {
        if (id <= 0) throw new IllegalArgumentException("El id debe ser positivo.");
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("El título es obligatorio.");
        if (artista == null || artista.isBlank()) throw new IllegalArgumentException("El artista es obligatorio.");
        if (duracionSegundos <= 0) throw new IllegalArgumentException("La duración debe ser positiva.");
        this.id = id;
        this.titulo = titulo.trim();
        this.artista = artista.trim();
        this.duracionSegundos = duracionSegundos;
        this.rutaArchivo = rutaArchivo == null || rutaArchivo.isBlank() ? null : rutaArchivo;
        this.rutaImagen = rutaImagen == null || rutaImagen.isBlank() ? null : rutaImagen;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }
    public int getDuracionSegundos() { return duracionSegundos; }
    public String getRutaArchivo() { return rutaArchivo; }
    public String getRutaImagen() { return rutaImagen; }

    public void actualizar(String titulo, String artista, int duracionSegundos) {
        actualizar(titulo, artista, duracionSegundos, rutaArchivo);
    }

    public void actualizar(String titulo, String artista, int duracionSegundos, String rutaArchivo) {
        actualizar(titulo, artista, duracionSegundos, rutaArchivo, rutaImagen);
    }

    public void actualizar(String titulo, String artista, int duracionSegundos, String rutaArchivo, String rutaImagen) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("El título es obligatorio.");
        if (artista == null || artista.isBlank()) throw new IllegalArgumentException("El artista es obligatorio.");
        if (duracionSegundos <= 0) throw new IllegalArgumentException("La duración debe ser positiva.");
        this.titulo = titulo.trim();
        this.artista = artista.trim();
        this.duracionSegundos = duracionSegundos;
        this.rutaArchivo = rutaArchivo == null || rutaArchivo.isBlank() ? null : rutaArchivo;
        this.rutaImagen = rutaImagen == null || rutaImagen.isBlank() ? null : rutaImagen;
    }

    @Override
    public String toString() {
        int minutos = duracionSegundos / 60;
        int segundos = duracionSegundos % 60;
        return "[" + id + "] " + titulo + " — " + artista
                + " (" + minutos + ":" + String.format("%02d", segundos) + ")";
    }
}
