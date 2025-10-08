package dao;

import entity.User;
import org.hibernate.Session;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class UserDAOImplementation implements UserDAO{

    @Override
    public User save(User user, Session session) {
        session.persist(user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id, Session session) {
        User user = session.find(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    public List<User> findAll(Session session) {
        List<User> users;
        users = session.createQuery("from User", User.class).getResultList();
        return users;
    }

    @Override
    public User update(Long id, User user, Session session) {
        User existingUser = session.find(User.class, id);
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setAge(user.getAge());
        return existingUser;
    }

    @Override
    public void delete(Long id, Session session) {
        User user = session.find(User.class, id);
        if (user != null) {
            session.remove(user);
        }
    }
}
