package dev.hairflow.ui;

import dev.hairflow.data.HairPreset;
import dev.hairflow.data.PresetStore;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;

/** Этап 1: простое окно-заготовка. Визуальный редактор со скином и 3D-предпросмотром добавим на этапе 2. */
public final class HairEditorScreen extends Screen {
    private final HairPreset preset = new HairPreset();
    private Component status = Component.empty();

    public HairEditorScreen() {
        super(Component.translatable("hairflow.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 30;
        addRenderableWidget(Button.builder(Component.translatable("hairflow.button.add_strand"), b -> {
            HairPreset.Strand s = new HairPreset.Strand();
            s.id = "strand_" + (preset.strands.size() + 1);
            preset.strands.add(s);
        }).bounds(cx - 100, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("hairflow.button.save"), b -> {
            try {
                PresetStore.save(preset);
                status = Component.translatable("hairflow.status.saved");
            } catch (IOException e) {
                status = Component.translatable("hairflow.status.error");
            }
        }).bounds(cx - 100, y + 26, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("hairflow.button.close"), b -> onClose())
                .bounds(cx - 100, y + 52, 200, 20).build());
    }
}
