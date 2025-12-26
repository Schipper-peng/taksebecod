package ru.kata.spring.boot_security.demo.dao;




import org.springframework.stereotype.Repository;
import ru.kata.spring.boot_security.demo.entity.User;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDAOImpl implements UserDAO {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<User> getAllUsers() {
        return entityManager.createQuery("from User", User.class).getResultList();
    }

    @Override
    public User saveUser(User user) {
        entityManager.merge(user);

        return user;
    }

    @Override
    public Optional <User> findById(Long id) {
        return Optional.ofNullable(entityManager.find(User.class, id));

    }

    @Override
    public void deleteUser(Long id) {
        User user = entityManager.find(User.class, id);
        entityManager.remove(user);
    }

    @Override
    public User findByName(String username) {
        return entityManager.createQuery("from User where name=:name", User.class)
                .setParameter("name", username)
                .getSingleResult();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        List<User> list = entityManager.createQuery(
                "select u from User u left join fetch u.roles where u.email = :email",
                User.class)
                .setParameter("email", email)
                .getResultList();
        return list.stream().findFirst();
    }
}
