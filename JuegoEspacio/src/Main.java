import javax.swing.JFrame;

public class Main {

    public static void main(String[] args) {

        JFrame ventana = new JFrame();

        ventana.setTitle("Juego Espacio");
        ventana.setSize(800, 600);

        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ventana.setLocationRelativeTo(null);

        GamePanel panel = new GamePanel();

        ventana.setContentPane(panel);

        ventana.setVisible(true);
    }
}
