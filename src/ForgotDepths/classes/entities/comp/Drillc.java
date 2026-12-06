package ForgotDepths.classes.entities.comp;

import arc.math.Mathf;
import arc.util.io.*;
import mindustry.entities.Units;
import mindustry.gen.TankUnit;

//Idk why, but after reentering a map his logic breaks :/
public class Drillc extends TankUnit {
    public boolean under = true;
    public float time = 0;
    @Override
    public void update() {
        super.update();
        if (!dead) {
            Units.nearbyEnemies(team, x, y, 3 * 8, unit -> {
                under = false;
                time = 0;
            });
            Units.nearbyBuildings(x, y,3 * 8, building -> {
                if (building.team != team){
                    under = false;
                    time = 0;
                }
            });
            time = Mathf.approachDelta(time, 1f, 0.0025f);
            if (time == 1) under = true;

            if (isShooting()){
                under = false;
                time = 0;
            }
            if (under()) speedMultiplier(0.75f);
        }
    }
    public boolean under(){
        return under;
    }
    //Write/Read thing breaks saves >:(
/*
    public void write(Writes write) {
        super.write(write);
        write.bool(under);
    }

    public void read(Reads read) {
        super.read(read);
        under = read.bool();
    }*/

    public static Drillc create() {
        return new Drillc();
    }
}
