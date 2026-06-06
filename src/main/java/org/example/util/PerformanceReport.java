package org.example.util;

import org.hibernate.Session;
import org.hibernate.stat.Statistics;
import org.example.model.Salle;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class PerformanceReport {

    private final EntityManagerFactory emf;
    private final Map<String, TestResult> results = new HashMap<>();

    public PerformanceReport(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void runPerformanceTests() {
        System.out.println("Exécution des tests de performance...");
        resetStatistics();

        testPerformance("Recherche de salles disponibles", () -> {
            EntityManager em = emf.createEntityManager();
            try {
                LocalDateTime start = LocalDateTime.now().plusDays(1);
                LocalDateTime end = start.plusHours(2);

                return em.createQuery(
                                "SELECT DISTINCT s FROM Salle s WHERE s.id NOT IN " +
                                        "(SELECT r.salle.id FROM Reservation r " +
                                        "WHERE (r.dateDebut <= :end AND r.dateFin >= :start))", Salle.class)
                        .setParameter("start", start)
                        .setParameter("end", end)
                        .getResultList();
            } finally {
                em.close();
            }
        });
        testPerformance("Recherche multi-critères", () -> {
            EntityManager em = emf.createEntityManager();
            try {
                return em.createQuery(
                                "SELECT DISTINCT s FROM Salle s JOIN s.equipements e " +
                                        "WHERE s.capacite >= :capacite AND s.batiment = :batiment AND e.id = :equipementId", Salle.class)
                        .setParameter("capacite", 30)
                        .setParameter("batiment", "Bâtiment B")
                        .setParameter("equipementId", 1L)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        testPerformance("Pagination", () -> {
            EntityManager em = emf.createEntityManager();
            try {
                return em.createQuery("SELECT s FROM Salle s ORDER BY s.id", Salle.class)
                        .setFirstResult(0)
                        .setMaxResults(10)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        testPerformance("Accès répété avec cache", () -> {
            Salle result = null;
            int i = 0;
            while (100 > i) {
                EntityManager em = emf.createEntityManager();
                try {
                    result = em.find(Salle.class, 1L);
                } finally {
                    em.close();
                }
                i++;
            }
            return result;
        });

        testPerformance("Requête avec JOIN FETCH", () -> {
            EntityManager em = emf.createEntityManager();
            try {
                return em.createQuery(
                                "SELECT DISTINCT s FROM Salle s LEFT JOIN FETCH s.equipements WHERE s.capacite > 20",
                                Salle.class)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        generateReport();
    }

    private void testPerformance(String testName, Supplier<?> testFunction) {
        System.out.println("Exécution du test: " + testName);
        resetStatistics();

        long startTime = System.currentTimeMillis();
        Object result = testFunction.get();
        long executionTime = System.currentTimeMillis() - startTime;

        EntityManager em = emf.createEntityManager();
        Session session = em.unwrap(Session.class);
        Statistics stats = session.getSessionFactory().getStatistics();

        TestResult testResult = new TestResult();
        testResult.executionTime = executionTime;
        testResult.queryCount = stats.getQueryExecutionCount();
        testResult.entityLoadCount = stats.getEntityLoadCount();
        testResult.cacheHitCount = stats.getSecondLevelCacheHitCount();
        testResult.cacheMissCount = stats.getSecondLevelCacheMissCount();

        int sizeResult = 0;
        if (result instanceof java.util.Collection) {
            sizeResult = ((java.util.Collection<?>) result).size();
        } else if (result != null) {
            sizeResult = 1;
        }
        testResult.resultSize = sizeResult;

        results.put(testName, testResult);
        em.close();
        System.out.println("Test terminé: " + testName + " en " + executionTime + "ms");
    }

    private void resetStatistics() {
        EntityManager em = emf.createEntityManager();
        try {
            Session session = em.unwrap(Session.class);
            Statistics stats = session.getSessionFactory().getStatistics();
            stats.clear();
        } finally {
            em.close();
        }
    }

    private void generateReport() {
        System.out.println("Génération du rapport de performance...");
        String fileName = "performance_report_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("=== RAPPORT DE PERFORMANCE ===");
            writer.println("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("==============\n");

            results.forEach((key, value) -> {
                writer.println("Test: " + key);
                writer.println("Temps d'exécution: " + value.executionTime + "ms");
                writer.println("Nombre de requêtes: " + value.queryCount);
                writer.println("Entités chargées: " + value.entityLoadCount);
                writer.println("Hits du cache: " + value.cacheHitCount);
                writer.println("Miss du cache: " + value.cacheMissCount);
                writer.println("Taille du résultat: " + value.resultSize);

                long totalCacheAccess = value.cacheHitCount + value.cacheMissCount;
                double cacheHitRatio = 0;
                if (totalCacheAccess > 0) {
                    cacheHitRatio = (double) value.cacheHitCount / totalCacheAccess;
                }
                writer.println("Ratio de hit du cache: " + String.format("%.2f", cacheHitRatio * 100) + "%");
                writer.println("----------------------------------\n");
            });

            writer.println("\n=== RECOMMANDATIONS ===");
            boolean needsCacheOptimization = results.values().stream().anyMatch(r -> r.queryCount > 5 && r.cacheHitCount < r.cacheMissCount);
            boolean needsQueryOptimization = results.values().stream().anyMatch(r -> r.executionTime > 500 || r.queryCount > 10);

            if (!needsCacheOptimization) {
                // rien
            } else {
                writer.println("1. Optimisation du cache recommandée:");
                writer.println("   - Vérifier la configuration du cache de second niveau");
                writer.println("   - Ajuster les paramètres de cache pour les entités fréquemment accédées");
            }

            if (needsQueryOptimization) {
                writer.println("2. Optimisation des requêtes recommandée:");
                writer.println("   - Utiliser JOIN FETCH pour éviter les problèmes N+1");
                writer.println("   - Créer des index sur les colonnes fréquemment utilisées");
            }

            System.out.println("Rapport généré avec succès dans le fichier : " + fileName);
        } catch (IOException e) {
            System.err.println("Erreur lors de la génération du rapport: " + e.getMessage());
        }
    }

    private static class TestResult {
        long executionTime;
        long queryCount;
        long entityLoadCount;
        long cacheHitCount;
        long cacheMissCount;
        int resultSize;
    }
}