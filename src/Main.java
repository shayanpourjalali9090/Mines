import java.util.Scanner;

public class Main {

	public static void main(String[] args){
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
