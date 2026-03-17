package org.example.config.domain;

import java.util.ArrayList;
import java.util.List;

public class Card<T extends Duck> {
    private long id;
    private String name;
    private List<T> ducks =  new ArrayList<>();

    public Card(String name) {
        this.name = name;
    }


    public double getAveragePerformance(){
        double s = 0;
        double e = 0;
        for(T d : ducks){
            s += d.getSpeed();
            e += d.getEndurance();
        }

        s = s/ducks.size();
        e = e/ducks.size();

        return s;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<T> getDucks() {
        return ducks;
    }

    @Override
    public String toString() {
        return "Card{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", ducks=" + ducks +
                '}';
    }

    public void addDuck(T d) {
        ducks.add(d);
    }

    public void removeDuck(T duck) {
        ducks.remove(duck);
    }

    public String getName() {
        return name;
    }

}
