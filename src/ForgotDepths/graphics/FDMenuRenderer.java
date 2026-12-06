package ForgotDepths.graphics;

import ForgotDepths.FDMain;
import ForgotDepths.FDVars;
import arc.Core;
import arc.graphics.g2d.Draw;
import arc.util.Time;
import mindustry.graphics.MenuRenderer;

public class FDMenuRenderer extends MenuRenderer {
    int variant;
    float time;
    public int frames = 3;
    public float interval = 20f;
    int frame = 1;
    public FDMenuRenderer(int variant) {
        this.variant = variant;
    }

    public void render() {
        time += Time.delta;
        if (time > interval){
            frame += 1;
            time = 0;
        }
        if (frame > frames){
            frame = 1;
        }
        Draw.rect(Core.atlas.find(FDMain.modName +"-menu-" + variant + "-" + frame), (float)Core.graphics.getWidth() / 2.0F, (float)Core.graphics.getHeight() / 2.0F);

    }
}
