package meowtail;

import android.media.AudioTrack;
import android.media.AudioFormat;
import android.media.AudioAttributes;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;

public class Sound {
    volatile int master = 80;
    volatile int music = 60;
    volatile int effects = 80;
    volatile int voice = 90;
    private volatile boolean rock;
    private volatile boolean battle;
    private volatile boolean running = true;
    private volatile boolean paused;
    public void setPaused(boolean value) { paused = value; if(value) queue.clear(); }
    private static final int rate = 22050;
    private final int[] pitches = {440, 265, 650, 380, 490, 740, 310, 560, 360, 85};
    private final ArrayBlockingQueue<int[]> queue = new ArrayBlockingQueue<>(16);
    private final short[][] sounds = new short[76][];
    private final Thread worker;

    public Sound() {
        worker = new Thread(this::mix, "Meowtail audio");
        worker.setDaemon(true);
        worker.start();
    }

    public void setRock(boolean value) {
        rock = value;
    }

    public void setBattle(boolean value) {
        battle = value;
    }

    public void close() {
        running = false;
        worker.interrupt();
    }

    public void meow(int cat) {
        meow(cat, 0);
    }

    public void meow(int cat, int kind) {
        if (master > 0 && voice > 0) queue.offer(new int[]{(cat < 6 ? cat * 5 : 46 + (cat - 6) * 5) + kind, 1});
    }

    public void hit() {
        effect(30);
    }

    public void ultimate() {
        effect(31);
    }

    public void win() {
        effect(32);
    }

    public void lose() {
        effect(33);
    }

    public void coin() {
        effect(34);
    }

    public void phoenix() {
        effect(35);
    }

    private void effect(int id) {
        if (master > 0 && effects > 0) queue.offer(new int[]{id, 0});
    }

    public void element(int type) {
        effect(36 + Math.max(0, Math.min(9, type)));
    }

    public void impact(int type, boolean ultimate) {
        int e=Math.max(0,Math.min(9,type));
        if(ultimate) effect(66+e); else element(e);
    }

    // Original synthesized boss voice, precomputed once per voice variation.
    private short[] larryRoar(int kind) {
        int n=rate*(kind==2?1550:kind==3?700:1150)/1000;
        short[] clip=new short[n];
        Random random=new Random(1901+kind);
        double phase=0,low=0;
        for(int i=0;i<n;i++) {
            double t=i/(double)rate,q=i/(double)n;
            double noise=random.nextDouble()*2-1;
            low=.91*low+.09*noise;
            double f=(kind==2?64:82)+28*Math.sin(Math.PI*q)-22*q+5*Math.sin(2*Math.PI*17*t);
            phase+=2*Math.PI*f/rate;
            double growl=Math.tanh(2.1*(Math.sin(phase)+.62*Math.sin(phase*2)+.36*Math.sin(phase*3)+.2*Math.sin(phase*5)));
            double vowel=Math.sin(phase*(4+2*q))*.18+Math.sin(phase*9)*.11;
            double pulse=.72+.28*Math.sin(2*Math.PI*23*t);
            double env=Math.min(1,q*13)*Math.pow(1-q,.68);
            double v=(growl*pulse*.72+vowel+low*.7+(noise-low)*.09)*env;
            clip[i]=(short)(Math.tanh(v)*22800);
        }
        return clip;
    }

