package com.example;

import com.example.entity.*;
import com.example.service.CustomerService;
import com.example.service.RentalService;
import com.example.service.FilmService;
import com.example.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Year;

public class Main {
    public static void main(String[] args) {
        EntityManager entityManager = HibernateUtil.getSessionFactory().createEntityManager();

        try {
            System.out.println("=== Testing Hibernate Movie Database ===");

            // Basic tests
            testGetLanguages(entityManager);
            testGetFilms(entityManager);

            // Testing of all requirements
            testCreateCustomer(entityManager);
            testReturnFilm(entityManager);
            testRentFilm(entityManager);
            testCreateFilm(entityManager);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            entityManager.close();
            HibernateUtil.shutdown();
        }
    }

    private static void testGetLanguages(EntityManager em) {
        System.out.println("\n1. Testing languages...");

        var languages = em.createQuery(
                        "SELECT l FROM Language l", Language.class)
                .getResultList();

        System.out.println("Found " + languages.size() + " languages:");
        for (Language language : languages) {
            System.out.println(" - " + language.getName() + " (ID: " + language.getLanguageId() + ")");
        }
    }

    private static void testGetFilms(EntityManager em) {
        System.out.println("\n2. Testing films...");

        var films = em.createQuery(
                        "SELECT f FROM Film f ORDER BY f.filmId", Film.class)
                .setMaxResults(5)
                .getResultList();

        System.out.println("First 5 films:");
        for (Film film : films) {
            System.out.println(" - " + film.getTitle() + " (" + film.getReleaseYear() + ")");
        }
    }

    private static void testCreateCustomer(EntityManager em) {
        System.out.println("\n3. Testing customer creation...");

        try {
            CustomerService customerService = new CustomerService(em);

            Store store = em.find(Store.class, 1);
            Address address = em.find(Address.class, 1);

            if (store != null && address != null) {
                Customer customer = customerService.createNewCustomer(
                        "John", "Doe", "john.doe@example.com", store, address);
                System.out.println("✅ Created customer: " + customer.getFirstName() + " " + customer.getLastName());
            } else {
                System.out.println("❌ Store or Address not found");
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to create customer: " + e.getMessage());
        }
    }

    private static void testReturnFilm(EntityManager em) {
        System.out.println("\n4. Testing film return...");

        try {
            RentalService rentalService = new RentalService(em);

            // Finding an active lease for a refund
            var activeRental = em.createQuery(
                            "SELECT r FROM Rental r WHERE r.returnDate IS NULL", Rental.class)
                    .setMaxResults(1)
                    .getSingleResult();

            if (activeRental != null) {
                Rental returnedRental = rentalService.returnRentedFilm(activeRental.getRentalId());
                System.out.println("✅ Returned rental ID: " + returnedRental.getRentalId());
            } else {
                System.out.println("ℹ️ No active rentals found for return");
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to return film: " + e.getMessage());
        }
    }

    private static void testRentFilm(EntityManager em) {
        System.out.println("\n5. Testing film rental...");

        try {
            RentalService rentalService = new RentalService(em);

            Customer customer = em.find(Customer.class, 1);
            Staff staff = em.find(Staff.class, 1);

            // We find the available inventory
            var availableInventory = em.createQuery(
                            "SELECT i FROM Inventory i " +
                                    "WHERE i NOT IN (" +
                                    "    SELECT r.inventory FROM Rental r " +
                                    "    WHERE r.returnDate IS NULL" +
                                    ")", Inventory.class)
                    .setMaxResults(1)
                    .getSingleResult();

            if (availableInventory != null) {
                Rental rental = rentalService.rentFilm(customer, availableInventory, staff, BigDecimal.valueOf(4.99));
                System.out.println("✅ Created rental ID: " + rental.getRentalId());
            } else {
                System.out.println("ℹ️ No available inventory found");
            }

        } catch (Exception e) {
            System.err.println("❌ Failed to rent film: " + e.getMessage());
        }
    }

    private static void testCreateFilm(EntityManager em) {
        System.out.println("\n6. Testing film creation...");

        try {
            FilmService filmService = new FilmService(em);
            Language language = em.find(Language.class, 1);

            if (language == null) {
                System.err.println("❌ Language not found");
                return;
            }

            Film film = filmService.createNewFilm(
                    "The Great Hibernate Adventure",
                    "A thrilling adventure about database mapping",
                    Year.of(2024),
                    language,
                    120,
                    "PG"
            );

            System.out.println("✅ Created film: " + film.getTitle() + " (ID: " + film.getFilmId() + ")");

        } catch (Exception e) {
            System.err.println("❌ Failed to create film: " + e.getMessage());
        }
    }
}