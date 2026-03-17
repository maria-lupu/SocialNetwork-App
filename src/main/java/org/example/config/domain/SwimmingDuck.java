package org.example.config.domain;

public class SwimmingDuck extends Duck implements Swimming {
    public SwimmingDuck(String userName, String password, String email, DuckType type, double speed, double endurance) {
        super(userName, password, email, type, speed, endurance);
    }

    @Override
    public void swim() {
        System.out.println("Swimming duck");
    }

}
