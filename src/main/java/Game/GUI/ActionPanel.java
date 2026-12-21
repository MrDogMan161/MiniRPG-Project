package Game.GUI;

import Game.Gameplay.Attack;
import Game.DrawableObject;
import Game.GamePanel;

import java.awt.*;

public class ActionPanel extends DrawableObject {
    String name="", str="",man="",def="",hp="";
    Image hpImage, strImage, defImage, mpImage, equipmentImage, armorImage, weaponImage, necklaceImage,skipImage;
    public ButtonPanel panel;
    public Button blockButton,skipButton;
    boolean overlay = false;
    String ovrButText,pow,mpUse,effect,type;
    public int font = 30;

    public ActionPanel(int x, int y, GamePanel gp){
        this.x = x;
        this.y = y;
        this.gp = gp;

        loadImages();
        setSize();

        panel = new ButtonPanel(this.x+gp.getPixel(32), this.y+gp.getPixel(1),gp.getPixel(23),gp.getPixel(40),4,gp);

        panel.setRowsColsMargin(4,1,0,gp.getPixel(2));
        panel.addButton("",20,Color.WHITE);
        panel.addButton("",20,Color.WHITE);
        panel.addButton("",20,Color.WHITE);
        panel.addButton("",20,Color.WHITE);

        panel.disableButtonsDisplay();
        panel.setButtonVisible(true);

        panel.setButtonsSize(gp.getPixel(23),gp.getPixel(8));
        panel.setButtonImage("SignUIA");
        panel.updateButPos();

        blockButton = new Button(x+19,y+207,100,50,gp){
            @Override
            public void action() {
                if(gp.turn==0){
                    gp.player.dfBonus++;
                    gp.turn=1;
                    gp.updateGUI();
                    enableButtons(false);
                }
            }
        };
        blockButton.display = false;
        blockButton.visible = true;
        blockButton.font = 30;
        blockButton.text = "Block";
        blockButton.displayText = true;
        blockButton.clickable = true;

        skipButton = new Button(x+126,y+207,50,50,gp){
            @Override
            public void action() {
                if(gp.turn==0){
                    gp.turn=1;
                    gp.player.mana = gp.player.mana>=gp.player.getMp() ? gp.player.getMp(): gp.player.mana+1;
                    enableButtons(false);
                }
            }
        };
        skipButton.text = "Skip turn";
        skipButton.clickable = true;
        skipButton.image = skipImage;
        skipButton.visible = true;
        skipButton.displayImage = true;
        skipButton.display = false;

    }

    public void loadImages(){
        image          = loadImage("ActionBook");
        hpImage        = loadImage("HealthIcon");
        strImage       = loadImage("SwordIcon");
        defImage       = loadImage("DefenceIcon");
        mpImage        = loadImage("ManaIcon");
        equipmentImage = loadImage("EquipmentUI");
        armorImage     = loadImage("ArmorIcon");
        weaponImage    = loadImage("WeaponIcon");
        necklaceImage  = loadImage("NecklaceIcon");
        skipImage      = loadImage("ButtonSkip");
    }

    public void update(){
        if(visible){panel.setVisible(true);}

        panel.update();
        blockButton.update();
        skipButton.update();

        for (Button but : panel.buttons) {
            if(but.visible && but.atk > -1 && but.checkCollision(gp.kH.curX,gp.kH.curY)){
                overlay = but.clickable;
                if(type==null || ovrButText==null || !ovrButText.equals(but.text)) {
                    Attack at = Attack.getAttacks(gp.player.name, but.atk);
                    ovrButText = at.name;
                    pow = "Power: " +at.power;
                    mpUse = "Mp Usage: " +at.manaUse;
                    type = at.curType +(at.effectPower>1 ? "x"+at.effectPower : "");
                    effect = at.effect;
                }
                break;
            }else{
                type=null;
                overlay = false;
            }
        }
        if(type==null){
            if(skipButton.visible && skipButton.checkCollision(gp.kH.curX,gp.kH.curY)){
                overlay = skipButton.clickable;
                if(ovrButText==null || !ovrButText.equals(skipButton.text)) {
                    ovrButText = skipButton.text;
                    type=null;
                }
            }else if(blockButton.visible && blockButton.checkCollision(gp.kH.curX,gp.kH.curY)){
                overlay = blockButton.clickable;
                if(ovrButText==null || !ovrButText.equals(blockButton.text)) {
                    ovrButText = blockButton.text;
                    type=null;
                }
            }else{
                overlay = false;
            }
        }

    }

