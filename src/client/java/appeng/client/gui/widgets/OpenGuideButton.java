package appeng.client.gui.widgets;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import appeng.core.localization.ButtonToolTips;
import appeng.util.Icons;

public class OpenGuideButton extends IconButton {
    public OpenGuideButton(OnPress onPress) {
        super(onPress);
    }

    @Override
    public List<Component> getTooltipMessage() {
        return List.of(
                ButtonToolTips.OpenGuide.text(),
                ButtonToolTips.OpenGuideDetail.text());
    }

    @Override
    protected Identifier getIcon() {
        return Icons.HELP;
    }
}
