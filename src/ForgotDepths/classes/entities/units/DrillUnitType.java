package ForgotDepths.classes.entities.units;

import ForgotDepths.classes.entities.comp.Drillc;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.game.Team;
import mindustry.gen.Unit;

public class DrillUnitType extends TarnUnitType {
    public DrillUnitType(String name) {
        super(name);
    }
    @Override
    public boolean targetable(Unit unit, Team targeter){
        if (unit instanceof Drillc d) {
            return !d.under() || unit.isShooting();
        }
        return hittable;
    }

    @Override
    public boolean hittable(Unit unit){
        if (unit instanceof Drillc d) {
            return !d.under() || unit.isShooting();
        }
        return hittable;
    }

    @Override
    public void draw(Unit unit){
        if (unit instanceof Drillc d){
            if (d.under() && !unit.isShooting()){
                if (Mathf.chance(0.45f)) Fx.breakProp.at(unit.x, unit.y, unit.floorOn().mapColor);
                return;
            } else super.draw(unit);
        }
        super.draw(unit);
    }


}
