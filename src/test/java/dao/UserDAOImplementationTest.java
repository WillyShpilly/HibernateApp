package dao;

import entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DisplayName("UserDAO Integration Tests")
class UserDAOImplementationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("testuser")
                    .withPassword("testpass");

    private static SessionFactory sessionFactory;
    private UserDAO userDAO;
    private Session session;
    private Transaction transaction;

    @BeforeAll
    static void beforeAll() {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        configuration.setProperty("hibernate.connection.username", postgres.getUsername());
        configuration.setProperty("hibernate.connection.password", postgres.getPassword());
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");
        configuration.addAnnotatedClass(User.class);

        sessionFactory = configuration.buildSessionFactory();
    }

    @AfterAll
    static void afterAll() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        userDAO = new UserDAOImplementation();
        session = sessionFactory.openSession();
        transaction = session.beginTransaction();
    }

    @AfterEach
    void tearDown() {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
        if (session != null && session.isOpen()) {
            session.close();
        }
    }

    @Test
    @DisplayName("Should save user to database")
    void shouldSaveUser() {
        User user = new User("John Doe", "john.doe@example.com", 30);

        User savedUser = userDAO.save(user, session);
        session.flush(); // Force insert to database

        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("John Doe");
        assertThat(savedUser.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(savedUser.getAge()).isEqualTo(30);
        assertThat(savedUser.getCreated_at()).isNotNull();
    }

    @Test
    @DisplayName("Should find user by id")
    void shouldFindUserById() {

        User user = new User("Jane Smith", "jane.smith@example.com", 25);
        User savedUser = userDAO.save(user, session);
        session.flush();
        session.clear();

        Optional<User> foundUser = userDAO.findById(savedUser.getId(), session);

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("Jane Smith");
        assertThat(foundUser.get().getEmail()).isEqualTo("jane.smith@example.com");
        assertThat(foundUser.get().getAge()).isEqualTo(25);
    }

    @Test
    @DisplayName("Should return empty when user not found by id")
    void shouldReturnEmptyWhenUserNotFoundById() {

        Optional<User> foundUser = userDAO.findById(999L, session);

        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("Should find all users")
    void shouldFindAllUsers() {

        userDAO.save(new User("User1", "user1@example.com", 20), session);
        userDAO.save(new User("User2", "user2@example.com", 30), session);
        userDAO.save(new User("User3", "user3@example.com", 40), session);
        session.flush();
        session.clear();

        List<User> users = userDAO.findAll(session);

        assertThat(users).hasSize(3);
        assertThat(users).extracting(User::getName)
                .containsExactlyInAnyOrder("User1", "User2", "User3");
    }

    @Test
    @DisplayName("Should update user")
    void shouldUpdateUser() {

        User user = new User("Original Name", "original@example.com", 25);
        User savedUser = userDAO.save(user, session);
        session.flush();
        session.clear();

        User updateData = new User("Updated Name", "updated@example.com", 30);
        User updatedUser = userDAO.update(savedUser.getId(), updateData, session);
        session.flush();
        session.clear();

        Optional<User> foundUser = userDAO.findById(savedUser.getId(), session);
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo("Updated Name");
        assertThat(foundUser.get().getEmail()).isEqualTo("updated@example.com");
        assertThat(foundUser.get().getAge()).isEqualTo(30);
    }

    @Test
    @DisplayName("Should delete user")
    void shouldDeleteUser() {

        User user = new User("To Delete", "delete@example.com", 99);
        User savedUser = userDAO.save(user, session);
        session.flush();

        Optional<User> beforeDelete = userDAO.findById(savedUser.getId(), session);
        assertThat(beforeDelete).isPresent();

        userDAO.delete(savedUser.getId(), session);
        session.flush();
        session.clear();

        Optional<User> afterDelete = userDAO.findById(savedUser.getId(), session);
        assertThat(afterDelete).isEmpty();
    }

    @Test
    @DisplayName("Should handle null values gracefully")
    void shouldHandleNullValuesGracefully() {

        User user = new User(null, "test@example.com", null);

        User savedUser = userDAO.save(user, session);
        session.flush();
        session.clear();

        Optional<User> foundUser = userDAO.findById(savedUser.getId(), session);
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isNull();
        assertThat(foundUser.get().getAge()).isNull();
        assertThat(foundUser.get().getEmail()).isEqualTo("test@example.com");
    }
}