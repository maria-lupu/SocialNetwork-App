package org.example.config.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.example.config.Exception.NotFoundException;

public class RaceEvent extends Event {
    private final List<Integer> lanes = new ArrayList<>();
    private int nrLanes;
    List<List<SwimmingDuck>> arrangements = new ArrayList<>();
    private float minTime = 1000f;
    List<SwimmingDuck> bestAssigment = new ArrayList<>();
    List<SwimmingDuck> ducks = new ArrayList<>();

    public RaceEvent(String name, List<Integer> lanes) {
        super(name);
        this.lanes.addAll(lanes);
        nrLanes = lanes.size();
        //this.ducks.addAll(ducks);
    }

    private void generateArrangements(int id, List<SwimmingDuck> arrangement) {
        if(arrangement.size() == this.nrLanes) {
            this.arrangements.add(new ArrayList<>(arrangement));
            return;
        }

        for(int i=id; i<ducks.size(); i++) {
            if(arrangement.isEmpty() || this.ducks.get(i).getEndurance() >= arrangement.getLast().getEndurance()) {
                arrangement.add(ducks.get(i));
                generateArrangements(i+1, arrangement);
                arrangement.removeLast();
            }
        }
    }

    private void solution(){
        for(int i = 0; i < this.nrLanes; i++) {
            System.out.println("Duck: " + bestAssigment.get(i) + " on lane " + i);
        }
    }

    @Override
    public void start() {
        List<SwimmingDuck> a = new ArrayList<>();

        this.ducks.sort(Comparator.comparingDouble(SwimmingDuck::getEndurance));
        this.generateArrangements(0,a);
        if(arrangements.isEmpty()){
            throw new NotFoundException("Arrangement not found!\n");
        }

        for(int i=0;i<arrangements.size();i++){
            float [] times = new  float[nrLanes];
            float totalTime = 0f;

            for(int j = 0; j< nrLanes; j++)
                times[j]= 2*lanes.get(j)/(float)arrangements.get(i).get(j).getSpeed();


            for(int j = 0; j< nrLanes; j++)
                if (times[j] > totalTime) {
                    totalTime = times[j];
                }

            if(totalTime < minTime){
                minTime = totalTime;
                bestAssigment = arrangements.get(i);
            }
        }
        solution();
    }

    public void setDucks(List<SwimmingDuck> ducks) {
        this.ducks = ducks;
    }

    public int getNrLanes() {
        return nrLanes;
    }

    public List<Integer> getLanes() {
        return lanes;
    }


}
