import java.awt.*;

public class Square {
	boolean mine, concealed=true, flagged=false, hovered=false;
	int bombNeighbours=0;
	int row,col;

	final Color concealedSquareColor=new Color(130, 130, 130);
	final Color revealedSquareColor=new Color(178, 168, 148);
	final Color hoverSquareColor=new Color(173, 173, 173);
	final Color flagPoleColor=new Color(200,0,0);
	final Color mineColor=new Color(33, 33, 35);

	public Square(int row, int col, boolean mine){
		this.mine=mine;
		this.row=row;
		this.col=col;

	}

	public void draw(Graphics g){
		final int x=col*Utils.SQUARE_SIZE,y=row*Utils.SQUARE_SIZE;
		if (hovered){
			g.setColor(hoverSquareColor);
		}
		else{
			g.setColor(concealedSquareColor);

		}
		g.fillRect(x,y,Utils.SQUARE_SIZE,Utils.SQUARE_SIZE);

		if (concealed){
			if (flagged){
				final int flagPoleWidth=5;
				final int flagPoleX=x+(Utils.SQUARE_SIZE/2)-(flagPoleWidth/2);

				final Polygon flag=new Polygon(
						new int[]{flagPoleX,x+Utils.SQUARE_SIZE,flagPoleX},
						new int[]{y,y+(Utils.SQUARE_SIZE/4),y+(Utils.SQUARE_SIZE/2)},
						3);

				g.setColor(flagPoleColor);
				g.fillRect(flagPoleX,y,flagPoleWidth,Utils.SQUARE_SIZE);
				g.fillPolygon(flag);
				g.setColor(Color.BLACK);
				g.drawRect(flagPoleX,y,flagPoleWidth,Utils.SQUARE_SIZE);
				g.drawPolygon(flag);

			}
		}
		else{
			g.setColor(revealedSquareColor);
			g.fillRect(x,y,Utils.SQUARE_SIZE,Utils.SQUARE_SIZE);

			if (mine){
				final int mineWidth=Utils.SQUARE_SIZE-(Utils.SQUARE_SIZE/3);
				final int mineX=x+Utils.SQUARE_SIZE/6;
				final int mineY=y+Utils.SQUARE_SIZE/6;

				g.setColor(mineColor);
				g.fillOval(mineX,mineY,mineWidth,mineWidth);

			}
			else if (bombNeighbours>0){
				final Color[] bombNeighborColors={Color.GREEN,Color.YELLOW,Color.ORANGE,Color.RED,Color.BLUE,Color.MAGENTA,Color.PINK,Color.CYAN};
				final Color strColor=bombNeighborColors[bombNeighbours-1];

				final int fontSize=32;
				final int stringX=x+(Utils.SQUARE_SIZE-fontSize);
				final int stringY=y+(Utils.SQUARE_SIZE-fontSize)*2;
				g.setFont(new Font("DejaVu Sans",0,fontSize));
				g.setColor(strColor);
				g.drawString(String.valueOf(bombNeighbours),stringX,stringY);
			}



		}

		g.setColor(Color.BLACK);
		g.drawRect(x,y,Utils.SQUARE_SIZE,Utils.SQUARE_SIZE);

	}
}
