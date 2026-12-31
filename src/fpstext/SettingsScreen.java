package fpstext;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Live preview on top (drag to move, scroll to resize), pages with all options below. */
public final class SettingsScreen extends Screen {
	private static final String[] PAGES = {"text", "color", "background", "values", "position"};
	private static final int ROWS = 5;
	private static final int SNAP = 4;
	private static final int GRAB = 4;
	private static final int[] PALETTE = {0xFFFFFF, 0xFFFF55, 0xFFAA00, 0xFF5555, 0xFF55FF, 0xAA55FF, 0x5555FF, 0x55FFFF, 0x55FF55, 0x000000};
	private static final String[] TEMPLATES = {
			"%fps% FPS",
			"FPS: %fps%",
			"%fps%",
			"%fps% FPS (%ms% ms)",
			"%fps% FPS | min %min% / avg %avg% / max %max%",
			"%fps% FPS | 1% low: %low%",
			"%fps% FPS | %x% / %y% / %z% | %time%"
	};

	private static int page;

	private final Screen parent;
	private boolean dragging, moved;
	private double grabX, grabY, pressX, pressY;
	private int left, right, column, row;

	public SettingsScreen(Screen parent) {
		super(Component.translatable("fpstext.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int total = Math.min(304, width - 8);
		left = (width - total) / 2;
		column = (total - 4) / 2;
		right = left + column + 4;
		row = height - (ROWS + 2) * 21 - 3;

		int tab = (total - 2 * (PAGES.length - 1)) / PAGES.length;
		for (int i = 0; i < PAGES.length; i++) {
			int target = i;
			String name = "fpstext.page." + PAGES[i] + (i == page ? ".open" : "");
			button(left + i * (tab + 2), tab, () -> Component.translatable(name), () -> {
				page = target;
				reopen();
			});
		}
		row += 21;

		switch (page) {
			case 0 -> textPage(total);
			case 1 -> colorPage();
			case 2 -> backgroundPage();
			case 3 -> valuesPage();
			default -> positionPage(total);
		}

		row = height - 21 - 3;
		int third = (total - 4) / 3;
		button(left, third, () -> Component.translatable("fpstext.profile", Config.profile), () -> {
			Config.nextProfile();
			reopen();
		});
		button(left + third + 2, third, () -> Component.translatable("fpstext.reset"), () -> {
			Config.reset();
			reopen();
		});
		button(left + 2 * (third + 2), third, () -> Component.translatable("fpstext.done"), this::onClose);
	}

	private void textPage(int total) {
		EditBox box = new EditBox(Minecraft.getInstance().font, left + 1, row + 1, total - 2, 18, null, Component.translatable("fpstext.format"));
		box.setMaxLength(200);
		box.setValue(Config.FORMAT.value);
		box.setResponder(t -> {
			Config.FORMAT.value = t;
			Overlay.changed();
		});
		addRenderableWidget(box);
		row += 21;
		button(left, column, () -> Component.translatable("fpstext.template"), () -> {
			int next = 0;
			for (int i = 0; i < TEMPLATES.length; i++) {
				if (TEMPLATES[i].equals(Config.FORMAT.value)) next = (i + 1) % TEMPLATES.length;
			}
			box.setValue(TEMPLATES[next]);
		});
		choice(right, "align", Config.ALIGN);
		row += 21;
		toggle(left, "bold", Config.BOLD);
		toggle(right, "italic", Config.ITALIC);
		row += 21;
		toggle(left, "shadow", Config.SHADOW);
		slider(right, "size", Config.SIZE);
		row += 21;
		button(left, total, () -> Component.translatable("fpstext.design"), () -> {
			Design.applyNext();
			reopen();
		});
	}

	private void colorPage() {
		choice(left, "colorMode", Config.COLOR_MODE);
		button(right, column, () -> Component.translatable("fpstext.palette"), () -> {
			int now = Config.color() & 0xFFFFFF, next = 0;
			for (int i = 0; i < PALETTE.length; i++) {
				if (PALETTE[i] == now) next = (i + 1) % PALETTE.length;
			}
			Config.setColor(PALETTE[next]);
			reopen(); // moves the sliders
		});
		row += 21;
		slider(left, "red", Config.RED);
		slider(right, "green", Config.GREEN);
		row += 21;
		slider(left, "blue", Config.BLUE);
		slider(right, "opacity", Config.OPACITY);
		row += 21;
		slider(left, "lowFps", Config.LOW);
		slider(right, "goodFps", Config.GOOD);
		row += 21;
		slider(left, "rainbowSpeed", Config.RAINBOW_SPEED);
	}

	private void backgroundPage() {
		toggle(left, "background", Config.BACKGROUND);
		toggle(right, "border", Config.BORDER);
		row += 21;
		slider(left, "red", Config.BG_RED);
		slider(right, "green", Config.BG_GREEN);
		row += 21;
		slider(left, "blue", Config.BG_BLUE);
		slider(right, "opacity", Config.BG_OPACITY);
		row += 21;
		slider(left, "padding", Config.PADDING);
	}

	private void valuesPage() {
		toggle(left, "enabled", Config.ENABLED);
		toggle(right, "hideF3", Config.HIDE_F3);
		row += 21;
		toggle(left, "live", Config.LIVE);
		slider(right, "interval", Config.INTERVAL);
		row += 21;
		slider(left, "window", Config.WINDOW);
		slider(right, "onlyBelow", Config.ONLY_BELOW);
		row += 21;
		toggle(left, "graph", Config.GRAPH);
		slider(right, "graphWidth", Config.GRAPH_WIDTH);
		row += 21;
		slider(left, "graphHeight", Config.GRAPH_HEIGHT);
	}

	private void positionPage(int total) {
		int third = (total - 4) / 3;
		String[] names = {"\u2196", "\u2191", "\u2197", "\u2190", "\u25cf", "\u2192", "\u2199", "\u2193", "\u2198"};
		for (int i = 0; i < 9; i++) {
			int cx = i % 3, cy = i / 3;
			String name = names[i];
			button(left + cx * (third + 2), third, () -> Component.literal(name), () -> {
				Config.X.set(cx * 50);
				Config.Y.set(cy * 50);
				reopen();
			});
			if (cx == 2) row += 21;
		}
		addRenderableWidget(new Slider(left, row, column, "fpstext.x", 0, 1000, 1, Config.X.value * 10, 10, v -> Config.X.set(v / 10.0)));
		addRenderableWidget(new Slider(right, row, column, "fpstext.y", 0, 1000, 1, Config.Y.value * 10, 10, v -> Config.Y.set(v / 10.0)));
		row += 21;
		toggle(left, "snap", Config.SNAP);
	}

	// Building blocks

	private void button(int x, int w, Supplier<Component> label, Runnable action) {
		addRenderableWidget(Button.builder(label.get(), b -> {
			action.run();
			Overlay.changed();
			b.setMessage(label.get());
		}).bounds(x, row, w, 20).build());
	}

	private void toggle(int x, String name, Config.Bool option) {
		button(x, column, () -> Component.translatable("fpstext." + name + (option.value ? ".on" : ".off")), () -> option.value = !option.value);
	}

	private void choice(int x, String name, Config.Int option) {
		button(x, column, () -> Component.translatable("fpstext." + name + "." + option.value),
				() -> option.value = option.value >= option.max ? option.min : option.value + 1);
	}

	private void slider(int x, String name, Config.Int o) {
		addRenderableWidget(new Slider(x, row, column, "fpstext." + name, o.min, o.max, o.step, o.value, 1, o::set));
	}

	private void reopen() {
		Overlay.changed();
		Minecraft.getInstance().gui.setScreen(new SettingsScreen(parent));
	}

	// Moving the text

	private boolean over(double x, double y) {
		double dx = x - Overlay.left(width), dy = y - Overlay.top(height);
		return dx >= -GRAB && dy >= -GRAB && dx <= Overlay.width() + GRAB && dy <= Overlay.height() + GRAB;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (!over(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
		dragging = true;
		moved = false;
		pressX = event.x();
		pressY = event.y();
		grabX = pressX - Overlay.left(width);
		grabY = pressY - Overlay.top(height);
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!dragging) return super.mouseDragged(event, dx, dy);
		if (!moved && Math.abs(event.x() - pressX) < 2 && Math.abs(event.y() - pressY) < 2) return true;
		moved = true;
		Config.X.set(percent(event.x() - grabX, width - Overlay.width()));
		Config.Y.set(percent(event.y() - grabY, height - Overlay.height()));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (!dragging) return super.mouseReleased(event);
		dragging = false;
		if (moved) {
			if (page == 4) reopen(); // moves the position sliders
			else Config.save();
			return true;
		}
		// Not moved: it was a plain click, pass it on to a button that lies under the text.
		super.mouseClicked(event, false);
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (!over(x, y) || scrollY == 0) return super.mouseScrolled(x, y, scrollX, scrollY);
		Config.SIZE.set(Config.SIZE.value + (scrollY > 0 ? 5 : -5));
		Overlay.changed();
		if (page == 0) reopen(); // moves the size slider
		return true;
	}

	private static double percent(double pos, double free) {
		if (free <= 0) return 0;
		if (Config.SNAP.value && Math.abs(pos - free / 2) <= SNAP) return 50;
		return pos * 100 / free;
	}

	// Drawing. 26.3 passes the mouse position and tick, 26.4 does not, so both forms exist (no @Override on purpose).

	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (!hideMenu()) super.extractRenderState(graphics);
		drawPreview(graphics);
	}

	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (!hideMenu()) super.extractRenderState(graphics, mouseX, mouseY, delta);
		drawPreview(graphics);
	}

	/** Nothing covers the view while the text is being moved. */
	private boolean hideMenu() {
		return dragging && moved;
	}

	/** No blur in a world, so the text is seen the way it will look in game. */
	public void extractBackground(GuiGraphicsExtractor graphics) {
		if (Minecraft.getInstance().player == null) super.extractBackground(graphics);
	}

	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (Minecraft.getInstance().player == null) super.extractBackground(graphics, mouseX, mouseY, delta);
	}

