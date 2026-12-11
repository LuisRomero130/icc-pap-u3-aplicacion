import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

public class Ventana extends JFrame {
    private final Pista pista;
    private final JPanel lienzo;
    private final JLabel estado;
    private static final int IZQ = 65;      // espacio para el nombre
    private static final int SUPERIOR = 35; // donde empieza la carretera
    private static final int CARRIL = 55;   // alto de cada carril
    private Point mouse;

    public Ventana(Pista pista) {
        super("Carrera de Hilos");
        this.pista = pista;
        estado = new JLabel("En carrera...");

        lienzo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };
        lienzo.setBackground(new Color(120, 180, 90)); // pasto
        lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, 300));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = e.getPoint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
                pista.acelerar(null);
            }
        };
        lienzo.addMouseMotionListener(raton);
        lienzo.addMouseListener(raton);
        add(new JScrollPane(lienzo), BorderLayout.CENTER);

        JPanel controles = new JPanel();
        for (String name : new String[] { "A", "B" }) {
            JButton btnClonar = new JButton("Clonar " + name);
            btnClonar.addActionListener(e -> pista.clonar(name));
            controles.add(btnClonar);
        }

        Timer refresco = new Timer(30, null);
        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            actualizarMouse(vista);
            int altura = Math.max(300, SUPERIOR + vista.corredores().size() * CARRIL + 30);
            if (lienzo.getPreferredSize().height != altura) {
                lienzo.setPreferredSize(new Dimension(IZQ + pista.meta() + 65, altura));
                lienzo.revalidate();
            }
            lienzo.repaint();
            if (vista.ganador() != null) {
                estado.setText("Ganador: " + vista.ganador());
                refresco.stop();
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            estado.setText("En carrera...");
            refresco.restart();
            lienzo.repaint();
        });
        controles.add(btnReiniciar);
        controles.add(estado);
        add(controles, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // Rectangulo que ocupa el carrito del carril i cuando esta en la posicion x
    private Rectangle rectAuto(int carril, int x) {
        int y = SUPERIOR + carril * CARRIL + (CARRIL - Pista.ALTO) / 2;
        return new Rectangle(IZQ + x, y, Pista.ANCHO, Pista.ALTO);
    }

    private void dibujar(Graphics g0, Pista.Vista vista) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = vista.corredores().size();
        int metaX = IZQ + pista.meta();
        int altoCarretera = n * CARRIL;

        // Carretera (asfalto)
        g.setColor(new Color(60, 63, 66));
        g.fillRect(IZQ, SUPERIOR, pista.meta(), altoCarretera);

        // Bordes de la carretera
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawLine(IZQ, SUPERIOR + 2, metaX, SUPERIOR + 2);
        g.drawLine(IZQ, SUPERIOR + altoCarretera - 2, metaX, SUPERIOR + altoCarretera - 2);

        // Lineas discontinuas entre carriles
        g.setColor(new Color(240, 220, 80));
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10, new float[] { 14, 12 }, 0));
        for (int i = 1; i < n; i++) {
            int y = SUPERIOR + i * CARRIL;
            g.drawLine(IZQ, y, metaX, y);
        }
        g.setStroke(new BasicStroke(1));

        // Meta a cuadros
        for (int yy = 0; yy < altoCarretera; yy += 5) {
            for (int col = 0; col < 2; col++) {
                g.setColor(((yy / 5) + col) % 2 == 0 ? Color.BLACK : Color.WHITE);
                g.fillRect(metaX + col * 5, SUPERIOR + yy, 5, 5);
            }
        }
        g.setColor(Color.BLACK);
        g.drawString("META", metaX - 8, SUPERIOR - 8);

        // Nombres y carritos
        int i = 0;
        for (Pista.Estado c : vista.corredores()) {
            g.setColor(Color.BLACK);
            g.drawString(c.nombre(), 8, SUPERIOR + i * CARRIL + CARRIL / 2 + 5);
            Rectangle r = rectAuto(i, c.x());
            dibujarAuto(g, r.x, r.y, c.color());
            i++;
        }
        g.dispose();
    }

    // Carrito visto de lado, mirando hacia la derecha
    private void dibujarAuto(Graphics2D g, int x, int y, Color color) {
        int w = Pista.ANCHO;
        int h = Pista.ALTO;

        // Sombra
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(x + 2, y + h - 4, w - 4, 6);

        // Cabina
        g.setColor(color.darker());
        g.fillRoundRect(x + 14, y, 28, 14, 10, 10);
        g.setColor(new Color(175, 220, 245));
        g.fillRoundRect(x + 17, y + 3, 10, 8, 3, 3);
        g.fillRoundRect(x + 29, y + 3, 10, 8, 3, 3);

        // Carroceria
        g.setColor(color);
        g.fillRoundRect(x, y + 8, w, h - 12, 10, 10);
        g.setColor(color.darker().darker());
        g.drawRoundRect(x, y + 8, w, h - 12, 10, 10);

        // Luces
        g.setColor(new Color(255, 240, 150));
        g.fillRect(x + w - 4, y + 12, 4, 5);
        g.setColor(new Color(200, 30, 30));
        g.fillRect(x, y + 12, 3, 5);

        // Ruedas
        int[] ruedas = { x + 8, x + w - 18 };
        for (int rx : ruedas) {
            g.setColor(Color.BLACK);
            g.fillOval(rx, y + h - 10, 10, 10);
            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(rx + 3, y + h - 7, 4, 4);
        }
    }

    // Si el mouse esta sobre un carrito, ese corredor se acelera
    private void actualizarMouse(Pista.Vista vista) {
        String seleccionado = null;
        int i = 0;
        for (Pista.Estado c : vista.corredores()) {
            if (mouse != null && rectAuto(i, c.x()).contains(mouse)) {
                seleccionado = c.nombre();
                break;
            }
            i++;
        }
        pista.acelerar(seleccionado);
    }
}