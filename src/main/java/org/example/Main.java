package org.example;

import DAO.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("BankDB");
        EntityManager em = emf.createEntityManager();

        UserDAO userDAO = new UserDAO(em);
        AccountDAO accountDAO = new AccountDAO(em);
        TransactionDAO transactionDAO = new TransactionDAO(em);
        ExchangeRateDAO exchangeRateDAO = new ExchangeRateDAO(em);

        exchangeRateDAO.add(new ExchangeRate("USD", "UAH", 41.5));
        exchangeRateDAO.add(new ExchangeRate("EUR", "UAH", 45.0));
        exchangeRateDAO.add(new ExchangeRate("UAH", "USD", 0.024));
        exchangeRateDAO.add(new ExchangeRate("EUR", "USD", 0.92));

        User kate = new User("Kate", "kata@gmail.com", "2749639274");
        userDAO.add(kate);

        Account usdAccount = new Account(kate, "USD", 100.0);
        Account eurAccount = new Account(kate, "EUR", 200.0);
        Account uahAccount = new Account(kate, "UAH", 300.0);
        accountDAO.add(usdAccount);
        accountDAO.add(eurAccount);
        accountDAO.add(uahAccount);

        System.out.println("\n=== Replenishment of USD account by 400 ===");
        accountDAO.deposit(usdAccount.getId(), 400.0);
        transactionDAO.add(new Transaction(usdAccount, 400.0, "DEPOSIT", LocalDateTime.now()));
        System.out.println(accountDAO.findByID(uahAccount.getId()));

        System.out.println("\n=== Conversion of 100 USD to UAH ===");
        accountDAO.convert(usdAccount.getId(), "UAH", 100.0, em);
        transactionDAO.add(new Transaction(usdAccount, 100.0, "CONVERSION", LocalDateTime.now()));
        System.out.println(accountDAO.findByID(uahAccount.getId()));
        System.out.println(accountDAO.findByID(usdAccount.getId()));

        System.out.println("\n=== Transfer 500 USD to a EUR account ===");
        accountDAO.transfer(usdAccount.getId(), eurAccount.getId(), 500.0);
        transactionDAO.add(new Transaction(usdAccount, 500.0, "TRANSFER", LocalDateTime.now()));
        System.out.println(accountDAO.findByID(usdAccount.getId()));
        System.out.println(accountDAO.findByID(eurAccount.getId()));


        System.out.println("\n=== Kate's total amount in UAH ===");
        double total = accountDAO.getTotalInUAH(kate.getId());

        em.close();
        emf.close();
    }
}
