import java.util.Random;

public class Sound {
	public enum SoundType{
		explosion,
		victory,
		dig,
		dig2,
		tension,
		bgmusic,
		angry,
		scream,
	}

	private static final SoundType[] digTypes={SoundType.dig,SoundType.dig2};

	public static void play(SoundType type){
//		if (true)return;

		if (type==SoundType.dig){
			type=digTypes[new Random().nextInt(0, digTypes.length)];
		}
		else if (type==SoundType.explosion){
			if (new Random().nextInt(0,2)==1){
				play(SoundType.scream);
			}
		}
		try {
			ProcessBuilder pb=new ProcessBuilder("pw-play", String.format("%s.wav",type.toString()));
			pb.start();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void stopAll(){
		try {
			ProcessBuilder pb=new ProcessBuilder("./kill-pw-play");
			pb.start();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
