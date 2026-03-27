import javax.swing.*;

public class App {
    public static void main(String[] args) {

        JFrame janela = new JFrame("Flappy Bird");

        FlappyBird flappybird = new FlappyBird();
        janela.add(flappybird);

        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setResizable(false);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}