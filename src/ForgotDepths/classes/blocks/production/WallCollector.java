package ForgotDepths.classes.blocks.production;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Rect;
import arc.struct.EnumSet;
import arc.struct.ObjectFloatMap;
import arc.util.Nullable;
import arc.util.Strings;
import arc.util.Tmp;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.production.BeamDrill;
import mindustry.world.blocks.units.UnitAssembler;
import mindustry.world.meta.BlockFlag;

import static mindustry.Vars.*;

//... No comments, this is literally a shit
public class WallCollector extends Block {

    public float drillTime = 200f;
    public int range = 2;
    public int tier = 2;
    public ObjectFloatMap<Item> drillMultipliers = new ObjectFloatMap<>();
    public WallCollector(String name) {
        super(name);

        hasItems = true;
        update = true;
        solid = true;
        rotate = true;
        drawArrow = false;
        regionRotated1 = 1;
        ignoreLineRotation = true;

        flags = EnumSet.of(BlockFlag.drill);
    }

    @Override
    public void setBars(){
        super.setBars();

        addBar("drillspeed", (WallCollectorBuild e) ->
                new Bar(() -> Core.bundle.format("bar.drillspeed", Strings.fixed(60 / e.drillTimeA, 2)), () -> Pal.ammo, () -> e.warmup));
    }

    public Rect getRect(Rect rect, float x, float y, int rotation){
        rect.setCentered(x, y, range * tilesize);
        float len = tilesize * (range + size)/2f;

        rect.x += Geometry.d4x(rotation) * len;
        rect.y += Geometry.d4y(rotation) * len;

        return rect;
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        Item item = null, invalidItem = null;
        boolean multiple = false;
        int count = 0;

        for(int i = 0; i < range; i++){
            nearbySide(x, y, rotation, i, Tmp.p1);
            for(int j = 0; j < range; j++){
                Tile other = world.tile(Tmp.p1.x + Geometry.d4x(rotation)*j, Tmp.p1.y + Geometry.d4y(rotation)*j);
                if(other != null && other.solid()){
                    Item drop = other.wallDrop();
                    if(drop != null && drop.hardness <= tier){
                        item = drop;
                        count++;
                    }else{
                        invalidItem = drop;
                    }
                }
            }
        }

        if(item != null){
            float width = drawPlaceText(Core.bundle.formatFloat("bar.drillspeed", 60f / getDrillTime(item) * count, 2), x, y, valid);
            if(!multiple){
                float dx = x * tilesize + offset - width/2f - 4f, dy = y * tilesize + offset + size * tilesize / 2f + 5, s = iconSmall / 4f;
                Draw.mixcol(Color.darkGray, 1f);
                Draw.rect(item.fullIcon, dx, dy - 1, s, s);
                Draw.reset();
                Draw.rect(item.fullIcon, dx, dy, s, s);
            }
        }else if(invalidItem != null){
            drawPlaceText(Core.bundle.get("bar.drilltierreq"), x, y, false);
        }

        x *= tilesize;
        y *= tilesize;
        x += offset;
        y += offset;

        Rect rect = getRect(Tmp.r1, x, y, rotation);
        Drawf.dashRect(valid ? Pal.accent : Pal.remove, rect);
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        for(int i = 0; i < range; i++){
            nearbySide(tile.x, tile.y, rotation, i, Tmp.p1);
            for(int j = 0; j < range; j++){
                Tile other = world.tile(Tmp.p1.x + Geometry.d4x(rotation)*j, Tmp.p1.y + Geometry.d4y(rotation)*j);
                if(other != null && other.solid()){
                    Item drop = other.wallDrop();
                    if(drop != null && drop.hardness <= tier){
                        return true;
                    }
                }
            }
        }

        return false;
    }
    public float getDrillTime(Item item){
        return drillTime / drillMultipliers.get(item, 1f);
    }

    public class WallCollectorBuild extends Building {
        public @Nullable Item lastItem;
        public int areaAmount;
        float progress;
        public float warmup, drillTimeA;

        @Override
        public void drawSelect(){

            drawItemSelection(lastItem);
        }

        @Override
        public void updateTile(){
            super.updateTile();
            updateArea();
            warmup = Mathf.approachDelta(warmup, Mathf.num(efficiency > 0), 1f / 60f);
            progress += edelta();
            drillTimeA = getDrillTime(lastItem) / areaAmount;
            if(progress >= drillTimeA){
                if(items.total() < itemCapacity && lastItem != null){
                    items.add(lastItem, 1);
                    produced(lastItem);
                }
                progress %= drillTimeA;
            }
            if(timer(timerDump, dumpTime / timeScale)){
                dump();
            }
        }

        @Override
        public void onProximityUpdate(){
            updateArea();
        }

        protected void updateArea(){
            float len = tilesize * (range + size)/2f;
            float mineX = x + Geometry.d4x(rotation) * len, mineY = y + Geometry.d4y(rotation) * len;
            lastItem = null;
            boolean multiple = false;
            areaAmount = 0;
            for(float i = 0; i < range * tilesize; i += 8){
                for(float j = 0; j < range * tilesize; j +=8) {
                    Tile other = world.tileWorld(mineX + i - 4, mineY + j - 4);
                    if(other != null) {
                        if (other.solid()) {
                            Item drop = other.wallDrop();
                            if(drop != null && drop.hardness <= tier){
                                areaAmount++;
                                if(lastItem != drop && lastItem != null){
                                    multiple = true;
                                }
                                lastItem = drop;
                            }
                        }
                    }
                }
            }

            if(multiple){
                lastItem = null;
            }
        }
    }
}
