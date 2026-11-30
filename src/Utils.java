public class Utils {
	static final int SQUARE_SIZE=50;

	public static String formatTime(long ticks, long tps) {
		if (ticks<=0)return null;

		long h = ticks / (tps * 3600);
		long remAfterHours = ticks % (tps * 3600);
		long m = remAfterHours / (tps * 60);
		long remAfterMins=remAfterHours%(tps*60);
		long s = remAfterMins / tps;
		long remTicks=remAfterMins%tps;
		long ms=(remTicks*1000)/tps;

		return h > 0
				? String.format("%d:%02d:%02d.%03d", h, m, s,ms)
				: String.format("%d:%02d.%03d", m, s,ms);
	}
}
