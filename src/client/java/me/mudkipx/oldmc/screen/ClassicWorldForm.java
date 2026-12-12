package me.mudkipx.oldmc.screen;

import me.mudkipx.oldmc.config.ClientCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The two pages share the current game's world creation state and vanilla action buttons. */
public final class ClassicWorldForm {
    private static final Logger LOGGER = LoggerFactory.getLogger("OldMC");
    private final WorldCreationUiState state;
    private final EditBox name, seed;
    private final AbstractWidget mode, difficulty, commands, type, customize, packs, rules, experiments;
    private final CycleButton<Boolean> structures, chest;
    private final Button page, create, cancel;
    private boolean more;

    private ClassicWorldForm(WorldCreationUiState state, EditBox name, EditBox seed, AbstractWidget mode,
                            AbstractWidget difficulty, AbstractWidget commands, AbstractWidget type,
                            AbstractWidget customize, AbstractWidget packs, AbstractWidget rules,
                            AbstractWidget experiments, Button create, Button cancel, Runnable switchPage) {
        this.state = state;
        this.name = name;
        this.seed = seed;
        this.mode = mode;
        this.difficulty = difficulty;
        this.commands = commands;
        this.type = type;
        this.customize = customize;
        this.packs = packs;
        this.rules = rules;
        this.experiments = experiments;
        this.create = create;
        this.cancel = cancel;
        structures = WorldFormButtons.onOffBuilder(state.isGenerateStructures()).create(
                Component.translatable("selectWorld.mapFeatures"), (button, value) -> state.setGenerateStructures(value));
        chest = WorldFormButtons.onOffBuilder(state.isBonusChest()).create(
                Component.translatable("selectWorld.bonusItems"), (button, value) -> state.setBonusChest(value));
        page = Button.builder(Component.empty(), b -> switchPage.run()).build();
        seed.setHint(Component.empty());
    }

    public static ClassicWorldForm fromTabs(List<Tab> tabs, WorldCreationUiState state,
                                            Button create, Button cancel, Runnable switchPage) {
        if (tabs.size() != 3) {
            logFallback("expected 3 tabs, found {}.", tabs.size());
            return null;
        }
        if (create == null || cancel == null) {
            logFallback("missing footer button '{}'.", create == null ? "selectWorld.create" : "gui.cancel");
            return null;
        }
        var controls = new HashMap<String, AbstractWidget>();
        for (Tab tab : tabs) {
            List<AbstractWidget> widgets = new ArrayList<>();
            tab.visitChildren(widgets::add);
            String previousLabel = "";
            for (AbstractWidget widget : widgets) {
                String key = WidgetLabels.optionKey(widget.getMessage());
                if (widget instanceof StringWidget && (key.equals("selectWorld.enterName")
                        || key.equals("selectWorld.enterSeed") || key.equals("selectWorld.mapFeatures")
                        || key.equals("selectWorld.bonusItems"))) {
                    previousLabel = key;
                    continue;
                }
                // Vanilla's two World-tab switches display only On/Off after a separate text label.
                if (widget instanceof CycleButton<?> cycle && cycle.getValue() instanceof Boolean
                        && (key.equals("options.on") || key.equals("options.off"))
                        && (previousLabel.equals("selectWorld.mapFeatures") || previousLabel.equals("selectWorld.bonusItems"))) {
                    key = previousLabel;
                }
                previousLabel = "";
                if (controls.putIfAbsent(key, widget) != null) {
                    logFallback("duplicate control key '{}' ({}).", displayKey(key), widget.getClass().getName());
                    return null;
                }
            }
        }
        // Preserve the original tabs when another mod adds controls we cannot represent.
        EditBox name = takeControl(controls, "selectWorld.enterName", EditBox.class);
        if (name == null) return null;
        EditBox seed = takeControl(controls, "selectWorld.enterSeed", EditBox.class);
        if (seed == null) return null;
        CycleButton<?> mode = takeControl(controls, "selectWorld.gameMode", CycleButton.class);
        if (mode == null) return null;
        CycleButton<?> difficulty = takeControl(controls, "options.difficulty", CycleButton.class);
        if (difficulty == null) return null;
        CycleButton<?> commands = takeControl(controls, "selectWorld.allowCommands", CycleButton.class);
        if (commands == null) return null;
        if (!(commands.getValue() instanceof Boolean)) {
            logFallback("control 'selectWorld.allowCommands' does not have a boolean value.");
            return null;
        }
        CycleButton<?> type = takeControl(controls, "selectWorld.mapType", CycleButton.class);
        if (type == null) return null;
        Button customize = takeControl(controls, "selectWorld.customizeType", Button.class);
        if (customize == null) return null;
        Button packs = takeControl(controls, "selectWorld.dataPacks", Button.class);
        if (packs == null) return null;
        Button rules = takeControl(controls, "selectWorld.gameRules", Button.class);
        if (rules == null) return null;
        Button experiments = takeControl(controls, "selectWorld.experiments", Button.class);
        if (experiments == null) return null;
        if (takeControl(controls, "selectWorld.mapFeatures", CycleButton.class) == null
                || takeControl(controls, "selectWorld.bonusItems", CycleButton.class) == null) return null;
        if (!controls.isEmpty()) {
            var extra = controls.entrySet().iterator().next();
            logFallback("unexpected control '{}' ({}).", displayKey(extra.getKey()), extra.getValue().getClass().getName());
            return null;
        }
        return new ClassicWorldForm(state, name, seed, mode, difficulty, commands, type, customize,
                packs, rules, experiments, create, cancel, switchPage);
    }

