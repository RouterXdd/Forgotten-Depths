package ForgotDepths.classes.blocks.power;

import ForgotDepths.graphics.FDPal;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Units;
import mindustry.graphics.*;
import mindustry.world.Tile;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.meta.Stat;

public class LinkLessNode extends PowerNode {
    public float effectChance = 0.15f;
    public LinkLessNode(String name) {
        super(name);
        laserScale = 0;
        update = true;
    }
    public void setBars() {
        super.setBars();
        this.removeBar("connections");
    }
    public void setStats() {
        super.setStats();
        this.stats.remove(Stat.powerConnections);
    }
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        Tile tile = Vars.world.tile(x, y);
        if (tile != null && this.autolink) {
            Lines.stroke(1.0F);
            Draw.color(Pal.placing);
            Drawf.circles((float)(x * 8) + this.offset, (float)(y * 8) + this.offset, this.laserRange * 8.0F);
            Draw.reset();
        }
    }
    public class LinkLessNodeBuild extends PowerNodeBuild {
        @Override
        public void updateTile() {
            if (canConsume() && efficiency == 1) {
                Units.nearbyBuildings(x, y, laserRange * 8, other -> {
                    if (other instanceof LinkLessNode.LinkLessNodeBuild && other != this) {
                        if (Mathf.chance(effectChance)) Fx.chainLightning.at(x, y, 0, FDPal.shockColor, other);
                    }
                });
            }
        }
    }
}
