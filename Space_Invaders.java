import java.awt.*;
import java.awt.event.*;
import  java.util.ArrayList;
import java.util.Optional;
import java.util.Random;
import javax.swing.*;

public class Space_Invaders extends JPanel implements ActionListener, KeyListener {
    class Block {
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean alive = true;
        boolean used = false;

        Block(int x, int y, int width, int height, Image img){
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;

        }
    }
    //board
    int tileSize = 32;
    int rows = 16;
    int columns = 16;
    int boardWidth = tileSize * columns;
    int boardHeight = tileSize * rows;

    Image ShipImg;
    Image alienWhiteImg;
    Image  alienCyanImg;
    Image alienMagentaImg;
    Image alienYellowImg;
    ArrayList<Image> alienImgArray;

    //ship
    int ShipWidth = tileSize*2; // 64px
    int ShipHeight = tileSize; // 32px
    int ShipVelocityX = tileSize;
    int ShipX = tileSize*columns/2 - tileSize;
    int ShipY = boardHeight - tileSize*3;
    Block Ship;

    //aliens
    ArrayList<Block> alienArray;
    int alienWidth = tileSize*2;
    int alienHeight = tileSize;
    int alienX = tileSize;
    int alienY = tileSize;
    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0;//number of aliens to defeat
    int alienVelocityX = 1; //alien moving speed

    //bullets
    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize/8;
    int bulletHeight = tileSize/2;
    int bulletVelocityY = -10;

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;


    Space_Invaders(){
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        //load images
        ShipImg = new ImageIcon(getClass().getResource("./rocket.png")).getImage();
        alienWhiteImg = new ImageIcon(getClass().getResource("./alien.png")).getImage();
        alienCyanImg = new ImageIcon(getClass().getResource("./alien-cyan.png")).getImage();
        alienMagentaImg = new ImageIcon(getClass().getResource("./alien-magenta.png")).getImage();
        alienYellowImg = new ImageIcon(getClass().getResource("./alien-yellow.png")).getImage();


        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienWhiteImg);
        alienImgArray.add(alienCyanImg);
        alienImgArray.add(alienMagentaImg);
        alienImgArray.add(alienYellowImg);

        Ship = new Block(ShipX, ShipY, ShipWidth, ShipHeight, ShipImg);
        alienArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();

        //game timer
        gameLoop = new Timer(1000/60, this);
        createAliens();
        gameLoop.start();

    }

    public void  paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        //ship
        g.drawImage(ShipImg,ShipX,ShipY,ShipWidth,ShipHeight,null);
        //aliens
       for (int i = 0; i < alienArray.size(); i++){
           Block alien = alienArray.get(i);
           if (alien.alive) {
               g.drawImage(alien.img,alien.x,alien.y,alien.width,alien.height,null);

               }
       }
       //bullets
        g.setColor(Color.red);
       for (int i = 0; i < bulletArray.size(); i++){
           Block bullet = bulletArray.get(i);
           if(!bullet.used){
               g.drawRect(bullet.x,bullet.y,bullet.width,bullet.height);
               g.fillRect(bullet.x,bullet.y,bullet.width,bullet.height);
           }
       }
       //score
        g.setColor(Color.green);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if(gameOver){
            g.drawString("Game Over:" + String.valueOf(score),10,35);
        }
        else{
            g.drawString(String.valueOf(score),10,35);
        }


    }
    public void move(){
        //aliens
        for(int i = 0; i < alienArray.size(); i++){
            Block alien = alienArray.get(i);
            if(alien.alive){
                alien.x +=  alienVelocityX;
                //if alien touches the borders
                if(alien.x + alien.width >= boardWidth || alien.x <= 0){
                    alienVelocityX *= -1;
                    alien.x += alienVelocityX*2;
                    //move all aliens down by one row
                    for (int j = 0; j < alienArray.size(); j++){
                        alienArray.get(j).y += alienHeight;

                    }
                }
                if(alien.y >= Ship.y){
                    gameOver = true;
                }
            }
        }
        //bullets
        for(int i = 0; i < bulletArray.size(); i++){
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocityY;

            //bullet collision with aliens
            for (int j = 0; j < alienArray.size(); j++){
                Block alien = alienArray.get(j);
                if(!bullet.used && alien.alive && detectCollision(bullet,alien)){
                    bullet.used = true;
                    alien.alive = false;
                    alienCount--;
                    score += 100;
                }
            }
        }
        //clear bullets
        while (bulletArray.size() > 0 && (bulletArray.get(0).used || bulletArray.get(0).y < 0)){
            bulletArray.remove(0);//removes the first element of the  array
        }
        //next level
        if(alienCount == 0){
            //increase the number of aliens in the columns and rows by 1
            score += alienColumns * alienRows * 100;
            alienColumns = Math.min(alienColumns + 1, columns/2 - 2);
            alienRows = Math.min(alienRows + 1, rows - 6);
            alienArray.clear();
            bulletArray.clear();
            alienVelocityX = 1;
            createAliens();

        }

    }
    public void createAliens(){
        Random random = new Random();
        for(int r = 0; r < alienRows; r++){
            for(int c = 0; c < alienColumns; c++){
                int randomImgIndex = random.nextInt(alienImgArray.size());
                Block alien = new Block(
                alienX + c*alienWidth,
                alienY + r*alienHeight,
                        alienWidth,
                        alienHeight,
                        alienImgArray.get(randomImgIndex)
                        );
                alienArray.add(alien);
            }
        }
        alienCount = alienArray.size();
    }
    public boolean detectCollision(Block a, Block b){
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;

    }
    @Override
    public void actionPerformed(ActionEvent e){
        move();
        repaint();
        if(gameOver){
            gameLoop.stop();
        }
    }
    @Override
    public void keyTyped(KeyEvent e){

    }
    @Override
    public void keyPressed(KeyEvent e){

    }
    @Override
    public void keyReleased(KeyEvent e){
        if(gameOver){ //any key to restart
            Ship.x = ShipX;
            alienArray.clear();
            bulletArray.clear();
            score = 0;
            alienVelocityX = 1;
            alienColumns = 3;
            alienRows = 2;
            gameOver = false;
            createAliens();
            gameLoop.start();


        }
         else if(e.getKeyCode() == KeyEvent.VK_LEFT && ShipX -ShipVelocityX >= 0){
            ShipX -= ShipVelocityX;//move left one tile
        }
        else if(e.getKeyCode() == KeyEvent.VK_RIGHT  && ShipX + ShipWidth + ShipVelocityX <= boardWidth){
            ShipX += ShipVelocityX;//move right one tile

        }
        else if(e.getKeyCode() == KeyEvent.VK_SPACE){
            Block bullet = new Block(ShipX + Ship.width*15/32, ShipY,bulletWidth,bulletHeight,null);
            bulletArray.add(bullet);
        }

    }
}
