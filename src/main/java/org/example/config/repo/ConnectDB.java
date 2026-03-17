package org.example.config.repo;

import org.example.config.domain.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

//import static java.lang.IO.println;


public class ConnectDB {
    private String url;
    private String username;
    private String password;
    Connection connection;

    public ConnectDB(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
        try {
            this.connection = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<User> findAllUsers(){
        List<User> users = new ArrayList<>();
        users.addAll((List<? extends User>) findAllPersons());
        users.addAll((List<? extends User>) findAllDucks());
        return users;
    }

    public List<Person> findAllPersons() {
        List<Person> people = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT p.id, u.username, u.email, u.password, " +
                                                                           "p.firstName, p.lastName, p.birthdate, p.occupation, p.empathy_level " +
                                                                           "FROM Person p " +
                                                                           "JOIN Users u ON p.id = u.id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                long id = resultSet.getLong("id");
                String username = resultSet.getString("username");
                String email = resultSet.getString("email");
                String password = resultSet.getString("password");
                String firstName = resultSet.getString("firstName");
                String lastName = resultSet.getString("lastName");
                String birthDate = resultSet.getString("birthdate");
                String occupation = resultSet.getString("occupation");
                int empathylevel = resultSet.getInt("empathy_level");

                Person person = new Person(username,password, email, firstName, lastName, birthDate, occupation, empathylevel);
                person.setId(id);
                people.add(person);
            }
            return people;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Duck> findAllDucks() {
        List<Duck> ducks = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT d.id, u.username, u.email, u.password, d.type, d.speed, d.endurance " +
                     "FROM Duck d " +
                     "JOIN Users u ON d.id = u.id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                long id = resultSet.getLong("id");
                String username = resultSet.getString("username");
                String email = resultSet.getString("email");
                String password = resultSet.getString("password");
                DuckType duckType = DuckType.valueOf(resultSet.getString("type"));
                double speed = resultSet.getFloat("speed");
                double endurance = resultSet.getFloat("endurance");

                Duck duck = switch (duckType) {
                    case SWIMMING -> new SwimmingDuck(username,password, email, duckType, speed, endurance);
                    case FLYING -> new FlyingDuck(username, password, email, duckType, speed, endurance);
                    case FLYING_AND_SWIMMING -> new FlyingSwimmingDuck(username,password, email, duckType, speed, endurance);
                    default -> throw new IllegalArgumentException("Unknown duck type: " + duckType);
                };
                duck.setId(id);
                ducks.add(duck);
                try (PreparedStatement statement1 = connection.prepareStatement("select * from MemberCards where member_id = ?")){
                    statement1.setLong(1, id);
                     try(ResultSet resultSet1 = statement1.executeQuery()) {
                         if (resultSet1.next()) {
                             Long cardId = resultSet1.getLong("card_id");
                             Card<Duck> card = findOneCard(connection, cardId).orElse(null);
                             duck.addCard(card);
                         }
                     }
                }
            }
            return ducks;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Duck> findAllFilterDucks(String type) {
        List<Duck> ducks = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT d.id, u.username, u.email, u.password, d.type, d.speed, d.endurance " +
                "FROM Duck d " +
                "JOIN Users u ON d.id = u.id " +
                "WHERE d.type = ?")) {
            statement.setString(1, type);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    DuckType duckType = DuckType.valueOf(resultSet.getString("type"));
                    double speed = resultSet.getFloat("speed");
                    double endurance = resultSet.getFloat("endurance");

                    Duck duck = switch (duckType) {
                        case SWIMMING -> new SwimmingDuck(username,password, email, duckType, speed, endurance);
                        case FLYING -> new FlyingDuck(username, password, email, duckType, speed, endurance);
                        case FLYING_AND_SWIMMING -> new FlyingSwimmingDuck(username,password, email, duckType, speed, endurance);
                        default -> throw new IllegalArgumentException("Unknown duck type: " + duckType);
                    };
                    duck.setId(id);
                    ducks.add(duck);
                    try (PreparedStatement statement1 = connection.prepareStatement("select * from MemberCards where member_id = ?")){
                        statement1.setLong(1, id);
                        try(ResultSet resultSet1 = statement1.executeQuery()) {
                            if (resultSet1.next()) {
                                Long cardId = resultSet1.getLong("card_id");
                                Card<Duck> card = findOneCard(connection, cardId).orElse(null);
                                duck.addCard(card);
                            }
                        }
                    }
                }
                return ducks;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }





