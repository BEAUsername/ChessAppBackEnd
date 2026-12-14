package org.chess.interfaces;

import org.chess.model.Credentials;
import org.chess.model.Player;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlayerRepository {

    Optional<Player> findByUsername(String username);

    Optional<Credentials> findCredentialsByUsername(String username);

    List<Player> findPage(String text, int limit, int offset);

    int countByUsernameContaining(String text);

    boolean existsByUsername(String username);

    void insert(String username, LocalDate creationDate, String passwordHash, LocalDate birthDate);
}