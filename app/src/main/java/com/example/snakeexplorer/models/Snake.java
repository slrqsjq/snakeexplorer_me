package com.example.snakeexplorer.models;

import java.util.ArrayList;
import java.util.List;

public class Snake {
    private List<Position> body;
    private int direction;

    public static final int UP = 0;
    public static final int RIGHT = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 3;

    public Snake(int startX, int startY) {
        body = new ArrayList<>();
        body.add(new Position(startX, startY));
        body.add(new Position(startX, startY + 1));
        body.add(new Position(startX, startY + 2));
        direction = UP;
    }

    public List<Position> getBody() {
        return body;
    }

    public Position getHead() {
        return body.get(0);
    }

    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        // 防止反向移动
        if ((this.direction == UP && direction != DOWN) ||
                (this.direction == DOWN && direction != UP) ||
                (this.direction == LEFT && direction != RIGHT) ||
                (this.direction == RIGHT && direction != LEFT)) {
            this.direction = direction;
        }
    }

    public void move() {
        Position head = getHead();
        Position newHead = null;

        switch (direction) {
            case UP:
                newHead = new Position(head.getX(), head.getY() - 1);
                break;
            case DOWN:
                newHead = new Position(head.getX(), head.getY() + 1);
                break;
            case LEFT:
                newHead = new Position(head.getX() - 1, head.getY());
                break;
            case RIGHT:
                newHead = new Position(head.getX() + 1, head.getY());
                break;
        }

        body.add(0, newHead);
        body.remove(body.size() - 1);
    }

    public void grow() {
        Position tail = body.get(body.size() - 1);
        body.add(new Position(tail.getX(), tail.getY()));
    }

    public boolean checkSelfCollision() {
        Position head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }
}