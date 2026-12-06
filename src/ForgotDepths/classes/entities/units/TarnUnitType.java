package ForgotDepths.classes.entities.units;

import arc.graphics.Color;
import mindustry.gen.Unit;
import mindustry.type.UnitType;

public class TarnUnitType extends UnitType{
    public TarnUnitType(String name) {
        super(name);
        outlineColor = mechLegColor = Color.valueOf("03031c");
        researchCostMultiplier = 0;
    }

}
