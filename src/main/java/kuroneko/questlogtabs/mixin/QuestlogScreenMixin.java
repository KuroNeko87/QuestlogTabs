package kuroneko.questlogtabs.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.client.gui.screen.QuestlogScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sfiomn.legendarytabs.client.screens.NextTabsButton;
import sfiomn.legendarytabs.client.screens.TabButton;

/** Questlog removes everything from its screen and builds it again when a chapter or the search is clicked. This puts the tabs back, and hides those that lie under the open search bar. */
@Mixin(value = QuestlogScreen.class, remap = false)
public abstract class QuestlogScreenMixin extends Screen {
    @Shadow private boolean searchExpanded;
    @Unique private final List<AbstractWidget> questlogtabs$tabs = new ArrayList<>();

    private QuestlogScreenMixin(Component title) { super(title); }

    @Inject(method = "refreshList", at = @At("HEAD"))
    private void questlogtabs$keep(CallbackInfo info) {
        questlogtabs$tabs.clear();
        for (GuiEventListener child : children()) if (child instanceof TabButton || child instanceof NextTabsButton) questlogtabs$tabs.add((AbstractWidget) child);
    }

    @Inject(method = "refreshList", at = @At("TAIL"))
    private void questlogtabs$putBack(CallbackInfo info) {
        var gui = Questlog.getConfig().gui;
        int search = (width - 245) / 2 + 1 + gui.mainPanelX + 245 - 193 + 12 + gui.searchBarX;      // left end of the open search bar, as in Questlog
        for (AbstractWidget tab : questlogtabs$tabs) {
            tab.visible = !searchExpanded || tab.getX() + tab.getWidth() <= search;
            addRenderableWidget(tab);
        }
    }
}
