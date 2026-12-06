import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import javax.swing.SwingUtilities;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reproducción MP3 en un hilo separado para no congelar la interfaz Swing. */
public class ReproductorAudio {
    private volatile Player reproductor;
    private volatile Thread hilo;

    public synchronized void reproducir(String ruta, Runnable alTerminar, java.util.function.Consumer<String> alFallar) {
        detener();
        Path archivo = Path.of(ruta);
        if (!Files.isRegularFile(archivo)) {
            alFallar.accept("No se encuentra el archivo: " + ruta);
            return;
        }
        hilo = new Thread(() -> {
            try (FileInputStream entrada = new FileInputStream(archivo.toFile())) {
                Player nuevo = new Player(entrada);
                reproductor = nuevo;
                nuevo.play();
            } catch (IOException | JavaLayerException ex) {
                SwingUtilities.invokeLater(() -> alFallar.accept("No se pudo reproducir el MP3: " + ex.getMessage()));
            } finally {
                reproductor = null;
                SwingUtilities.invokeLater(alTerminar);
            }
        }, "reproductor-mp3");
        hilo.setDaemon(true);
        hilo.start();
    }

    public synchronized void detener() {
        Player activo = reproductor;
        if (activo != null) activo.close();
        Thread proceso = hilo;
        if (proceso != null) proceso.interrupt();
        reproductor = null;
        hilo = null;
    }

    public boolean estaReproduciendo() {
        Thread proceso = hilo;
        return proceso != null && proceso.isAlive();
    }
}