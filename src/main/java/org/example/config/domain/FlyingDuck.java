package org.example.config.domain;

public class FlyingDuck extends Duck implements Flying {

    public FlyingDuck(String userName, String password, String email, DuckType type, double speed, double endurance) {
        super(userName, password, email, type, speed, endurance);
    }

    @Override
    public void fly() {
        System.out.println("Flying duck");
    }
}
