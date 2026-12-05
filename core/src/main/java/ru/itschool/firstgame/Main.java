package ru.itschool.firstgame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.TimeUtils;

public class Main extends ApplicationAdapter {
    public static final int SCR_WIDTH = 1280, SCR_HEIGHT = 720;

    private SpriteBatch batch;
    OrthographicCamera camera;
    Vector3 tap;
    BitmapFont font;
    private Texture imgGhost;
    private Texture imgBackGround;
    Sound[] sndDeath = new Sound[15];
    Ghost[] ghosts = new Ghost[20];
    int kills;
    long timeCurrent, timeStartGame;
    boolean gameOver = false;

    // Подготвка. Вызывается 1 раз
    @Override
    public void create() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCR_WIDTH, SCR_HEIGHT);
        tap = new Vector3();
        batch = new SpriteBatch();
        font = new BitmapFont(Gdx.files.internal("ghost64.fnt"));

        imgGhost = new Texture("ghost.png");
        imgBackGround = new Texture("grave.jpg");
        for (int i = 0; i < sndDeath.length; i++) {
            if(i<10) {
                sndDeath[i] = Gdx.audio.newSound(Gdx.files.internal("sound/man_death_0" + i + ".ogg"));
            } else {
                sndDeath[i] = Gdx.audio.newSound(Gdx.files.internal("sound/man_death_" + i + ".ogg"));
            }
        }

        for (int i = 0; i < ghosts.length; i++) {
            ghosts[i] = new Ghost();
        }
        timeStartGame = TimeUtils.millis();
    }

    // Игровой цикл (отображение, получение данных от пользоваиеля, обработка). Бесконечное кол-во раз
    @Override
    public void render() {
        // обработка касаний
        if(Gdx.input.justTouched()){
            tap.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(tap);
            for (int i = 0; i < ghosts.length; i++) {
                if(ghosts[i].isTapped(tap.x, tap.y)){
                    ghosts[i].isAlive = false;
                    ghosts[i].x = -10000;
                    kills++;
                    sndDeath[MathUtils.random(0, 14)].play();
                }
            }
        }

        // события игры
        if(kills == ghosts.length){
            gameOver = true;
        }
        for (int i = 0; i < ghosts.length; i++) {
            Ghost ghost = ghosts[i];
            if (ghost.isAlive){
                ghost.move();
            }
        }

        // отрисовка
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(imgBackGround, 0, 0, SCR_WIDTH, SCR_HEIGHT);
        for (int i = 0; i < ghosts.length; i++) {
            batch.draw(imgGhost, ghosts[i].x, ghosts[i].y, ghosts[i].width, ghosts[i].height);
        }
        font.draw(batch, "kills: "+kills, 10, SCR_HEIGHT-10);
        font.draw(batch, timeToString(), SCR_WIDTH-180, SCR_HEIGHT-10);
        batch.end();
    }

    // Освобождение ресурсов
    @Override
    public void dispose() {
        batch.dispose();
        imgGhost.dispose();
        imgBackGround.dispose();
        for (int i = 0; i < sndDeath.length; i++) {
            sndDeath[i].dispose();
        }
    }

    String timeToString(){
        if(!gameOver){
            timeCurrent = TimeUtils.millis()-timeStartGame;
        }
        long sec = timeCurrent/1000%60;
        long min = timeCurrent/1000/60%60;
        long hour = timeCurrent/1000/60/60;
        return hour+":"+min/10+min%10+":"+sec/10+sec%10;
    }
}
