import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

	private static void checkFiles() {
		Path dir = Paths.get(System.getProperty("user.home"), ".mines");
		Path file = dir.resolve("times.txt");

		try {
			Files.createDirectories(dir);
			if (Files.notExists(file)) {
				Files.createFile(file);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	public static void main(String[] args){
		checkFiles();

		Scanner sc=new Scanner(System.in);

		System.out.print("Enter game in format (cols)x(rows)x(mines): ");

		String boardSizesStr=sc.nextLine();
		boardSizesStr=boardSizesStr.toLowerCase();
		int count=0;
		for (int i=0;i<boardSizesStr.length();i++){
			if (boardSizesStr.charAt(i)=='x'){
				count++;
			}
		}

		if (count!=2){
			throw new RuntimeException("invalid format");
		}

		String[] sizes=boardSizesStr.split("x");
		int rows,cols,mines;
		try{
			cols=Integer.parseInt(sizes[0]);
			rows=Integer.parseInt(sizes[1]);
			mines=Integer.parseInt(sizes[2]);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		Mines game =new Mines(rows,cols,mines);


	}
}
