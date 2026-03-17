package org.example.config.domain;

public class Friendship {
    private User u1;
    private User u2;

    public Friendship(User u1, User u2) {
        this.u1 = u1;
        this.u2 = u2;
    }

    public User getU1() {
        return u1;
    }

    public User getU2() {
        return u2;
    }

    @Override
    public String toString() {
        return "Friendship{" +
                "u1=" + u1 +
                ", u2=" + u2 +
                '}';
    }
}