    public void draw(Graphics2D g2){
        if (visible){
            g2.drawImage(image,x,y,width,height,null);
            panel.draw(g2);
                if (panel.buttons != null) {
                    for (Button but : panel.buttons) {
                        but.draw(g2,gp.alpha);
                    }
                }

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif",Font.BOLD,font));
            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(name + " " + gp.player.level, x + 19, y + 37);

            int imWidth  = (int) (hpImage.getWidth(null) *gp.pixelMult);
            int imHeight = (int) (hpImage.getHeight(null)*gp.pixelMult);

            g2.drawImage(hpImage,x+gp.getPixel(3),y+gp.getPixel(8), imWidth, imHeight, null);
            g2.drawString(hp , x + gp.getPixel(4)+imWidth, y + gp.getPixel(8) + ((imWidth - fm.getHeight())/2)+fm.getAscent());

            g2.drawImage(strImage,x+gp.getPixel(4)+(imWidth*2),y + gp.getPixel(8), imWidth, imHeight, null);
            g2.drawString(str , x + gp.getPixel(6)+(imWidth*3), y + gp.getPixel(8) + ((imWidth - fm.getHeight())/2)+fm.getAscent());

            g2.drawImage(defImage,x+gp.getPixel(3),y+gp.getPixel(10)+imHeight, imWidth, imHeight, null);
            g2.drawString(def , x + gp.getPixel(4)+imWidth, y+gp.getPixel(10)+imHeight + ((imWidth - fm.getHeight())/2)+fm.getAscent());

            g2.drawImage(mpImage,x+gp.getPixel(4)+(imWidth*2),y+gp.getPixel(10)+imHeight, imWidth, imHeight, null);
            g2.drawString(man , x + gp.getPixel(6)+(imWidth*3), y+gp.getPixel(10)+imHeight + ((imWidth - fm.getHeight())/2)+fm.getAscent());

            blockButton.draw(g2,gp.alpha);
            skipButton.draw(g2,gp.alpha);

            if (overlay){
                int mX = gp.kH.curX+gp.getPixel(2), mY = gp.kH.curY;

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(6));
                g2.drawRect(mX-3, mY-3,gp.getPixel(33),type!=null?gp.getPixel(33):gp.getPixel(9));
                g2.setColor(Color.WHITE);
                g2.fillRect(mX, mY,gp.getPixel(32),type!=null?gp.getPixel(32):gp.getPixel(8));

                g2.setFont(new Font("SansSerif",Font.BOLD, (int) (font*0.833f)));
                g2.setColor(Color.BLACK);
                g2.drawString(ovrButText,mX+gp.getPixel(1),mY+fm.getHeight());

                g2.setFont(new Font("SansSerif",Font.BOLD,font/2));
                if(pow!=null && type!=null && mpUse!=null && effect!=null){
                    g2.fillRect(mX+gp.getPixel(1),mY+fm.getHeight()+gp.getPixel(1),fm.stringWidth(type)/2+gp.getPixel(2),gp.getPixel(4));

                    g2.setColor(type.split("x")[0].equals("FIRE")?Color.RED.darker() : type.split("x")[0].equals("WATER") ? Color.BLUE : Color.WHITE);

                    g2.drawString(type,mX+gp.getPixel(2),mY+fm.getHeight()+gp.getPixel(4));

                    g2.setColor(Color.BLACK);
                    g2.drawString(pow,mX+gp.getPixel(2),mY+fm.getHeight()+gp.getPixel(8));
                    g2.drawString(mpUse,mX+gp.getPixel(14),mY+fm.getHeight()+gp.getPixel(8));
                }


            }
            //g2.drawString("Block",x+25,y+213+fm.getHeight());
            //g2.fillRect(x+126,y+207,50,50);
        }
    }

    public void setParameters(String name,int str,int hp,int mp,int def){
        this.name = name;
        this.str = !this.str.equals(String.valueOf(str)) ? String.valueOf(str) : this.str;
        this.hp  = !this.hp.equals(String.valueOf(hp)) ? String.valueOf(hp) : this.hp;
        this.man = !this.man.equals(String.valueOf(mp)) ? String.valueOf(mp) : this.man;
        this.def = !this.def.equals(String.valueOf(def)) ? String.valueOf(def) : this.def;
    }

    public void enableButtons(boolean enable){
       panel.enableButtons(enable);
       skipButton.clickable = enable;
       blockButton.clickable = enable;
    }
}
