package org.example.config.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public abstract class Duck extends User{
    private  DuckType type;
    private double speed;
    private double endurance;
    private Card card;
    private User[] friendList;
    private Event[] eventHistory;

    public Duck(String userName,String password,String email, DuckType type, double speed, double endurance) {
        super(userName,password, email);
        this.type = type;
        this.speed = speed;
        this.endurance = endurance;
        this.friendList = new User[200];
        this.eventHistory = new Event[200];
    }

    public DuckType getType() {
        return type;
    }

    public double getSpeed() {
        return speed;
    }

    public double getEndurance() {
        return endurance;
    }

    public Card getCard() {
        return card;
    }

//    public void sendAutoMessage(List<User> receiver){
//        Message mess = new Message(1, this, receiver,"Quack! Am terminat antrenamentul!");
//        receiver.receiveMessage(mess);
//    }

    @Override
    public User[] friendList() {
        return friendList;
    }

    @Override
    public Event[] eventHistory() {
        return eventHistory;
    }

    @Override
    public String toString() {
        return "Duck{" +
                "id='" + this.getId() + '\'' +
                ", type=" + type +
                ", speed=" + speed +
                ", endurance=" + endurance +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Duck duck = (Duck) o;
        return Double.compare(speed, duck.speed) == 0 && Double.compare(endurance, duck.endurance) == 0 && type == duck.type && Objects.equals(card, duck.card) && Objects.deepEquals(friendList, duck.friendList) && Objects.deepEquals(eventHistory, duck.eventHistory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), type, speed, endurance, card, Arrays.hashCode(friendList), Arrays.hashCode(eventHistory));
    }

    public void addCard(Card<?> card){
        this.card = card;
    }

    public void removeCard() {
        this.card = null;
    }
}
