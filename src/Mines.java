import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class Mines extends JPanel implements MouseListener, MouseMotionListener, KeyListener {
	boolean gameStop=false;
	Board board;
	Square tmpHover=null;
	JFrame frame;
	Timer timer;
	long ticks;
	final int frameWidth,frameHeight,bombCount;

	public Mines(int rows, int cols, int bombCount){
		Sound.play(Sound.SoundType.bgmusic);

		board=new Board(rows,cols,bombCount);
		this.bombCount=bombCount;
		frame=new JFrame("Mines");
		ticks=0;

		frameWidth=board.cols*Utils.SQUARE_SIZE+5;
		frameHeight=board.rows*Utils.SQUARE_SIZE+30;
		frame.setSize(frameWidth,frameHeight);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(this);

		addMouseListener(this);
		addMouseMotionListener(this);
		addKeyListener(this);

		this.setFocusable(true);

		frame.setVisible(true);

		this.requestFocusInWindow();

		timer=new Timer(1000/100,null);

	}

	private boolean bgMusicStopped(){
		ProcessBuilder pb=new ProcessBuilder("pgrep","-f","pw-play bgmusic.wav");
		try{
			Process p=pb.start();
			String res=new String(p.getInputStream().readAllBytes()).trim();
			return res.isBlank();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private void initTimer(){
		timer.addActionListener(e->{
			if (board.touched)ticks++;
			if (ticks%100==0){
				if (bgMusicStopped()){
					Sound.play(Sound.SoundType.bgmusic);
				}
			}

		});timer.start();
	}

	private void restart(){
		ticks=0;
		board.init();
		initTimer();
		repaint();
		gameStop=false;
	}

	private void die(){
		gameStop=true;
		JDialog dialog=new JDialog(frame,"dialog",false);
		dialog.setVisible(true);
		dialog.setTitle("You died!");
		dialog.setSize(new Dimension(500,350));
		dialog.setLocationRelativeTo(frame);
		dialog.setLocation(new Point(frame.getWidth()/2-dialog.getWidth()/2,frame.getHeight()/2-dialog.getHeight()/2));
		JPanel main = createJPanel("<html>You died! Go again?</html>", dialog);
		dialog.add(main);
	}

	public void checkWin(){
		boolean won=true;

		label:
		for (int row=0;row<board.rows;row++){
			for (int col=0;col<board.cols;col++){
				Square cur=board.squares[row][col];
				if (cur.concealed && !cur.mine) {
					won=false;
					break label;
				}

			}

		}

		if (won){
			Sound.play(Sound.SoundType.victory);
			gameStop=true;
			JDialog dialog=new JDialog(frame,"dialog",false);
			dialog.setVisible(true);
			dialog.setTitle("You died!");
			dialog.setSize(new Dimension(500,350));
			dialog.setLocationRelativeTo(frame);
			dialog.setLocation(new Point(frame.getWidth()/2-dialog.getWidth()/2,frame.getHeight()/2-dialog.getHeight()/2));
			JPanel main = createJPanel("<html>You won! Go again?</html>", dialog);
			dialog.add(main);
		}

	}

	private JPanel createJPanel(String text, JDialog dialog) {
		JPanel main = new JPanel();
		main.setLayout(new GridLayout(2, 1));
		JPanel top = new JPanel();
		JLabel label = new JLabel(text);
		label.setFont(new Font("Free Sans", 0, 32));
		top.add(label);
		main.add(top);
		JPanel bottom = new JPanel(new GridLayout(1, 2));
		JButton yes = new JButton("yes"), no = new JButton("no (quit)");
		yes.setFont(new Font("Free Sans", 0, 18));
		no.setFont(new Font("Free Sans", 0, 18));
		yes.setBackground(Color.GREEN);
		no.setBackground(Color.RED);

		yes.addActionListener(e -> {
			dialog.dispose();
			restart();
		});

		no.addActionListener(e -> {
			dialog.dispose();
			frame.dispose();
		});

		bottom.add(yes);
		bottom.add(no);
		main.add(bottom);
		return main;
	}

	@Override
	public void paintComponent(Graphics g){
		super.paintComponent(g);
		board.draw(g);

	}

	@Override
	public void mouseClicked(MouseEvent mouseEvent) {
		if (gameStop)return;
		boolean leftClick=SwingUtilities.isLeftMouseButton(mouseEvent);
		Point p=new Point(mouseEvent.getX(),mouseEvent.getY());

		final int row=p.y/Utils.SQUARE_SIZE;
		final int col=p.x/Utils.SQUARE_SIZE;

		Square hit=board.getSquare(row,col);

		if (leftClick){
			if (hit.mine){
				Sound.play(Sound.SoundType.explosion);
				hit.concealed=false;
				board.showMines();
				repaint();
				die();

			}
			else{
				if (hit.concealed)Sound.play(Sound.SoundType.dig);
				board.destroySquare(hit);
				repaint();
				checkWin();

			}

		}
		else{
			if (board.flagCount<board.bombCount || hit.flagged) {
				Sound.play(Sound.SoundType.tension);
				hit.flagged = !hit.flagged;
				repaint();
				if (hit.flagged)board.flagCount++;
				else board.flagCount--;
			}
		}

	}

	@Override
	public void mousePressed(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseReleased(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseEntered(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseExited(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseDragged(MouseEvent mouseEvent) {

	}

	@Override
	public void mouseMoved(MouseEvent mouseEvent) {
		Point p=new Point(mouseEvent.getX(),mouseEvent.getY());
		final int row=p.y/Utils.SQUARE_SIZE;
		final int col=p.x/Utils.SQUARE_SIZE;

		Square square=board.getSquare(row,col);

		if (square!=null) {
			square.hovered=true;
		}

		if (tmpHover!=null && tmpHover!=square)tmpHover.hovered=false;

		tmpHover=square;

		repaint();

	}

	@Override
	public void keyTyped(KeyEvent keyEvent) {

	}

	@Override
	public void keyPressed(KeyEvent keyEvent) {
		if (keyEvent.getKeyCode()==KeyEvent.VK_SPACE){
			if (board.flagCount<board.bombCount || tmpHover.flagged){
				Sound.play(Sound.SoundType.tension);
				tmpHover.flagged = !tmpHover.flagged;
				repaint();
				if (tmpHover.flagged)board.flagCount++;
				else board.flagCount--;
			}
		}

	}

	@Override
	public void keyReleased(KeyEvent keyEvent) {

	}
}
