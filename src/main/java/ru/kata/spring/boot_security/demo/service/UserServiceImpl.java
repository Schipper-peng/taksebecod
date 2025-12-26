package ru.kata.spring.boot_security.demo.service;






import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.dao.RoleDAO;
import ru.kata.spring.boot_security.demo.dao.UserDAO;
import ru.kata.spring.boot_security.demo.dto.UserUpsertRequest;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;

import javax.transaction.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
@Transactional
@Service
public class UserServiceImpl implements UserService, UserDetailsService {


    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;
    private final RoleDAO roleDAO;

    @Autowired
    public UserServiceImpl(UserDAO userDAO, PasswordEncoder passwordEncoder, RoleDAO roleDAO) {
        this.userDAO = userDAO;
        this.passwordEncoder = passwordEncoder;
        this.roleDAO = roleDAO;
    }

    @Override
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }
    @Override
    public void saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDAO.saveUser(user);

    }

    @Override
    public Optional<User> findById(Long id) {
        return userDAO.findById(id);
    }

    @Override
    public void deleteUser(Long id) {
        userDAO.deleteUser(id);
    }

    @Override
    public User findByName(String name) {
        return userDAO.findByName(name);
    }

    @Override
    public void updateUser(Long id, String name, String surname, Integer age, String email, String password, List<Long> roleIds) {
        Optional<User> user = userDAO.findById(id);
        user.get().setName(name);
        user.get().setSurname(surname);
        user.get().setAge(age);
        user.get().setEmail(email);
        if (password != null && !password.isBlank()) {
            user.get().setPassword(passwordEncoder.encode(password));
        }
        Set<Role> roles = new HashSet<>(roleDAO.findByIds(roleIds));
        user.get().setRoles(roles);
        userDAO.saveUser(user.orElse(null));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDAO.findByEmail(email);
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userDAO.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with: " + email));
    }
    @Override
    public User createOrUpdate(UserUpsertRequest req) {
        User user;
        if (req.getId() == null) {
            user = new User();
        } else  {
            user = userDAO.findById(req.getId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + req.getId()));
        }
        user.setName(req.getName());
        user.setSurname(req.getSurname());
        user.setAge(req.getAge());
        user.setEmail(req.getEmail());
        if (req.getRoleIds() == null || req.getRoleIds().isEmpty()) {
            throw new RuntimeException("Roles are required");
        }
        Set<Role> roles = new HashSet<>(roleDAO.findByIds(req.getRoleIds()));
        user.setRoles(roles);

        String rawPassword = req.getPassword();
        if (req.getId() == null) {
            if (rawPassword == null || rawPassword.isBlank()) {
                throw new RuntimeException("Password is required for creating user");
            }
            user.setPassword(passwordEncoder.encode(rawPassword));
        } else {
            if (rawPassword != null && !rawPassword.isBlank()) {
                user.setPassword(passwordEncoder.encode(rawPassword));
            }
        }
        return userDAO.saveUser(user);
    }
}
