package kuroneko.questlogtabs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.QuestlogClient;
import org.infernalstudios.questlog.QuestlogClientEvents;
import org.infernalstudios.questlog.client.gui.components.QuestlogOpenButton;
import org.infernalstudios.questlog.client.gui.screen.QuestlogScreen;
import org.infernalstudios.questlog.core.quests.Quest;
import sfiomn.legendarytabs.client.screens.TabButton;
import sfiomn.legendarytabs.data.TabRegistry;

/** The tab itself is data: data/legendarytabs/tabs/questlog.json. Legendary Tabs places, draws and clicks it. This class only opens the screen, removes Questlog's own button and draws Questlog's quest mark on the tab. */
@Mod(value = QuestlogTabs.ID, dist = Dist.CLIENT)
public final class QuestlogTabs {
    public static final String ID = "questlogtabs", TAB = "questlog";

    public QuestlogTabs() {
        // After Legendary Tabs, which adds and draws its tabs in the same events
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.Init.Post.class, QuestlogTabs::onInit);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.Render.Post.class, QuestlogTabs::onRender);
    }

    /** Called by Legendary Tabs when the tab is clicked. Closing the questlog leads back to the inventory if it was opened there. */
    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new QuestlogScreen(mc.screen instanceof InventoryScreen ? mc.screen : null));
    }

    private static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen) || TabRegistry.getInstance().getTab(TAB) == null) return;
        boolean tabs = false;
        List<GuiEventListener> buttons = new ArrayList<>();
        for (GuiEventListener child : event.getListenersList()) {
            if (child instanceof TabButton) tabs = true;
            else if (child instanceof QuestlogOpenButton) buttons.add(child);
        }
        if (tabs) buttons.forEach(event::removeListener);       // no tabs shown, as on a very small window: the button stays
    }

    private static void onRender(ScreenEvent.Render.Post event) {
        TabButton tab = tab(event.getScreen());
        if (tab == null || !tab.visible || tab.isDisabled) return;
        var settings = Questlog.getConfig().button;
        Quest quest = settings.showBadge ? waiting() : null;
        if (quest == null) return;
        if (tab.isMouseOver(event.getMouseX(), event.getMouseY())) tab.setTooltip(Tooltip.create(Component.translatable("questlog.gui.open_notification", quest.getDisplay().getTitle())));
        var badge = quest.getDisplay().getBadge();
        if (badge == null) badge = QuestlogOpenButton.DEFAULT_BADGE;
        GuiGraphics gui = event.getGuiGraphics();
        gui.pose().pushPose();
        if (settings.bobbingBadge) gui.pose().translate(0, (float) Math.sin((Minecraft.getInstance().level.getGameTime() + event.getPartialTick()) * .2) * 1.5F, 0);
        badge.blit(gui, tab.getX() + 14, tab.getY() - 4);
        gui.pose().popPose();
    }

    private static TabButton tab(Screen screen) {
        for (GuiEventListener child : screen.children()) if (child instanceof TabButton b && b.tabBase != null && b.tabBase.getId().equals(TAB)) return b;
        return null;
    }

    /** The quest Questlog's own button would point at: the newest message, or else one with an uncollected reward. */
    private static Quest waiting() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        if (QuestlogClientEvents.mostRecentNotificationQuest != null) return QuestlogClientEvents.mostRecentNotificationQuest;
        for (Quest quest : QuestlogClient.getLocal().getAllQuests()) if (quest.isCompleted() && !quest.isRewarded()) return quest;
        return null;
    }
}
