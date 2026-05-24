package DAO;

import jakarta.persistence.EntityManager;
import org.example.Transaction;

public class TransactionDAO {
    private EntityManager em;

    public TransactionDAO(EntityManager em) {
        this.em = em;
    }

    public void add(Transaction transaction) {
        em.getTransaction().begin();
        em.persist(transaction);
        em.getTransaction().commit();
    }

    public Transaction findById(int id) {
        return em.find(Transaction.class, id);
    }
}