	private void drawPreview(GuiGraphicsExtractor graphics) {
		Overlay.tick();
		if (hideMenu() && Config.SNAP.value) {
			if (Config.X.value == 50) graphics.fill(width / 2, 0, width / 2 + 1, height, 0x60FFFFFF);
			if (Config.Y.value == 50) graphics.fill(0, height / 2, width, height / 2 + 1, 0x60FFFFFF);
		}
		int x0 = (int) Overlay.left(width) - GRAB;
		int y0 = (int) Overlay.top(height) - GRAB;
		int x1 = (int) Math.ceil(x0 + Overlay.width()) + 2 * GRAB;
		int y1 = (int) Math.ceil(y0 + Overlay.height()) + 2 * GRAB;
		Overlay.frame(graphics, x0, y0, x1, y1, dragging ? 0xFFFFFF55 : 0xA0FFFFFF);
		Overlay.draw(graphics);
		if (hideMenu()) return;
		var font = Minecraft.getInstance().font;
		graphics.centeredText(font, Component.translatable("fpstext.hint"), width / 2, 4, 0xFFFFFFFF);
		if (page == 0) {
			graphics.centeredText(font, Component.translatable("fpstext.help1"), width / 2, 15, 0xFFAAAAAA);
			graphics.centeredText(font, Component.translatable("fpstext.help2"), width / 2, 26, 0xFFAAAAAA);
		}
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(parent);
	}

	/** Called however the screen closes, also on disconnect or reset. */
	@Override
	public void removed() {
		super.removed();
		Config.save();
	}

	private interface Target {
		void set(int value);
	}

	/** Slider over whole numbers, shown divided by {@code divisor}. */
	private static final class Slider extends AbstractSliderButton {
		private final String key;
		private final int min, max, step, divisor;
		private final Target target;

		Slider(int x, int y, int w, String key, int min, int max, int step, double current, int divisor, Target target) {
			super(x, y, w, 20, Component.literal(""), (current - min) / (max - min));
			this.key = key;
			this.min = min;
			this.max = max;
			this.step = step;
			this.divisor = divisor;
			this.target = target;
			updateMessage();
		}

		private int number() {
			return Math.min(max, min + (int) Math.round(value * (max - min) / step) * step);
		}

		@Override
		protected void updateMessage() {
			int n = number();
			setMessage(n == 0 && key.endsWith("onlyBelow")
					? Component.translatable("fpstext.onlyBelow.off")
					: Component.translatable(key, divisor == 1 ? "" + n : "" + n / (double) divisor));
		}

		@Override
		protected void applyValue() {
			target.set(number());
			Overlay.changed();
		}
	}
}
