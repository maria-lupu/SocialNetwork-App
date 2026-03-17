package org.example.config.domain;

public class Person extends User {

    private String lastName;
    private String firstName;
    private String birthDate;
    private String occupation;
    private int empathyLevel;
    private User[] friendList;
    private Event[] eventHistory;

    public Person(String username, String password, String email, String firstName, String lastName, String birthDate, String occupation,  int empathyLevel) {
        super(username, password, email);
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
        this.occupation = occupation;
        this.empathyLevel = empathyLevel;
        this.friendList = new User[2];
        this.eventHistory = new Event[2];
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getOccupation() {
        return occupation;
    }

    public int getEmpathyLevel() {
        return empathyLevel;
    }

    @Override
    public String toString() {
        return "Person{" +
                "id='" + this.getId() + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", occupation='" + occupation + '\'' +
                '}';
    }


    @Override
    public User[] friendList() {
        return friendList;
    }

    @Override
    public Event[] eventHistory() {
        return eventHistory;
    }

//    public Event createEvent(){
//        Event e = new Event();
//        return e;
//    }
}
