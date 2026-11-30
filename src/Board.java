import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Board {
	Square[][] squares;
	ArrayList<Point> bombs;
	int cols, rows;
	int bombCount,flagCount=0;
	boolean touched=false;

	public Board(int rows, int cols, int bombCount){
		this.cols=cols;
		this.rows=rows;

		squares=new Square[this.rows][this.cols];

		this.bombCount=bombCount;

		init();
	}

	public void showMines(){
		for (Point p:bombs){
			Square bomb=getSquare(p.y,p.x);
			bomb.concealed=false;
		}

	}


	public void destroySquare(Square square){
		if (square.mine || !square.concealed)return;

		touched=true;

		if (square.flagged)flagCount--;

		square.concealed=false;
		if (square.bombNeighbours==0){
			for (int i=-1;i<=1;i++){
				for (int j=-1;j<=1;j++){
					if (i==0 && j==0)continue;

					Square neighbor=getSquare(square.row+i,square.col+j);
					if (neighbor!=null && square!=neighbor){
						destroySquare(neighbor);
					}
				}
			}
		}


	}

	public void init(){
		bombs=new ArrayList<>();
		flagCount=0;
		touched=false;

		Random rand=new Random();

		//create bombCount uniquely placed bombs at Point p
		for (int i=0;i<bombCount;i++){
			Point p=null;
			while (p==null || bombs.contains(p)){
				p=new Point(rand.nextInt(0,cols), rand.nextInt(0,rows));
			}
			bombs.add(p);

		}

		//create the squares
		for (int row=0;row<rows;row++){
			for (int col=0;col<cols;col++){
				boolean found=false;

				for (Point bomb : bombs) { //check if we are on a square to be made a bomb
					if (new Point(col, row).equals(bomb)) {
						found = true;
						break;
					}
				}
				if (found){
					squares[row][col]=new Square(row,col,true);

				}
				else {
					squares[row][col]=new Square(row, col, false);
				}

			}
		}

		//set bombNeighbors for each square
		for (int row=0;row<rows;row++){
			for (int col=0;col<cols;col++){
				final Square cur=squares[row][col];

				for (int i=-1;i<=1;i++){
					for (int j=-1;j<=1;j++){
						if (i==0 && j==0)continue;

						final int neighborCol=col+j;
						final int neighborRow=row+i;

						Square neighbor=getSquare(neighborRow,neighborCol);

						if (neighbor!=null && neighbor.mine){
							cur.bombNeighbours++;

						}

					}
				}

			}
		}
	}

	public void draw(Graphics g){
		for (int row=0;row<rows;row++){
			for (int col=0;col<cols;col++){
				squares[row][col].draw(g);
			}
		}
		System.out.println("Flag count="+flagCount);
		System.out.println("bombCount="+bombCount);

	}

	public Square getSquare(int row, int col){
		if (row<0 || row>=rows || col<0 || col>=cols)return null;
		return squares[row][col];

	}

}
