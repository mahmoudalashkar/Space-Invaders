import java.util.ArrayList;
import java.util.Random;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener{

	class Block{
		int x;
		int y;
		int width;
		int height;
		Image img;
		boolean alive = true;
		boolean used = false;
		
		Block(int x, int y,int width, int height, Image img){
			this.x = x;
			this.y = y;
			this.img = img;
			this.height = height;
			this.width = width;
		}
		
	}
	//board
	int tileSize = 32;
	int rows = 16;
	int columns = 16;
	int boardWidth = tileSize*columns;
	int boardHeight = tileSize*rows;
	
	Image shipImg;
	Image alienImg;
	Image alienOrangeImg;
	Image alienCyanImg;
	Image alienMagentaImg;
	Image alienYellowImg;
	ArrayList<Image> alienImgArray;
	
	//ship
	int shipWidth = tileSize*2; //64px
	int shipHeight = tileSize; //32px
	int shipX = tileSize*(columns/2) - tileSize;
	int shipY = boardHeight - tileSize*2;
	int shipVelocityX = tileSize/2;
	Block ship;
	
	//aliens
	ArrayList<Block> alienArray;
	int alienWidth = tileSize*2;
	int alienHeight = tileSize;
	int alienX = tileSize;
	int alienY = tileSize;
	
	int alienRows =2;
	int alienColumns = 3;
	int alienCount =0;
	int alienVelocityX = 2;
	
	//bullets
	ArrayList<Block> bulletArray;
	int bulletWidth = tileSize/8;
	int bulletHeight = tileSize/4;
	int bulletvelocityY = -10;
	
	int score;
	Boolean gameOver = false;
	Timer gameLoop;
	

	
	SpaceInvaders(){
		setPreferredSize(new Dimension(boardWidth, boardHeight));
		setBackground(Color.black);
		setFocusable(true);
		addKeyListener(this);
		
		//load images
		shipImg = new ImageIcon(getClass().getResource("images/ship.png")).getImage();
		alienImg = new ImageIcon(getClass().getResource("images/alien.png")).getImage();
		alienOrangeImg = new ImageIcon(getClass().getResource("images/alien-orange.png")).getImage();
		alienCyanImg = new ImageIcon(getClass().getResource("images/alien-cyan.png")).getImage();
		alienMagentaImg = new ImageIcon(getClass().getResource("images/alien-magenta.png")).getImage();
		alienYellowImg = new ImageIcon(getClass().getResource("images/alien-yellow.png")).getImage();
		
		alienImgArray = new ArrayList<Image>();
		alienImgArray.add(alienCyanImg);
		alienImgArray.add(alienOrangeImg);
		alienImgArray.add(alienMagentaImg);
		alienImgArray.add(alienYellowImg);
		alienImgArray.add(alienImg);
		
		ship = new Block(shipX, shipY, shipWidth, shipHeight, shipImg);
		
		alienArray = new ArrayList<Block>();
		
		bulletArray = new ArrayList<Block>();
		
		createAliens();
		
		//game timer
		gameLoop = new Timer(1000/60, this);
		gameLoop.start();
		
		
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}
	public void draw(Graphics g) {
		//ship
		g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null); 
		
		//aliens
		for(int i=0; i< alienArray.size(); i++) {
			Block alien = alienArray.get(i);
			if(alien.alive) {
				g.drawImage(alien.img,  alien.x,  alien.y, alien.width, alien.height, null);
			}
		}
		//bullets
		g.setColor(Color.white);
		for (int i=0; i<bulletArray.size(); i++) {
			Block bullet = bulletArray.get(i);
			if(!bullet.used) {
				g.fill3DRect(bullet.x, bullet.y, bullet.width, bullet.height , true);
			}
		}
		
		g.setColor(Color.white);
		g.setFont(new Font("Arial", Font.PLAIN, 32));
		if(gameOver) {
			g.drawString("GAME OVER: " + String.valueOf(score), 10, 35);
		}
			else {
				g.drawString("" + String.valueOf(score), 10, 35);
			}
		}
		
	
	
	
	public void move() {
		//aliens
		for(int i=0 ; i< alienArray.size(); i++) {
			Block alien = alienArray.get(i);
			if(alien.alive) {
				alien.x += alienVelocityX;
				
				if(alien.x + alien.width >= boardWidth || alien.x <=0) {
					alienVelocityX *= -1;
					alien.x += alienVelocityX*2;
					
					for(int j=0; j< alienArray.size(); j++) {
						alienArray.get(j).y += alienHeight;
					}
				}
				
				if ( alien.y >= ship.y ) {
					gameOver = true;
				}
			}
		}
		  for (int i = 0; i < bulletArray.size(); i++) {
		        Block bullet = bulletArray.get(i);
		        bullet.y += bulletvelocityY;  

		        for(int j=0; j< alienArray.size(); j++) {
		        	Block alien = alienArray.get(j);
		        	if(!bullet.used && alien.alive && detectCollision(bullet, alien)) {
		        		bullet.used = true;
		        		alien.alive = false;
		        		alienCount--;
		        		score+= 10;
		        	}
		        }
		        
		        if (bullet.y + bullet.height < 0) {
		            bullet.used = true; 
		        }
		    }
		  
		    bulletArray.removeIf(bullet -> bullet.used);
		
		    if(alienCount == 0) {
		    	alienColumns = Math.min(alienColumns + 1 , columns/2 -2);
		    	alienRows = Math.min(alienRows +1, rows-6);
		    	alienArray.clear();
		    	bulletArray.clear();
		    	createAliens();
		    }
	}
	
	public void createAliens() {
		Random random = new Random();
		for(int r=0 ; r< alienRows ; r++) {
			for(int c=0; c< alienColumns; c++) {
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
	
	public boolean detectCollision(Block a, Block b) {
		return a.x < b.x + b.width &&
			   a.x + a.width > b.x &&
			   a.y < b.y + b.height&&
			   a.y + a.height > b.y;
				
	}
	@Override
	public void actionPerformed(ActionEvent e) {
		move();
		repaint();
		if(gameOver) {
		gameLoop.stop();
		}
	}
	@Override
	public void keyTyped(KeyEvent e) {
		
		
	}
	@Override
	public void keyPressed(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_LEFT && (ship.x - shipVelocityX >=0)) {
			ship.x -= shipVelocityX;
		}
		else if(e.getKeyCode() == KeyEvent.VK_RIGHT && (ship.x + shipVelocityX < boardWidth - tileSize)) {
			ship.x += shipVelocityX;
		} 
		
	}
	@Override
	public void keyReleased(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			Block bullet = new Block(ship.x + shipWidth*15/32, ship.y, bulletWidth, bulletHeight, null);
			bulletArray.add(bullet);
		}
	}
}
