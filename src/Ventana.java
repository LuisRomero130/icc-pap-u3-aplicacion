import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.Timer;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class Ventana extends JFrame{
    private final Pista pista;
    private final JPanel lienzo;

    private final JLabel estado;
    private static final int IZQ= 65;
    private static final int ALTO= 55;

    public Ventana(Pista pista){
        super("Carrera de Hilos");
        this.pista=pista;
        estado= new JLabel();
        lienzo= new JPanel(){
            @Override 
            protectes void paintComponents(Graphics g){
                super.paintComponents(g);
                dibujar(g,pista.vista());
            }

        };
        lienzo.setBackground(Color.WHITE);
        lienzo.setPreferredSize(
            new Dimension(IZQ +pista.meta()+65,300);
        add(new JScrollPane(lienzo), BorderLayout.CENTER);

        JPanel controles= new JPanel();
        controles.add(estado);
        // Frame --> controles
        add(controles, BorderLayout.SOUTH);

        Timer refresco = new Timer(30,null);
        refresco.addActionListener(e->{
            Pista.Vista vista= pista.vista();
            lienzo.repaint();
            if(vista.ganador()!=null){
                estado.setText("Ganador: "+ vista.ganador());
                refresco.stop();
            }

        });
        refresco.start();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

    }
    private void dibujar(Graphics g, Pista.Vista vista){
        int metaX= IZQ + pista.meta();

        g.setColor(Color.BLACK);
        g.drawString("META", metaX-15, 18);
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());

        int y= 35;
        for (Pista.Estado c  : vista.corredores()) {
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(),8,y+19);
            g.drawLine(IZQ, y+35, metaX, y+35);

            g.setColor(c.color());
            g.fillRect(IZQ+ c.x(), y, Pista.LADO, Pista.LADO);
            y += ALTO;
            
        }
    }
    
}
