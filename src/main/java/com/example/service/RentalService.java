package com.example.service;

import com.example.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RentalService {

    private final EntityManager entityManager;

    public RentalService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // 2. A method for returning a rented movie
    public Rental returnRentedFilm(Integer rentalId) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();

            Rental rental = entityManager.find(Rental.class, rentalId);
            if (rental == null) {
                throw new RuntimeException("Rental not found with id: " + rentalId);
            }

            if (rental.getReturnDate() != null) {
                throw new RuntimeException("Film already returned");
            }

            rental.setReturnDate(LocalDateTime.now());
            rental.setLastUpdate(LocalDateTime.now());

            entityManager.merge(rental);
            transaction.commit();
            return rental;

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to return film", e);
        }
    }

    // 3. A method for renting a movie
    public Rental rentFilm(Customer customer, Inventory inventory, Staff staff, BigDecimal amount) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();

            // Checking inventory availability
            if (!isInventoryAvailable(inventory.getInventoryId())) {
                throw new RuntimeException("Inventory is not available for rental");
            }

            // Creating a rental record
            Rental rental = new Rental();
            rental.setInventory(inventory);
            rental.setCustomer(customer);
            rental.setStaff(staff);
            rental.setRentalDate(LocalDateTime.now());
            rental.setLastUpdate(LocalDateTime.now());

            entityManager.persist(rental);

            // Creating a payment record
            Payment payment = new Payment();
            payment.setCustomer(customer);
            payment.setStaff(staff);
            payment.setRental(rental);
            payment.setAmount(amount);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setLastUpdate(LocalDateTime.now());

            entityManager.persist(payment);

            transaction.commit();
            return rental;

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to rent film", e);
        }
    }

    private boolean isInventoryAvailable(Integer inventoryId) {
        String query = """
            SELECT r FROM Rental r 
            WHERE r.inventory.inventoryId = :inventoryId 
            AND r.returnDate IS NULL 
            ORDER BY r.rentalDate DESC
            """;

        return entityManager.createQuery(query, Rental.class)
                .setParameter("inventoryId", inventoryId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .isEmpty();
    }
}