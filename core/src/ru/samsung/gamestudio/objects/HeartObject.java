package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.physics.box2d.World;

public class HeartObject extends GameObject {

    HeartObject(String texturePath, int x, int y, int width, int height, short cBits, World world) {
        super(texturePath, x, y, width, height, cBits, world);
    }
}
