package fpstext;

import java.util.Arrays;
import net.minecraft.client.Minecraft;

/** Measures frames. Recording one frame costs a few array writes, everything else runs once per interval. */
final class Stats {
	private static final int SIZE = 1 << 14;
	private static final int MASK = SIZE - 1;
	private static final long PAUSE = 2_000_000_000L;

	private static final long[] end = new long[SIZE];
	private static final int[] micros = new int[SIZE];
	private static int next, count;
	private static long last, updated;
	private static int sinceUpdate;

	static int fps, average, min, max, low1;
	static float frameMs;

	private Stats() { }

	/** @return true when new values were computed */
	static boolean frame(long now) {
		if (last != 0) {
			long d = now - last;
			if (d > PAUSE || d < 0) { // loading, minimized, HUD hidden: not a real frame
				count = 0;
				updated = now;
				sinceUpdate = 0;
			} else {
				end[next] = now;
				micros[next] = (int) (d / 1000);
				next = next + 1 & MASK;
				if (count < SIZE) count++;
				sinceUpdate++;
			}
		}
		last = now;
		if (updated != 0 && now - updated < Config.INTERVAL.value * 1_000_000L) return false;
		update(now);
		return true;
	}

	/** Length of a past frame in ms, 0 is the newest. */
	static float past(int age) {
		return age < count ? micros[next - 1 - age & MASK] / 1000f : 0;
	}

	private static void update(long now) {
		long elapsed = now - updated;
		int live = updated != 0 && elapsed > 0 ? (int) Math.round(sinceUpdate * 1e9 / elapsed) : 0;
		updated = now;
		sinceUpdate = 0;
		fps = Config.LIVE.value && count > 0 ? live : Minecraft.getInstance().getFps();
		frameMs = past(0);

		long from = now - Config.WINDOW.value * 1_000_000_000L;
		int n = 0;
		long sum = 0;
		int shortest = Integer.MAX_VALUE, longest = 0;
		while (n < count && end[next - 1 - n & MASK] >= from) {
			int m = micros[next - 1 - n & MASK];
			sum += m;
			shortest = Math.min(shortest, m);
			longest = Math.max(longest, m);
			n++;
		}
		if (n == 0 || sum == 0) {
			average = min = max = low1 = fps;
			return;
		}
		average = (int) Math.round(n * 1e6 / sum);
		min = rate(longest);
		max = rate(shortest);
		low1 = Config.FORMAT.value.contains("%low%") ? slowest(n) : 0;
	}

	/** 1 % low: average rate of the slowest hundredth of all frames. */
	private static int slowest(int n) {
		int[] copy = new int[n];
		for (int i = 0; i < n; i++) copy[i] = micros[next - 1 - i & MASK];
		Arrays.sort(copy);
		int k = Math.max(1, n / 100);
		long sum = 0;
		for (int i = n - k; i < n; i++) sum += copy[i];
		return (int) Math.round(k * 1e6 / Math.max(1, sum));
	}

	private static int rate(int us) {
		return (int) Math.round(1e6 / Math.max(1, us));
	}
}