    private static <T extends AbstractWidget> T takeControl(Map<String, AbstractWidget> controls, String key, Class<T> type) {
        AbstractWidget widget = controls.remove(key);
        if (type.isInstance(widget)) return type.cast(widget);
        if (widget == null) {
            logFallback("missing control '{}'.", key);
        } else {
            logFallback("control '{}' expected {}, found {}.", key, type.getName(), widget.getClass().getName());
        }
        return null;
    }

    private static String displayKey(String key) {
        return key.isEmpty() ? "<no translation key>" : key;
    }

    public static void logFallback(String reason, Object... arguments) {
        LOGGER.debug("[OldMC] Keeping the vanilla world creation tabs: " + reason, arguments);
    }

    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        List.of(name, seed, mode, difficulty, structures, type, customize, commands, packs, chest,
                rules, experiments, page, create, cancel).forEach(consumer);
    }

    public boolean more() {
        return more;
    }

    public EditBox show(boolean advanced) {
        more = advanced;
        ClientCompat.setVisible(name, !more);
        ClientCompat.setVisible(mode, !more);
        ClientCompat.setVisible(difficulty, !more);
        ClientCompat.setVisible(rules, !more);
        ClientCompat.setVisible(type, more);
        ClientCompat.setVisible(seed, more);
        ClientCompat.setVisible(experiments, more);
        page.setMessage(more ? CommonComponents.GUI_DONE : Component.translatable("oldmc.createWorld.moreOptions"));
        refresh();
        return more ? seed : name;
    }

    public void refresh() {
        boolean debug = state.isDebug();
        ClientCompat.setVisible(commands, !more && !debug);
        ClientCompat.setVisible(packs, !more && !debug);
        ClientCompat.setVisible(structures, more && !debug);
        ClientCompat.setVisible(chest, more && !debug);
        ClientCompat.setVisible(customize, more && !debug && state.getPresetEditor() != null);
        structures.setValue(state.isGenerateStructures());
        chest.setValue(state.isBonusChest());
        chest.active = !state.isHardcore();
        create.active = !name.getValue().isEmpty();
    }

    public boolean canCreate() {
        return create.active;
    }

    public void clearTabTooltips() {
        // The vanilla tabs reassign these tooltips when world creation settings change.
        name.setTooltip(null);
        mode.setTooltip(null);
        difficulty.setTooltip(null);
        commands.setTooltip(null);
        type.setTooltip(null);
    }

    public void position(int width, int height) {
        int center = width / 2, left = center - 155, right = center + 5;
        int footer = height - 28;
        // Vanilla can use a scaled height as low as 240. Keep the footer clear on smaller windows too.
        int lift = Math.min(0, footer - 209);
        place(name, center - 100, 60 + lift, 200);
        place(seed, center - 100, 60 + lift, 200);
        place(mode, left, 100 + lift, 150);
        place(difficulty, right, 100 + lift, 150);
        place(structures, left, 100 + lift, 150);
        place(type, right, 100 + lift, 150);
        place(customize, right, 120 + lift, 150);
        place(commands, left, 151 + lift, 150);
        place(packs, right, 151 + lift, 150);
        place(chest, left, 151 + lift, 150);
        place(rules, left, 185 + lift, 150);
        place(experiments, left, 185 + lift, 150);
        place(page, right, 185 + lift, 150);
        place(create, left, footer, 150);
        place(cancel, right, footer, 150);
    }

    private static void place(AbstractWidget widget, int x, int y, int width) {
        widget.setPosition(x, y);
        widget.setWidth(width);
    }

    @FunctionalInterface
    public interface Text {
        void draw(FormattedCharSequence line, int x, int y, int color);

        default void draw(Component text, int x, int y, int color) {
            draw(text.getVisualOrderText(), x, y, color);
        }
    }

    public void drawLabels(Font font, Component title, int width, Text text) {
        int center = width / 2, lift = name.getY() - 60, gray = 0xffa0a0a0;
        text.draw(title, center - font.width(title) / 2, 20 + lift, 0xffffffff);
        text.draw(Component.translatable(more ? "selectWorld.enterSeed" : "selectWorld.enterName"), center - 100, 47 + lift, gray);
        if (more) {
            text.draw(Component.translatable("selectWorld.seedInfo"), center - 100, 85 + lift, gray);
            if (ClientCompat.isVisible(structures)) text.draw(Component.translatable("selectWorld.mapFeatures.info"), center - 150, 122 + lift, gray);
            if (state.getWorldType().isAmplified()) {
                int y = 122 + lift;
                for (var line : font.split(Component.translatable("generator.minecraft.amplified.info"), 150)) {
                    text.draw(line, type.getX() + 2, y, gray);
                    y += font.lineHeight;
                }
            }
        } else {
            text.draw(Component.translatable("oldmc.createWorld.saveFolder", state.getTargetFolder()),
                    center - 100, 85 + lift, gray);
            String modeKey = state.isDebug() ? "spectator" : state.getGameMode().name().toLowerCase(Locale.ROOT);
            String prefix = "oldmc.createWorld." + modeKey;
            text.draw(Component.translatable(prefix + ".line1"), center - 150, 122 + lift, gray);
            text.draw(Component.translatable(prefix + ".line2"), center - 150, 134 + lift, gray);
            if (ClientCompat.isVisible(commands)) text.draw(Component.translatable("selectWorld.allowCommands.info"), center - 150, 172 + lift, gray);
        }
    }
}
