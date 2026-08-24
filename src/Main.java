import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class Main extends JPanel implements ActionListener {
    private Timer timer;
    private int playerX = 230;
    private int playerY = 510;
    private boolean leftPressed = false;
    private boolean rightPressed = false;

    private ArrayList<Rectangle> bullets = new ArrayList<>();
    private ArrayList<Alien> aliens = new ArrayList<>();
    private ArrayList<Point> stars = new ArrayList<>();
    private int alienDirection = 1;

    private int score = 0;
    private int lives = 3;
    private boolean gameOver = false;
    private Random random = new Random();

    // Classe interna para gerenciar o tipo/cor do alienígena
    private static class Alien {
        Rectangle rect;
        int type; // 0: Topo, 1: Meio, 2: Baixo
        Alien(int x, int y, int type) {
            this.rect = new Rectangle(x, y, 32, 24);
            this.type = type;
        }
    }

    public Main() {
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new TAdapter());

        // Gera estrelas de fundo fixas
        for (int i = 0; i < 50; i++) {
            stars.add(new Point(random.nextInt(480), random.nextInt(600)));
        }

        initGame();

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    private void initGame() {
        aliens.clear();
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 8; col++) {
                int type = (row == 0) ? 0 : (row < 3 ? 1 : 2);
                aliens.add(new Alien(40 + col * 52, 60 + row * 40, type));
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Ativa suavização para deixar o visual mais limpo
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Desenha o Fundo Estrelado (Estilo Arcade)
        g2d.setColor(Color.WHITE);
        for (Point star : stars) {
            g2d.fillRect(star.x, star.y, 2, 2);
        }

        // HUD / Placar
        g2d.setColor(Color.GREEN);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2d.drawString("SCORE: " + score, 20, 30);
        g2d.drawString("LIVES: " + lives, 380, 30);

        // Linha divisória inferior
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawLine(0, 560, 500, 560);

        if (gameOver) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Monospaced", Font.BOLD, 32));
            g2d.drawString("GAME OVER", 140, 280);
            g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
            g2d.drawString("Pressione R para Reiniciar", 145, 320);
            return;
        }

        // Desenha a Nave do Jogador (Estilo Retrô Pixelado detalhado)
        g2d.setColor(new Color(0, 255, 128));
        g2d.fillRect(playerX + 16, playerY, 8, 8); // Bico superior
        g2d.fillRect(playerX + 8, playerY + 8, 24, 8); // Corpo central
        g2d.fillRect(playerX, playerY + 16, 40, 6); // Base das asas
        // Detalhe do motor (fogo piscando)
        g2d.setColor(Color.ORANGE);
        g2d.fillRect(playerX + 10, playerY + 22, 6, 4);
        g2d.fillRect(playerX + 24, playerY + 22, 6, 4);

        // Desenha os Tiros
        g2d.setColor(Color.YELLOW);
        for (Rectangle bullet : bullets) {
            g2d.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
        }

        // Desenha os Aliens com formatos customizados por tipo
        for (Alien alien : aliens) {
            if (alien.type == 0) {
                g2d.setColor(new Color(255, 50, 50)); // Chefe Vermelho
                g2d.fillRect(alien.rect.x + 8, alien.rect.y, 16, 6);
                g2d.fillRect(alien.rect.x + 4, alien.rect.y + 6, 24, 12);
                g2d.fillRect(alien.rect.x, alien.rect.y + 18, 8, 6);
                g2d.fillRect(alien.rect.x + 24, alien.rect.y + 18, 8, 6);
            } else if (alien.type == 1) {
                g2d.setColor(new Color(255, 165, 0)); // Médio Laranja
                g2d.fillRect(alien.rect.x + 4, alien.rect.y, 24, 6);
                g2d.fillRect(alien.rect.x, alien.rect.y + 6, 32, 10);
                g2d.fillRect(alien.rect.x + 4, alien.rect.y + 16, 8, 8);
                g2d.fillRect(alien.rect.x + 20, alien.rect.y + 16, 8, 8);
            } else {
                g2d.setColor(new Color(0, 191, 255)); // Soldado Azul
                g2d.fillRect(alien.rect.x + 6, alien.rect.y, 20, 8);
                g2d.fillRect(alien.rect.x + 2, alien.rect.y + 8, 28, 8);
                g2d.fillRect(alien.rect.x, alien.rect.y + 16, 32, 6);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) {
            repaint();
            return;
        }

        // Movimento do Jogador
        if (leftPressed && playerX > 10) {
            playerX -= 6;
        }
        if (rightPressed && playerX < getWidth() - 50) {
            playerX += 6;
        }

        // Movimento dos Tiros
        Iterator<Rectangle> bIter = bullets.iterator();
        while (bIter.hasNext()) {
            Rectangle bullet = bIter.next();
            bullet.y -= 10;
            if (bullet.y < 0) {
                bIter.remove();
            }
        }

        // Movimento e Lógica dos Aliens
        boolean changeDirection = false;
        for (Alien alien : aliens) {
            alien.rect.x += alienDirection * 2;
            if (alien.rect.x <= 15 || alien.rect.x >= getWidth() - 45) {
                changeDirection = true;
            }
            // Se algum alien chegar perto da nave, game over
            if (alien.rect.y >= 480) {
                gameOver = true;
            }
        }

        if (changeDirection) {
            alienDirection *= -1;
            for (Alien alien : aliens) {
                alien.rect.y += 12; // Descem ao tocar na borda
            }
        }

        // Colisão: Tiro vs Alien
        Iterator<Rectangle> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Rectangle bullet = bulletIterator.next();
            Iterator<Alien> alienIterator = aliens.iterator();
            boolean bulletRemoved = false;
            while (alienIterator.hasNext()) {
                Alien alien = alienIterator.next();
                if (bullet.intersects(alien.rect)) {
                    bulletIterator.remove();
                    alienIterator.remove();
                    score += (alien.type + 1) * 100;
                    bulletRemoved = true;
                    break;
                }
            }
            if (bulletRemoved) continue;
        }

        // Se todos os aliens forem eliminados, recria a horda mais rápida!
        if (aliens.isEmpty()) {
            initGame();
        }

        repaint();
    }

    private class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_LEFT) {
                leftPressed = true;
            }
            if (key == KeyEvent.VK_RIGHT) {
                rightPressed = true;
            }
            if (key == KeyEvent.VK_SPACE) {
                if (!gameOver) {
                    // Cria tiro duplo saindo da ponta da nave
                    bullets.add(new Rectangle(playerX + 18, playerY - 6, 4, 12));
                }
            }
            if (key == KeyEvent.VK_R && gameOver) {
                gameOver = false;
                score = 0;
                lives = 3;
                playerX = 230;
                initGame();
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_LEFT) {
                leftPressed = false;
            }
            if (key == KeyEvent.VK_RIGHT) {
                rightPressed = false;
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Cosmic Defense - Retro Arcade");
        Main game = new Main();
        frame.add(game);
        frame.setSize(500, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}