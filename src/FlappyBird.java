// importing essential utilities
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

//aspects for the game is presented such as detectign key press
public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    // size of board of game
    int boardWidth = 360;
    int boardHeight = 640;

    //storing the game pictures
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    //where the bird will be postitioned when game is launched and size of bird
    int birdX = boardWidth/8;
    int birdY = boardHeight/2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x = birdX; // horizantal location
        int y = birdY; // vertical location
        int width = birdWidth;
        int height = birdHeight;
        Image img; // the bird image
        // giving the image ot bird
        Bird(Image img) {
            this.img = img;
        }
    }

    //pipe dimensions
    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64;  
    int pipeHeight = 512;
    
    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false; //checks if bird has crossed the pipe
        // giving image of pipe
        Pipe(Image img) {
            this.img = img;
        }
    }

    // creation for bird
    Bird bird;
    int velocityX = -4; //moves pipe towards left
    int velocityY = 0; //move the bird up or down
    int gravity = 1; // self explanatory

    ArrayList<Pipe> pipes;
    // ensuring that pipes don't spawn in the same location
    Random random = new Random();
    // how fast they will spawn in and where
    Timer gameLoop;
    Timer placePipeTimer;
    // game menu after loss
    boolean gameOver = false;
    double score = 0;

    FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        // allows the game to read keyboard inputs
        setFocusable(true);
        addKeyListener(this);

        //loading images
        backgroundImg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();

        
        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        //creating pipes every 1.5 seconds
        placePipeTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
              placePipes();
            }
        });
        placePipeTimer.start();
        
		gameLoop = new Timer(1000/60, this); // frame rate
        gameLoop.start();
	}
    
    void placePipes() {
        // giving the top pipe some random height
        int randomPipeY = (int) (pipeY - pipeHeight/4 - Math.random()*(pipeHeight/2));
        // ensuring that the same space exists between top and bottom pipes thorughout game
        int openingSpace = boardHeight/4;
        // create top
        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);
        // create bottom
        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y  + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }
    
    
    public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}

	public void draw(Graphics g) {
        //drawing background
        g.drawImage(backgroundImg, 0, 0, this.boardWidth, this.boardHeight, null);

        //drawing bird
        g.drawImage(birdImg, bird.x, bird.y, bird.width, bird.height, null);

        //drawing pipe
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        //drawing the score
        g.setColor(Color.white);

        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf((int) score), 10, 35);
        }
        else {
            g.drawString(String.valueOf((int) score), 10, 35);
        }
        
	}

    public void move() {
        //puts force of gravity on bird
        velocityY += gravity;
        bird.y += velocityY;
        // prevents bird from going above the screen
        bird.y = Math.max(bird.y, 0);

        // checks for collision with pipe
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;
            // increasing the score when the bird goes past a pipe (it is .5 because it goes thru 2)
            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                score += 0.5; 
                pipe.passed = true;
            }
            // placing text for game over if bird comes in contact with pipe
            if (collision(bird, pipe)) {
                gameOver = true;
            }
        }
        // putting game over if bird goess below screen
        if (bird.y > boardHeight) {
            gameOver = true;
        }
    }
    // code for if pipe touches bird
    boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width &&   
               a.x + a.width > b.x &&   
               a.y < b.y + b.height &&  
               a.y + a.height > b.y;    
    }

    @Override
    public void actionPerformed(ActionEvent e) { //called every x milliseconds by gameLoop timer
        move(); // updates the positions for bird and pipe
        repaint();  // redraws screen to match that
        if (gameOver) {
            placePipeTimer.stop();
            gameLoop.stop();
        }
    }  
    // game starts when key is pressed
    @Override
    public void keyPressed(KeyEvent e) {
        // code for setting jump key as spacebar
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            // making the bird jump
            velocityY = -9;

            if (gameOver) {
                // segment for pressing key if game over
                bird.y = birdY;
                velocityY = 0;
                pipes.clear();
                gameOver = false;
                score = 0;
                gameLoop.start();
                placePipeTimer.start();
            }
        }
    }
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}