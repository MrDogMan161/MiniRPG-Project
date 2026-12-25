package Game;

import Game.GUI.ActionPanel;
import Game.GUI.Button;
import Game.GUI.ButtonPanel;
import Game.GUI.Chooser;
import Game.Gameplay.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GamePanel extends JPanel implements Runnable{

    Image background;
    int FPS = 60;
    Thread gameThread;
    public KeyHandler kH = new KeyHandler();

    public float alpha =0;
    boolean pause = true;
    public double pixelMult = 6;
    public int width = getPixel(256),height = getPixel(144);

    public List<IClickable> clickableList = new ArrayList<>();

    ButtonPanel panel = new ButtonPanel(0,0,getPixel(46),getPixel(59),3,this); // Class Game.Chooser Tower  1.75

    public ActionPanel acPanel = new ActionPanel(getPixel(98),getPixel(97),this);
    public Map map = new Map(this);
    public Sound sManager = new Sound();

    DrawableObject resultPanel = new DrawableObject() {
        @Override
        public void draw(Graphics2D g2, float alpha) {
            if(visible){
                float renderX = prevX+alpha*(x-prevX);
                float renderY = prevY+alpha*(y-prevY);

                g2.setFont(new Font("SansSerif",Font.BOLD,30));
                FontMetrics fm = g2.getFontMetrics();
                if(velY==0) {
                    g2.drawString("Your Results", (getPixel(128) - (fm.stringWidth("Your Results") / 2)), y);
                    g2.setFont(new Font("SansSerif",Font.BOLD,25));
                    g2.drawString("You killed: "+player.monsterKills, x + getPixel(1),y + getPixel(5));
                    g2.drawString("Rooms you cleared: "+player.roomsCleared, x + getPixel(1),y + getPixel(10));
                    g2.drawString("???: "+ player.secret, x + getPixel(1),y + getPixel(15));
                }
            }
        }
    };

    DrawableObject scroll2 = new DrawableObject() {
       public Button but;
        @Override
        public void draw(Graphics2D g2, float alpha) {
            if(visible){
                float renderX = prevX+alpha*(x-prevX);
                float renderY = prevY+alpha*(y-prevY);

                g2.setColor(new Color(251, 205, 111));
                g2.fillRect(x + getPixel(6), y - (scroll2.y - (but.getY()+but.getHeight())), getPixel(46), y - (but.getY()+but.getHeight()));
                g2.setColor(new Color(91, 74, 41));
                g2.fillRect(x + getPixel(5),  y - (scroll2.y - (but.getY()+but.getHeight())), getPixel(1), y - (but.getY()+but.getHeight()));
                g2.fillRect(x + getPixel(52), y - (scroll2.y - (but.getY()+but.getHeight())), getPixel(1), y - (but.getY()+but.getHeight()));//g2.setColor(Color.BLACK);

                g2.setFont(new Font("SansSerif",Font.BOLD,30));
                FontMetrics fm = g2.getFontMetrics();
                if(velY==0 && !resultBut.clickable) g2.drawString("Choose Class",x+getPixel(6)+(getPixel(23)-(fm.stringWidth("Choose Class")/2)),y-gp.getPixel(63));
                g2.drawImage(image, (int) renderX, (int) renderY, width, height, null);
            }
        }

        @Override
        public void update() {
            if(but==null){but=startButton;}
            savePrevious();
            if(visible){
                if(y>=getPixel(107)){
                   //System.out.println("Scroll2 Stoped" + player.monsterKills);
                    velY=0;
                }
                this.x = (int) (this.x + velX);
                this.y = (int) (this.y + velY);
            }
        }
    };
    //width/2-getPixel(29),height/2-getPixel(5)
    Button startButton = new Button(width/2-getPixel(29),height/2-getPixel(5),getPixel(58),getPixel(11),this){
        @Override
        public void action() {
            this.velY = -24;
            scroll2.velY = 24;

            scroll2.setVisible(true);

            this.displayText(null,null);
            startGame();
        }
        @Override
        public void update() {
            if(visible){
                savePrevious();
                if(y<=getPixel(27) && velY!=0){
                    velY=0;
                    panel.x = startButton.x+getPixel(6);
                    panel.y = this.y+this.height+getPixel(10);
                    panel.updateButPos();
                    panel.setButtonVisible(true);

                    panel.setVisible(true);
                    panel.enableButtons(true);

                }
                this.x = (int) (this.x + velX);
                this.y = (int) (this.y + velY);
            }
        }
    };

    Button resultBut = new Button(width/2-getPixel(29),height/2-getPixel(5),getPixel(58),getPixel(11),this){
        @Override
        public void action() {
            this.velY = -24;
            startButton.velY = -24;
            scroll2.velY = 24;

            scroll2.setVisible(true);

            this.displayText(null,null);
            startGame();
        }
        @Override
        public void update() {
            if(visible){
                savePrevious();
                if(y<=getPixel(27) && velY!=0){
                    //System.out.println("resultBut Stoped");
                    velY=0;
                    resultPanel.setVisible(true);
                    resultPanel.x = this.x+getPixel(6);
                    resultPanel.y = this.y+this.getHeight()+getPixel(6);

                    panel.setVisible(false);
                    panel.enableButtons(false);
                    panel.setButtonVisible(false);

                    restartB.width = getPixel(44);
                    restartB.height = getPixel(18);
                    restartB.image = restartB.loadImage("SignUI");
                    restartB.setFont(30);
                    restartB.displayText("Restart",Color.WHITE);
                    restartB.x = x+getPixel(7);
                    restartB.y = getPixel(88);
                }
                this.x = (int) (this.x + velX);
                this.y = (int) (this.y + velY);
            }
        }
    };

    Button restartB = new Button(width-getPixel(16),0,getPixel(16),getPixel(16),this){
        @Override
        public void action() {
            //settings.setVisible(true);
            restartGame();
            //displayWin();
        }
    };

    public EventStructure event = new EventStructure(this);

    public Player player = new Player(this);
    public Entity dude = new Entity(this);
    public Entity dude1 = new Entity(this);

    public Entity enm1 = new Entity(this);
    public Entity enm2 = new Entity(this);
    public Entity enm3 = new Entity(this);

    public int turn = -1;
    int timer;

    JFrame fr;

    GamePanel(){
        this.setPreferredSize(new Dimension(width,height));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(kH);
        this.addMouseListener(kH);
        this.addMouseMotionListener(kH);
        this.setFocusable(true);

        Color cor = Color.WHITE.darker().darker();
        //acPanel.centerPanelAt(800,750);

        scroll2.image  = scroll2.loadImage("ScrollBut");
        scroll2.gp     = this;
        scroll2.width  = getPixel(58);
        scroll2.height = getPixel(11);
        scroll2.x = startButton.x;
        scroll2.y = startButton.y;

        startButton.displayText("Start Game",Color.WHITE);
        startButton.image = startButton.loadImage("ScrollBut");
        startButton.setClickable(true);
        startButton.setBVisible(true);

        panel.setRowsColsMargin(3,1,getPixel(1),getPixel(1));
        panel.addButton("Warrior",20,cor);
        panel.addButton("Mage",20,cor);
        panel.addButton("Archer",20,cor);
        panel.setButtonImage("SignUI");
        panel.setButtonsSize(getPixel(44),getPixel(18));
        panel.disableButtonsDisplay();

        startButton.setFont(20);

        restartB.setVisible(true);
        restartB.clickable = true;
        restartB.displayImage = true;
        restartB.image = restartB.loadImage("Cog");

        resultPanel.gp = this;
        Chooser.stGp = this;
        Artifacts.gp = this;
        loadImages();
        sManager.setClip(3);
        sManager.playLoop();
    }

    public void loadImages(){
        try {
            background = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/background2.png")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void startGameThread(){
        gameThread = new Thread(this);
        gameThread.start();
    }
    @Override
    public void run() {
        double drawInterval = (double) 1000000000 /FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null){

            currentTime = System.nanoTime();
            delta  += (currentTime - lastTime)/drawInterval;
            lastTime = currentTime;
            if(delta >= 1) {
                update();
                delta--;
                alpha = (float) delta;
                repaint();

            }
        }
    }

    private void update() {
        checkAllClickable();
        chooseClass(panel.buttons);
        restartB.update();

        if(kH.fullScreen){
            kH.fullScreen=false;
            fulScr(fr);
        }


        if(!pause){
            panel.update();
            // attacking
            takeTurns(1);
            if(player.CheckDead() && player.name != null && player.health==0){
                //restartGame();
                displayWin();
            }

            map.checkEventCompletion();

            for (int i=0;i<4;i++){
                setAttackButtons(i);
            }

            scroll2.update();
            event.update();
            map.update();
            acPanel.update();
            Chooser.updateAll();
            enm3.update();
            enm2.update();
            enm1.update();
            dude.update();
            dude1.update();
            player.update();

            startButton.update();
            resultBut.update();
            resultPanel.update();
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;

        g2.drawImage(background,0,0, (int) (background.getWidth(null)* pixelMult),(int)(background.getHeight(null)* pixelMult),null);


        event.draw(g2,alpha);
        enm3.draw(g2,alpha);
        enm2.draw(g2,alpha);
        enm1.draw(g2,alpha);
        dude.draw(g2,alpha);
        dude1.draw(g2,alpha);
        player.draw(g2,alpha);
        player.drawArtifacts(g2);
        acPanel.draw(g2);
        Chooser.drawAll(g2,alpha);
        map.draw(g2);
        if (scroll2!= null && scroll2.visible){
            scroll2.draw(g2,alpha);
        }
        panel.draw(g2);
        panel.drawButtons(g2);

        startButton.draw(g2,alpha);
        restartB.draw(g2,alpha);
        resultPanel.draw(g2,alpha);
        resultBut.draw(g2,alpha);

        g2.dispose();
    }

    public void executeEvent(int id){
        if(player.name==null){return;}
        switch (id){
            case 1 : spawnEnemy(Entity.getEnemy((int) Math.ceil(((double) (map.currentFloor+1) / 15) * 3)-1),1);break;
            case 5 : spawnEnemy(Entity.getEnemy(4),1); break;
            case 2,3,4 : event.spawnStructure(id); break;
            default:
                //System.out.println("There are no " +id);
        }
    }

    public void spawnEnemy(String name , int count){

        //System.out.println("Spawning enemy " + name);
        for(int i = 0; i <count; i++) {
            if (!enm1.visible || !enm2.visible || !enm3.visible) {

                Entity enem = new Entity(this);
                enem.setClass(name);
                enem.ChangePos(!enm1.visible ? 3 : !enm2.visible ? 4 : 5);
                enem.mirrored = true;
                enem.visible = true;
                if (!enm1.visible) {
                    enm1 = enem;
                } else if (!enm2.visible) {
                    enm2 = enem;
                } else if (!enm3.visible) {
                    enm3 = enem;
                }
            } else {
                //System.out.println("There are no free space");
                break;
            }
        }
    }

    // Components for Battle

    public Entity getClosestEnemy(){
        return enm1.visible ? enm1 : enm2.visible ? enm2 : enm3.visible ? enm3 : null;
    }

    public void playerAttack(){
        if (acPanel.panel.buttons[0] != null) {
            for (int i = 0; i < acPanel.panel.buttons.length; i++) {
                Button but = acPanel.panel.buttons[i];

                if (but.active && but.atk>-1) {
                    but.active = false;

                    Entity target = getClosestEnemy();

                    Attack at = Attack.getAttacks(player.name,but.atk);
                    acPanel.enableButtons(false);
                    if (target != null) {
                        if(player.mana<at.manaUse){return;}
                        if(at.curType== Attack.AttackType.MELEE){ player.playAnimation("AttackM");}else{ player.playAnimation("AttackR");}
                        sManager.setClip(0);
                        sManager.playSE();
                        at.doAttack(player, target);
                        player.activateArtifacts(2);
                        if (target.CheckDead() && !enm2.visible && !enm3.visible) {
                            player.expCount++;
                            player.monsterKills++;
                        } else {
                            turn++;
                        }
                    }
                    break;
                }

            }
        }
    }

    public void clearBonuses(){
        player.atBonus = 0;
        player.hpBonus = 0;
        player.mpBonus = 0;
        player.dfBonus = 0;
        for(Artifacts art : player.ownedArt){art.active = false;}
    }

    public void takeTurns(int waitTime){
        if(!event.visible){

            switch(turn){
                case -1:
                    clearBonuses();
                    player.activateArtifacts(0);
                    updateEffects();
                    player.activateEffect();
                    turn++; break;
                case 0 :
                    updateGUI();
                    playerAttack(); if(turn==1){acPanel.enableButtons(false); getClosestEnemy().activateEffect();} break;
                case 1 :
                    if(enm1.skipping){turn++; break;}
                    if (wait(waitTime)) { enm1.attack(player); turn++;} break;
                case 2 :
                    if(enm2.skipping){turn++; break;}
                    if (wait(waitTime)) { enm2.attack(player); turn++;} break;
                case 3 :
                    if(enm3.skipping){turn++; break;}
                    if (wait(waitTime)) { enm3.attack(player); turn++;}break;
                default : turn = -1; break;
            }
        }else {
            event.doStaff(player);

        }

    }
    // end of Components for Battle

    // Actions for Buttons
    public void chooseClass(Button[] buttons){
        if (buttons != null) {
            for (Button but : buttons) {
                if (but.active) {
                    but.active = false;
                    panel.enableButtons(false);

                    player.setClass(but.text);
                    setAttackButtons(0);
                    player.visible = true;
                    panel.setVisible(false);
                    startButton.visible = false;
                    scroll2.visible = false;

                    acPanel.setParameters(but.text,player.getAt(),player.getHp(),player.getMp(),player.getDf());
                    acPanel.setVisible(true);

                    map.generatePath();
                    map.showMap();
                    break;
                }
            }
        }
    }

    public void setAttackButtons(int num){

        Attack at = null;
        if(player.attacks[num]!=null){
            at = Attack.getAttacks(player.name,player.attacks[num]);
        }

        if(at!=null){
            acPanel.panel.buttons[num].atk = player.attacks[num];
            acPanel.panel.buttons[num].displayText(at.name, Color.WHITE.darker().darker());

        } else {
            acPanel.panel.buttons[num].atk = -1;
            acPanel.panel.buttons[num].displayText = false;
            acPanel.panel.buttons[num].subText = false;
            acPanel.panel.buttons[num].clickable = false;
        }
    }

    public void updateEffects(){

        if(!player.effects.isEmpty()){
            for(Effects effect : player.effects){
                effect.decreaseEffect(player);
            }
        }
        if(!enm1.effects.isEmpty()){
            for(Effects effect : enm1.effects){
                effect.decreaseEffect(enm1);
            }
        }
        if(!enm2.effects.isEmpty()){
            for(Effects effect : enm2.effects){
                effect.decreaseEffect(enm2);
            }
        }
        if(!enm3.effects.isEmpty()){
            for(Effects effect : enm3.effects){
                effect.decreaseEffect(enm3);
            }
        }
    }

    public void displayWin(){
        //pause = true;
        Chooser.clear();
        //player = new Player(this);
        player.health = -1;
        player.setVisible(false);

        map.resetMap();
        map.visible = false;
        enm1.setVisible(false);
        enm2.setVisible(false);
        enm3.setVisible(false);
        event = new EventStructure(this);
        acPanel.setVisible(false);

        turn = -1;
        //scroll2.visible = false;

        startButton.setPosition(width/2-getPixel(29),height/2-getPixel(5));
        startButton.displayText("Your run ended",Color.WHITE);
        startButton.setClickable(false);
        startButton.setVisible(true);

        scroll2.x = startButton.x;
        scroll2.y = startButton.y;

        resultBut.setVisible(true);
        resultBut.setClickable(true);
    }

    public void restartGame(){
        pause = true;
        Chooser.clear();
        player = new Player(this);
        player.setVisible(false);

        enm1 = new Entity(this);
        enm1.setVisible(false);
        enm2 = new Entity(this);
        enm2.setVisible(false);
        enm3 = new Entity(this);
        enm3.setVisible(false);
        event = new EventStructure(this);
        acPanel.setVisible(false);
        map.resetMap();
        map.visible=false;
        turn = -1;
        scroll2.visible = false;
        resultPanel.setVisible(false);
        resultBut.setClickable(false);
        resultBut.setVisible(false);

        startButton.setPosition(width/2-getPixel(29),height/2-getPixel(5));
        startButton.displayText("Restart Game",Color.WHITE);
        startButton.setClickable(true);
        startButton.setVisible(true);

        // = new Button(width-getPixel(16),0,getPixel(16),getPixel(16),this)
        restartB.image = restartB.loadImage("Cog");
        restartB.displayText = false;
        restartB.setSize(getPixel(16),getPixel(16));
        restartB.setPosition(width-getPixel(16),0);

        scroll2.x = startButton.x;
        scroll2.y = startButton.y;
    }

    public void startGame(){
        player.ChangePos(0);

        pause = false;
        startButton.setClickable(false);

        //startButton.visible = false;

    }
    // end of Actions for Buttons
    // Utilities
    public boolean wait(int secs){
        int frames = FPS *secs;
        boolean toReturn = false;
        if(timer == frames){
            timer = 0;
            toReturn = true;
        }else{
            timer++;
        }
        return toReturn;
    }

    public void checkAllClickable(){
        for (IClickable thing : clickableList) {
            if (kH.lMousePressed && thing.checkCollision(kH.lastPressX, kH.lastPressY)) {
                //System.out.println("Clicked");
                kH.lastPressX = 0;
                kH.lastPressY = 0;
                kH.lMousePressed = false;
                thing.action();
                break;
            }
        }
    }

    public void updateGUI(){
        acPanel.setParameters(player.name,player.getAt(),player.getHp(),player.getMp(),player.getDf());
        acPanel.enableButtons(true);

    }

    public void updatePos(){
        double mlt = pixelMult==6? 0.8 : 1.25;
        startButton.updateSIZE(mlt);
        panel.updateSIZE(mlt);
        panel.setButtonsSize(getPixel(44),getPixel(18));
        panel.updateButPos();
        scroll2.updateSIZE(mlt);
        map.updateSIZE(mlt);
        acPanel.updateSIZE(mlt);
        acPanel.panel.updateSIZE(mlt);
        acPanel.panel.setButtonsSize(getPixel(23),getPixel(8));
        acPanel.panel.updateButPos();

        acPanel.font = (int) (acPanel.font * mlt);

        acPanel.blockButton.updateSIZE(mlt);
        acPanel.skipButton.updateSIZE(mlt);
        //acPanel.b
        player.updateSIZE(mlt);
        enm1.updateSIZE(mlt);
        enm2.updateSIZE(mlt);
        enm3.updateSIZE(mlt);
        restartB.updateSIZE(mlt);
        resultBut.updateSIZE(mlt);
        resultPanel.updateSIZE(mlt);
    }

    public void fulScr(JFrame fr){
        if(fr==null) return;
        fr.dispose();

        fr.setUndecorated(pixelMult==6);
        this.pixelMult = pixelMult==6 ? 7.5 : 6;
        width = getPixel(256);
        height = getPixel(144);
        this.setPreferredSize(new Dimension(width,height));
        updatePos();
        fr.setLocation(0,0);
        fr.setVisible(true);

        fr.pack();
    }

    public int getPixel(int pixels){return (int) (pixels*pixelMult);}
}
