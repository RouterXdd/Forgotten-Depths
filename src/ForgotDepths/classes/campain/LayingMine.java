package ForgotDepths.classes.campain;

import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.gen.Building;
import mindustry.graphics.*;
import mindustry.logic.Ranged;
import mindustry.world.Block;

import static mindustry.Vars.*;

public class LayingMine extends Block {
    public float activationRange = 8 * 2.8f;
    public float explosionDamage = 600, explosionRange = 8 * 25;
    public LayingMine(String name) {
        super(name);
        solid = true;
        update = true;
        targetable = false;
    }
    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, activationRange, Pal.remove);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, explosionRange, Pal.accent);
    }

    public class LayingMineBuild extends Building implements Ranged {
        @Override
        public void updateTile(){
            Units.nearbyEnemies(null, x, y, activationRange, unit -> {
                kill();
            });
        }
        @Override
        public void afterDestroyed(){
            Damage.damage(null, x, y, explosionRange, explosionDamage);
            Units.nearbyEnemies(null, x, y, explosionRange, unit -> {
                unit.apply(StatusEffects.burning, 150);
            });
        }

        @Override
        public void drawSelect(){
            Drawf.dashCircle(x, y, activationRange, Pal.remove);
            Drawf.dashCircle(x, y, range(), Pal.accent);
        }

        @Override
        public float range() {
            return explosionRange;
        }
    }
}
