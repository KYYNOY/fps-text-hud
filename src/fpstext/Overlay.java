package fpstext;

import java.lang.reflect.Method;
import java.time.LocalTime;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/** Lays out and draws the text. Text and widths are cached and only rebuilt when values or settings change. */
public final class Overlay {
	private static final int TEXT_HEIGHT = 7;
	private static final int LINE = 10;
	private static final int GRAPH_GAP = 3;

	private static boolean broken, dirty = true;
	private static String[] lines = {""};
	private static int[] widths = {0};
	private static int boxWidth = 1, boxHeight = TEXT_HEIGHT;

	private static boolean f3Searched;
	private static Object f3Holder;
	private static Method f3Visible;

	private Overlay() { }

	public static void renderHud(GuiGraphicsExtractor graphics) {
		if (broken || !Config.ENABLED.value) return;
		try {
			Minecraft mc = Minecraft.getInstance();
			// The settings screen draws its own preview.
			if (mc.gui.screen() instanceof SettingsScreen) return;
			tick();
			if (mc.gui.hud.isHidden()) return;
			if (Config.ONLY_BELOW.value > 0 && Stats.fps >= Config.ONLY_BELOW.value) return;
			if (Config.HIDE_F3.value && f3Open(mc)) return;
			draw(graphics);
		} catch (LinkageError e) {
			broken = true; // a future version changed something: switch off instead of crashing
			System.err.println("[FPS Text HUD] Not compatible with this Minecraft version: " + e);
		}
	}

	/** Once per frame. */
	static void tick() {
		if (Stats.frame(System.nanoTime()) || dirty) layout();
	}

	/** Call after any setting changed. */
	static void changed() {
		dirty = true;
	}

	private static void layout() {
		dirty = false;
		Font font = Minecraft.getInstance().font;
		String style = (Config.BOLD.value ? "\u00a7l" : "") + (Config.ITALIC.value ? "\u00a7o" : "");
		String[] parts = fill(Config.FORMAT.value).split("\\|", -1);
		int[] w = new int[parts.length];
		int widest = 0;
		for (int i = 0; i < parts.length; i++) {
			parts[i] = parts[i].strip();
			if (!parts[i].isEmpty()) parts[i] = style + parts[i];
			// The last glyph ends with one empty pixel column.
			w[i] = Math.max(0, font.width(parts[i]) - 1);
			widest = Math.max(widest, w[i]);
		}
		lines = parts;
		widths = w;
		boxHeight = parts.length * LINE - (LINE - TEXT_HEIGHT);
		if (Config.GRAPH.value) {
			widest = Math.max(widest, Config.GRAPH_WIDTH.value);
			boxHeight += GRAPH_GAP + Config.GRAPH_HEIGHT.value;
		}
		boxWidth = Math.max(1, widest);
	}

