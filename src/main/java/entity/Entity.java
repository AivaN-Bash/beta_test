package entity;

import java.awt.Rectangle;

public abstract class Entity {
    public int worldX, worldY;
    public float fx, fy;
    public float walkPhase = 0f;
    public int speed = 4;
    public Direction direction = Direction.DOWN;
    public Rectangle solidArea = new Rectangle(12, 24, 24, 20);
    public int solidDefaultX = 12;
    public int solidDefaultY = 24;
    public boolean collisionOn = false;

    public int spriteCounter = 0;
    public int spriteNum = 0;
    public boolean moving = false;

    public void setPosition(int x, int y) {
        this.worldX = x;
        this.worldY = y;
        this.fx = x;
        this.fy = y;
    }

    public int tileCol(int tileSize) {
        return (worldX + tileSize / 2) / tileSize;
    }

    public int tileRow(int tileSize) {
        return (worldY + tileSize / 2) / tileSize;
    }
}
