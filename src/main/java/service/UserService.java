package service;

import dao.UserDAO;
import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
        logger.info("UserService initialized with UserDAO");
    }

    public User createUser(String name, String email, Integer age) {
        logger.debug("Attempting to create user: name={}, email={}, age={}", name, email, age);
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setAge(age);

            User savedUser = userDAO.save(user, session);
            transaction.commit();
            logger.info("User created successfully: id={}, email={}", savedUser.getId(), savedUser.getEmail());

            return savedUser;
        } catch (Exception e) {
            logger.error("Failed to create user: name={}, email={}, error={}", name, email, e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    public Optional<User> findById(Long id) {
        logger.debug("Searching for user by id: {}", id);
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            Optional<User> user = userDAO.findById(id, session);
            transaction.commit();

            if (user.isPresent()) {
                logger.debug("User found: id={}, name={}", id, user.get().getName());
            } else {
                logger.debug("User not found: id={}", id);
            }
            return user;

        } catch (Exception e) {
            logger.error("Error finding user by id: {}, error={}", id, e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to find user by id: " + id, e);
        }
    }

    public List<User> findAll() {
        logger.debug("Retrieving all users");
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            List<User> users = userDAO.findAll(session);
            transaction.commit();

            logger.info("Retrieved {} users from database", users.size());
            return users;
        } catch (Exception e) {
            logger.error("Error retrieving all users: {}", e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to retrieve all users", e);
        }
    }

    public User updateUser(Long id, String name, String email, Integer age) {
        logger.debug("Updating user: id={}, name={}, email={}, age={}", id, name, email, age);
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            User existingUser = userDAO.findById(id, session)
                    .orElseThrow(() -> {logger.warn("User not found for update: id={}", id);
                        return new IllegalArgumentException("User not found with id: " + id);}
                    );

            User updatedUserData = new User();
            updatedUserData.setName(name);
            updatedUserData.setEmail(email);
            updatedUserData.setAge(age);

            User updatedUser = userDAO.update(id, updatedUserData, session);
            transaction.commit();

            logger.info("User updated successfully: id={}", id);
            return updatedUser;

        } catch (Exception e) {
            logger.error("Failed to update user: id={}, error={}", id, e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to update user with id: " + id, e);
        }
    }

    public void deleteUser(Long id) {
        logger.debug("Deleting user: id={}", id);
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();
            User existingUser = userDAO.findById(id, session)
                    .orElseThrow(() -> {
                        logger.warn("User not found for deletion: id={}", id);
                        return new IllegalArgumentException("User not found with id: " + id);
                    });

            userDAO.delete(id, session);
            transaction.commit();

            logger.info("User deleted successfully: id={}", id);

        } catch (Exception e) {
            logger.error("Failed to delete user: id={}, error={}", id, e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to delete user with id: " + id, e);
        }
    }
}
