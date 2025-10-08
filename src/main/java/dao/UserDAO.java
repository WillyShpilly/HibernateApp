package dao;

import entity.User;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(Long id, Session session);
    List<User> findAll(Session session);
    User save(User user, Session session);
    User update(Long id, User user, Session session);
    void delete(Long id, Session session);
}
