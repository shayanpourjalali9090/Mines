import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Mines extends JPanel implements MouseListener, MouseMotionListener, KeyListener {
	boolean gameStop=false;
	Board board;
	Square tmpHover=null;
	JFrame frame;
	JLabel timeLabel=new JLabel("",SwingConstants.CENTER);
	Timer timer=new Timer(10,null);
	long ticks;
	final int frameWidth,frameHeight,bombCount;

	private class Time{
		String mode;
		String time;
		String date;

		public Time(String line){
			String[] fields=line.split(",");
			mode=fields[0];
			time=fields[1];
			date=fields[2];

		}

		public Time(String mode,String time,String date){
			this.mode=mode;
			this.date=date;
			this.time=time;
		}

		@Override
		public String toString(){
			return String.format("%s, %s, %s",mode,Utils.formatTime(Long.parseLong(time),100),date);
		}

	}

	public Mines(int rows, int cols, int bombCount){
		Sound.play(Sound.SoundType.bgmusic);

		board=new Board(rows,cols,bombCount);
		this.bombCount=bombCount;
		frame=new JFrame("Mines");
		frame.setLayout(new BorderLayout());

		frameWidth=board.cols*Utils.SQUARE_SIZE;
		frameHeight=board.rows*Utils.SQUARE_SIZE;

		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(false);
		this.setPreferredSize(new Dimension(frameWidth,frameHeight));
		frame.add(this,BorderLayout.CENTER);

		timeLabel.setFont(new Font("DejaVu Sans",Font.PLAIN,24));
		timeLabel.setForeground(Color.ORANGE);
		timeLabel.setText("0:000");
		frame.add(timeLabel,BorderLayout.NORTH);
		frame.pack();

		Runtime.getRuntime().addShutdownHook(new Thread(Sound::stopAll));

		addMouseListener(this);
		addMouseMotionListener(this);
		addKeyListener(this);

		this.setFocusable(true);

		frame.setVisible(true);

		this.requestFocusInWindow();

		initTimer();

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
		ticks=0;
		final int delay=10;

		timeLabel.setText("0:00:000");
		timer.stop();
		for (ActionListener al:timer.getActionListeners())timer.removeActionListener(al);

		timer.addActionListener(e->{
			if (gameStop)return;

			if (board.touched) {
				ticks++;
				timeLabel.setText(Utils.formatTime(ticks,1000/delay));
			}
			if (ticks%100==0){
				if (bgMusicStopped()){
					Sound.play(Sound.SoundType.bgmusic);
				}
			}

		});timer.start();
	}

	private void restart(){
		board.init();
		this.setPreferredSize(new Dimension(Utils.SQUARE_SIZE*board.cols,Utils.SQUARE_SIZE*board.rows));
		initTimer();
		this.revalidate();
		frame.pack();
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

	private void writeTime(){
		try {
			FileReader reader=new FileReader(System.getProperty("user.home")+"/.mines/times.txt");
			String file=reader.readAllAsString();
			file+=String.format("%dx%dx%d,%s,%s\n", board.cols,board.rows,board.bombCount, ticks, LocalDate.now());

			reader.close();

			FileWriter writer=new FileWriter(System.getProperty("user.home")+"/.mines/times.txt");

			writer.write(file);

			writer.close();


		}catch (Exception e){
			throw new RuntimeException(e);
		}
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
			writeTime();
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

	private void leftClick(Square hit){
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

	private void rightClick(Square hit) {
		if ((board.flagCount < board.bombCount || hit.flagged) && hit.concealed) {
			Sound.play(Sound.SoundType.tension);
			hit.flagged = !hit.flagged;
			repaint();
			if (hit.flagged) board.flagCount++;
			else board.flagCount--;
		}

	}

	private void closePauseMenu(JDialog dialog){
		dialog.dispose();
		gameStop=false;
	}

	private ArrayList<Time> readTimes(){
		ArrayList<Time> ret=new ArrayList<>();

		try (FileReader reader = new FileReader(System.getProperty("user.home") + "/.mines/times.txt")){
			for (String line: reader.readAllLines()){
				if (line.isBlank())continue;
				ret.add(new Time(line));
			}

		}catch (Exception e){
			throw new RuntimeException(e);
		}

		return ret;
	}

	private void sortTimes(ArrayList<Time> times){
		while (true) {
			boolean done=true;
			for (int i = 0; i < times.size() - 1; i++) {
				int score1=Integer.parseInt(times.get(i).time), score2=Integer.parseInt(times.get(i+1).time);

				if (score1>score2){
					done=false;
					Collections.swap(times,i,i+1);
				}

			}

			if (done)break;
		}

	}

	private void viewTimes(){
		Sound.play(Sound.SoundType.scream);

		JDialog dialog=new JDialog();
		dialog.setSize(500,600);

		ArrayList<Time> times=readTimes();
		sortTimes(times);
		DefaultListModel<Time> tmp=new DefaultListModel<>();
		tmp.addAll(times);

		JList<Time> timeJList=new JList<>(tmp);
		timeJList.setFont(new Font("DejaVu Sans",0,28));
		JScrollPane pane=new JScrollPane(timeJList);

		dialog.add(pane,BorderLayout.CENTER);

		dialog.setVisible(true);

	}

	private void showNewGameDialog(JDialog parent){
		Sound.play(Sound.SoundType.angry);

		JDialog dialog=new JDialog();
		dialog.setSize(new Dimension(500,350));
		dialog.setAlwaysOnTop(true);

		JPanel main=new JPanel();
		main.setLayout(new BoxLayout(main,BoxLayout.Y_AXIS));
		main.setBackground(Color.ORANGE);

		final Font entryFont=new Font("DejaVu Sans",Font.PLAIN,20);
		final Font titleFont=new Font("DejaVu Sans",Font.PLAIN,32);

		JLabel newGameLabel=new JLabel("<html>Enter game (in format(cols)x(rows)x(mines))</html>");
		newGameLabel.setFont(entryFont);
		newGameLabel.setForeground(Color.BLACK);
		newGameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JTextField gameField=new JTextField();
		gameField.setAlignmentX(Component.CENTER_ALIGNMENT);
		gameField.setMaximumSize(new Dimension(100,50));
		gameField.setFont(entryFont);

		JButton goButton=new JButton("Go");
		goButton.setBackground(Color.WHITE);
		goButton.setForeground(Color.BLACK);
		goButton.setFont(titleFont);

		goButton.addActionListener(e->{
			String entry=gameField.getText().toLowerCase().strip();
			boolean valid=true;
			int count=0;
			for (int i=0;i<entry.length();i++){
				if (entry.charAt(i)=='x'){
					count++;
				}
			}

			if (count!=2){
				valid=false;
			}

			String[] options=entry.split("x");
			int rows,cols,mines;
			rows=cols=mines=0;

			try{
				cols=Integer.parseInt(options[0]);
				rows=Integer.parseInt(options[1]);
				mines=Integer.parseInt(options[2]);
			} catch (NumberFormatException ex) {
				valid=false;
			}

			if (valid) {
				board=new Board(rows,cols,mines);

				parent.dispose();
				dialog.dispose();

				restart();
			}
		});

		main.add(Box.createVerticalStrut(25));
		main.add(newGameLabel);
		main.add(Box.createVerticalStrut(50));
		main.add(gameField);

		dialog.add(main,BorderLayout.CENTER);
		dialog.add(goButton,BorderLayout.SOUTH);

		dialog.setVisible(true);

	}

	private void showPauseMenu(){
		gameStop=true;
		Sound.play(Sound.SoundType.angry);

		JDialog dialog=new JDialog(frame,false);
		dialog.setSize(new Dimension(300,450));
		dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

		JPanel mainPanel=new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel,BoxLayout.Y_AXIS));
		mainPanel.setBackground(Color.ORANGE);

		final Font buttonFont=new Font("DejaVu Sans",Font.PLAIN,24);
		final Font titleFont=new Font("DejaVu Sans",Font.PLAIN,32);

		JLabel pausedLabel=new JLabel("Paused");
		pausedLabel.setFont(titleFont);
		pausedLabel.setForeground(Color.BLACK);
		pausedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JButton viewTimesButton=new JButton("View times");
		viewTimesButton.setFont(buttonFont);
		viewTimesButton.setBackground(Color.WHITE);
		viewTimesButton.setForeground(Color.BLACK);
		viewTimesButton.setAlignmentX(Component.CENTER_ALIGNMENT);

		JButton returnButton=new JButton("Return");
		returnButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		returnButton.setFont(buttonFont);
		returnButton.setBackground(Color.WHITE);
		returnButton.setForeground(Color.BLACK);

		JButton newGameButton=new JButton("New game");
		newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		newGameButton.setFont(buttonFont);
		newGameButton.setBackground(Color.WHITE);
		newGameButton.setForeground(Color.BLACK);

		JButton muteButton=new JButton("Mute");
		muteButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		muteButton.setFont(buttonFont);
		muteButton.setBackground(Color.WHITE);
		muteButton.setForeground(Color.BLACK);

		muteButton.addActionListener(e->{
			Sound.playAll();
		});

		returnButton.addActionListener(e->{
			closePauseMenu(dialog);
		});

		viewTimesButton.addActionListener(e->{
			viewTimes();
		});

		newGameButton.addActionListener(e->{
			showNewGameDialog(dialog);
		});

		final Component buttonVerticalStrut=Box.createVerticalStrut(25);
		final Component titleVerticalStrut=Box.createVerticalStrut(50);

		mainPanel.add(buttonVerticalStrut);
		mainPanel.add(pausedLabel);
		mainPanel.add(titleVerticalStrut);
		mainPanel.add(viewTimesButton);
		mainPanel.add(buttonVerticalStrut);
		mainPanel.add(newGameButton);
		mainPanel.add(buttonVerticalStrut);
		mainPanel.add(muteButton);

		dialog.add(mainPanel);
		dialog.add(returnButton,BorderLayout.SOUTH);
		dialog.setVisible(true);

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
			leftClick(hit);


		}
		else{
			rightClick(hit);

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
		if (gameStop)return;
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
		if (gameStop)return;
		if (keyEvent.getKeyCode()==KeyEvent.VK_F){
			rightClick(tmpHover);
		}
		else if (keyEvent.getKeyCode()==KeyEvent.VK_SPACE){
			leftClick(tmpHover);
		}
		else if (keyEvent.getKeyCode()==KeyEvent.VK_ESCAPE){
			showPauseMenu();
		}

	}

	@Override
	public void keyReleased(KeyEvent keyEvent) {

	}
}
