package ru.samsung.gamestudio.screens;

import static com.badlogic.gdx.math.MathUtils.random;

import static java.lang.Math.min;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.*;
import ru.samsung.gamestudio.components.*;
import ru.samsung.gamestudio.objects.EnemyObject;

import java.util.ArrayList;
import java.util.Random;

public class GameScreen extends ScreenAdapter {

    MyGdxGame myGdxGame;
    GameSession gameSession;


    ArrayList<EnemyObject> enemyArray;


    // PLAY state UI
    MovingBackgroundView backgroundView;
    ImageView topBlackoutView;

    TextView scoreTextView;
    ButtonView pauseButton;

    // PAUSED state UI
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;
    ButtonView ShootButton;

    // ENDED state UI
    TextView recordsTextView;

    ButtonView homeButton2;


    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();
        enemyArray = new ArrayList<>();
        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(
                605, 1200,
                46, 54,
                GameResources.PAUSE_IMG_PATH
        );
        ShootButton = new ButtonView(
                40, 100,
                630, 320,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Shoot"
        );

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 282, 842, "Pause");
        homeButton = new ButtonView(
                138, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );
        continueButton = new ButtonView(
                393, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Continue"
        );


        homeButton2 = new ButtonView(
                280, 365,
                160, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );

    }

    @Override
    public void show() {
        restartGame();
    }

    @Override
    public void render(float delta) {

        handleInput();
        for (int i = 0; i < enemyArray.size(); i++){
            if (enemyArray.get(i).isAlive() && enemyArray.get(i).contains(360, 850))
                myGdxGame.setScreen(myGdxGame.menuScreen);
        }


        if (gameSession.state == GameState.PLAYING) {
            if (gameSession.shouldSpawn()) {
                int type = random(0,5);
                int x = 0;
                int y = 0;
                int xv = 0;
                int yv = 0;
                if (type == 0)
                {
                    x = 185;
                    y = 490;
                    xv = 2;
                    yv = 4;
                }
                else if(type == 1)
                {
                    x = 100;
                    y = 1150;
                    xv = 3;
                    yv = -3;
                }
                else if(type == 2)
                {
                    x = 20;
                    y = 850;
                    xv = 4;
                    yv = 0;
                }
                else if(type == 3)
                {
                    x = 360;
                    y = 415;
                    xv = 0;
                    yv = 4;
                }
                else if(type == 4)
                {
                    x = 695;
                    y = 745;
                    xv = -3;
                    yv = 1;
                }
                else if(type == 5)
                {
                    x = 666;
                    y = 1060;
                    xv = -4;
                    yv = -3;
                }
                EnemyObject enemyObject = new EnemyObject(
                        GameSettings.WIDTH, GameSettings.HEIGHT,
                        GameResources.ENEMY_IMG_PATH,
                        myGdxGame.world,
                        x,
                        y,
                        xv,
                        yv
                );
                Random random = new Random();
                enemyArray.add(enemyObject);
            }
            updateEnemy();

            gameSession.updateScore();
            scoreTextView.setText("Score: " + gameSession.getScore());
            myGdxGame.stepWorld();
        }
        myGdxGame.camera.update();
        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                    }
                    for (int i = 0; i < enemyArray.size(); i++){
                        if (enemyArray.get(i).isAlive() && enemyArray.get(i).contains(myGdxGame.touch.x, myGdxGame.touch.y)) {
                            enemyArray.get(i).lock = true;
                        }
                    }
                    if (ShootButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        for (int i = 0; i < enemyArray.size(); i++){
                            if (enemyArray.get(i).isAlive() && enemyArray.get(i).lock) {
                                enemyArray.get(i).hit();

                            }
                        }
                    }
                    break;

                case PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;

                case ENDED:

                    if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
            }

        }
    }

    private void draw() {

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (EnemyObject enemyObject : enemyArray) enemyObject.draw(myGdxGame.batch);
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);
        ShootButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);

            homeButton2.draw(myGdxGame.batch);
        }

        myGdxGame.batch.end();

    }
    private void updateEnemy() {
        for (int i = 0; i < enemyArray.size(); i++) {

            boolean hasToBeDestroyed = !enemyArray.get(i).isAlive() || !enemyArray.get(i).isInFrame();

            if (!enemyArray.get(i).isAlive()) {
                gameSession.destructionRegistration();
            }

            if (hasToBeDestroyed) {
                myGdxGame.world.destroyBody(enemyArray.get(i).body);
                enemyArray.remove(i--);
            }
        }
    }
    private void restartGame() {

        for (int i = 0; i < enemyArray.size(); i++) {
            myGdxGame.world.destroyBody(enemyArray.get(i).body);
            enemyArray.remove(i--);
        }
        gameSession.startGame();
    }

}