    private short[] elementSound(int type) {
        int[] lengths = {360, 740, 720, 830, 810, 650, 710, 740, 680, 780};
        short[] clip = new short[rate * lengths[type] / 1000];
        Random random = new Random(83 + type);
        double low = 0;
        double phase = 0;
        for (int i = 0; i < clip.length; i++) {
            double t = i / (double) rate;
            double q = i / (double) clip.length;
            double noise = random.nextDouble() * 2 - 1;
            low = low * .94 + noise * .06;
            double env = Math.min(1, q * 30) * Math.pow(1 - q, 1.3);
            double v;
            switch (type) {
                case 1 -> v = low * 2.8 + noise * (.17 + .32 * Math.pow(Math.sin(t * 77), 8)) + .25 * Math.sin(t * 420);
                case 2 -> v = .45 * Math.sin(t * 2 * Math.PI * 1780) * Math.exp(-t * 12) + .25 * Math.sin(t * 2 * Math.PI * 2670) * Math.exp(-t * 8) + noise * .22 * Math.exp(-t * 20);
                case 3 -> v = noise * (.75 * Math.exp(-t * 21) + .25 * Math.pow(Math.sin(t * 48), 10)) + low * 3.2 * Math.exp(-t * 4) + .24 * Math.sin(t * 2 * Math.PI * (82 - 36 * q));
                case 4 -> v = .55 * Math.sin(2 * Math.PI * (125 * t - 65 * t * t)) + .24 * Math.sin(2 * Math.PI * 83 * t) + low * .9;
                case 5 -> v = (noise - low) * .38 * (.4 + .6 * Math.sin(t * 45) * Math.sin(t * 45)) + .15 * Math.sin(t * 1900);
                case 6 -> {
                    phase += 2 * Math.PI * (380 + 750 * (q * 5 % 1)) / rate;
                    v = .65 * Math.sin(phase) * Math.pow(1 - (q * 5 % 1), 2) + low * .4;
                }
                case 7 -> v = low * 3.1 * Math.sin(Math.PI * q) + (noise - low) * .13;
                case 8 -> v = low * 4 * Math.exp(-t * 11) + noise * .5 * Math.exp(-t * 19) + .3 * Math.sin(t * 2 * Math.PI * 64) * Math.exp(-t * 9);
                case 9 -> v = .32 * Math.sin(t * 2 * Math.PI * 880) + .24 * Math.sin(t * 2 * Math.PI * 1320) + .18 * Math.sin(t * 2 * Math.PI * 1760);
                default -> v = noise * .4 * Math.exp(-t * 20);
            }
            // A short, damped impact plus a distinct elemental texture.
            double thump = .42*Math.sin(2*Math.PI*(105*t-55*t*t))*Math.exp(-t*15);
            double texture = switch(type) {
                case 1 -> low*1.8*Math.exp(-t*3)+noise*.22*Math.pow(Math.sin(t*113),10);
                case 2 -> .25*Math.sin(2*Math.PI*2240*t)*Math.exp(-t*7)+.14*noise*Math.exp(-t*20);
                case 3 -> low*3.2*Math.exp(-t*6)+noise*.2*Math.pow(Math.sin(t*93),12);
                case 4 -> .35*Math.sin(2*Math.PI*(65*t+28*t*t))+.18*Math.sin(t*260);
                case 5 -> (noise-low)*.32*Math.pow(Math.sin(t*51),2);
                case 6 -> .23*Math.sin(2*Math.PI*(520*t+820*t*t))*Math.pow(Math.sin(q*18),4);
                case 7 -> low*2.4*Math.sin(Math.PI*q);
                case 8 -> low*3.0*Math.exp(-t*5)+noise*.2*Math.exp(-t*14);
                case 9 -> .23*Math.sin(2*Math.PI*1047*t)+.13*Math.sin(2*Math.PI*2093*t);
                default -> (noise-low)*.35*Math.exp(-t*18);
            };
            clip[i]=(short)(Math.tanh((v+texture+thump)*env)*21800);
        }
        return clip;
    }

    private short[] ultimateElement(int type, short[] base) {
        int n=rate*1250/1000;
        short[] result=new short[n];
        for(int i=0;i<n;i++) {
            double t=i/(double)rate;
            double direct=i<base.length?base[i]/32768.0:0;
            int j=i-rate/9;
            double echo=j>=0&&j<base.length?base[j]/32768.0:0;
            double sub=Math.sin(2*Math.PI*(72*t-20*t*t))*Math.exp(-t*5)*Math.min(1,t*100);
            result[i]=(short)(Math.tanh(1.3*direct+.45*echo+.48*sub)*27000);
        }
        return result;
    }

