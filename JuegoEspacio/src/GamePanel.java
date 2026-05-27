import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import java.util.Random;

public class GamePanel extends JPanel implements KeyListener, ActionListener {

    // Nave
    int x = 400;
    int y = 500;

    // Movimiento
    boolean izquierda = false;
    boolean derecha = false;

    // Bala
    int balaX = -100;
    int balaY = -100;

    boolean disparando = false;

    // Asteroides
    int[] asteroideX = new int[5];
    int[] asteroideY = new int[5];

    Random random = new Random();

    // Power up
    PowerUp power = new PowerUp();

    boolean escudoActivo = false;

    int golpesEscudo = 3;

    // Juego
    int puntos = 0;
    int vidas = 3;

    Timer timer;

    public GamePanel() {

        setFocusable(true);

        addKeyListener(this);

        // Posiciones iniciales asteroides
        for (int i = 0; i < 5; i++) {

            asteroideX[i] = random.nextInt(750);
            asteroideY[i] = random.nextInt(500) - 600;

        }

        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Fondo
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 800, 600);

        // Texto
        g.setColor(Color.WHITE);

        g.setFont(new Font("Arial", Font.BOLD, 20));

        g.drawString("Puntos: " + puntos, 20, 30);
        g.drawString("Vidas: " + vidas, 20, 60);

        // Nave
        int[] naveX = {x, x - 25, x + 25};
        int[] naveY = {y, y + 50, y + 50};

        g.fillPolygon(naveX, naveY, 3);

        // Escudo
        if (escudoActivo) {

            g.setColor(Color.CYAN);

            g.drawOval(x - 40, y - 20, 80, 80);
        }

        // Bala
        g.setColor(Color.WHITE);

        if (disparando) {

            g.fillOval(balaX, balaY, 8, 15);

        }

        // Asteroides
        g.setColor(Color.GRAY);

        for (int i = 0; i < 5; i++) {

            int[] astX = {
                asteroideX[i] + 25,
                asteroideX[i] + 50,
                asteroideX[i] + 40,
                asteroideX[i] + 10,
                asteroideX[i]
            };

            int[] astY = {
                asteroideY[i],
                asteroideY[i] + 15,
                asteroideY[i] + 50,
                asteroideY[i] + 50,
                asteroideY[i] + 20
            };

            g.fillPolygon(astX, astY, 5);
        }

        // Power up estrella
        if (power.activo) {

            g.setColor(Color.YELLOW);

            int[] starX = {
                power.x,
                power.x + 10,
                power.x + 20,
                power.x + 15,
                power.x + 20,
                power.x,
                power.x - 20,
                power.x - 15,
                power.x - 20,
                power.x - 10
            };

            int[] starY = {
                power.y - 20,
                power.y - 5,
                power.y - 5,
                power.y + 5,
                power.y + 20,
                power.y + 10,
                power.y + 20,
                power.y + 5,
                power.y - 5,
                power.y - 5
            };

            g.fillPolygon(starX, starY, 10);
        }

        // Game Over
        if (vidas <= 0) {

            g.setColor(Color.RED);

            g.setFont(new Font("Arial", Font.BOLD, 50));

            g.drawString("GAME OVER", 250, 300);

            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // Movimiento nave
        if (izquierda) {
            x -= 6;
        }

        if (derecha) {
            x += 6;
        }

        // Límites
        if (x < 30) {
            x = 30;
        }

        if (x > 770) {
            x = 770;
        }

        // Bala
        if (disparando) {

            balaY -= 12;

            if (balaY < 0) {

                disparando = false;

            }
        }

        // Asteroides
        for (int i = 0; i < 5; i++) {

            asteroideY[i] += 4;

            // Reinicio
            if (asteroideY[i] > 600) {

                asteroideY[i] = -50;
                asteroideX[i] = random.nextInt(750);

            }

            // Colisión bala
            if (disparando &&
                balaX > asteroideX[i] &&
                balaX < asteroideX[i] + 50 &&
                balaY > asteroideY[i] &&
                balaY < asteroideY[i] + 50) {

                // Guardar posición
                int explosionX = asteroideX[i];
                int explosionY = asteroideY[i];

                disparando = false;

                puntos++;

                // Power up aleatorio
                if (random.nextInt(100) < 50) {

                    power.activo = true;

                    power.x = explosionX;
                    power.y = explosionY;
                }

                // Reiniciar asteroide
                asteroideY[i] = -50;
                asteroideX[i] = random.nextInt(750);
            }

            // Colisión jugador
            if (x + 25 > asteroideX[i] &&
                x - 25 < asteroideX[i] + 50 &&
                y + 50 > asteroideY[i] &&
                y < asteroideY[i] + 50) {

                if (escudoActivo) {

                    golpesEscudo--;

                    if (golpesEscudo <= 0) {

                        escudoActivo = false;
                    }

                } else {

                    vidas--;
                }

                asteroideY[i] = -50;
                asteroideX[i] = random.nextInt(750);
            }
        }

        
        // Movimiento del power up
        if (power.activo) {

            power.y += 3;

        }
        // Recoger power up
        if (power.activo &&
            x > power.x - 30 &&
            x < power.x + 30 &&
            y > power.y - 30 &&
            y < power.y + 30) {

            escudoActivo = true;

            golpesEscudo = 3;

            power.activo = false;
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        // Izquierda
        if (e.getKeyCode() == KeyEvent.VK_A) {

            izquierda = true;

        }

        // Derecha
        if (e.getKeyCode() == KeyEvent.VK_D) {

            derecha = true;

        }

        // Disparo
        if (e.getKeyCode() == KeyEvent.VK_SPACE && !disparando) {

            balaX = x - 4;
            balaY = y;

            disparando = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_A) {

            izquierda = false;

        }

        if (e.getKeyCode() == KeyEvent.VK_D) {

            derecha = false;

        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }
}