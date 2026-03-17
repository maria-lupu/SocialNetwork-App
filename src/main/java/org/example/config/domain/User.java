package org.example.config.domain;

import java.util.Objects;

public abstract class User {
    private long id;
    private String username;
    private String password;
    private String email;

    private Boolean active;

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public  void login(){
        active = true;
    }

    public void logout(){
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public  void sendMessage(User receiver, Message mess){
        receiver.receiveMessage(mess);
    }

    public  Message receiveMessage( Message mess){
        return mess;
    }

    public abstract User[] friendList();

    public abstract Event[] eventHistory();

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, password, email, active);
    }
}
