package org.example.test;

import org.example.model.*;
import org.example.service.ReservationService;
import org.example.service.SalleService;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestScenarios {

    private final EntityManagerFactory emf;
    private final SalleService salleService;
    private final ReservationService reservationService;

    public TestScenarios(EntityManagerFactory emf, SalleService salleService, ReservationService reservationService) {
        this.emf = emf;
        this.salleService = salleService;
        this.reservationService = reservationService;
    }

    public void runAllTests() {
        System.out.println("\n=== EXÉCUTION DES SCÉNARIOS DE TEST ===\n");

        testRechercheDisponibilite();
        testRechercheMultiCriteres();
        testPagination();
        testOptimisticLocking();
        testCachePerformance();

        System.out.println("\n=== TOUS LES TESTS TERMINÉS ===\n");
    }

    private void testRechercheDisponibilite() {
        System.out.println("\n=== TEST 1: RECHERCHE DE DISPONIBILITÉ ===");
        LocalDateTime demainMatin = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        LocalDateTime demainMidi = demainMatin.plusHours(3);

        System.out.println("Recherche de salles disponibles entre " + demainMatin + " et " + demainMidi);
        List<Salle> sallesDisponibles = salleService.findAvailableRooms(demainMatin, demainMidi);

        System.out.println("Nombre de salles disponibles: " + sallesDisponibles.size());
        if (sallesDisponibles != null) {
            for (int i = 0; i < Math.min(5, sallesDisponibles.size()); i++) {
                Salle salle = sallesDisponibles.get(i);
                System.out.println("- " + salle.getNom() + " (Capacité: " + salle.getCapacite() + ", Bâtiment: " + salle.getBatiment() + ")");
            }
        }

        EntityManager em = emf.createEntityManager();
        try {
            List<Reservation> reservations = em.createQuery("SELECT r FROM Reservation r WHERE r.statut = :statut", Reservation.class)
                    .setParameter("statut", StatutReservation.CONFIRMEE)
                    .setMaxResults(1)
                    .getResultList();

            if (!reservations.isEmpty()) {
                Reservation reservation = reservations.get(0);
                System.out.println("\nRecherche de salles disponibles pendant une réservation existante:");
                List<Salle> sallesDispoCreneauReserve = salleService.findAvailableRooms(reservation.getDateDebut(), reservation.getDateFin());
                System.out.println("La salle réservée est-elle exclue des résultats? " + !sallesDispoCreneauReserve.contains(reservation.getSalle()));
            } else {
                System.out.println("\nAucune réservation confirmée trouvée pour tester l'exclusion.");
            }
        } finally { em.close(); }
    }

    private void testRechercheMultiCriteres() {
        System.out.println("\n=== TEST 2: RECHERCHE MULTI-CRITÈRES ===");
        Map<String, Object> criteres1 = new HashMap<>();
        criteres1.put("capaciteMin", 30);
        criteres1.put("equipement", 1L);

        List<Salle> resultat1 = salleService.searchRooms(criteres1);
        System.out.println("Nombre de salles trouvées (Capacite >= 30 + Ecran): " + (resultat1 != null ? resultat1.size() : 0));
    }

    private void testPagination() {
        System.out.println("\n=== TEST 3: PAGINATION ===");
        int pageSize = 5;
        int totalPages = salleService.getTotalPages(pageSize);
        System.out.println("Nombre total de pages: " + totalPages);

        List<Salle> sallesPage = salleService.getPaginatedRooms(1, pageSize);
        System.out.println("Éléments sur la page 1: " + (sallesPage != null ? sallesPage.size() : 0));
    }

    private void testOptimisticLocking() {
        System.out.println("\n=== TEST 4: OPTIMISTIC LOCKING ===");
        EntityManager em = emf.createEntityManager();
        Reservation reservation = null;
        try {
            List<Reservation> results = em.createQuery("SELECT r FROM Reservation r WHERE r.statut = :statut", Reservation.class)
                    .setParameter("statut", StatutReservation.CONFIRMEE)
                    .setMaxResults(1)
                    .getResultList();
            if (!results.isEmpty()) {
                reservation = results.get(0);
            }
        } finally { em.close(); }

        if (reservation == null) {
            System.out.println("Aucune réservation trouvée pour le test de verrouillage optimiste.");
            return;
        }

        final Long reservationId = reservation.getId();
        CountDownLatch latch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            try {
                latch.await();
                EntityManager em1 = emf.createEntityManager();
                try {
                    em1.getTransaction().begin();
                    Reservation r1 = em1.find(Reservation.class, reservationId);
                    Thread.sleep(1000);
                    r1.setMotif("Motif modifié par Thread 1");
                    em1.merge(r1);
                    em1.getTransaction().commit();
                    System.out.println("Thread 1: Mis à jour avec succès !");
                } catch (OptimisticLockException e) {
                    System.out.println("Thread 1: Conflit de verrouillage optimiste détecté !");
                    if (em1.getTransaction().isActive()) em1.getTransaction().rollback();
                } finally { em1.close(); }
            } catch (Exception e) { e.printStackTrace(); }
        });

        executor.submit(() -> {
            try {
                latch.await();
                Thread.sleep(100);
                EntityManager em2 = emf.createEntityManager();
                try {
                    em2.getTransaction().begin();
                    Reservation r2 = em2.find(Reservation.class, reservationId);
                    r2.setDateFin(r2.getDateFin().plusHours(1));
                    em2.merge(r2);
                    em2.getTransaction().commit();
                    System.out.println("Thread 2: Mis à jour avec succès !");
                } catch (OptimisticLockException e) {
                    System.out.println("Thread 2: Conflit de verrouillage optimiste détecté !");
                    if (em2.getTransaction().isActive()) em2.getTransaction().rollback();
                } finally { em2.close(); }
            } catch (Exception e) { e.printStackTrace(); }
        });

        latch.countDown();
        executor.shutdown();
        try { executor.awaitTermination(10, TimeUnit.SECONDS); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    private void testCachePerformance() {
        System.out.println("\n=== TEST 5: PERFORMANCE DU CACHE ===");
        emf.getCache().evictAll();

        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            EntityManager em = emf.createEntityManager();
            try {
                Salle salle = em.find(Salle.class, (i % 15) + 1L);
                if (salle != null && salle.getEquipements() != null) {
                    salle.getEquipements().size();
                }
            } finally { em.close(); }
        }
        long endTime = System.currentTimeMillis();
        System.out.println("Temps d'exécution sans cache: " + (endTime - startTime) + "ms");

        startTime = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            EntityManager em = emf.createEntityManager();
            try {
                Salle salle = em.find(Salle.class, (i % 15) + 1L);
                if (salle != null && salle.getEquipements() != null) {
                    salle.getEquipements().size();
                }
            } finally { em.close(); }
        }
        endTime = System.currentTimeMillis();
        System.out.println("Temps d'exécution avec cache: " + (endTime - startTime) + "ms");
    }
}