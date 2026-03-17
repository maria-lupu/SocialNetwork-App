package org.example.config.service;

import javafx.collections.ObservableList;
import org.example.config.domain.*;
import org.example.config.paging.Page;
import org.example.config.paging.Pageable;
import org.example.config.repo.Paging;
import org.example.config.repo.PagingRepoDB;
import org.example.config.repo.Repo;

import java.util.*;

public class Service {

    private Repo repository;
    private final Paging pagingRepo;

    public Service(Repo repository) {
        this.repository = repository;
        if (repository instanceof Paging) {
            this.pagingRepo = (Paging) repository;
        } else {
            this.pagingRepo = null;
        }
    }

    public void addUser(User user) {
        repository.addUser(user);
    }

    public void removeUser(long id){
        repository.removeUser(id);
    }

    public void addFriendship(long id1, long id2) {
        repository.addFriendship(id1, id2);
    }

    public void removeFriendship(long id1, long id2) {
        repository.removeFriendship(id1, id2);
    }

    public List<User> getAllUsers() {
        return repository.getAllUsers();
    }

    public List<Friendship> getAllFriends() {
        return repository.getFriends();
    }

    /**
     * Counts the number of connected components (communities) in the social network.
     * @return the number of connected components.
     */
    public int numberCommunities() {
        Map<Long, Set<Long>> graph = buildGraph();

        Set<Long> visited = new HashSet<>();
        int count = 0;

        // DFS
        for (User user : repository.getAllUsers()) {
            Long id = user.getId();
            if (!visited.contains(id)) {
                dfs(graph, visited, id);
                count++;
            }
        }

        return count;
    }


    /**
     * Recursive DFS implementation.
     * @param graph the friendsrepresentation of the users and their relationships.
     * @param visited a set of IDs representing the nodes that have already been visited.
     * @param id the ID of the node to be visited.
     */
    private void dfs(Map<Long, Set<Long>> graph, Set<Long> visited, Long id) {
        visited.add(id);
        for (Long friend : graph.get(id)) {
            if (!visited.contains(friend)) {
                dfs(graph, visited, friend);
            }
        }
    }

    /**
     *  Make a graph from the list of users
     * @return graph the friendsrepresentation of the users and their relationships.
     */
    private Map<Long, Set<Long>> buildGraph() {
        Map<Long, Set<Long>> graph = new HashMap<>();

        for(User user : repository.getAllUsers()) {
            graph.putIfAbsent(user.getId(), new HashSet<>());
        }

        for (Friendship f : repository.getFriends()) {
            graph.get(f.getU1().getId()).add(f.getU2().getId());
            graph.get(f.getU2().getId()).add(f.getU1().getId());
        }

        return graph;
    }

    /** returnează toate componentele conexe ca seturi de id-uri
     *
     * @param graph
     * @return
     */
    private List<Set<Long>> getComponents(Map<Long, Set<Long>> graph) {
        List<Set<Long>> components = new ArrayList<>();
        Set<Long> visited = new HashSet<>();

        for (Long id : graph.keySet()) {
            if (!visited.contains(id)) {
                // BFS/DFS pentru a colecta componenta
                Set<Long> comp = new HashSet<>();
                Deque<Long> dq = new ArrayDeque<>();
                dq.add(id);
                visited.add(id);
                while (!dq.isEmpty()) {
                    Long cur = dq.poll();
                    comp.add(cur);
                    for (Long nei : graph.getOrDefault(cur, Collections.emptySet())) {
                        if (!visited.contains(nei)) {
                            visited.add(nei);
                            dq.add(nei);
                        }
                    }
                }
                components.add(comp);
            }
        }
        return components;
    }

    /**
     * Performs a breadth-first search (BFS) to compute the shortest distances from a source node
     * to all other nodes within a specified connected component of the graph.
     * @param start the source node from which distances are calculated.
     * @param graph the friendslist representing the graph where keys are node identifiers
     *            and values are sets of friends nodes.
     * @param component the connected component represented as a set of node identifiers.
     * @return a map where keys are node identifiers and values are their shortest distances from the source node.
     */
    private Map<Long, Integer> bfsDistances(Long start, Set<Long> component, Map<Long, Set<Long>> graph) {
        Map<Long, Integer> dist = new HashMap<>();
        Deque<Long> q = new ArrayDeque<>();
        q.add(start);
        dist.put(start, 0);

        while (!q.isEmpty()) {
            Long cur = q.poll();
            int dcur = dist.get(cur);
            for (Long nei : graph.getOrDefault(cur, Collections.emptySet())) {
                if (component.contains(nei) && !dist.containsKey(nei)) {
                    dist.put(nei, dcur + 1);
                    q.add(nei);
                }
            }
        }
        return dist;
    }

