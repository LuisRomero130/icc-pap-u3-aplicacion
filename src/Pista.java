import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class Pista {

    public static final int ANCHO = 56; // largo del carrito
    public static final int ALTO = 28;  // alto del carrito

    private final int meta;
    private final List<Corredor> base;      // corredores originales
    private final List<Corredor> corredores; // originales + clones
    private final HashSet<HiloCorredor> procesos;
    private String ganador;
    private boolean iniciada;
    private int secuencia;
    private boolean alterno;

    public Pista(int meta) {
        this.meta = meta;
        base = new ArrayList<>();
        corredores = new ArrayList<>();
        procesos = new HashSet<>();
    }

    public int meta() {
        return meta;
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("Carrera iniciada");
        }
        base.add(c);
        corredores.add(c);
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }
        iniciada = true;
        for (Corredor c : corredores) {
            lanzar(c);
        }
    }

    private void lanzar(Corredor c) {
        HiloCorredor hilo = new HiloCorredor(this, c);
        procesos.add(hilo);
        hilo.start();
    }

    public synchronized boolean avanzar(Corredor c) {
        // Si el hilo ya no esta registrado (carrera reiniciada) o ya hay ganador, se detiene
        if (ganador != null || !procesos.contains(Thread.currentThread())) {
            return false;
        }
        c.x = Math.min(meta - ANCHO, c.x + c.paso());
        if (c.x + ANCHO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color) {
    }

    public record Vista(List<Estado> corredores, String ganador) {
    }

    public synchronized Vista vista() {
        return new Vista(
                corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(),
                ganador);
    }

    // Patron Prototype: crea un corredor nuevo a partir de uno en marcha
    public synchronized void clonar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                Corredor clon = c.copiar(nombre + " - " + (++secuencia));
                corredores.add(clon);
                lanzar(clon);
                return;
            }
        }
    }

    // Patron Decorator: acelera solo al corredor indicado (null = ninguno)
    public synchronized void acelerar(String nombre) {
        for (Corredor corredor : corredores) {
            corredor.acelerar(ganador == null && corredor.nombre.equals(nombre));
        }
    }

       public synchronized void reiniciar() {
        for (HiloCorredor h : procesos) {
            h.interrupt();
        }
        procesos.clear();
        corredores.clear();
        corredores.addAll(base);

        alterno = !alterno;
        Color[] paleta = alterno
                ? new Color[] { Color.BLUE, Color.YELLOW }
                : new Color[] { Color.RED, Color.GREEN };
        int i = 0;
        for (Corredor c : corredores) {
            c.x = 0;
            c.acelerar(false);
            c.color = paleta[i++ % paleta.length];
        }
        ganador = null;
        secuencia = 0;
        iniciada = false;
        iniciar();
    }
}