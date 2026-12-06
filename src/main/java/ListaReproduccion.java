import java.util.ArrayList;
import java.util.List;

/** Lista enlazada simple que conserva referencias a cabeza y cola. */
public class ListaReproduccion {
    private Nodo cabeza;
    private Nodo cola;
    private Nodo actual;
    private int tamanio;

    public boolean estaVacia() { return cabeza == null; }
    public int getTamanio() { return tamanio; }

    /** Devuelve una copia en orden para que la interfaz pueda mostrar la lista. */
    public List<Cancion> obtenerCanciones() {
        List<Cancion> canciones = new ArrayList<>();
        for (Nodo nodo = cabeza; nodo != null; nodo = nodo.siguiente)
            canciones.add(nodo.cancion);
        return canciones;
    }

    public boolean agregarAlFinal(Cancion cancion) {
        if (buscarPorId(cancion.getId()) != null) return false;
        Nodo nuevo = new Nodo(cancion);
        if (estaVacia()) {
            cabeza = cola = actual = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamanio++;
        return true;
    }

    public boolean agregarAlInicio(Cancion cancion) {
        if (buscarPorId(cancion.getId()) != null) return false;
        Nodo nuevo = new Nodo(cancion);
        if (estaVacia()) {
            cabeza = cola = actual = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        }
        tamanio++;
        return true;
    }

    /** Inserta inmediatamente después de la canción con el id indicado. */
    public boolean insertarDespuesDe(int idReferencia, Cancion cancion) {
        if (buscarPorId(cancion.getId()) != null) return false;
        Nodo referencia = buscarNodoPorId(idReferencia);
        if (referencia == null) return false;
        Nodo nuevo = new Nodo(cancion);
        nuevo.siguiente = referencia.siguiente;
        referencia.siguiente = nuevo;
        if (cola == referencia) cola = nuevo;
        tamanio++;
        if (actual == null) actual = cabeza;
        return true;
    }

    public Cancion buscarPorId(int id) {
        Nodo nodo = buscarNodoPorId(id);
        return nodo == null ? null : nodo.cancion;
    }

    private Nodo buscarNodoPorId(int id) {
        for (Nodo nodo = cabeza; nodo != null; nodo = nodo.siguiente)
            if (nodo.cancion.getId() == id) return nodo;
        return null;
    }

    /** Posiciones numeradas desde 1; búsqueda parcial y sin distinguir mayúsculas. */
    public List<String> buscar(String consulta) {
        List<String> resultados = new ArrayList<>();
        if (consulta == null || consulta.isBlank()) return resultados;
        String texto = consulta.trim().toLowerCase();
        int posicion = 1;
        for (Nodo nodo = cabeza; nodo != null; nodo = nodo.siguiente, posicion++) {
            Cancion c = nodo.cancion;
            if (c.getTitulo().toLowerCase().contains(texto)
                    || c.getArtista().toLowerCase().contains(texto))
                resultados.add("Posición " + posicion + ": " + c);
        }
        return resultados;
    }

    public boolean actualizar(int id, String titulo, String artista, int duracionSegundos) {
        Cancion cancion = buscarPorId(id);
        if (cancion == null) return false;
        cancion.actualizar(titulo, artista, duracionSegundos);
        return true;
    }

    public boolean actualizar(int id, String titulo, String artista, int duracionSegundos, String rutaArchivo) {
        Cancion cancion = buscarPorId(id);
        if (cancion == null) return false;
        cancion.actualizar(titulo, artista, duracionSegundos, rutaArchivo);
        return true;
    }

    public boolean actualizar(int id, String titulo, String artista, int duracionSegundos,
                              String rutaArchivo, String rutaImagen) {
        Cancion cancion = buscarPorId(id);
        if (cancion == null) return false;
        cancion.actualizar(titulo, artista, duracionSegundos, rutaArchivo, rutaImagen);
        return true;
    }

    public boolean eliminarPorId(int id) {
        Nodo anterior = null;
        Nodo nodo = cabeza;
        while (nodo != null && nodo.cancion.getId() != id) {
            anterior = nodo;
            nodo = nodo.siguiente;
        }
        if (nodo == null) return false;
        quitarNodo(anterior, nodo);
        return true;
    }

    /** Elimina la primera coincidencia exacta del título (sin distinguir mayúsculas). */
    public boolean eliminarPorTitulo(String titulo) {
        if (titulo == null) return false;
        Nodo anterior = null;
        Nodo nodo = cabeza;
        while (nodo != null && !nodo.cancion.getTitulo().equalsIgnoreCase(titulo.trim())) {
            anterior = nodo;
            nodo = nodo.siguiente;
        }
        if (nodo == null) return false;
        quitarNodo(anterior, nodo);
        return true;
    }

    private void quitarNodo(Nodo anterior, Nodo nodo) {
        Nodo sucesor = nodo.siguiente;
        if (anterior == null) cabeza = sucesor;
        else anterior.siguiente = sucesor;
        if (nodo == cola) cola = anterior;
        if (nodo == actual) actual = sucesor != null ? sucesor : cabeza;
        tamanio--;
        if (tamanio == 0) cabeza = cola = actual = null;
    }

    /** Devuelve y selecciona la siguiente canción; al llegar al final vuelve a cabeza. */
    public Cancion avanzarSiguiente() {
        if (estaVacia()) return null;
        if (actual.siguiente != null) actual = actual.siguiente;
        else actual = cabeza;
        return actual.cancion;
    }

    public Cancion getCancionActual() { return actual == null ? null : actual.cancion; }

    /** Cambia la canción actual a la canción identificada, si existe. */
    public boolean seleccionarPorId(int id) {
        Nodo nodo = buscarNodoPorId(id);
        if (nodo == null) return false;
        actual = nodo;
        return true;
    }

    public long duracionTotalSegundos() {
        long total = 0;
        for (Nodo nodo = cabeza; nodo != null; nodo = nodo.siguiente)
            total += nodo.cancion.getDuracionSegundos();
        return total;
    }

    public void mostrar() {
        if (estaVacia()) {
            System.out.println("La playlist está vacía.");
            return;
        }
        int posicion = 1;
        for (Nodo nodo = cabeza; nodo != null; nodo = nodo.siguiente, posicion++) {
            String marca = nodo == actual ? "  ▶ actual" : "";
            System.out.println(posicion + ". " + nodo.cancion + marca);
        }
    }
}
