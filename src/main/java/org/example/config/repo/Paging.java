package org.example.config.repo;

import org.example.config.domain.Friendship;
import org.example.config.domain.User;
import org.example.config.paging.Page;
import org.example.config.paging.Pageable;

public interface Paging {

    /**
     * Extrage o pagină de utilizatori.
     * @param pageable - Obiectul care definește numărul și dimensiunea paginii.
     * @return Un obiect Page care conține lista de Useri și meta-datele (total count, total pages).
     */
    Page<User> findAllUsers(Pageable pageable);

    /**
     * Extrage o pagină de prietenii.
     * @param pageable - Obiectul care definește numărul și dimensiunea paginii.
     * @return Un obiect Page care conține lista de Friendships și meta-datele.
     */
    Page<Friendship> findAllFriends(Pageable pageable);

    /**
     * Returnează numărul total de utilizatori.
     */
    int getTotalUsersCount();

    /**
     * Returnează numărul total de prietenii.
     */
    int getTotalFriendsCount();
}