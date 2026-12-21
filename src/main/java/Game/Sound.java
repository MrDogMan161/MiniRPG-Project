package Game;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public class Sound {
    Clip clip;
    URL[] soundsURL = new URL[10];

    Sound(){

        // soundsURL[0] = getClass().getResource("url on wav");
        soundsURL[0] = getClass().getResource("/sound/punch.wav");
        soundsURL[1] = getClass().getResource("/sound/hurt.wav");
        soundsURL[2] = getClass().getResource("/sound/boost.wav");
        soundsURL[3] = getClass().getResource("/sound/GoblinsDance_16bit.wav");
    }

    public void setClip(int i){
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundsURL[i]);
            clip = AudioSystem.getClip();
            clip.open(ais);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void playLoop(){
        clip.start();
        clip.loop(Clip.LOOP_CONTINUOUSLY);

    }
    public void playSE(){
        clip.start();
    }
    public void stop(){
        clip.stop();
    }
}
