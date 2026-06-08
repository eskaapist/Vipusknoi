package ru.samsung.gamestudio.objects;

import static com.badlogic.gdx.math.MathUtils.random;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.MassData;
import com.badlogic.gdx.physics.box2d.World;

import java.util.Random;

import ru.samsung.gamestudio.GameSettings;

public class EnemyObject extends GameObject {

    private static final int paddingHorizontal = 30;

    public long livesLeft = 1;
    Random random = new Random();

    public EnemyObject(int width, int height, String texturePath, World world, int x, int y, int xv, int yv) {
        super(

                texturePath,
                x,
                y,
                width, height,
                GameSettings.BIT,
                world
        );

        body.setLinearVelocity(new Vector2(xv , yv));


        MassData massData = new MassData();
        massData.mass = 1000f;
        body.setMassData(massData);
        body.setMassData(massData);
    }


    public boolean contains(float touchX, float touchY) {
        return touchX >= getX() - width / 2f &&
                touchX <= getX() + width / 2f &&
                touchY >= getY() - height / 2f &&
                touchY <= getY() + height / 2f;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }
     public boolean lock = false;



}
