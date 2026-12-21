package Game.Gameplay;

import Game.DrawableObject;
import Game.GamePanel;
import Game.Waiter;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class Entity extends DrawableObject {
    public int attack, maxHealth, defence, maxMana;
    public int health, mana;
    int size = 100;
    public int hpBonus, mpBonus,atBonus,dfBonus;
    public int level = 1, expDrop = 0, expCount = 0, expMax= 2;
    int maxX = 50,timer;
    double deg;
    int pos,barWidth,barHeight,shadowWidth,shadowHeight;
    double powBonus = 1;
    public String name ,curAnim , curHealth="",lastDam;
    Image healthBar,shadow,effectIm;
    public boolean mirrored;
    boolean playAnim;
    boolean floatingDam;
    public boolean skipping = false;
    Waiter waiter = new Waiter();
    public Integer[] attacks = new Integer[4];
    public List<Effects> effects = new CopyOnWriteArrayList<>();
    public Attack.AttackType[] weakness;
    AffineTransform at = new AffineTransform();
    int atWeight = 7, skWeight = 9;
    // exp need = lev^2 - previous exp need

    public Entity(GamePanel gp){
        this.gp = gp;
        healthBar = loadImage("HealthBar");
        shadow = loadImage("EntityShadow");

    }

    public void update(){
        this.x += velX;
        this.y += velY;
        savePrevious();

        barWidth     = (int) (healthBar.getWidth(null) * gp.pixelMult);
        barHeight    = (int) (healthBar.getHeight(null) * gp.pixelMult);
        shadowWidth  = (int) (shadow.getWidth(null) * gp.pixelMult);
        shadowHeight = (int) (shadow.getHeight(null) * gp.pixelMult);

        if(expCount>=expMax){
            expCount-=expMax;
            expMax = level>=3? 4 : 2;
            level++;
            attack+=2;maxHealth++;maxMana++;
            health=getHp();mana=getMp();
            this.curHealth = String.valueOf(this.health);
            //expMax = (int) (Math.pow(level,2)-Math.pow(level-1,2));
        }
        doAnimation();

        if(this.CheckDead()){this.visible = false;}

    }

    public void draw(Graphics2D g2,float alpha){
        if (visible) {
            if (image != null) {
                g2.drawImage(shadow, x+gp.getPixel(1), (int) (y+gp.getPixel(16)-((double) shadowHeight /2)-gp.getPixel(1)),shadowWidth,shadowHeight,null);

                g2.setColor(Color.RED);
                g2.fillRect(x+gp.getPixel(5), y-gp.getPixel(5), (int)((double)health/maxHealth*gp.getPixel(10)), gp.getPixel(2));
                g2.setColor(Color.BLUE);
                g2.fillRect(x+gp.getPixel(5), y-gp.getPixel(3), (int)((double)mana/maxMana*gp.getPixel(10)), gp.getPixel(2));
                g2.drawImage(healthBar,x,y-barHeight-gp.getPixel(1),barWidth,barHeight,null);

                if(floatingDam){
                    g2.setFont(new Font("SansSerif",Font.BOLD,20));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.setColor(Color.RED);
                    int xText = (size - fm.stringWidth(lastDam)) / 2;
                    int yText =  y - 40-(waiter.timer/2);
                    g2.drawString(lastDam,x+xText,yText);
                    if(waiter.wait(2)){
                        floatingDam = false;
                        lastDam = null;
                    }
                }

                float renderX = prevX+alpha*(x-prevX);
                float renderY = prevY+alpha*(y-prevY);
                at.setToIdentity();
                at.translate(mirrored? renderX+gp.getPixel(16):renderX,renderY);
                at.scale(mirrored? -gp.pixelMult : gp.pixelMult,gp.pixelMult);
                at.rotate( Math.toRadians(deg),8,8);

                g2.drawImage(image,at,null);
                //g2.drawImage(image, mirrored ? x+size : x, y, mirrored ? -size : size, size, null);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif",Font.BOLD,15));
                // (width - fm.stringWidth(text)) / 2;
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(curHealth, x+((gp.getPixel(5)-fm.stringWidth(curHealth))/2), y-gp.getPixel(1)-( barHeight/2+fm.getHeight()/2)/2);

                if(!effects.isEmpty()){
                    for (int i = 0; i < effects.size(); i++) {

                       g2.drawImage(effects.get(i).image,x + (i*gp.getPixel(9)),y-gp.getPixel(16),gp.getPixel(8),gp.getPixel(8),null);
                       g2.drawString(String.valueOf(effects.get(i).duration),x +gp.getPixel(8)+ (i*gp.getPixel(9)),y-gp.getPixel(8));

                    }

                }
                //g2.drawString(String.valueOf(mana),x+size,y-30);
                if(effectIm!=null){
                    g2.drawImage(effectIm,x,y,size,size,null);
                }

            }
        }
    }

    public void setStats(){
        switch (name){
            case "Warrior"     : attack = 2  ; maxHealth = 10; maxMana = 5   ; break;
            case "Mage"        : attack = 1  ; maxHealth = 8 ; maxMana = 12  ; break;
            case "Archer"      : attack = 1  ; maxHealth = 9 ; maxMana = 8   ; break;

            case "Zombie"      : attack = 1  ; maxHealth = 6 ; maxMana = 3   ; weakness= new Attack.AttackType[]{Attack.AttackType.FIRE, Attack.AttackType.HOLY}; break;
            case "Skeleton"    : attack = 1  ; maxHealth = 5 ; maxMana = 3   ; weakness= new Attack.AttackType[]{Attack.AttackType.FIRE, Attack.AttackType.HOLY};  break;

            case "Vampire"     : attack = 3  ; maxHealth = 8 ; maxMana = 5   ; weakness= new Attack.AttackType[]{Attack.AttackType.FIRE, Attack.AttackType.HOLY};  break;
            case "EyeMonster"  : attack = 1  ; maxHealth = 6 ; maxMana = 5   ; weakness= new Attack.AttackType[]{Attack.AttackType.POISON};  break;

            case "FireSkull"   : attack = 6  ; maxHealth = 12; maxMana = 5   ; weakness= new Attack.AttackType[]{Attack.AttackType.WATER, Attack.AttackType.HOLY};   break;
            case "WaterHand"   : attack = 5  ; maxHealth = 15; maxMana = 2   ; weakness= new Attack.AttackType[]{Attack.AttackType.GROUND, Attack.AttackType.HOLY}; break;

            case "Necromancer" : attack = 10 ; maxHealth = 40; maxMana = 10  ; weakness= new Attack.AttackType[]{Attack.AttackType.FIRE, Attack.AttackType.HOLY};  break;

        }
    }

    public void loadEffect(String effectName){
        effectIm = switch (effectName){
            case "Fire"  -> loadImage("FireEffect");
            case "Freeze"-> loadImage("FreezeEffect");
            case "Block" -> loadImage("Test Shield");
            default -> null;
        };
    }

    public void setAttacks(){
        attacks[0] = Attack.getAttacks(this.name,0)!=null ? 0 : null;
        attacks[1] = Attack.getAttacks(this.name,1)!=null ? 1 : null;;
        attacks[2] = Attack.getAttacks(this.name,2)!=null ? 2 : null;;
        attacks[3] = Attack.getAttacks(this.name,3)!=null ? 3 : null;;
    }

    public void addAttack(int num){
        for (int i=0; i < attacks.length;i++){
            if (attacks[i]==null){
                //System.out.println("added "+num);
                attacks[i]= num;

                break;
            }
        }
    }

    public void removeAttack(int num){
        attacks[num] = null;
    }

    public void activateEffect(){
        if(!effects.isEmpty()){
            for(Effects effect : effects){
                effect.doEffect(this);
            }
        }
    }

    public boolean hasEffectOf(String type){
        boolean toReturn = false;
        if(!effects.isEmpty()){
            for(Effects effect : effects){
                if(effect.effect.equals(type)) {toReturn = true;break;}
            }
        }
        return toReturn;
    }

    public void getHurt(double damage, Attack.AttackType type){
        if(weakness!=null){for(Attack.AttackType weak : weakness){if(weak==type){ damage*=1.5; break;}}}

        gp.sManager.setClip(1);
        gp.sManager.playSE();
        health = (int) (health - Math.max(damage, 0));
        curHealth = String.valueOf(getHp());
        lastDam = damage>0? "-" + (int)damage : "0";
        floatingDam = true;
    }

    public void resetWeights(){atWeight = 7; skWeight = 9;}
    // for Enemy AI
    public void attack(Entity target){
        // new Random().nextInt
        if(this.CheckDead()){return;}
        if(this.mana==maxMana){skWeight=-1;} // if full mana then no skip
        if(this.health<=this.maxHealth*0.2){atWeight-=2;skWeight-=2;} // if 20% hp then more chance to use block
        if(this.mana<Attack.getAttacks(this.name,0).manaUse){atWeight=-1;skWeight-=1;} // if no mana then no attack and skip or block

        int turn = new Random().nextInt(10); // 0-7 - Attack, 8 - Block, 9 - Skip
        gp.sManager.setClip(0);
        gp.sManager.playSE();
        if(turn <= atWeight){
            resetWeights();

            Attack at;
            int rn, atNum=4;

            do{
                rn = atNum==0? 0 : new Random().nextInt(atNum);
                if(attacks[rn]==null){atNum=rn-1;}
                at = attacks[rn]!=null ? Attack.getAttacks(this.name, attacks[rn]) : null;
                if(at!=null && at.manaUse>mana){atNum = rn-1;}

            } while (attacks[rn]==null && at==null);

            playAnimation("Attack");
            at.doAttack(this, target);
            // attack
        }else if(turn <= skWeight){
            resetWeights();
            this.mana = Math.min(this.mana+Attack.getAttacks(this.name,0).manaUse,this.maxMana);
            // skip
        }

//        if(this.mana>=Attack.getAttacks(this.name,0).manaUse) {
//            Attack at;
//            int rn;
//
//            do{
//                rn = new Random().nextInt(4);
//                at = attacks[rn]!=null ? Attack.getAttacks(this.name, attacks[rn]) : null;
//            } while (attacks[rn]==null && at==null || at!=null && at.manaUse > mana );
//
//            playAnimation("Attack");
//            at.doAttack(this, target);
//        }else if(!this.CheckDead()){
//            this.mana += Attack.getAttacks(this.name,0).manaUse;
//        }
    }

    public void doAnimation(){
        if(playAnim && visible){
            switch(curAnim){
                case "Attack" :
                    if(timer<10){ // mirrored ? x>getPosX(pos)-maxX : x<maxX+getPosX(pos)
                        timer++;
                        velX =  mirrored ? -12: 12;
                        if(mirrored ? x<((velX*5)+getPosX(pos)) : x>getPosX(pos)+(velX*5)){
                            deg+=9;
                        }
                        //deg+=2;
                    } else {
                        velX = mirrored ? 12: -12;
                        deg-=4.5;

                        if(mirrored ? x>=getPosX(pos) : x<=getPosX(pos)){
                            playAnim = false;
                            timer=0;
                            velX = 0;
                            deg =0;
                            x = getPosX(pos);
                            this.ChangePos(pos);
                            curAnim="";
                        }

                        // deg=0;
                        // x = getPosX(pos);
                        // this.ChangePos(pos);
                    }
                    break;
                case "AttackM" :
                    if(timer<20){
                        timer++;
                        velX =  mirrored ? -42: 42;
                        if(mirrored ? x<((velX*10)+getPosX(pos)) : x>getPosX(pos)+(velX*10)){
                            deg+=4.5;
                        }
                        //deg+=2;
                    } else {
                        velX = mirrored ? 42: -42;
                        if(deg!=0){deg-=4.5;}
                        if(mirrored ? x>=getPosX(pos) : x<=getPosX(pos)){
                            playAnim = false;
                            timer=0;
                            velX = 0;
                            deg =0;
                            x = getPosX(pos);
                            this.ChangePos(pos);
                            curAnim="";
                        }
                    }
                    break;
                case "AttackR" :
                    if(timer<10){
                        timer++;
                        velX =  mirrored ? -6: 6;
                        if(mirrored ? x<((velX*5)+getPosX(pos)) : x>getPosX(pos)+(velX*5)){
                            deg+=4.5;
                        }
                        //deg+=2;
                    } else {
                        velX = mirrored ? 6: -6;
                        if(deg!=0){deg-=4.5;}
                        if(mirrored ? x>=getPosX(pos) : x<=getPosX(pos)){
                            playAnim = false;
                            timer=0;
                            velX = 0;
                            deg =0;
                            x = getPosX(pos);
                            this.ChangePos(pos);
                            curAnim="";
                        }
                    }
                    break;
            }
        }else {
            playAnim = false;
        }
    }

    public void playAnimation(String name){
        this.playAnim = true;
        this.curAnim = name;
    }

    public boolean CheckDead(){
        if(health<=0){this.visible=false;}
        return health<=0;
    }

    public void setClass(String name){
        this.name = name;
        image = loadImage(name);

        setStats();
        //if(image!=null) {size = (int) (image.getWidth(null) * gp.pixelMult);}
        size = gp.getPixel(16);
        mirrored = false;
        this.health = maxHealth;
        this.mana = maxMana;
        curHealth = String.valueOf(health);
        this.setAttacks();

    }

    public int getPosX(int pos){
        return switch (pos){
            case 0 ->   (int) ((47*gp.pixelMult) - (double) size /2); // 39
            case 1,2 -> (int) ((39*gp.pixelMult) - (double) size /2); // 22 137  // 22 137
            case 3 ->   (int) ((211*gp.pixelMult)- (double) size /2); // 203 1268
            case 4,5 -> (int) ((228*gp.pixelMult)- (double) size /2); // 220 1375 // 220 1268
            default -> 0;
        };
    }

    public int getPosY(int pos){
        return switch (pos){
            case 0,3 ->  (int) ((83*gp.pixelMult)-size); // 67
            case 1,4 ->  (int) ((70*gp.pixelMult)-size); // 22 137  // 22 137
            case 2,5 ->  (int) ((96*gp.pixelMult)-size); // 203 1268
            default -> 0;
        };
    }

    public void ChangePos(int pos){
        this.pos = pos;
        x = getPosX(pos);
        y = getPosY(pos);
        savePrevious();
    }

    public static String getEnemy(int tier){
        return switch (tier){
            case 0 -> switch (new Random().nextInt(2)){
                case 0 -> "Zombie";
                case 1 -> "Skeleton";
                //case 2 -> "Vampire";
                default -> "Warrior";};
            case 1 -> switch (new Random().nextInt(2)) {
                case 0 -> "EyeMonster";
                case 1 -> "Vampire";
                default -> "Warrior";};
            case 2 -> switch (new Random().nextInt(2)) {
                    case 0 -> "FireSkull";
                    case 1 -> "WaterHand";
                    //case 2 -> "Golem"; // there are no golem yet
                    default -> "Warrior";};
            //case 3 -> switch (new Random().nextInt(3)) { // on purpose not spawning
                //case 0 -> "Knight";
                //case 1 -> "Demon";    // there are no this guy yet
                //case 2 -> "EvilTree"; // there are no this guy yet
                //default -> "Warrior";};
            case 4 -> switch (new Random().nextInt(2)) { // boss
                case 0 -> "Necromancer";
                //case 1 -> "Demon";    // there are no this guy yet
                //case 2 -> "EvilTree"; // there are no this guy yet
                default -> "Necromancer";};
            default -> throw new IllegalStateException("There are nos such tier as: " + tier);
        };

    }

    public int getHp(){return this.maxHealth+hpBonus;}
    public int getMp(){return this.maxMana+mpBonus;}
    public int getAt(){return this.attack+atBonus;}
    public int getDf(){return this.defence+dfBonus;}

}
