package fpstext;

/** Ready-made looks. They keep position, visibility and measuring options. */
enum Design {
	CLASSIC, CLEAR, BOX, TRAFFIC_LIGHT, PRO, RAINBOW;

	private static int next;

	/** Applies the next design, starting with the second one because the first is the default look. */
	static void applyNext() {
		next = (next + 1) % values().length;
		values()[next].apply();
	}

	void apply() {
		for (Config.Option o : new Config.Option[] {Config.FORMAT, Config.SIZE, Config.SHADOW, Config.BOLD, Config.ITALIC, Config.ALIGN,
				Config.COLOR_MODE, Config.RED, Config.GREEN, Config.BLUE, Config.OPACITY, Config.RAINBOW_SPEED,
				Config.BACKGROUND, Config.BORDER, Config.BG_RED, Config.BG_GREEN, Config.BG_BLUE, Config.BG_OPACITY, Config.PADDING,
				Config.GRAPH, Config.GRAPH_WIDTH, Config.GRAPH_HEIGHT}) {
			o.reset();
		}
		switch (this) {
			case CLASSIC -> { }
			case CLEAR -> {
				Config.OPACITY.value = 100;
				Config.SHADOW.value = true;
			}
			case BOX -> {
				Config.OPACITY.value = 100;
				Config.BACKGROUND.value = true;
				Config.PADDING.value = 4;
			}
			case TRAFFIC_LIGHT -> {
				Config.COLOR_MODE.value = Config.BY_FPS;
				Config.OPACITY.value = 100;
				Config.SHADOW.value = true;
			}
			case PRO -> {
				Config.FORMAT.value = "%fps% FPS | avg %avg%  1% low %low%";
				Config.COLOR_MODE.value = Config.BY_FPS;
				Config.OPACITY.value = 100;
				Config.BACKGROUND.value = true;
				Config.GRAPH.value = true;
				Config.GRAPH_WIDTH.value = 100;
				Config.PADDING.value = 4;
				Config.ALIGN.value = 0;
			}
			case RAINBOW -> {
				Config.COLOR_MODE.value = Config.RAINBOW;
				Config.OPACITY.value = 100;
				Config.SHADOW.value = true;
				Config.BOLD.value = true;
			}
		}
	}
}
