package dev.cheat.client.gui.clickgui;

import dev.cheat.client.Client;
import dev.cheat.client.module.Category;
import dev.cheat.client.module.Module;
import dev.cheat.client.module.impl.client.ClickGuiModule;
import dev.cheat.client.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * LiquidBounce-style ClickGUI: one draggable panel per category.
 * Left click a module to toggle it, right click it to edit its settings and key bind.
 *
 * <p>Everything is drawn in a virtual coordinate space scaled by {@link #scale()}, so the GUI keeps the same
 * size whatever the game's GUI scale is. Mouse positions are converted with {@link #toVirtual}. The scale is
 * capped so that a panel always fits in the window, and panels are pulled back on screen when it changes.</p>
 */
public final class ClickGuiScreen extends Screen {
    private static final int REFERENCE_GUI_SCALE = 2;
    private static final int MARGIN = 6;
    /**
     * Smallest virtual area the GUI needs: one panel with a few rows, plus margins.
     */
    private static final int MIN_VIRTUAL_WIDTH = Theme.PANEL_WIDTH + MARGIN * 2;
    private static final int MIN_VIRTUAL_HEIGHT = Theme.HEADER_HEIGHT + Theme.MODULE_HEIGHT * 3 + MARGIN * 2;

    private final ClickGuiModule module;
    private final List<Panel> panels = new ArrayList<>();
    /**
     * Scale the layout was last fitted for; the panels are fitted again when it changes.
     */
    private float layoutScale = Float.NaN;

    public ClickGuiScreen(ClickGuiModule module) {
        super(Component.literal(Client.NAME + " ClickGUI"));
        this.module = module;
        for (Category category : Category.values()) {
            List<Module> modules = Client.modules().getModules(category);
            if (!modules.isEmpty()) panels.add(new Panel(category, module.panel(category), modules));
        }
    }

    /**
     * The configured scale, lowered when needed so that the GUI cannot be larger than the window.
     */
    private float scale() {
        float requested = (float) (module.scale.getDouble() * REFERENCE_GUI_SCALE / minecraft.getWindow().getGuiScale());
        float fit = Math.min((float) width / MIN_VIRTUAL_WIDTH, (float) height / MIN_VIRTUAL_HEIGHT);
        return fit > 0 ? Math.min(requested, fit) : requested;
    }

    private double toVirtual(double screenCoordinate) {
        return screenCoordinate / scale();
    }

    private int virtualWidth() {
        return (int) (width / scale());
    }

    private int virtualHeight() {
        return (int) (height / scale());
    }

    @Override
    protected void init() {
        fitLayout();
    }

    /**
     * If the saved/default layout does not fit the window at the current scale, flow the panels into rows that do.
     */
    private void fitLayout() {
        layoutScale = scale();
        int vw = virtualWidth();
        int vh = virtualHeight();
        boolean outside = panels.stream().anyMatch(p -> p.savedX() < 0 || p.savedY() < 0 || p.savedX() + Theme.PANEL_WIDTH > vw || p.savedY() + Theme.HEADER_HEIGHT > vh);
        if (!outside) {
            panels.forEach(Panel::clearPlacement);
            return;
        }
        int columns = Math.max(1, (vw - MARGIN) / (Theme.PANEL_WIDTH + MARGIN));
        int rows = (panels.size() + columns - 1) / columns;
        int rowStep = Theme.HEADER_HEIGHT + Theme.MODULE_HEIGHT * 3 + 10;
        if (rows > 1) {
            int available = (vh - MARGIN - Theme.HEADER_HEIGHT) / (rows - 1);
            rowStep = Math.clamp(available, Theme.HEADER_HEIGHT + 2, rowStep);
        }
        for (int i = 0; i < panels.size(); i++) {
            int x = MARGIN + (i % columns) * (Theme.PANEL_WIDTH + MARGIN);
            int y = MARGIN + (i / columns) * rowStep;
            panels.get(i).placeAt(x, Math.max(0, Math.min(y, vh - Theme.HEADER_HEIGHT)));
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (module.blur.isEnabled()) extractBlurredBackground(g);
        extractTransparentBackground(g);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        float scale = scale();
        if (scale != layoutScale) fitLayout();
        int mx = (int) toVirtual(mouseX);
        int my = (int) toVirtual(mouseY);
        int vw = virtualWidth();
        int vh = virtualHeight();
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);

        Panel hovered = null;
        for (int i = panels.size() - 1; i >= 0 && hovered == null; i--) {
            if (panels.get(i).isOver(mx, my)) hovered = panels.get(i);
        }
        for (Panel panel : panels) panel.render(g, mx, my, panel == hovered, vw, vh);

        if (module.descriptions.isEnabled()) {
            String description = null;
            for (int i = panels.size() - 1; i >= 0 && description == null; i--) {
                Panel panel = panels.get(i);
                if (panel.isOver(mx, my)) description = panel.getDescription(mx, my);
            }
            if (description != null && !description.isEmpty()) {
                int w = RenderUtil.width(description) + 8;
                int y = vh - RenderUtil.fontHeight() - 10;
                RenderUtil.rect(g, 4, y, w, RenderUtil.fontHeight() + 6, Theme.TOOLTIP);
                RenderUtil.rect(g, 4, y, 1, RenderUtil.fontHeight() + 6, Theme.accent());
                RenderUtil.text(g, description, 8, y + 3, Theme.TEXT, false);
            }
        }
        String footer = Client.NAME + " " + Client.VERSION;
        RenderUtil.text(g, footer, vw - RenderUtil.width(footer) - 4, vh - RenderUtil.fontHeight() - 4, Theme.TEXT_DIM, true);

        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = toVirtual(event.x());
        double my = toVirtual(event.y());
        // Topmost panel first; the clicked panel moves to the front.
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel panel = panels.get(i);
            if (panel.isOver(mx, my)) {
                panel.mouseClicked(mx, my, event.button());
                panels.remove(i);
                panels.add(panel);
                // Let the other panels reset transient state (e.g. stop waiting for a key bind).
                for (Panel other : panels) {
                    if (other != panel) other.mouseClicked(Double.NaN, Double.NaN, event.button());
                }
                return true;
            }
        }
        for (Panel panel : panels) panel.mouseClicked(Double.NaN, Double.NaN, event.button());
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        for (Panel panel : panels) panel.mouseReleased(toVirtual(event.x()), toVirtual(event.y()), event.button());
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double mx = toVirtual(mouseX);
        double my = toVirtual(mouseY);
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel panel = panels.get(i);
            if (panel.isOver(mx, my)) {
                panel.mouseScrolled(mx, my, scrollY);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        double mx = toVirtual(mouseX);
        double my = toVirtual(mouseY);
        for (Panel panel : panels) panel.mouseMoved(mx, my);
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        // While a bind row waits for a key, every key (including Escape) goes to it.
        for (Panel panel : panels) {
            if (panel.isListening()) {
                panel.keyPressed(event.key());
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(@NonNull CharacterEvent event) {
        for (Panel panel : panels) {
            if (panel.isListening()) return panel.charTyped(event.codepoint());
        }
        return super.charTyped(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        panels.forEach(Panel::defocus);
        Client.config().save();
        super.removed();
    }
}
