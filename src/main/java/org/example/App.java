package org.example;

import org.example.repository.ReservationRepositoryImpl;
import org.example.repository.SalleRepositoryImpl;
import org.example.service.ReservationService;
import org.example.service.SalleService;
import org.example.service.ReservationServiceImpl;
import org.example.service.SalleServiceImpl;
import org.example.test.TestScenarios;
import org.example.util.DataInitializer;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("=== APPLICATION DE RÉSERVATION DE SALLES ===");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("capstone-pu");
        new DataInitializer(emf).initializeData();
        EntityManager em = emf.createEntityManager();
        SalleService salleService = new SalleServiceImpl(em, new SalleRepositoryImpl(em));
        ReservationService reservationService = new ReservationServiceImpl(em, new ReservationRepositoryImpl(em));

        TestScenarios testScenarios = new TestScenarios(emf, salleService, reservationService);

        Scanner scanner = new Scanner(System.in);
        int choix = 0;

        do {
            System.out.println("\n MENU PRINCIPAL");
            System.out.println("1. Gérer les Salles");
            System.out.println("2. Gérer les Réservations");
            System.out.println("3. Lancer les Scénarios de Test (Performance & Cache)");
            System.out.println("4. Quitter");
            System.out.print("Votre choix : ");



            try {
                choix = Integer.parseInt(scanner.nextLine());
                switch (choix) {

                    case 1:
                        System.out.println("Gestion des salles (En cours)");
                        break;
                    case 2:
                        System.out.println("Gestion des réservations (En cours)");
                        break;
                    case 3:
                        testScenarios.runAllTests();
                        break;
                    case 4:
                        System.out.println("Fin de l'application. Au revoir");
                        break;
                    default:
                        System.out.println("Choix invalide, veuillez réessayer.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre valide.");
            }
        } while (choix != 4);
        scanner.close();
        em.close();
        emf.close();
    }
}