    public Optional<Person> savePerson(Person entity) {

        try (PreparedStatement psUser = connection.prepareStatement("INSERT INTO Users (username, email, password) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, entity.getUsername());
                psUser.setString(2, entity.getEmail());
                String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(entity.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt());
                psUser.setString(3, hashedPassword);

                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }

                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long userId = generatedKeys.getLong(1);

                        try (PreparedStatement psPerson = connection.prepareStatement("INSERT INTO Person (id, firstName, lastName, birthdate, occupation, empathy_level) VALUES (?, ?, ?, ?, ?, ?)")) {
                            psPerson.setLong(1, userId);
                            psPerson.setString(2, entity.getFirstName());
                            psPerson.setString(3, entity.getLastName());
                            psPerson.setString(4, entity.getBirthDate());
                            psPerson.setString(5, entity.getOccupation());
                            psPerson.setInt(6, 0);

                            int personAffected = psPerson.executeUpdate();
                            if (personAffected > 0) {
                                entity.setId(userId);  // setează id-ul generat
                                return Optional.of(entity);
                            }
                        }
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }


    public Optional<Person> deletePerson(long id) {

            //Optional<Person> existing = findOnePerson(connection, (long) id);

            try (PreparedStatement statement = connection.prepareStatement("delete from Users where id = ?")) {
                Optional<Person> existing = findOnePerson(connection, (long) id);
                statement.setLong(1, id);
                int affected = statement.executeUpdate();
                if (affected > 0) {
                    return existing;
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return Optional.empty();

    }

    private Optional<Person> findOnePerson(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT p.id, u.username, u.email, u.password, " +
                "p.firstName, p.lastName, p.birthdate, p.occupation, p.empathy_level " +
                "FROM Person p " +
                "JOIN Users u ON p.id = u.id " +
                "WHERE p.id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    String firstName = resultSet.getString("firstName");
                    String lastName = resultSet.getString("lastName");
                    String birthDate = resultSet.getString("birthdate");
                    String occupation = resultSet.getString("occupation");
                    int empathylevel = resultSet.getInt("empathy_level");

                    Person person = new Person(username,password, email, firstName, lastName, birthDate, occupation, empathylevel);
                    person.setId(id);
                    return Optional.of(person);
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Duck> saveDuck(Duck entity) {
        String insertUserSql = "INSERT INTO Users (username, email, password) VALUES (?, ?, ?)";
        String insertDuckSql = "INSERT INTO Duck (id, type, speed, endurance) VALUES (?, ?, ?, ?)";

        try (PreparedStatement psUser = connection.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, entity.getUsername());
                psUser.setString(2, entity.getEmail());
                String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(entity.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt());
                psUser.setString(3, hashedPassword);

                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }


                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long userId = generatedKeys.getLong(1);

                        try (PreparedStatement psDuck = connection.prepareStatement(insertDuckSql)) {
                            psDuck.setLong(1, userId);
                            psDuck.setString(2, entity.getType().toString());
                            psDuck.setFloat(3, (float) entity.getSpeed());
                            psDuck.setFloat(4, (float) entity.getEndurance());

                            int duckAffected = psDuck.executeUpdate();
                            if (duckAffected > 0) {
                                entity.setId(userId); // setează id-ul generat
                                return Optional.of(entity);
                            }
                        }
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }


    public Optional<Duck> deleteDuck(long id) {
        try (PreparedStatement statement = connection.prepareStatement("delete from Users where id = ?")) {
                Optional<Duck> existing = findOneDuck(connection, (long) id);
                statement.setLong(1, id);
                int affected = statement.executeUpdate();
                if (affected > 0) {
                    return existing;
                }
                return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<Duck> findOneDuck(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT d.id, u.username, u.email, u.password, d.type, d.speed, d.endurance " +
                "FROM Duck d " +
                "JOIN Users u ON d.id = u.id " +
                "WHERE d.id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    DuckType duckType = DuckType.valueOf(resultSet.getString("type"));
                    double speed = resultSet.getFloat("speed");
                    double endurance = resultSet.getFloat("endurance");

                    Duck duck = switch (duckType) {
                        case SWIMMING -> new SwimmingDuck(username,password, email, duckType, speed, endurance);
                        case FLYING -> new FlyingDuck(username,password, email, duckType, speed, endurance);
                        case FLYING_AND_SWIMMING -> new FlyingSwimmingDuck(username,password, email, duckType, speed, endurance);
                        default -> throw new IllegalArgumentException("Unknown duck type: " + duckType);
                    };
                    duck.setId(id);
                    return Optional.of(duck);
                }
            }
        }
        return Optional.empty();
    }

    public List<Friendship> findAllFriendships() {
        List<Friendship> friendships = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("select * from Friendship");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                long idU1 = resultSet.getLong("user1_id");
                long idU2 = resultSet.getLong("user2_id");
                User u1 = null;
                User u2 = null;

                List<User> users = this.findAllUsers();
                for(User user : users) {
                    if(idU1 == user.getId()) {
                        u1 = user;
                    }
                    if(idU2 == user.getId()) {
                        u2 = user;
                    }
                }
                Friendship friendship = new Friendship(u1, u2);
                friendships.add(friendship);
            }
            return friendships;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Friendship> saveFrienship(Friendship friendship) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("insert into Friendship (user1_id, user2_id) values(?,?)")) {
            preparedStatement.setLong(1, friendship.getU1().getId());
            preparedStatement.setLong(2, friendship.getU2().getId());


            int i = preparedStatement.executeUpdate();
            if (i > 0) {
                return Optional.of(friendship);
            }
            System.out.println("Inserted rows: " + i);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public Optional<Friendship> removeFriendship(Friendship friendship) {
            try (PreparedStatement statement = connection.prepareStatement("delete from Friendship where user1_id = ? and user2_id = ?")) {
                statement.setLong(1, friendship.getU1().getId());
                statement.setLong(2, friendship.getU2().getId());
                int affected = statement.executeUpdate();
                if (affected > 0) {
                    return Optional.of(friendship);
                }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Card<? extends Duck>> saveCard(Card<? extends Duck> card) {
        try ( PreparedStatement preparedStatement = connection.prepareStatement("insert into Cards (name) values(?)")) {
            preparedStatement.setString(1, card.getName());


            int i = preparedStatement.executeUpdate();
            if (i > 0) {
                return Optional.of(card);
            }
            System.out.println("Inserted rows: " + i);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private Optional<Card<Duck>> findOneCard(Connection connection, Long cardId) throws SQLException{
        Card<Duck> card = null;
        try (PreparedStatement statement = connection.prepareStatement("SELECT c.id AS card_id, c.name AS card_name, d.id AS duck_id " +
                "FROM Cards c " +
                "LEFT JOIN MemberCards m ON c.id = m.card_id " +
                "LEFT JOIN Duck d ON d.id = m.member_id " +
                "WHERE c.id = ?")) {
            statement.setLong(1, cardId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    if(card == null) {
                        String cardName = resultSet.getString("card_name");
                        card = new Card<>(cardName);
                        card.setId(cardId);
                    }

                    long duckId = resultSet.getLong("duck_id");
                    if (!resultSet.wasNull()) {
                        Duck duck = findOneDuck(connection, duckId).orElse(null);
                        if (duck != null) {
                            card.addDuck(duck);
                        }
                    }

                }
            }
        }
        return Optional.ofNullable(card);
    }

    public List<Card<Duck>> findAllCards() {
        List<Card<Duck>> cards = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT c.id AS card_id, c.name AS card_name, d.id AS duck_id " +
                     "FROM Cards c " +
                     "LEFT JOIN MemberCards m ON c.id = m.card_id " +
                     "LEFT JOIN Duck d ON d.id = m.member_id " +
                     "ORDER BY c.id");
             ResultSet resultSet = statement.executeQuery()) {

            Card<Duck> currentCard = null;
            long lastCardId = -1;

            while (resultSet.next()) {
                long cardId = resultSet.getLong("card_id");

                if (cardId != lastCardId) {
                    String cardName = resultSet.getString("card_name");
                    currentCard = new Card<>(cardName);
                    currentCard.setId(cardId);
                    cards.add(currentCard);
                    lastCardId = cardId;
                }


                long duckId = resultSet.getLong("duck_id");
                if (!resultSet.wasNull()) {
                    Duck duck = findOneDuck(connection, duckId).orElse(null);
                    if (duck != null) {
                        currentCard.addDuck(duck);
                    }
                }

            }
            return cards;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public <T extends Duck> void saveMember(T duck, Card<T> card) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("insert into MemberCards (card_id, member_id) values(?,?)")) {
            preparedStatement.setLong(1, card.getId());
            preparedStatement.setLong(2, duck.getId());


            int i = preparedStatement.executeUpdate();
            //System.out.println("Inserted rows: " + i);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public <T extends Duck> void removeMember(T duck, Card<T> card) {
        try (PreparedStatement statement = connection.prepareStatement("delete from MemberCards where card_id = ? and member_id = ?")) {
                statement.setLong(1, card.getId());
                statement.setLong(2, duck.getId());
                statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<RaceEvent> saveRaceEvent(RaceEvent event) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("insert into RaceEvent (name, nrLanes) values(?,?)",  Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, event.getName());
            preparedStatement.setInt(2, event.getNrLanes());

            int i = preparedStatement.executeUpdate();

            List<Integer> lanes =  event.getLanes();
            if (i > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long generatedId = generatedKeys.getLong(1);
                        event.setId(generatedId);
                        for (int l : lanes) {
                            saveLane(l, generatedId, connection);
                        }
                        return Optional.of(event);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private void saveLane(int l, long cardId, Connection connection) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "insert into Lanes (number,  reId) values(?,?)"
        )) {
            preparedStatement.setLong(1, l);
            preparedStatement.setLong(2, cardId);

            preparedStatement.executeUpdate();
        }
    }

    public List<RaceEvent> findAllEvents() {
        List<RaceEvent> events = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT re.id AS revent_id, re.name AS revent_name, l.number AS lane , s.user_id AS user_id " +
                     "FROM RaceEvent re " +
                     "JOIN Lanes l ON re.id = l.reId " +
                     "LEFT JOIN Subscribers s ON re.id = s.event_id " +
                     "ORDER BY re.id, l.number");
             ResultSet resultSet = statement.executeQuery()) {


            long lastEventId = -1;
            String lastEventName = "";

            List<Integer> lanes =  new ArrayList<>();
            List<User> currentSubscribers = new ArrayList<>();

            List<Duck> allDucks = findAllDucks();

            List<SwimmingDuck> swimmingDucks = allDucks.stream()
                    .filter(d -> d instanceof SwimmingDuck)
                    .map(d -> (SwimmingDuck) d)
                    .collect(Collectors.toList());

            List<User> users = findAllUsers();
            Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));

            while (resultSet.next()) {
                long reventId = resultSet.getLong("revent_id");

                if (reventId != lastEventId ) {
                    if (lastEventId != -1) {
                        RaceEvent re = new RaceEvent(lastEventName, lanes);
                        re.setId(lastEventId);

                        re.setDucks(swimmingDucks);
                        re.setSubscribers(currentSubscribers);

                        events.add(re);
                    }

                    lastEventId = reventId;
                    lastEventName = resultSet.getString("revent_name");

                    lanes = new ArrayList<>();
                    currentSubscribers = new ArrayList<>();
                }


                int lane = resultSet.getInt("lane");
                if (!lanes.contains(lane)) {
                    lanes.add(lane);
                }


                resultSet.getString("user_id");
                if (!resultSet.wasNull()) {
                    long userId = resultSet.getLong("user_id");

                    User user = userMap.get(userId);
                    if(user != null) {
                        if(!currentSubscribers.contains(user)) {
                            currentSubscribers.add(user);
                        }
                    }
                }

            }
            if (lastEventId != -1) {
                RaceEvent re = new RaceEvent(lastEventName, lanes);
                re.setId(lastEventId);

                re.setDucks(swimmingDucks);
                re.setSubscribers(currentSubscribers);

                events.add(re);
            }
            return events;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void saveSubscriber(long user_id, long event_id) {
        try (PreparedStatement preparedStatement = connection.prepareStatement("insert into Subscribers (user_id, event_id) values(?,?)")) {
            preparedStatement.setLong(1, user_id);
            preparedStatement.setLong(2, event_id);


            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeSubscriber(long user_id, long event_id) {
        try (PreparedStatement statement = connection.prepareStatement("delete from Subscribers where user_id = ? and event_id = ?")) {
                statement.setLong(1, user_id);
                statement.setLong(2, event_id);
                statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    /**
     * Retrieves a page of users using LIMIT and OFFSET clauses.
     * Note: This only retrieves the basic User IDs first, then fetches full object details.
     * * @param offset - The number of records to skip.
     * @param limit - The maximum number of records to return (page size).
     * @return List of Users for the requested page.
     */
    public List<User> findUsersPage(int offset, int limit) {
        List<User> users = new ArrayList<>();
        // Selectăm doar ID-urile din tabela principală, sortate, și aplicăm paginarea
        String sql = "SELECT id FROM Users ORDER BY id LIMIT ? OFFSET ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    long userId = resultSet.getLong("id");

                    Optional<Duck> duckOpt = findOneDuck(connection, userId);
                    if (duckOpt.isPresent()) {
                        users.add(duckOpt.get());
                    } else {
                        Optional<Person> personOpt = findOnePerson(connection, userId);
                        personOpt.ifPresent(users::add);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return users;
    }

    /**
     * Counts the total number of users in the Users table.
     * @return The total number of records in the Users table.
     */
    public int countAllUsers() {
        String sql = "SELECT COUNT(*) FROM Users";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return 0;
    }

    /**
     * Retrieves a page of friendships using LIMIT and OFFSET clauses.
     * * @param offset - The number of records to skip.
     * @param limit - The maximum number of records to return.
     * @return List of Friendship for the requested page.
     */
    public List<Friendship> findFriendshipsPage(int offset, int limit) {
        List<Friendship> friendships = new ArrayList<>();
        // Selectăm ID-urile prieteniilor, sortate, și aplicăm paginarea
        String sql = "SELECT user1_id, user2_id FROM Friendship ORDER BY user1_id LIMIT ? OFFSET ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    long idU1 = resultSet.getLong("user1_id");
                    long idU2 = resultSet.getLong("user2_id");

                    // Extragem detaliile complete ale fiecărui user (u1 și u2)
                    User u1 = findFullUser(connection, idU1).orElse(null);
                    User u2 = findFullUser(connection, idU2).orElse(null);

                    if (u1 != null && u2 != null) {
                        Friendship friendship = new Friendship(u1, u2);
                        friendships.add(friendship);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return friendships;
    }

    /**
     * Counts the total number of friendships in the Friendship table.
     * @return The total number of records in the Friendship table.
     */
    public int countAllFriendships() {
        String sql = "SELECT COUNT(*) FROM Friendship";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return 0;
    }

    private Optional<User> findFullUser(Connection connection, long id) throws SQLException {
        // Tentativa de a găsi ca Duck
        Optional<Duck> duckOpt = findOneDuck(connection, id);
        if (duckOpt.isPresent()) {
            return Optional.of(duckOpt.get());
        }
        // Tentativa de a găsi ca Person
        return findOnePerson(connection, id).map(user -> (User) user);
    }


    public Optional<User> findUserByUsername(String username) {
        // 1. Încercăm să găsim o persoană cu acest username
        String sqlPerson = "SELECT u.id, u.username, u.email, u.password, " +
                "p.firstName, p.lastName, p.birthdate, p.occupation, p.empathy_level " +
                "FROM Users u " +
                "JOIN Person p ON u.id = p.id " +
                "WHERE u.username = ?";

        try (PreparedStatement statement = connection.prepareStatement(sqlPerson)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    String firstName = resultSet.getString("firstName");
                    String lastName = resultSet.getString("lastName");
                    String birthDate = resultSet.getString("birthdate");
                    String occupation = resultSet.getString("occupation");
                    int empathyLevel = resultSet.getInt("empathy_level");

                    Person person = new Person(username, password, email, firstName, lastName, birthDate, occupation, empathyLevel);
                    person.setId(id);
                    return Optional.of(person);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea persoanei: " + e.getMessage());
        }

        // 2. Dacă nu am găsit o persoană, încercăm să găsim o rață
        String sqlDuck = "SELECT u.id, u.username, u.email, u.password, " +
                "d.type, d.speed, d.endurance " +
                "FROM Users u " +
                "JOIN Duck d ON u.id = d.id " +
                "WHERE u.username = ?";

        try (PreparedStatement statement = connection.prepareStatement(sqlDuck)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    long id = resultSet.getLong("id");
                    String email = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    DuckType duckType = DuckType.valueOf(resultSet.getString("type"));
                    double speed = resultSet.getDouble("speed");
                    double endurance = resultSet.getDouble("endurance");

                    Duck duck = switch (duckType) {
                        case SWIMMING -> new SwimmingDuck(username, password, email, duckType, speed, endurance);
                        case FLYING -> new FlyingDuck(username, password, email, duckType, speed, endurance);
                        case FLYING_AND_SWIMMING -> new FlyingSwimmingDuck(username, password, email, duckType, speed, endurance);
                    };
                    duck.setId(id);
                    return Optional.of(duck);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la căutarea raței: " + e.getMessage());
        }

        // 3. Dacă nu am găsit nimic în nicio tabelă
        return Optional.empty();
    }


    public void saveMessage(Message msg) {
        // SQL pentru tabela principală de mesaje
        String sqlMsg = "INSERT INTO Messages (from_user_id, message_text, sent_at, reply_to_id) VALUES (?, ?, ?, ?)";
        // SQL pentru tabela de legătură (destinatari)
        String sqlReceivers = "INSERT INTO Message_Receivers (message_id, receiver_id) VALUES (?, ?)";

        try (PreparedStatement psMsg = connection.prepareStatement(sqlMsg, Statement.RETURN_GENERATED_KEYS)) {
            // 1. Setăm datele pentru mesajul principal
            psMsg.setLong(1, msg.getFrom().getId());
            psMsg.setString(2, msg.getMessage());
            psMsg.setTimestamp(3, Timestamp.valueOf(msg.getData()));

            // Gestionăm atributul 'reply': dacă e null, punem NULL în baza de date
            if (msg.getReply() != null) {
                psMsg.setLong(4, msg.getReply().getId());
            } else {
                psMsg.setNull(4, java.sql.Types.INTEGER);
            }

            psMsg.executeUpdate();

            // 2. Recuperăm ID-ul generat automat de baza de date pentru acest mesaj
            try (ResultSet generatedKeys = psMsg.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long messageId = generatedKeys.getLong(1);

                    // 3. Salvăm lista de destinatari (List<User> to)
                    try (PreparedStatement psRec = connection.prepareStatement(sqlReceivers)) {
                        for (User receiver : msg.getTo()) {
                            psRec.setLong(1, messageId);
                            psRec.setLong(2, receiver.getId());
                            psRec.executeUpdate();
                        }
                    }
                }
            }
            System.out.println("Mesajul a fost salvat cu succes!");

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea mesajului: " + e.getMessage());
        }
    }


    private List<User> getReceiversForMessage(long msgId) throws SQLException {
        List<User> receivers = new ArrayList<>();
        String sql = "SELECT receiver_id FROM Message_Receivers WHERE message_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, msgId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    findFullUser(connection, rs.getLong("receiver_id")).ifPresent(receivers::add);
                }
            }
        }
        return receivers;
    }


    public Optional<Message> findMessageById(long id) {
        String sql = "SELECT * FROM Messages WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long fromId = rs.getLong("from_user_id");
                    String text = rs.getString("message_text");
                    LocalDateTime date = rs.getTimestamp("sent_at").toLocalDateTime();

                    // Gestionăm reply_to_id
                    Long replyId = rs.getLong("reply_to_id");
                    if (rs.wasNull()) replyId = null;

                    // 1. Găsim expeditorul (folosind metoda ta existentă findFullUser)
                    User sender = findFullUser(connection, fromId).orElse(null);

                    // 2. Găsim lista de destinatari
                    List<User> receivers = getReceiversForMessage(id);

                    // 3. Dacă este un reply, căutăm recursiv mesajul original
                    Message replyMsg = null;
                    if (replyId != null) {
                        replyMsg = findMessageById(replyId).orElse(null);
                    }

                    Message message = new Message(id, sender, receivers, text, date, replyMsg);
                    return Optional.of(message);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la găsirea mesajului: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<Message> getMessagesBetween(long user1Id, long user2Id) {
        List<Message> messages = new ArrayList<>();

        // SQL care caută mesajele dintre mine și contactul selectat
        String sql = "SELECT DISTINCT m.* FROM messages m " +
                "JOIN message_receivers mr ON m.id = mr.message_id " +
                "WHERE (m.from_user_id = ? AND mr.receiver_id = ?) " +
                "OR (m.from_user_id = ? AND mr.receiver_id = ?) " +
                "ORDER BY m.sent_at ASC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, user1Id);
            ps.setLong(2, user2Id);
            ps.setLong(3, user2Id);
            ps.setLong(4, user1Id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String text = rs.getString("message_text");
                    LocalDateTime date = rs.getTimestamp("sent_at").toLocalDateTime();
                    long fromId = rs.getLong("from_user_id");
                    long replyToId = rs.getLong("reply_to_id");

                    // 1. Reconstruim expeditorul
                    User sender = findFullUser(connection, fromId).orElse(null);

                    // 2. Reconstruim mesajul la care s-a răspuns (REPLY)
                    Message replyMessage = null;
                    if (replyToId != 0) {
                        replyMessage = findMessageById(replyToId).orElse(null);
                    }

                    // 3. Reconstruim lista de destinatari
                    List<User> receivers = getReceiversForMessage(id);

                    // 4. Creăm obiectul final
                    Message msg = new Message(id, sender, receivers, text, date, replyMessage);
                    messages.add(msg);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }


    //LAB 12

    // 1. Salvează cererea
    public boolean insertFriendRequest(Long senderId, Long receiverId, String status) {
        String sql = "INSERT INTO friend_requests (sender_id, receiver_id, status) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, senderId);
            ps.setLong(2, receiverId);
            ps.setString(3, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Aduce cererile pentru notificări
    public List<FriendRequest> getRequestsForUser(Long userId, String status) {
        List<FriendRequest> requests = new ArrayList<>();
        // Folosim JOIN ca să luăm și numele celui care a trimis cererea
        String sql = "SELECT fr.*, u.username FROM friend_requests fr " +
                "JOIN users u ON fr.sender_id = u.id " +
                "WHERE fr.receiver_id = ? AND fr.status = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(new FriendRequest(
                            rs.getLong("id"),
                            rs.getLong("sender_id"),
                            rs.getLong("receiver_id"),
                            rs.getString("username"), // Luat din tabelul users
                            rs.getString("status"),
                            rs.getTimestamp("sent_at").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    // 3. Actualizează statusul (Cerința 1)
    public void updateRequestStatus(Long requestId, String status) {
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, requestId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // 4. Găsește o cerere după ID
    public Optional<FriendRequest> getFriendRequestById(Long id) {
        String sql = "SELECT * FROM friend_requests WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new FriendRequest(
                            rs.getLong("id"), rs.getLong("sender_id"), rs.getLong("receiver_id"),
                            null, rs.getString("status"), rs.getTimestamp("sent_at").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<User> getFriendsForUser(Long userId) {
        List<User> friends = new ArrayList<>();
        // Selectăm doar username-urile prietenilor
        String sql = "SELECT u.username FROM users u " +
                "JOIN friendship f ON (u.id = f.user1_id OR u.id = f.user2_id) " +
                "WHERE (f.user1_id = ? OR f.user2_id = ?) AND u.id != ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setLong(3, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Luăm username-ul din baza de date
                    String friendUsername = rs.getString("username");

                    // Folosim metoda ta existentă care știe să facă Rata sau Persoana
                    findUserByUsername(friendUsername).ifPresent(user -> {
                        friends.add(user);
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return friends;
    }

    public List<User> getNonFriends(Long userId) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT username FROM users " +
                "WHERE id != ? " +
                "AND id NOT IN (" +
                "    /*Excludem prietenii existenți */ " +
                "    SELECT user1_id FROM friendship WHERE user2_id = ? " +
                "    UNION " +
                "    SELECT user2_id FROM friendship WHERE user1_id = ? " +
                "    UNION " +
                "    /* Excludem cererile deja trimise (indiferent de cine e sender) */ " +
                "    SELECT receiver_id FROM friend_requests WHERE sender_id = ? AND status = 'pending' " +
                "    UNION " +
                "    SELECT sender_id FROM friend_requests WHERE receiver_id = ? AND status = 'pending'" +
                ")";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setLong(3, userId);
            ps.setLong(4, userId);
            ps.setLong(5, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                findUserByUsername(rs.getString("username")).ifPresent(users::add);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return users;
    }
}