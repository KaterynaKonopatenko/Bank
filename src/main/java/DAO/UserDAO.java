package DAO;

import jakarta.persistence.EntityManager;
import org.example.User;

public class UserDAO {
    private EntityManager em;

    public UserDAO(EntityManager em) {
        this.em = em;
    }

    public void add(User user) {
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
    }

    public User findById(int id) {
        return em.find(User.class, id);
    }
}

