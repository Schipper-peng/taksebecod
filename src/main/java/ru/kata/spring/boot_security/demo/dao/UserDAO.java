package ru.kata.spring.boot_security.demo.dao;







import ru.kata.spring.boot_security.demo.entity.User;


import java.util.List;
import java.util.Optional;

public interface UserDAO {
    public List<User> getAllUsers();

    public User saveUser(User user);

    Optional <User> findById(Long id);

    public void deleteUser(Long id);

    User findByName(String name);

    Optional<User> findByEmail(String email);

}
