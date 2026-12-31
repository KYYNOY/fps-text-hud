package fpstext;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** All settings. Every profile is one file in the config folder. */
final class Config {
	static final int PROFILES = 3;

	private static final List<Option> OPTIONS = new ArrayList<>();

	static final Bool ENABLED = new Bool("enabled", true);

	// Text
	static final Text FORMAT = new Text("format", "%fps% FPS");
	static final Int SIZE = new Int("size", 100, 50, 400, 5);
	static final Bool SHADOW = new Bool("shadow", false);
	static final Bool BOLD = new Bool("bold", false);
	static final Bool ITALIC = new Bool("italic", false);
	/** 0 left, 1 center, 2 right */
	static final Int ALIGN = new Int("align", 1, 0, 2, 1);

	// Color
	static final int FIXED = 0, BY_FPS = 1, RAINBOW = 2;
	static final Int COLOR_MODE = new Int("colorMode", FIXED, 0, 2, 1);
	static final Int RED = new Int("red", 255, 0, 255, 1);
	static final Int GREEN = new Int("green", 255, 0, 255, 1);
	static final Int BLUE = new Int("blue", 255, 0, 255, 1);
	static final Int OPACITY = new Int("opacity", 75, 5, 100, 5);
	static final Int LOW = new Int("lowFps", 30, 5, 240, 5);
	static final Int GOOD = new Int("goodFps", 60, 10, 360, 5);
	static final Int RAINBOW_SPEED = new Int("rainbowSpeed", 20, 1, 100, 1);

	// Background
	static final Bool BACKGROUND = new Bool("background", false);
	static final Bool BORDER = new Bool("border", false);
	static final Int BG_RED = new Int("backgroundRed", 0, 0, 255, 1);
	static final Int BG_GREEN = new Int("backgroundGreen", 0, 0, 255, 1);
	static final Int BG_BLUE = new Int("backgroundBlue", 0, 0, 255, 1);
	static final Int BG_OPACITY = new Int("backgroundOpacity", 50, 5, 100, 5);
	static final Int PADDING = new Int("padding", 3, 0, 20, 1);

	// Values
	/** false: the number Minecraft shows in F3, true: measured over the update interval */
	static final Bool LIVE = new Bool("live", false);
	static final Int INTERVAL = new Int("intervalMs", 250, 50, 2000, 50);
	static final Int WINDOW = new Int("windowSeconds", 10, 1, 60, 1);
	/** 0: always visible */
	static final Int ONLY_BELOW = new Int("onlyBelowFps", 0, 0, 240, 5);
	static final Bool HIDE_F3 = new Bool("hideWithF3", true);
	static final Bool GRAPH = new Bool("graph", false);
	static final Int GRAPH_WIDTH = new Int("graphWidth", 60, 20, 200, 10);
	static final Int GRAPH_HEIGHT = new Int("graphHeight", 20, 8, 60, 2);

	// Position in percent of the free space: 50/50 is centered at every window size
	static final Num X = new Num("x", 50, 0, 100);
	static final Num Y = new Num("y", 25, 0, 100);
	static final Bool SNAP = new Bool("snap", true);

	static int profile = 1;

	private Config() { }

	static void reset() {
		for (Option o : OPTIONS) o.reset();
	}

	static int color() {
		return argb(OPACITY.value, RED.value, GREEN.value, BLUE.value);
	}

	static int argb(int opacity, int r, int g, int b) {
		return Math.round(Math.max(5, opacity) * 2.55f) << 24 | r << 16 | g << 8 | b;
	}

	static void setColor(int rgb) {
		RED.value = rgb >> 16 & 255;
		GREEN.value = rgb >> 8 & 255;
		BLUE.value = rgb & 255;
	}

	private static Path dir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	private static Path file() {
		return dir().resolve(profile == 1 ? "fpstext.properties" : "fpstext-" + profile + ".properties");
	}

	/** Loads the profile used last. */
	static void start() {
		try {
			Path f = dir().resolve("fpstext-profile.txt");
			if (Files.isRegularFile(f)) profile = Math.clamp(Integer.parseInt(Files.readString(f).trim()), 1, PROFILES);
		} catch (IOException | NumberFormatException e) {
			profile = 1;
		}
		load();
	}

	static void nextProfile() {
		save();
		profile = profile % PROFILES + 1;
		try {
			Files.createDirectories(dir());
			Files.writeString(dir().resolve("fpstext-profile.txt"), "" + profile);
		} catch (IOException e) {
			System.err.println("[FPS Text HUD] Could not save profile: " + e);
		}
		load();
	}

	static void load() {
		reset();
		if (!Files.isRegularFile(file())) return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(file())) {
			p.load(r);
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("[FPS Text HUD] Could not read settings, using defaults: " + e);
			return;
		}
		for (Option o : OPTIONS) {
			String v = p.getProperty(o.key);
			if (v == null) continue;
			try {
				o.read(v);
			} catch (NumberFormatException e) {
				o.reset();
			}
		}
	}

	static void save() {
		Properties p = new Properties();
		for (Option o : OPTIONS) p.setProperty(o.key, o.write());
		try {
			Files.createDirectories(dir());
			try (Writer w = Files.newBufferedWriter(file())) {
				p.store(w, "FPS Text HUD");
			}
		} catch (IOException e) {
			System.err.println("[FPS Text HUD] Could not save settings: " + e);
		}
	}

	abstract static class Option {
		final String key;

		Option(String key) {
			this.key = key;
			OPTIONS.add(this);
		}

		abstract void reset();

		abstract void read(String s);

		abstract String write();
	}

	static final class Bool extends Option {
		private final boolean def;
		boolean value;

		Bool(String key, boolean def) {
			super(key);
			this.def = value = def;
		}

		@Override void reset() { value = def; }
		@Override void read(String s) { value = Boolean.parseBoolean(s.trim()); }
		@Override String write() { return "" + value; }
	}

	static final class Int extends Option {
		final int def, min, max, step;
		int value;

		Int(String key, int def, int min, int max, int step) {
			super(key);
			this.def = value = def;
			this.min = min;
			this.max = max;
			this.step = step;
		}

		void set(double v) {
			value = Math.clamp(Math.round(v), min, max);
		}

		@Override void reset() { value = def; }

		@Override void read(String s) {
			double d = Double.parseDouble(s);
			if (Double.isNaN(d)) throw new NumberFormatException();
			set(d);
		}

		@Override String write() { return "" + value; }
	}

	static final class Num extends Option {
		private final double def, min, max;
		double value;

		Num(String key, double def, double min, double max) {
			super(key);
			this.def = value = def;
			this.min = min;
			this.max = max;
		}

		void set(double v) {
			value = Math.clamp(v, min, max);
		}

		@Override void reset() { value = def; }

		@Override void read(String s) {
			double d = Double.parseDouble(s);
			if (Double.isNaN(d)) throw new NumberFormatException();
			set(d);
		}

		@Override String write() { return "" + value; }
	}

	static final class Text extends Option {
		private final String def;
		String value;

		Text(String key, String def) {
			super(key);
			this.def = value = def;
		}

		@Override void reset() { value = def; }
		@Override void read(String s) { value = s.length() > 200 ? s.substring(0, 200) : s; }
		@Override String write() { return value; }
	}
}
