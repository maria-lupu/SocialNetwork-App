package org.example.config.repo;

import org.example.config.Exception.DuplicateException;
import org.example.config.Exception.NotFoundException;
import org.example.config.domain.*;

import java.util.List;
import java.util.Optional;

public interface Repo {
    void addUser(User user) throws DuplicateException;
    void removeUser(long id) throws NotFoundException;

    void addFriendship(long id1, long id2) throws NotFoundException;
    void removeFriendship(long id1, long id2) throws NotFoundException;

    List<User> getAllUsers();
    List<Friendship> getFriends();

    void addCard(Card<?> card);

    <T extends Duck> void addDuckinCard(long idd, long idc);

    <T extends Duck> void removeDuckfromcard(long idd, long idc);

    public List<Card<Duck>> getCards();

    void startEvent(long id);

    void addRaceEvent(RaceEvent re);

    Card<? extends Duck> getCard(long id);

    Event getEvent(long id);

    User getUser(long id);

    void subscribeEvent(User u, Event e);

    void unsubscribeEvent(User u, Event e);

    List<Duck> getAllDucks();

    List<Duck> getAllFilterDucks(String type);

    List<User> getUserFriends(long id);

    Optional<User> findUserByusername(String username);

    void saveMessage(Message msg);


    List<Message> getMessagesBetween(long user1, long user2);

    boolean saveFriendRequest(Long sId, Long rId, String status);

    List<FriendRequest> getFriendRequestsByReceiver(Long rId, String status);

    void updateFriendRequestStatus(Long requestId, String status);

    Optional<FriendRequest> findFriendRequestById(Long id);

    List<User> getFriendsForUser(Long userId);

    List<User> getNonFriends(long id);
}
