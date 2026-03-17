package org.example.config.repo;

import org.example.config.domain.*;
import org.example.config.paging.Page;
import org.example.config.paging.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Repository combinat: implementează Repo (delegând) și Paginare (direct).
 */
public class PagingRepoDB implements Repo, Paging {

    private ConnectDB connectDB;
    private final RepoDB repoDB;

    public PagingRepoDB(String url, String username, String password) {
        this.repoDB = new RepoDB(url, username, password);
        this.connectDB = new ConnectDB(url, username, password);
    }


    @Override public void addUser(User user) {
        repoDB.addUser(user);
    }

    @Override public void removeUser(long id) {
        repoDB.removeUser(id);
    }
    @Override public User getUser(long id) {
        return repoDB.getUser(id);
    }

    @Override public void addFriendship(long id1, long id2) { repoDB.addFriendship(id1, id2); }
    @Override public void removeFriendship(long id1, long id2) { repoDB.removeFriendship(id1, id2); }
    @Override public void addCard(Card<?> card) { repoDB.addCard(card); }
    @Override public <T extends Duck> void addDuckinCard(long idd, long idc) { repoDB.addDuckinCard(idd, idc); }
    @Override public <T extends Duck> void removeDuckfromcard(long idd, long idc) { repoDB.removeDuckfromcard(idd, idc); }
    @Override public List<Card<Duck>> getCards() { return repoDB.getCards(); }
    @Override public void addRaceEvent(RaceEvent event) { repoDB.addRaceEvent(event); }
    @Override public void startEvent(long id) { repoDB.startEvent(id); }
    @Override public Event getEvent(long id) { return repoDB.getEvent(id); }
    @Override public Card<? extends Duck> getCard(long id) { return repoDB.getCard(id); }
    @Override public List<User> getAllUsers() { return repoDB.getAllUsers(); }
    @Override public List<Duck> getAllDucks() { return repoDB.getAllDucks(); }

    @Override
    public List<Duck> getAllFilterDucks(String type) {
        return repoDB.getAllFilterDucks(type);
    }

    @Override public List<Friendship> getFriends() { return repoDB.getFriends(); }
    @Override public List<User> getUserFriends(long id) { return repoDB.getUserFriends(id); }

    @Override
    public Optional<User> findUserByusername(String username) {
        return repoDB.findUserByusername(username);
    }

    @Override
    public void saveMessage(Message msg) {
        repoDB.saveMessage(msg);
    }



    @Override
    public List<Message> getMessagesBetween(long user1, long user2) {
        return repoDB.getMessagesBetween(user1, user2);
    }

    @Override
    public boolean saveFriendRequest(Long sId, Long rId, String status) {
        return repoDB.saveFriendRequest(sId, rId, status);
    }

    public List<FriendRequest> getFriendRequestsByReceiver(Long rId, String status) {
        return repoDB.getFriendRequestsByReceiver(rId, status);
    }

    public void updateFriendRequestStatus(Long requestId, String status) {
        repoDB.updateFriendRequestStatus(requestId, status);
    }

    public Optional<FriendRequest> findFriendRequestById(Long id) {
        return repoDB.findFriendRequestById(id);
    }

    @Override
    public List<User> getFriendsForUser(Long userId) {
        return repoDB.getFriendsForUser(userId);
    }

    @Override
    public List<User> getNonFriends(long id) {
        return repoDB.getNonFriends(id);
    }


    public void addFriendship(Long u1, Long u2) {
        repoDB.addFriendship(u1, u2);
    }

    @Override public void subscribeEvent(User u, Event e) { repoDB.subscribeEvent(u, e); }
    @Override public void unsubscribeEvent(User u, Event e) { repoDB.unsubscribeEvent(u, e); }


    @Override
    public Page<User> findAllUsers(Pageable pageable) {
        int offset = pageable.getOffset();
        int limit = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();

        List<User> users = connectDB.findUsersPage(offset, limit);

        int totalCount = getTotalUsersCount();

        return new Page<>(users, totalCount, pageNumber, limit);
    }

    @Override
    public int getTotalUsersCount() {
        return connectDB.countAllUsers();
    }

    @Override
    public Page<Friendship> findAllFriends(Pageable pageable) {
        int offset = pageable.getOffset();
        int limit = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();

        List<Friendship> friendships = connectDB.findFriendshipsPage(offset, limit);

        int totalCount = getTotalFriendsCount();

        return new Page<>(friendships, totalCount, pageNumber, limit);
    }

    @Override
    public int getTotalFriendsCount() {

        return connectDB.countAllFriendships();
    }
}