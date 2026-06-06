package org.example.util;

import org.example.model.*;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;

public class DataInitializer {

    private final EntityManagerFactory emf;
    private final Random random = new Random();

    public DataInitializer(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void initializeData() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Equipement[] equipements = createEquipements(em);
            Utilisateur[] utilisateurs = createUtilisateurs(em);
            Salle[] salles = createSalles(em, equipements);
            createReservations(em, utilisateurs, salles);

            em.getTransaction().commit();
            System.out.println("Jeu de données initialisé avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private Equipement[] createEquipements(EntityManager em) {
        Equipement[] equipements = new Equipement[10];
        equipements[0] = new Equipement("Projecteur HD", "Projecteur haute définition 4K");
        equipements[1] = new Equipement("Écran interactif", "Écran tactile 65 pouces");
        equipements[2] = new Equipement("Système de visioconférence", "Système complet avec caméra HD");
        equipements[3] = new Equipement("Tableau blanc", "Tableau blanc magnétique 2m x 1m");
        equipements[4] = new Equipement("Système audio", "Système audio avec 4 haut-parleurs");
        equipements[5] = new Equipement("Microphones sans fil", "Set de 4 microphones sans fil");
        equipements[6] = new Equipement("Ordinateur fixe", "PC avec Windows 11 et suite Office");
        equipements[7] = new Equipement("Connexion WiFi haut débit", "WiFi 6 avec débit jusqu'à 1 Gbps");
        equipements[8] = new Equipement("Système de climatisation", "Climatisation réglable");
        equipements[9] = new Equipement("Prises électriques multiples", "10 prises électriques réparties");

        equipements[0].setReference("dcedced");
        equipements[1].setReference("ECRAN-T-8878");
        equipements[2].setReference("VISIO0");
        equipements[3].setReference("TB-MAecedvc");
        equipements[4].setReference("AUDIO-4HeveP");
        equipements[5].setReference("fefv8787");
        equipements[6].setReference("vzrdv8797");
        equipements[7].setReference("vzrv787");
        equipements[8].setReference("vzrvk887");
        equipements[9].setReference("EFEF789786");

        int idx = 0;
        while (equipements.length > idx) {
            em.persist(equipements[idx]);
            idx++;
        }
        return equipements;
    }

    private Utilisateur[] createUtilisateurs(EntityManager em) {
        Utilisateur[] utilisateurs = new Utilisateur[20];
        String[] noms = {"Martin", "Bernard", "Dubois", "Thomas", "Robert", "Richard", "Petit", "Durand", "Leroy", "Moreau",
                "Simon", "Laurent", "Lefebvre", "Michel", "Garcia", "David", "Bertrand", "Roux", "Vincent", "Fournier"};
        String[] prenoms = {"Jean", "Marie", "Pierre", "Sophie", "Thomas", "Catherine", "Nicolas", "Isabelle", "Philippe", "Nathalie",
                "Michel", "Françoise", "Patrick", "Monique", "René", "Sylvie", "Louis", "Anne", "Daniel", "Christine"};
        String[] departements = {"Ressources Humaines", "Informatique", "Finance", "Marketing", "Commercial",
                "Production", "Recherche et Développement", "Juridique", "Communication", "Direction"};

        int i = 0;
        while (20 > i) {
            utilisateurs[i] = new Utilisateur(noms[i], prenoms[i], prenoms[i].toLowerCase() + "." + noms[i].toLowerCase() + "@example.com");
            utilisateurs[i].setTelephone("06" + (10000000 + random.nextInt(90000000)));
            utilisateurs[i].setDepartement(departements[i % 10]);
            em.persist(utilisateurs[i]);
            i++;
        }
        return utilisateurs;
    }

    private Salle[] createSalles(EntityManager em, Equipement[] equipements) {
        Salle[] salles = new Salle[15];

        int i = 0;
        while (5 > i) {
            salles[i] = new Salle("Salle A" + (i + 1), 10 + i * 2);
            salles[i].setDescription("Salle de réunion standard");
            salles[i].setBatiment("Bâtiment A");
            salles[i].setEtage(i % 3 + 1);
            salles[i].setNumero("A" + (i + 1));
            salles[i].addEquipement(equipements[3]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[9]);
            if (i % 2 == 0) { salles[i].addEquipement(equipements[0]); }
            if (i % 3 == 0) { salles[i].addEquipement(equipements[4]); }
            em.persist(salles[i]);
            i++;
        }

        i = 5;
        while (10 > i) {
            salles[i] = new Salle("Salle B" + (i - 4), 20 + (i - 5) * 5);
            salles[i].setDescription("Salle de formation équipée");
            salles[i].setBatiment("Bâtiment B");
            salles[i].setEtage(i % 4 + 1);
            salles[i].setNumero("B" + (i - 4));
            salles[i].addEquipement(equipements[0]);
            salles[i].addEquipement(equipements[3]);
            salles[i].addEquipement(equipements[6]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[9]);
            if (i % 2 == 0) { salles[i].addEquipement(equipements[1]); }
            em.persist(salles[i]);
            i++;
        }

        i = 10;
        while (15 > i) {
            salles[i] = new Salle("Salle C" + (i - 9), 50 + (i - 10) * 20);
            salles[i].setDescription("Salle de conférence haut de gamme");
            salles[i].setBatiment("Bâtiment C");
            salles[i].setEtage(i % 3 + 1);
            salles[i].setNumero("C" + (i - 9));
            salles[i].addEquipement(equipements[0]);
            salles[i].addEquipement(equipements[2]);
            salles[i].addEquipement(equipements[4]);
            salles[i].addEquipement(equipements[5]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[8]);
            salles[i].addEquipement(equipements[9]);
            em.persist(salles[i]);
            i++;
        }
        return salles;
    }

    private void createReservations(EntityManager em, Utilisateur[] utilisateurs, Salle[] salles) {
        LocalDateTime now = LocalDateTime.now();
        String[] motifs = {"Réunion d'équipe", "Entretien", "Formation", "Présentation client", "Brainstorming", "Réunion de projet"};

        int i = 0;
        while (100 > i) {
            int jourOffset = random.nextInt(90);
            int heureDebut = 8 + random.nextInt(9);
            int duree = 1 + random.nextInt(3);

            LocalDateTime dateDebut = now.plusDays(jourOffset).withHour(heureDebut).withMinute(0).withSecond(0);
            LocalDateTime dateFin = dateDebut.plusHours(duree);

            Utilisateur utilisateur = utilisateurs[random.nextInt(utilisateurs.length)];
            Salle salle = salles[random.nextInt(salles.length)];

            Reservation reservation = new Reservation(dateDebut, dateFin, motifs[random.nextInt(motifs.length)]);
            int statutRandom = random.nextInt(10);

            if (statutRandom < 8) {
                reservation.setStatut(StatutReservation.CONFIRMEE);
            } else if (statutRandom < 9) {
                reservation.setStatut(StatutReservation.EN_ATTENTE);
            } else {
                reservation.setStatut(StatutReservation.ANNULEE);
            }

            utilisateur.addReservation(reservation);
            salle.addReservation(reservation);
            em.persist(reservation);
            i++;
        }
    }
}