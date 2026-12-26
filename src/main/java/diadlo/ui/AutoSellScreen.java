package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AutoSellScreen extends TestScreen {
    public AutoSellScreen() {
        super(TestScreen.ScreenMode.AUTO_SELL);
    }
}
