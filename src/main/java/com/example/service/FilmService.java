package com.example.service;

import com.example.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.Year;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class FilmService {

    private final EntityManager entityManager;

    public FilmService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // Method for adding a new movie (simplified version)
    public Film createNewFilm(String title, String description, Year releaseYear,
                              Language language, Integer length, String rating) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();

            // Creating a movie
            Film film = new Film();
            film.setTitle(title);
            film.setDescription(description);
            film.setReleaseYear(releaseYear);
            film.setLanguage(language);
            film.setLength(length);
            film.setRating(rating);
            film.setRentalDuration(3);
            film.setRentalRate(BigDecimal.valueOf(4.99));
            film.setReplacementCost(BigDecimal.valueOf(19.99));
            film.setLastUpdate(LocalDateTime.now());

            entityManager.persist(film);

            // Adding inventory for rent
            addInventoryForFilm(film);

            transaction.commit();
            return film;

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to create film: " + e.getMessage(), e);
        }
    }

    private void addInventoryForFilm(Film film) {
        try {
            // We get the first store to add inventory to
            Store store = entityManager.createQuery(
                            "SELECT s FROM Store s ORDER BY s.storeId", Store.class)
                    .setMaxResults(1)
                    .getSingleResult();

            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setStore(store);
            inventory.setLastUpdate(LocalDateTime.now());

            entityManager.persist(inventory);

        } catch (Exception e) {
            System.err.println("Warning: Failed to add inventory: " + e.getMessage());
            // We continue without inventory - the movie was created anyway.
        }
    }

    // Alternative method without inventory (if needed)
    public Film createSimpleFilm(String title, String description, Year releaseYear,
                                 Language language, Integer length, String rating) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();

            Film film = new Film();
            film.setTitle(title);
            film.setDescription(description);
            film.setReleaseYear(releaseYear);
            film.setLanguage(language);
            film.setLength(length);
            film.setRating(rating);
            film.setRentalDuration(3);
            film.setRentalRate(BigDecimal.valueOf(4.99));
            film.setReplacementCost(BigDecimal.valueOf(19.99));
            film.setLastUpdate(LocalDateTime.now());

            entityManager.persist(film);
            transaction.commit();

            return film;

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to create film: " + e.getMessage(), e);
        }
    }
}