package org.example.config.domain;

public class FlyingSwimmingDuck extends Duck implements Flying, Swimming{

    public FlyingSwimmingDuck(String userName, String password, String email, DuckType type, double speed, double endurance) {
        super(userName, password, email, type, speed, endurance);
    }

    @Override
    public void fly() {

    }

    @Override
    public void swim() {

    }
}
