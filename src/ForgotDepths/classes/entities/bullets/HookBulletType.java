package ForgotDepths.classes.entities.bullets;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Unitc;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;

import static ForgotDepths.FDMain.modName;

public class HookBulletType extends BasicBulletType {
    public String toss = "toss";
    public float tossScale = 0.65f;
    public TextureRegion tossRegion;
    public TextureRegion tossRegionEnd;

    public HookBulletType(float speed, float damage, String bulletSprite){
        super(speed, damage);
        this.sprite = bulletSprite;
    }
    public HookBulletType(float speed, float damage){
        this(speed, damage, "bullet");
    }

    @Override
    public void load(){
        super.load();

        tossRegion = Core.atlas.find(modName + "-" + toss);
        tossRegionEnd = Core.atlas.find(modName + "-" + toss + "-end");
    }

    @Override
    public void draw(Bullet b){
        super.draw(b);
        if(b.owner instanceof Unitc u) {
            Draw.z(Layer.legUnit - 0.2f);
            Drawf.laser(tossRegion, tossRegionEnd, b.x, b.y, u.x(), u.y(), tossScale);
        }
    }
}
