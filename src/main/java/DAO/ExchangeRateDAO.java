package DAO;

import jakarta.persistence.EntityManager;
import org.example.ExchangeRate;

public class ExchangeRateDAO {
    private EntityManager em;

    public ExchangeRateDAO(EntityManager em) {
        this.em = em;
    }

    public void add(ExchangeRate exchangeRate) {
        em.getTransaction().begin();
        em.persist(exchangeRate);
        em.getTransaction().commit();
    }

    public ExchangeRate findById(int id) {
        return em.find(ExchangeRate.class, id);
    }

    public ExchangeRate findByCode(String from, String to) {
        return (ExchangeRate) em.createQuery(
                        "SELECT r FROM ExchangeRate r WHERE r.from = :from and r.to = :to")
                .setParameter("from", from)
                .setParameter("to", to)
                .getSingleResult();
    }
}