    private short[] meowSound(int cat, int kind) {
        if(cat==9)return larryRoar(kind);
        int[] lengths = {370, 510, 330, 420, 450, 270, 460, 350, 430, 850};
        int n = rate * (lengths[cat] + (kind == 2 ? 350 : kind == 3 ? -100 : 0)) / 1000;
        short[] a = new short[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double)n;
            double curve = Math.sin(Math.PI * t);
            double f = pitches[cat] * (0.68 + 0.7 * curve + 0.04 * Math.sin(42 * t));
            if (cat == 9) f *= .85 + .08 * Math.sin(30*t);
            if (cat == 1) f *= 0.74 + 0.05 * Math.sin(25 * t);
            if (cat == 2) f *= 1.12 + 0.08 * Math.sin(48 * t);
            if (cat == 3) f *= 1 + 0.13 * Math.sin(65 * t);
            if (cat == 4) f *= 0.9 + 0.13 * Math.sin(14 * t);
            if (kind == 1) f *= 1.15;
            if (kind == 2) f *= 0.78;
            if (kind == 3) f *= 1.25;
            if (kind == 4) f *= 1.15 + 0.12 * Math.sin(19 * t);
            phase += 2 * Math.PI * f / rate;
            double env = Math.min(1, t * 25) * Math.pow(1 - t, 0.65);
            if (cat == 4) env *= 1 - 0.85 * Math.exp(-Math.pow((t - 0.48) * 11, 2));
            double harmonic = cat == 9 ? .85 : cat == 1 ? 0.52 : cat == 2 ? 0.12 : 0.28;
            double breath = cat == 1 ? 0.11 : 0.035;
            double v = Math.sin(phase) + harmonic * Math.sin(phase * 2) + 0.14 * Math.sin(phase * 3) + breath * Math.sin(phase * 5.13);
            a[i] = (short)(6500 * env * v);
        }
        return a;
    }

    private short[] notes(int[] notes, int ms) {
        int n = rate * ms / 1000;
        short[] a = new short[n * notes.length];
        for (int j = 0; j < notes.length; j++) for (int i = 0; i < n; i++) {
            double t = i / (double)rate;
            double v = Math.sin(2 * Math.PI * notes[j] * t) + 0.25 * Math.sin(4 * Math.PI * notes[j] * t);
            a[j * n + i] = (short)(4500 * v * Math.min(1, i / 100.0) * Math.pow(1 - i / (double)n, 0.8));
        }
        return a;
    }

    private short[] phoenixSound() {
        short[] a = new short[rate * 2];
        double phase = 0;
        for (int i = 0; i < a.length; i++) {
            double t = i / (double)rate;
            double f = 360 + 540 * t + 90 * Math.sin(t * 18);
            phase += 2 * Math.PI * f / rate;
            double env = Math.min(1, t * 9) * Math.pow(Math.max(0, 1 - t / 2), 0.8);
            double bell = Math.sin(phase) + 0.35 * Math.sin(phase * 2) + 0.18 * Math.sin(phase * 3);
            double shimmer = Math.sin(2 * Math.PI * 1568 * t) * Math.exp(-Math.pow((t - 1.35) * 5, 2));
            a[i] = (short)(env * 5800 * bell + 2100 * shimmer);
        }
        return a;
    }

    private short[] song(boolean hard, boolean battle) {
        int beat = rate * (hard ? 190 : 380) / 1000;
        int[] riff = hard ? new int[]{82, 82, 82, 98, 110, 110, 98, 73, 82, 82, 123, 110, 98, 98, 73, 73, 82, 82, 82, 98, 110, 110, 131, 123, 98, 98, 110, 98, 73, 73, 82, 82} : battle ? new int[]{146, 146, 174, 130, 146, 196, 174, 130} : new int[]{262, 330, 392, 330, 294, 349, 440, 392};
        short[] a = new short[beat * riff.length];
        Random rand = new Random(12);
        for (int j = 0; j < riff.length; j++) for (int i = 0; i < beat; i++) {
            double t = i / (double)rate;
            double ph = 2 * Math.PI * riff[j] * t;
            double env = Math.min(1, i / 45.0) * Math.pow(1 - i / (double)beat, j % 4 == 3 ? 0.35 : 0.8);
            double v;
            if (hard) {
                double chord = Math.sin(ph) + 0.7 * Math.sin(ph * 1.498) + 0.4 * Math.sin(ph * 2) + 0.22 * Math.sin(ph * 3);
                double guitar = Math.tanh(5 * chord);
                double doubleTrack = Math.tanh(4 * (Math.sin(ph * 1.004) + 0.65 * Math.sin(ph * 1.494)));
                double kick = Math.sin(2 * Math.PI * (112 * t - 290 * t * t)) * Math.exp(-t * 38);
                double noise = rand.nextDouble() * 2 - 1;
                double snare = (noise * 0.8 + 0.2 * Math.sin(2 * Math.PI * 190 * t)) * Math.exp(-t * 25);
                double hat = noise * Math.exp(-t * 115);
                double bass = Math.tanh(2 * Math.sin(ph / 2));
                double lead = j >= 16 ? Math.sin(ph * 4) * Math.exp(-t * 10) : 0;
                v = 4600 * guitar * env + 2000 * doubleTrack * env + 2300 * bass * env + 4500 * kick * (j % 4 == 0 || j % 4 == 3 ? 1 : 0.45) + 3800 * snare * (j % 4 == 2 ? 1 : 0) + 1300 * hat + 1100 * lead;
            } else v = 2600 * (Math.sin(ph) + 0.18 * Math.sin(ph * 2)) * env;
            a[j * beat + i] = (short)Math.max(-32767, Math.min(32767, v));
        }
        return a;
    }

    private void mix() {
        for (int i = 0; i < 6; i++) for (int j = 0; j < 5; j++) sounds[i * 5 + j] = meowSound(i, j);
        sounds[30] = notes(new int[]{900, 570, 150}, 65);
        sounds[31] = notes(new int[]{146, 174, 196, 73}, 140);
        sounds[32] = notes(new int[]{392, 494, 587, 784}, 170);
        sounds[33] = notes(new int[]{440, 349, 262}, 240);
        sounds[34] = notes(new int[]{880, 1320}, 100);
        sounds[35] = phoenixSound();
        for (int i = 0; i < 10; i++) { sounds[36+i]=elementSound(i); sounds[66+i]=ultimateElement(i,sounds[36+i]); }
        for (int i = 6; i < pitches.length; i++) for (int j = 0; j < 5; j++) sounds[46 + (i - 6) * 5 + j] = meowSound(i, j);
        short[][] songs = {song(false, false), song(false, true), song(true, false)};
        AudioTrack line = null;
        try {
            int minimum = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
            line = new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(Math.max(4096, minimum)).setTransferMode(AudioTrack.MODE_STREAM).build();
            if (line.getState() != AudioTrack.STATE_INITIALIZED) return;
            line.play();
            short[] bytes = new short[512];
            ArrayList<int[]> active = new ArrayList<>();
            int pos = 0;
            int last = -1;
            while (running) {
                if (paused) { line.pause(); line.flush(); active.clear(); while (paused && running) Thread.sleep(50); if (!running) break; line.play(); }
                int mode = rock ? 2 : battle ? 1 : 0;
                if (mode != last) {
                    pos = 0;
                    last = mode;
                }
                int[] item;
                while ((item = queue.poll()) != null) {
                    if (active.size() < 8) active.add(new int[]{item[0], item[1], 0});
                }
                for (int i = 0; i < 512; i++) {
                    double v = songs[mode][pos++] * music / 100.0;
                    if (pos >= songs[mode].length) pos = 0;
                    for (int j = active.size() - 1; j >= 0; j--) {
                        int[] s = active.get(j);
                        short[] clip = sounds[s[0]];
                        v += clip[s[2]++] * (s[1] == 1 ? voice : effects) / 100.0;
                        if (s[2] >= clip.length) active.remove(j);
                    }
                    double mixed=v*master/100;
                    double peak=Math.abs(mixed);
                    if(peak>24500)mixed=Math.copySign(24500+8260*(1-Math.exp(-(peak-24500)/8260)),mixed);
                    int out=(int)mixed;
                    bytes[i] = (short)out;
                }
                if (line.write(bytes, 0, bytes.length, AudioTrack.WRITE_BLOCKING) < 0) break;
            }
        } catch (Exception ignored) {
            queue.clear();
        } finally {
            if (line != null) { try { line.stop(); } catch (Exception ignored) {} line.release(); }
        }
    }
}
