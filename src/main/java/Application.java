import dao.UserDAO;
import dao.UserDAOImplementation;
import entity.User;
import service.UserService;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Application {
    public static void main(String[] args) {
        Application app = new Application();
        app.run();
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);

        UserDAO userDAO = new UserDAOImplementation();
        UserService userService = new UserService(userDAO);

        System.out.println("""
                Введите в консоль цифру:
                1 - Получить пользователя по id 🔎
                2 - Получить список всех пользователей 📒
                3 - Сохранить нового пользователя 💾
                4 - Удалить пользователя по id ❌
                5 - Обновить информацию пользователя 🔄
                6 - Выйти из приложения 🛑
                """);

        boolean running = true;
        while (running) {
            String input = scanner.nextLine();

            switch (input) {
                case "1" -> {
                    System.out.println("Введите id пользователя");
                    long id = scanner.nextLong();
                    scanner.nextLine();
                    Optional<User> user = userService.findById(id);
                    if (user.isPresent()) {
                        System.out.println(user.get());
                    } else {
                        System.out.println("Пользователь с id " + id + " не найден");
                    }
                }
                case "2" -> {

                    List<User> users = userService.findAll();
                    for (User user : users) {
                        System.out.println(user);
                    }
                }
                case "3" -> {
                    System.out.println("""
                            Введите данные пользователя через пробел:
                            [Имя] [Почта] [Возраст - целое число]
                            """);
                    String[] userData = scanner.nextLine().split(" ");
                    User savedUser = userService.createUser(userData[0], userData[1], Integer.parseInt(userData[2]));
                    System.out.println("Сохранен пользователь: " + savedUser);
                }
                case "4" -> {
                    System.out.println("Введите id пользователя");
                    long id = scanner.nextLong();
                    scanner.nextLine();
                    userService.deleteUser(id);
                    System.out.println("Пользователь с id " + id + " удален");
                }
                case "5" -> {
                    System.out.println("""
                            Введите данные пользователя через пробел:
                            [ID] [Имя] [Почта] [Возраст - целое число]
                            * ID - id того, чьи данные хотите обновить
                            * Имя, возраст, почта - новые данные для пользователя
                            """);
                    String[] userData = scanner.nextLine().split(" ");
                    User updatedUser = userService.updateUser(
                            Long.parseLong(userData[0]),
                            userData[1],
                            userData[2],
                            Integer.parseInt(userData[3])
                    );
                    System.out.println("Обновленный пользователь: " + updatedUser);
                }
                case "6" -> {
                    running = false;
                    System.out.println("Выход из приложения");
                    HibernateUtil.shutdown();
                }
                default -> {
                    System.out.println("Неверная команда. Попробуйте снова.");
                }
            }
            if (running) {
                System.out.println("""
                Выберите следующую команду (1-6):
                1 - Получить пользователя по id 🔎
                2 - Получить список всех пользователей 📒
                3 - Сохранить нового пользователя 💾
                4 - Удалить пользователя по id ❌
                5 - Обновить информацию пользователя 🔄
                6 - Выйти из приложения 🛑
                """);
            }
        }
        scanner.close();
    }
}