	private static String fill(String f) {
		if (f.indexOf('%') < 0) return f;
		f = f.replace("%fps%", "" + Stats.fps)
				.replace("%avg%", "" + Stats.average)
				.replace("%min%", "" + Stats.min)
				.replace("%max%", "" + Stats.max)
				.replace("%low%", "" + Stats.low1);
		if (f.contains("%ms%")) f = f.replace("%ms%", String.format(Locale.ROOT, "%.1f", Stats.frameMs));
		if (f.contains("%ram%")) {
			Runtime r = Runtime.getRuntime();
			f = f.replace("%ram%", (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "%");
		}
		if (f.contains("%time%")) {
			LocalTime t = LocalTime.now();
			f = f.replace("%time%", String.format(Locale.ROOT, "%02d:%02d", t.getHour(), t.getMinute()));
		}
		if (f.contains("%x%") || f.contains("%y%") || f.contains("%z%")) {
			LocalPlayer p = Minecraft.getInstance().player;
			f = f.replace("%x%", p == null ? "0" : "" + (int) Math.floor(p.getX()))
					.replace("%y%", p == null ? "0" : "" + (int) Math.floor(p.getY()))
					.replace("%z%", p == null ? "0" : "" + (int) Math.floor(p.getZ()));
		}
		return f;
	}

	static float scale() {
		return Config.SIZE.value / 100f;
	}

	/** Space around the text that background and border need. */
	static int padding() {
		return Config.BACKGROUND.value || Config.BORDER.value ? Config.PADDING.value + (Config.BORDER.value ? 1 : 0) : 0;
	}

	static float width() {
		if (dirty) layout();
		return (boxWidth + 2 * padding()) * scale();
	}

	static float height() {
		if (dirty) layout();
		return (boxHeight + 2 * padding()) * scale();
	}

	static float left(int screenWidth) {
		return Math.max(0, Math.round((screenWidth - width()) * Config.X.value / 100));
	}

	static float top(int screenHeight) {
		return Math.max(0, Math.round((screenHeight - height()) * Config.Y.value / 100));
	}

	static void draw(GuiGraphicsExtractor g) {
		float x = left(g.guiWidth()), y = top(g.guiHeight());
		Font font = Minecraft.getInstance().font;
		int color = color(System.nanoTime());
		int pad = padding();
		int right = boxWidth + 2 * pad, bottom = boxHeight + 2 * pad;

		g.pose().pushMatrix();
		g.pose().translate(x, y);
		if (Config.SIZE.value != 100) g.pose().scale(scale());

		if (Config.BACKGROUND.value) {
			g.fill(0, 0, right, bottom, Config.argb(Config.BG_OPACITY.value, Config.BG_RED.value, Config.BG_GREEN.value, Config.BG_BLUE.value));
		}
		if (Config.BORDER.value) frame(g, 0, 0, right, bottom, color);

		for (int i = 0; i < lines.length; i++) {
			if (widths[i] == 0) continue;
			int lx = pad + (boxWidth - widths[i]) * Config.ALIGN.value / 2;
			g.text(font, lines[i], lx, pad + i * LINE, color, Config.SHADOW.value);
		}
		if (Config.GRAPH.value) {
			int gx = pad + (boxWidth - Config.GRAPH_WIDTH.value) * Config.ALIGN.value / 2;
			graph(g, gx, pad + boxHeight, color);
		}
		g.pose().popMatrix();
	}

	static void frame(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
		g.fill(x0, y0, x1, y0 + 1, color);
		g.fill(x0, y1 - 1, x1, y1, color);
		g.fill(x0, y0 + 1, x0 + 1, y1 - 1, color);
		g.fill(x1 - 1, y0 + 1, x1, y1 - 1, color);
	}

	/** One bar per frame, newest on the right. The full height is 50 ms (20 FPS). Equal neighbors share one rectangle. */
	private static void graph(GuiGraphicsExtractor g, int x, int bottom, int color) {
		int w = Config.GRAPH_WIDTH.value, h = Config.GRAPH_HEIGHT.value;
		int start = 0, bar = barHeight(w - 1, h);
		for (int i = 1; i <= w; i++) {
			int b = i < w ? barHeight(w - 1 - i, h) : -1;
			if (b == bar) continue;
			if (bar > 0) g.fill(x + start, bottom - bar, x + i, bottom, color);
			start = i;
			bar = b;
		}
	}

	private static int barHeight(int age, int h) {
		float ms = Stats.past(age);
		return ms <= 0 ? 0 : Math.clamp(Math.round(ms * h / 50), 1, h);
	}

	private static int color(long now) {
		switch (Config.COLOR_MODE.value) {
			case Config.BY_FPS: {
				int o = Config.OPACITY.value;
				if (Stats.fps < Config.LOW.value) return Config.argb(o, 255, 85, 85);
				if (Stats.fps < Config.GOOD.value) return Config.argb(o, 255, 255, 85);
				return Config.argb(o, 85, 255, 85);
			}
			case Config.RAINBOW: {
				// speed 100 = one round per second
				double hue = now / 1e9 * Config.RAINBOW_SPEED.value / 100 % 1 * 6;
				return Config.argb(Config.OPACITY.value, channel(hue + 5), channel(hue + 3), channel(hue + 1));
			}
			default:
				return Config.color();
		}
	}

	private static int channel(double k) {
		k %= 6;
		return (int) Math.round(255 * (1 - 0.7 * Math.clamp(Math.min(k, 4 - k), 0, 1)));
	}

	/** Looked up by name, because the holder class may move between versions. Missing means "never open". */
	private static boolean f3Open(Minecraft mc) {
		if (!f3Searched) {
			f3Searched = true;
			try {
				f3Holder = Minecraft.class.getField("debugEntries").get(mc);
				f3Visible = f3Holder.getClass().getMethod("isOverlayVisible");
			} catch (ReflectiveOperationException | RuntimeException e) {
				f3Visible = null;
			}
		}
		if (f3Visible == null) return false;
		try {
			return (Boolean) f3Visible.invoke(f3Holder);
		} catch (ReflectiveOperationException | RuntimeException e) {
			f3Visible = null;
			return false;
		}
	}
}
