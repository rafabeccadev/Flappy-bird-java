import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.sound.sampled.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    int larguraBorda = 360;
    int alturaBorda = 640;

    Image birdImage;
    Image backgroundImage;
    Image bottomPipeImage;
    Image topPipeImage;

    int score = 0;

    boolean muted = false;
    float volume = -10.0f; // ajuste do volume

    int birdX = larguraBorda / 8;
    int birdY = alturaBorda / 2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x, y, width, height;
        Image img;

        Bird(Image img) {
            this.x = birdX;
            this.y = birdY;
            this.width = birdWidth;
            this.height = birdHeight;
            this.img = img;
        }
    }

    int pipeWidth = 64;
    int pipeHeight = 512;

    class Pipe {
        int x, y, width, height;
        Image img;
        boolean passed = false;
        boolean isTop;

        Pipe(Image img, boolean isTop) {
            this.x = larguraBorda;
            this.y = 0;
            this.width = pipeWidth;
            this.height = pipeHeight;
            this.img = img;
            this.isTop = isTop;
        }
    }

    Bird bird;
    int velocityX = -4;
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes;

    Timer gameLoop;
    Timer placePipesTimer;

    boolean gameOver = false;

    FlappyBird() {
        setPreferredSize(new Dimension(larguraBorda, alturaBorda));

        setFocusable(true);
        addKeyListener(this);

        backgroundImage = new ImageIcon(getClass().getResource("/flappybirdbg.png")).getImage();
        birdImage = new ImageIcon(getClass().getResource("/flappybird.png")).getImage();
        topPipeImage = new ImageIcon(getClass().getResource("/toppipe.png")).getImage();
        bottomPipeImage = new ImageIcon(getClass().getResource("/bottompipe.png")).getImage();

        bird = new Bird(birdImage);
        pipes = new ArrayList<>();

        placePipesTimer = new Timer(1500, e -> placePipes());
        placePipesTimer.start();

        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();

        requestFocus();
    }

    // 🔊 SOM COM VOLUME
    public void playSound(String file) {
        if (muted) return;

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                getClass().getResource(file)
            );

            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(volume);

            clip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void placePipes() {
        int randomY = (int) (-pipeHeight / 4 - Math.random() * (pipeHeight / 2));

        Pipe topPipe = new Pipe(topPipeImage, true);
        topPipe.y = randomY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImage, false);
        bottomPipe.y = topPipe.y + pipeHeight + 150;
        pipes.add(bottomPipe);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(backgroundImage, 0, 0, larguraBorda, alturaBorda, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        for (Pipe pipe : pipes) {
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        // SCORE
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("SCORE: " + score, 10, 30);

        // MUTE STATUS
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("M: Mute " + (muted ? "ON" : "OFF"), 10, 50);

        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("GAME OVER", 80, 320);

            g.setFont(new Font("Arial", Font.PLAIN, 15));
            g.drawString("Pressione ENTER", 100, 350);
        }
    }

    public void move() {
        if (gameOver) return;

        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0);

        for (Pipe pipe : pipes) {
            pipe.x += velocityX;

            // SCORE correto (só cano de cima)
            if (!pipe.passed && pipe.isTop && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score++;
            }

            if (collision(bird, pipe)) {
                gameOver = true;
                gameLoop.stop();
                placePipesTimer.stop();
            }
        }

        if (bird.y + bird.height >= alturaBorda) {
            gameOver = true;
            gameLoop.stop();
            placePipesTimer.stop();
        }
    }

    public boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -10;
            playSound("/flap.wav"); // 🔊 SOM
        }

        // 🔇 MUTE
        if (e.getKeyCode() == KeyEvent.VK_M) {
            muted = !muted;
        }

        // 🔄 RESET
        if (gameOver && e.getKeyCode() == KeyEvent.VK_ENTER) {
            bird.y = birdY;
            velocityY = 0;
            pipes.clear();
            score = 0;
            gameOver = false;

            placePipesTimer.restart();
            gameLoop.restart();
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
}