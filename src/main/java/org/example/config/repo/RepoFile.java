package org.example.config.repo;

import org.example.config.Exception.DuplicateException;
import org.example.config.Exception.NotFoundException;
import org.example.config.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepoFile implements Repo {
    private List<User> users = new ArrayList<>();
    private List<Friendship> friends = new ArrayList<>();
    private List<Card<? extends Duck>> cards = new ArrayList<>();
    private List<Card<Duck>> cardss = new ArrayList<>();
    private List<Event> events = new ArrayList<>();

    /**
     * Adds a new user to the repository. Throws DuplicateException
     * @param user The user to be added
     */
    @Override
    public void addUser(User user) throws DuplicateException {
        for(User us: users){
            if(user.getId() == us.getId()){
                throw new DuplicateException("User with ID " + user.getId() + " already exists");
            }
        }
        users.add(user);
    }


    /**
     * Removes a user by their ID. Throws NotFoundException if the user does not exist.
     * @param id The ID of the user to be removed
     */
    @Override
    public void removeUser(long id) throws NotFoundException {
        User userToRemove = null;
        for(User user : users){
            if(user.getId() == id){
                userToRemove = user;
                break;
            }
        }
        if(userToRemove == null){
            throw new NotFoundException("User with ID " + id + " not found");
        }

        // Remove all friendships involving this user
        friends.removeIf(friendship ->
                friendship.getU1().getId() == id || friendship.getU2().getId() == id
        );

        users.remove(userToRemove);
    }
    /**
     * Establishes a friendship between two users identified by their IDs.
     * @param id1 The ID of the first user.
     * @param id2 The ID of the second user.
     * @throws NotFoundException if either user with the specified IDs does not exist.
     */
    @Override
    public void addFriendship(long id1, long id2) throws NotFoundException {
        boolean found1 = false, found2 = false;
        User u1 = null, u2 = null;
        for(User user : users){
            if(user.getId() == id1){
                u1 = user;
                found1 = true;
            }
            if(user.getId() == id2){
                u2 = user;
                found2 = true;
            }
        }

        if(found1 && found2){
            friends.add(new Friendship(u1, u2));
        }
        else{
            throw new NotFoundException("User not found");
        }
    }

    /**
     * Removes the friendship between two users identified by their IDs.
     * @param id1 The ID of the first user.
     * @param id2 The ID of the second user.
     * @throws NotFoundException if either user does not exist or if the friendship does not exist.
     */
    @Override
    public void removeFriendship(long id1, long id2) throws NotFoundException {
        boolean removed = friends.removeIf(friendship ->
                (friendship.getU1().getId() == id1 && friendship.getU2().getId() == id2) ||
                        (friendship.getU1().getId() == id2 && friendship.getU2().getId() == id1)
        );

        if(!removed){
            throw new NotFoundException("User not found");
        }
    }

    @Override
    public List<User> getAllUsers() {
        return users;
    }

    public List<Friendship> getFriends() {
        return friends;
    }

    @Override
    public void addCard(Card<?> card) {
        for(Card c: cards){
            if(c.getId() == card.getId()){
                throw new DuplicateException("Card with ID " + c.getId() + " already exists");
            }
        }
        cards.add(card);
    }

    @Override
    public <T extends Duck> void addDuckinCard(long idd, long idc) {
        Card<T> card = null;
        T duck = null;

        for (Card<? extends Duck> c : cards) {
            if (c.getId() == idc) {
                card = (Card<T>) c;
            }
        }

        if (card == null) {
            throw new NotFoundException("Card with ID " + idc + " not found");
        }

        for (Duck d : card.getDucks()) {
            if (idd == d.getId()) {
                throw new DuplicateException("Duck with ID " + d.getId() + " already exists in card");
            }
        }

        for(User us: users){
            if(idd == us.getId()){
                duck = (T) us;
            }
        }

        if (duck == null) {
            throw new NotFoundException("Duck with ID " + idd + " not found");
        }

        duck.addCard(card);
        card.addDuck(duck);
    }

    @Override
    public <T extends Duck> void removeDuckfromcard(long idd, long idc) {
        Card<T> card = null;
        T duck = null;

        for (Card<? extends Duck> c : cards) {
            if (c.getId() == idc) {
                card = (Card<T>) c;
            }
        }

        if (card == null) {
            throw new NotFoundException("Card with ID " + idc + " not found");
        }

        for (Duck d : card.getDucks()) {
            if (idd == d.getId()) {
                duck = (T) d;
            }
        }

        if(duck == null){
            throw new NotFoundException("Duck with ID " + idc + " not found");
        }

        duck.removeCard();
        card.removeDuck(duck);
    }

    public List<Card<Duck>> getCards() {
        return cardss;
    }

    @Override
    public void startEvent(long id) {
        for(Event re : events){
            if(re.getId() == id) re.start();
            return;
        }
        throw new NotFoundException("Event with ID " + id + " not found");
    }

    @Override
    public void addRaceEvent(RaceEvent re) {
        List<SwimmingDuck> ducks = new ArrayList<>();
        for(User user : users){
            if(user instanceof SwimmingDuck){
                ducks.add((SwimmingDuck)user);
            }
        }

        re.setDucks(ducks);
        events.add(re);
    }

    @Override
    public Card<? extends Duck> getCard(long id) {
        for (Card<? extends Duck> c : cards)
            if (c.getId() == id) return c;
        throw new NotFoundException("Card with ID " + id + " not found");
    }

    @Override
    public Event getEvent(long id) {
        for(Event re : events)
            if(re.getId() == id) return re;
        throw new NotFoundException("Event with ID " + id + " not found");
    }

    @Override
    public User getUser(long id) {
        for(User us: users)
        {if(id == us.getId()) return us;
            System.out.println(us.getId());}
        throw new NotFoundException("User with ID " + id + " not found");
    }

    @Override
    public void subscribeEvent(User u, Event e) {
        e.subscribe(u);
    }

    @Override
    public void unsubscribeEvent(User u, Event e) {
        e.unsubscribe(u);
    }

    @Override
    public List<Duck> getAllDucks() {
        List<Duck> ducks = new java.util.ArrayList<>();
        for(User u : users){
            if(u instanceof Duck){
                ducks.add((Duck)u);
            }
        }
        return ducks;
    }

    @Override
    public List<Duck> getAllFilterDucks(String type) {
        List<Duck> ducks = new java.util.ArrayList<>();
        for(User u : users){
            if(u instanceof Duck){
                ducks.add((Duck)u);
            }
        }
        return ducks;
    }

    @Override
    public List<User> getUserFriends(long id) {
        User user = getUser(id);
        List<User> friendss = new java.util.ArrayList<>();

        for(Friendship f : friends){
            if(f.getU1().getId() == id){
                friendss.add(f.getU2());
            } else if(f.getU2().getId() == id){
                friendss.add(f.getU1());
            }
        }

        return friendss;
    }

    @Override
    public Optional<User> findUserByusername(String username) {
        return Optional.empty();
    }

    @Override
    public void saveMessage(Message msg) {

    }


    @Override
    public List<Message> getMessagesBetween(long user1, long user2) {
        return List.of();
    }

    @Override
    public boolean saveFriendRequest(Long sId, Long rId, String status) {
        return false;
    }

    @Override
    public List<FriendRequest> getFriendRequestsByReceiver(Long rId, String status) {
        return List.of();
    }

    @Override
    public void updateFriendRequestStatus(Long requestId, String status) {

    }

    @Override
    public Optional<FriendRequest> findFriendRequestById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<User> getFriendsForUser(Long userId) {
        return List.of();
    }

    @Override
    public List<User> getNonFriends(long id) {
        return List.of();
    }

}