    /**
     * Computes the diameter of a connected component in a graph. The diameter is defined
     * as the longest shortest path between any two nodes in the component.
     * @param component the connected component represented as a list of node identifiers.
     * @param graph the friendslist representing the graph where keys are node identifiers
     *            and values are sets of friends nodes.
     * @return the diameter of the connected component.
     */
    private int diameterOfComponent(Set<Long> component, Map<Long, Set<Long>> graph) {
        int diameter = 0;
        // pentru fiecare nod din componentă, calculează distanțele și ia maximul
        for (Long node : component) {
            Map<Long, Integer> dist = bfsDistances(node, component, graph);
            // dacă componentă conține noduri neconectate (nu ar trebui), dist va fi parțial
            for (Integer d : dist.values()) {
                if (d > diameter) diameter = d;
            }
        }
        return diameter;
    }

    /**
     * Computes the most sociable community in the social network based on the diameter of connected components.
     * The most sociable community is defined as the connected component with the largest diameter.
     * @return a list of users representing the most sociable community.
     */
    public List<User> mostSociableCommunity() {
        Map<Long, Set<Long>> graph = buildGraph();
        List<Set<Long>> components = getComponents(graph);

        Map<Long, User> idToUser = new HashMap<>();
        for (User u : repository.getAllUsers()) idToUser.put(u.getId(), u);

        int bestDiameter = -1;
        Set<Long> bestComponent = null;

        for (Set<Long> comp : components) {
            int diam = diameterOfComponent(comp, graph);
            if (diam > bestDiameter) {
                bestDiameter = diam;
                bestComponent = comp;
            }
        }

        List<User> result = new ArrayList<>();
        if (bestComponent != null) {
            for (Long id : bestComponent) {
                User u = idToUser.get(id);
                if (u != null) result.add(u);
            }
        }

        return result;
    }

    /**
     *
     * @param name
     * @param type
     */
    public void addCard(String name, DuckType type) {
        switch(type) {
            case SWIMMING:
            {
                Card<SwimmingDuck> card = new Card<>(name);
                repository.addCard(card);
                break;
            }

            case FLYING:
            {
                Card<FlyingDuck> card = new Card<>(name);
                repository.addCard(card);
                break;
            }

            case FLYING_AND_SWIMMING:
            {
                Card<FlyingSwimmingDuck> card = new Card<>(name);
                repository.addCard(card);
                break;
            }
        }
    }

    public void addDuckinCard(long idd, long idc) {
        repository.addDuckinCard(idd, idc);
    }

    public void removeDuckfromCard(long idd, long idc) {
        repository.removeDuckfromcard(idd, idc);
    }

    public List<Card<Duck>> getCards() {
        return repository.getCards();
    }

    public void startEvent(long id) {
        repository.startEvent(id);
    }

    public void addRaceEvent(RaceEvent re) {
        repository.addRaceEvent(re);
    }

    public void subscribeEvent(long idu, long ide) {
        User u = repository.getUser(idu);
        Event e = repository.getEvent(ide);
        repository.subscribeEvent(u, e);
    }

    public void unsubscribeEvent(long idu, long ide) {
        User u = repository.getUser(idu);
        Event e = repository.getEvent(ide);
        repository.unsubscribeEvent(u, e);
    }

    public Event getEvent(long ide) {
        return repository.getEvent(ide);
    }

    public List<Duck> getAllDucks() {
        return repository.getAllDucks();
    }

    public List<Duck> getAllFilterDucks(String type) {
        return repository.getAllFilterDucks(type);
    }

    /**
     * Obține o pagină de Useri de la repository.
     */
    public Page<User> getUsersPage(Pageable pageable) {
        return pagingRepo.findAllUsers(pageable);
    }

    /**
     * Obține o pagină de Friendships de la repository.
     */
    public Page<Friendship> getFriendshipsPage(Pageable pageable) {
        return pagingRepo.findAllFriends(pageable);
    }



    public Optional<User> findUserByUsername(String username) {
        return repository.findUserByusername(username);
    }


    public void saveMessage(Message msg) {
        repository.saveMessage(msg);
    }

    public List<Message> getMessagesBetween(long user1, long user2){
        return repository.getMessagesBetween(user1, user2);
    }


    //LAB 12

    public boolean sendFriendRequest(Long senderId, String targetUsername) {
        // Simulare trimitere invitație
        return repository.findUserByusername(targetUsername).map(receiver -> {
            // Salvăm cererea cu statusul inițial 'pending'
            return repository.saveFriendRequest(senderId, receiver.getId(), "pending");
        }).orElse(false);
    }

    public List<FriendRequest> getPendingRequests(Long userId) {
        return repository.getFriendRequestsByReceiver(userId, "pending");
    }

    public int getPendingRequestsCount(Long userId) {
        return getPendingRequests(userId).size();
    }

    public void respondToRequest(Long requestId, String status) {
        repository.updateFriendRequestStatus(requestId, status);

        if ("approved".equals(status)) {
            repository.findFriendRequestById(requestId).ifPresent(fr -> {
                repository.addFriendship(fr.getSenderId(), fr.getReceiverId());
            });
        }
    }

    public List<User> getFriendsForUser(Long userId){
        return repository.getFriendsForUser(userId);
    }

    public List<User> getNonFriends(long id) {
        return repository.getNonFriends(id);
    }
}

