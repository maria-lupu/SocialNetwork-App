package org.example.config.ui;

import org.example.config.domain.*;
import org.example.config.service.Service;
import org.example.config.validation.DuckValidator;
import org.example.config.validation.PersonValidation;
import org.example.config.validation.Validator;
import org.example.config.Exception.DuplicateException;
import org.example.config.Exception.NotFoundException;
import org.example.config.Exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final Service service;
    private Scanner sc = new Scanner(System.in);
    private Validator<Duck> duckValidator = new DuckValidator();
    private Validator<Person> personValidator = new PersonValidation();

    public ConsoleUI(Service service) {
        this.service = service;
    }

    public void run(){
        //addDefault();
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addPerson();
                    case "2" -> addDuck();
                    case "3" -> removeUser();
                    case "4" -> addFriendship();
                    case "5" -> removeFriendship();
                    case "6" -> numberOfCommunities();
                    case "7" -> showMostSociableCommunity();
                    case "8" -> showAllUsers();
                    case "9" -> showFriendship();
                    case "10" -> addCard();
                    case "11" -> addDuckinCard();
                    case "12" -> removeDuckfromCard();
                    case "13" -> printCard();
                    case "14" -> addRaceEvent();
                    case "15" -> startEvent();
                    case "16" -> subscribeEvent();
                    case "17" -> unsubscribeEvent();
                    case "18" -> showSubscribers();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice");
                }
            }   catch (NotFoundException e){
                System.out.println(e.getMessage());
            }   catch (DuplicateException e){
                System.out.println("ERROR: Duplicate person\n");
            } catch (ValidationException e){
                System.out.println("ERROR: Invalid input\n");
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage() + "\n");
            }

        }
    }

    private void showSubscribers() {
        System.out.print("Enter ID event: ");
        long ide = Long.parseLong(sc.nextLine().trim());

        Event e = service.getEvent(ide);

        List<User> subs = e.getSubscribers();
        if (subs.isEmpty()) {
            System.out.println("No users found.");
        } else {
            subs.forEach(System.out::println);
        }
    }

    private void unsubscribeEvent() {
        System.out.print("Enter ID user: ");
        long idu = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter ID event: ");
        long ide = Long.parseLong(sc.nextLine().trim());
        service.unsubscribeEvent(idu, ide);
        System.out.println("Event successfully unsubscribed!");
    }

    private void subscribeEvent() {
        System.out.print("Enter ID user: ");
        long idu = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter ID event: ");
        long ide = Long.parseLong(sc.nextLine().trim());
        service.subscribeEvent(idu, ide);
        System.out.println("Event successfully subscribed!");
    }

    private void startEvent() {
        System.out.print("Enter ID event: ");
        long id = Long.parseLong(sc.nextLine().trim());
        service.startEvent(id);
        System.out.println("Event started successfully!\n");
    }

    private void addRaceEvent() {
//        System.out.print("Enter ID: ");
//        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter number of lanes: ");
        int nr = Integer.parseInt(sc.nextLine().trim());
        List<Integer> lanes = new ArrayList<>();
        while(nr != 0){
            System.out.print("Enter distance: ");
            int d = Integer.parseInt(sc.nextLine().trim());
            lanes.add(d);
            nr--;
        }

        RaceEvent re = new RaceEvent(name, lanes);
        service.addRaceEvent(re);
        System.out.println("Event added successfully!");
    }

    private void removeDuckfromCard() {
        System.out.print("Enter ID duck: ");
        long idd = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter ID card: ");
        long idc = Long.parseLong(sc.nextLine().trim());
        service.removeDuckfromCard(idd, idc);
        System.out.println("Duck removed successfully!");
    }

    private void addDuckinCard() {
        System.out.print("Enter ID duck: ");
        long idd = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter ID card: ");
        long idc = Long.parseLong(sc.nextLine().trim());
        service.addDuckinCard(idd, idc);
        System.out.println("Duck added in Card successfully!");
    }

    private void addCard() {
//        System.out.print("Enter ID: ");
//        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter (SWIMMING/FLYING/FLYING_AND_SWIMMING): ");
        DuckType type = DuckType.valueOf(sc.nextLine().trim().toUpperCase());
        service.addCard(name, type);
        System.out.println("Card added successfully!");
    }

    private void addDuck() {
//        System.out.print("Enter ID: ");
//        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();
        System.out.print("Enter email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter type (SWIMMING/FLYING/FLYING_AND_SWIMMING): ");
        DuckType type = DuckType.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Enter speed: ");
        double speed = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Enter endurance: ");
        double endurance = Double.parseDouble(sc.nextLine().trim());
        switch(type) {
            case SWIMMING:
            {
                SwimmingDuck duck = new SwimmingDuck(username, password,email, type, speed, endurance);
                duckValidator.validate(duck);
                service.addUser(duck);
                break;
            }

            case FLYING:
            {
                FlyingDuck duck = new FlyingDuck(username, password,email, type, speed, endurance);
                duckValidator.validate(duck);
                service.addUser(duck);
                break;
            }

            case FLYING_AND_SWIMMING:
            {
                FlyingSwimmingDuck duck = new FlyingSwimmingDuck(username, password,email, type, speed, endurance);
                duckValidator.validate(duck);
                service.addUser(duck);
                break;
            }
        }
        System.out.println("Duck added successfully!");
    }

    private void addPerson() {
//        System.out.print("Enter ID: ");
//        long id = Long.parseLong(sc.nextLine().trim());
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();
        System.out.print("Enter email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter first name: ");
        String firstName = sc.nextLine().trim();
        System.out.print("Enter last name: ");
        String lastName = sc.nextLine().trim();
        System.out.print("Enter birth date: ");
        String birthDate = sc.nextLine().trim();
        System.out.print("Enter ocupation: ");
        String ocupation = sc.nextLine().trim();
        System.out.print("Enter empathy level: ");
        int empathyLevel = Integer.parseInt(sc.nextLine().trim());

        Person person = new Person(username, password,email, firstName, lastName,birthDate, ocupation,  empathyLevel);
        personValidator.validate(person);
        service.addUser(person);
        System.out.println("Person added successfully!");
    }

    private void removeUser() {
        System.out.print("Enter user ID to remove: ");
        long id = Long.parseLong(sc.nextLine().trim()) ;
        service.removeUser(id);
        System.out.println("User removed successfully!");
    }

    private void addFriendship() {
        System.out.print("Enter first user ID: ");
        long id1 = Long.parseLong(sc.nextLine().trim()) ;
        System.out.print("Enter second user ID: ");
        long id2 = Long.parseLong(sc.nextLine().trim()) ;
        service.addFriendship(id1, id2);
        System.out.println("Friendship added successfully!");
    }

    private void removeFriendship() {
        System.out.print("Enter first user ID: ");
        long id1 = Long.parseLong(sc.nextLine().trim()) ;
        System.out.print("Enter second user ID: ");
        long id2 = Long.parseLong(sc.nextLine().trim()) ;
        service.removeFriendship(id1, id2);
        System.out.println("Friendship removed successfully!");
    }

    private void numberOfCommunities() {
        int count = service.numberCommunities();
        System.out.println("Number of communities: " + count);
    }

    private void showAllUsers() {
        List<User> users = service.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            users.forEach(System.out::println);
        }
    }

    private void showFriendship() {
        List<Friendship> friendships = service.getAllFriends();
        if (friendships.isEmpty()) {
            System.out.println("No friendships found.");
        } else {
            friendships.forEach(System.out::println);
        }
    }

    private void showMostSociableCommunity() {
        List<User> community = service.mostSociableCommunity();
        if (community.isEmpty()) {
            System.out.println("No communities found.");
        } else {
            System.out.println("Most sociable community:");
            community.forEach(System.out::println);
        }
    }

    private void addDefault() {
        Person p1 = new Person("user1", "pass1", "john.doe@example.com", "John", "Doe", "21.07.2007","Engineer", 7);
        Person p2 = new Person( "user2", "pass2", "jane.smith@example.com", "Jane", "Smith", "21.08.2000","Doctor", 9);
        Person p3 = new Person( "user3", "pass3", "alice.johnson@example.com", "Alice", "Johnson", "21.07.2007","Artist",10);
        Duck d1 = new SwimmingDuck( "duck1", "pass4", "Daffy", DuckType.SWIMMING, 10, 5);
        Duck d2 = new FlyingDuck( "duck2", "pass5", "Donald", DuckType.FLYING, 8, 7);
        Duck d3 = new FlyingSwimmingDuck( "duck3", "pass6", "Howard", DuckType.FLYING_AND_SWIMMING, 12, 6);
        Duck d4 = new SwimmingDuck( "duck3", "pass6", "Howard", DuckType.SWIMMING, 12, 6);
        service.addUser(p1);
        service.addUser(p2);
        service.addUser(p3);
        service.addUser(d1);
        service.addUser(d2);
        service.addUser(d3);
        service.addUser(d4);
        service.addFriendship(1, 2);
        service.addFriendship(2, 3);
        service.addFriendship(4, 5);

    }

    private void printCard(){
        List<Card<Duck>> cards =  service.getCards();
        if (cards.isEmpty()) {
            System.out.println("No cards found.");
        } else {
            cards.forEach(System.out::println);
        }
    }

    private void printMenu() {
        System.out.println("1. Add Person");
        System.out.println("2. Add Duck");
        System.out.println("3. Remove User");
        System.out.println("4. Add Friendship");
        System.out.println("5. Remove Friendship");
        System.out.println("6. Number of Communities");
        System.out.println("7. Most Sociable Community");
        System.out.println("8. Show All Users");
        System.out.println("9. Show All Friendships");
        System.out.println("10. Add Card");
        System.out.println("11. Add Duck in Card");
        System.out.println("12. Remove Duck from Card");
        System.out.println("13. Show Card");
        System.out.println("14. Add RaceEvent");
        System.out.println("15. Start Event");
        System.out.println("16. Subscribe Event");
        System.out.println("17. Unsubscribe Event");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }
}
