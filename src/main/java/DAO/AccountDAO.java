package DAO;

import jakarta.persistence.EntityManager;
import org.example.Account;
import org.example.ExchangeRate;

import java.util.List;

public class AccountDAO {
    private EntityManager em;

    public AccountDAO(EntityManager em) {
        this.em = em;
    }

    public void add(Account account) {
        em.getTransaction().begin();
        em.persist(account);
        em.getTransaction().commit();
    }

    public Account findByID(int id) {
        return em.find(Account.class, id);
    }

    public void deposit(int accountId, double amount) {
        em.getTransaction().begin();
        Account account = em.find(Account.class, accountId);
        account.setBalance(account.getBalance() + amount);
        em.getTransaction().commit();
    }

    public void transfer(int fromAccountId, int toAccountId, double amount) {
        em.getTransaction().begin();
        Account from = em.find(Account.class, fromAccountId);
        Account to = em.find(Account.class, toAccountId);

        if (from.getBalance() < amount) {
            System.out.println("Insufficient funds");
            em.getTransaction().rollback();
            return;
        }
        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        em.getTransaction().commit();
    }

    public void convert(int accountId, String toCurrency, double amount, EntityManager em) {
        em.getTransaction().begin();
        Account account = em.find(Account.class, accountId);

        ExchangeRate rate = (ExchangeRate) em.createQuery(
                        "SELECT r FROM ExchangeRate r WHERE r.fromCurrency = :from AND r.toCurrency = :to")
                .setParameter("from", account.getCurrency())
                .setParameter("to", toCurrency)
                .getSingleResult();

        double converted = amount * rate.getRate();
        account.setBalance(account.getBalance() - amount);

        Account toAccount = (Account) em.createQuery(
                        "SELECT a FROM Account a WHERE a.user = :user AND a.currency = :currency")
                .setParameter("user", account.getUser())
                .setParameter("currency", toCurrency)
                .getSingleResult();
        toAccount.setBalance(toAccount.getBalance() + converted);
        em.getTransaction().commit();
    }

    public double getTotalInUAH(int userId) {
        List<Account> accounts = em.createQuery(
                        "SELECT a FROM Account a WHERE a.user.id = :userID", Account.class)
                .setParameter("userID", userId)
                .getResultList();

        double totalInUAH = 0;
        for (Account account : accounts) {
            if (account.getCurrency().equals("UAH")) {
                totalInUAH += account.getBalance();
            } else {
                ExchangeRate rate = (ExchangeRate) em.createQuery(
                                "SELECT r FROM ExchangeRate r WHERE r.fromCurrency = :from AND r.toCurrency = :to")
                        .setParameter("from", account.getCurrency())
                        .setParameter("to", "UAH")
                        .getSingleResult();
                totalInUAH += account.getBalance() * rate.getRate();
            }
        }
        return totalInUAH;
    }
}
