package org.example.config.domain;

import java.util.ArrayList;
import java.util.List;
import org.example.config.Exception.NotFoundException;

public abstract class Event {
    private List<User> subscribers = new ArrayList<>();
    private String name;
    private long id;

    public Event(String name) {
        this.name = name;
    }

    public List<User> getSubscribers() {
        return subscribers;
    }

    public void subscribe(User user) {
        subscribers.add(user);
    }

    public void unsubscribe(User user) {
        if(subscribers.contains(user)){
            subscribers.remove(user);
        }
        else{
            throw new NotFoundException("User with ID " + id + "is not a subscriber");
        }

    }

    public abstract void start();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setSubscribers(List<User> currentSubscribers) {
        subscribers = currentSubscribers;
    }
}
