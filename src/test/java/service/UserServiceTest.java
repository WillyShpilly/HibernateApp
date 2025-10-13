package service;

import dao.UserDAO;
import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private Session session;

    @Mock
    private Transaction transaction;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("John Doe", "john.doe@example.com", 30);
        testUser.setId(1L);

        try (var mockedHibernateUtil = mockStatic(HibernateUtil.class)) {
            mockedHibernateUtil.when(HibernateUtil::getSessionFactory)
                    .thenReturn(mock(org.hibernate.SessionFactory.class));

            var sessionFactory = HibernateUtil.getSessionFactory();
            when(sessionFactory.getCurrentSession()).thenReturn(session);
            when(session.beginTransaction()).thenReturn(transaction);
        }
    }

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully() {
        when(userDAO.save(any(User.class), any(Session.class))).thenReturn(testUser);

        User result = userService.createUser("John Doe", "john.doe@example.com", 30);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getAge()).isEqualTo(30);

        verify(userDAO).save(userCaptor.capture(), any(Session.class));
        User capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getName()).isEqualTo("John Doe");
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should find user by id when user exists")
    void shouldFindUserByIdWhenUserExists() {

        when(userDAO.findById(1L, session)).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        verify(userDAO).findById(1L, session);
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should return empty when user not found by id")
    void shouldReturnEmptyWhenUserNotFoundById() {

        when(userDAO.findById(999L, session)).thenReturn(Optional.empty());

        Optional<User> result = userService.findById(999L);

        assertThat(result).isEmpty();
        verify(userDAO).findById(999L, session);
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should find all users")
    void shouldFindAllUsers() {
        // Given
        List<User> users = List.of(
                new User("John Doe", "john@example.com", 30),
                new User("Jane Smith", "jane@example.com", 25)
        );
        when(userDAO.findAll(session)).thenReturn(users);

        List<User> result = userService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(User::getName)
                .containsExactly("John Doe", "Jane Smith");
        verify(userDAO).findAll(session);
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {

        User updatedUser = new User("John Updated", "john.updated@example.com", 35);
        updatedUser.setId(1L);

        when(userDAO.findById(1L, session)).thenReturn(Optional.of(testUser));
        when(userDAO.update(eq(1L), any(User.class), any(Session.class))).thenReturn(updatedUser);

        User result = userService.updateUser(1L, "John Updated", "john.updated@example.com", 35);

        assertThat(result.getName()).isEqualTo("John Updated");
        assertThat(result.getEmail()).isEqualTo("john.updated@example.com");
        assertThat(result.getAge()).isEqualTo(35);
        verify(userDAO).findById(1L, session);
        verify(userDAO).update(eq(1L), any(User.class), any(Session.class));
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent user")
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {
        when(userDAO.findById(999L, session)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(999L, "Name", "email@test.com", 30))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to update user with id: 999");

        verify(userDAO).findById(999L, session);
        verify(userDAO, never()).update(anyLong(), any(User.class), any(Session.class));
        verify(transaction).rollback();
    }

    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUserSuccessfully() {
        when(userDAO.findById(1L, session)).thenReturn(Optional.of(testUser));
        doNothing().when(userDAO).delete(1L, session);

        userService.deleteUser(1L);

        verify(userDAO).findById(1L, session);
        verify(userDAO).delete(1L, session);
        verify(transaction).commit();
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {

        when(userDAO.findById(999L, session)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to delete user with id: 999");

        verify(userDAO).findById(999L, session);
        verify(userDAO, never()).delete(anyLong(), any(Session.class));
        verify(transaction).rollback();
    }

    @Test
    @DisplayName("Should rollback transaction on exception during create")
    void shouldRollbackTransactionOnExceptionDuringCreate() {

        when(userDAO.save(any(User.class), any(Session.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> userService.createUser("John", "john@test.com", 30))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to create user");

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
}