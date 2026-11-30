public class Sound {
	public enum SoundType{
		explosion,
		victory,
		dig,
		tension,
		bgmusic,
	}
	public static void play(SoundType type){
		if (true)return;
		try {
			ProcessBuilder pb=new ProcessBuilder("pw-play", String.format("%s.wav",type.toString()));
			pb.start();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
