package org.example.config.repo;

import org.example.config.Exception.DuplicateException;
import org.example.config.Exception.NotFoundException;
import org.example.config.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepoDB implements Repo{
    private ConnectDB connectDB;
    //private List<User> allUsers = new java.util.ArrayList<>();
    //private List<Friendship> friendships = new java.util.ArrayList<>();
    //private List<Card<? extends Duck>> cards = new java.util.ArrayList<>();
    //private List<Event> events = new java.util.ArrayList<>();

    public RepoDB(String url, String username, String password) {
        this.connectDB = new ConnectDB(url, username, password);
    }
    /**
     * Adds a user to the repository after checking for duplicates
     * @param user - the user to be added
     * @raises DuplicateException if user already exists
     */
    @Override
    public void addUser(User user) {
        for(User u : connectDB.findAllUsers()){
            if(u.getId() == user.getId()){
                throw new DuplicateException("User already exists");
            }
        }
        if(user instanceof Person) connectDB.savePerson((Person)user);
        else if(user instanceof Duck) connectDB.saveDuck((Duck)user);
    }

    /**
     * Removes a user from the repository by id
     * @param id - the id of the user to be removed
     * @raises NotFoundException if user does not exist
     */
    @Override
    public void removeUser(long id) {
        User userToRemove = null;
        for(User user : connectDB.findAllUsers()){
            if(user.getId() == id){
                userToRemove = user;
                break;
            }
        }
        if(userToRemove == null){
            throw new NotFoundException("User with ID " + id + " not found");
        }

        List<Friendship> friendships = connectDB.findAllFriendships();
        if(!friendships.isEmpty()){
            friendships.removeIf(friendship ->
                    friendship.getU1().getId() == id || friendship.getU2().getId() == id
            );
        }


        if(userToRemove instanceof Person) connectDB.deletePerson(userToRemove.getId());
        else if(userToRemove instanceof Duck) connectDB.deleteDuck(userToRemove.getId());
    }

    /**
     * Retrieves a user from the repository by id
     * @param id - the id of the user to be retrieved
     * @return the user with the specified id
     * @raises NotFoundException if user does not exist
     */
    @Override
    public User getUser(long id) {
        for(User u : connectDB.findAllUsers()){
            if(u.getId() == id){
                return u;
            }
        }
        throw new NotFoundException("User not found");
    }

    /**
     * Adds a friendship between two users
     * @param id1 - the id of the first user
     * @param id2 - the id of the second user
     * @raises DuplicateException if friendship already exists
     */
    @Override
    public void addFriendship(long id1, long id2) {
        User user1 = getUser(id1);
        User user2 = getUser(id2);

        List<Friendship> friendships = connectDB.findAllFriendships();
        if(!friendships.isEmpty()){
            for(Friendship f : friendships){
                if((f.getU1().getId() == id1 && f.getU2().getId() == id2) ||
                        (f.getU1().getId() == id2 && f.getU2().getId() == id1)){
                    throw new DuplicateException("Friendship already exists");
                }
            }
        }


        Friendship friendship = new Friendship(user1,user2);
        connectDB.saveFrienship(friendship);

    }

    /**
     * Removes a friendship between two users
     * @param id1 - the id of the first user
     * @param id2 - the id of the second user
     * @raises NotFoundException if friendship does not exist
     */
    @Override
    public void removeFriendship(long id1, long id2) {
        User user1 = getUser(id1);
        User user2 = getUser(id2);

        List<Friendship> friendships = connectDB.findAllFriendships();
        if(!friendships.isEmpty()){
            for(Friendship f : friendships){
                if((f.getU1().getId() == id1 && f.getU2().getId() == id2) ||
                        (f.getU1().getId() == id2 && f.getU2().getId() == id1)){
                    connectDB.removeFriendship(f);
                    return;
                }
            }
        }

        throw new NotFoundException("Friendship not found");
    }

    /**
     * Adds a card to the repository
     * @param card - the card to be added
     */
    @Override
    public void addCard(Card<?> card) {
        connectDB.saveCard(card);
    }


    @Override
    public <T extends Duck> void addDuckinCard(long idd, long idc) {
        Card<T> card = null;
        T duck = null;

        for (Card<? extends Duck> c : connectDB.findAllCards()) {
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

        for(User us: connectDB.findAllUsers()){
            if(idd == us.getId()){
                duck = (T) us;
            }
        }

        if (duck == null) {
            throw new NotFoundException("Duck with ID " + idd + " not found");
        }

        duck.addCard(card);
        card.addDuck(duck);
        connectDB.saveMember(duck,card);
    }

    @Override
    public <T extends Duck> void removeDuckfromcard(long idd, long idc) {
        Card<T> card = null;
        T duck = null;

        for (Card<? extends Duck> c : connectDB.findAllCards()) {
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
        connectDB.removeMember(duck, card);
    }

    /**
     * Retrieves all cards from the repository
     *
     * @return list of all cards
     */
    @Override
    public List<Card<Duck>> getCards() {
        return connectDB.findAllCards();
    }

    /**
     * Adds a race event to the repository
     * @param event - the race event to be added
     */
    @Override
    public void addRaceEvent(RaceEvent event) {
        List<SwimmingDuck> ducks = new ArrayList<>();
        for(User user : connectDB.findAllUsers()){
            if(user instanceof SwimmingDuck){
                ducks.add((SwimmingDuck)user);
            }
        }

        event.setDucks(ducks);
        connectDB.saveRaceEvent(event);
    }

    @Override
    public void startEvent(long id) {
        for(Event re : connectDB.findAllEvents()){
            if(re.getId() == id) re.start();
            return;
        }
        throw new NotFoundException("Event with ID " + id + " not found");
    }

    @Override
    public Event getEvent(long id) {
        for(Event re : connectDB.findAllEvents())
            if(re.getId() == id) return re;
        throw new NotFoundException("Event with ID " + id + " not found");
    }

    @Override
    public Card<? extends Duck> getCard(long id) {
        for (Card<? extends Duck> card : connectDB.findAllCards())
            if (card.getId() == id) return card;
        throw new NotFoundException("Card with ID " + id + " not found");
    }


    /**
     * Retrieves all users from the repository
     * @return list of all users
     */
    @Override
    public List<User> getAllUsers() {
        return (List<User>) connectDB.findAllUsers();
    }

    /**
     * Retrieves all duck users from the repository
     * @return list of all ducks
     */
    @Override
    public List<Duck> getAllDucks() {
        List<Duck> ducks = new java.util.ArrayList<>();
        for(User u : connectDB.findAllUsers()){
            if(u instanceof Duck){
                ducks.add((Duck)u);
            }
        }
        return ducks;
    }

    @Override
    public List<Duck> getAllFilterDucks(String type) {
        return connectDB.findAllFilterDucks(type);
    }

    /**
     * Retrieves all friendships from the repository
     * @return list of all friendships
     */
    @Override
    public List<Friendship> getFriends() {
        return connectDB.findAllFriendships();
    }

    /**
     * Retrieves all friends of a user by user id
     * @param id - the id of the user
     * @return list of friends of the user
     */
    @Override
    public List<User> getUserFriends(long id) {
        User user = getUser(id);
        List<User> friends = new java.util.ArrayList<>();

        for(Friendship f : connectDB.findAllFriendships()){
            if(f.getU1().getId() == id){
                friends.add(f.getU2());
            } else if(f.getU2().getId() == id){
                friends.add(f.getU1());
            }
        }

        return friends;
    }


    @Override
    public void subscribeEvent(User u, Event e) {
        e.subscribe(u);
        connectDB.saveSubscriber(u.getId(), e.getId());
    }

    @Override
    public void unsubscribeEvent(User u, Event e) {
        e.unsubscribe(u);
        connectDB.removeSubscriber(u.getId(), e.getId());
    }


    @Override
    public Optional<User> findUserByusername(String username) {
        return connectDB.findUserByUsername(username);
    }

    @Override
    public void saveMessage(Message msg) {
        connectDB.saveMessage(msg);
    }


    @Override
    public List<Message> getMessagesBetween(long user1, long user2) {
        return connectDB.getMessagesBetween(user1, user2);
    }


    public boolean saveFriendRequest(Long sId, Long rId, String status) {
        return connectDB.insertFriendRequest(sId, rId, status);
    }

    public List<FriendRequest> getFriendRequestsByReceiver(Long rId, String status) {
        return connectDB.getRequestsForUser(rId, status);
    }

    public void updateFriendRequestStatus(Long requestId, String status) {
        connectDB.updateRequestStatus(requestId, status);
    }

    public Optional<FriendRequest> findFriendRequestById(Long id) {
        return connectDB.getFriendRequestById(id);
    }

    @Override
    public List<User> getFriendsForUser(Long userId) {
        return connectDB.getFriendsForUser(userId);
    }

    @Override
    public List<User> getNonFriends(long id) {
        return connectDB.getNonFriends(id);
    }

}
