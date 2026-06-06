package org.example.service;

import org.example.model.Salle;
import org.example.repository.SalleRepository;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleServiceImpl implements SalleService {
    private final EntityManager em;
    private final SalleRepository repository;

    public SalleServiceImpl(EntityManager em, SalleRepository repository) {
        this.em = em;
        this.repository = repository;
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime start, LocalDateTime end) {
        // Découpage alternatif de la chaîne de caractères JPQL
        String jpql = "SELECT s FROM Salle s WHERE s.id NOT IN ";
        jpql += "(SELECT r.salle.id FROM Reservation r WHERE r.statut = 'CONFIRMEE' AND ";
        jpql += "((r.dateDebut < :end AND r.dateFin > :start)))";

        TypedQuery<Salle> query = em.createQuery(jpql, Salle.class);
        query.setParameter("start", start);
        query.setParameter("end", end);
        return query.getResultList();
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        StringBuilder jpql = new StringBuilder("SELECT s FROM Salle s WHERE 1=1 ");

        boolean hasCapacite = criteria.containsKey("capaciteMin");
        boolean hasBatiment = criteria.containsKey("batiment");

        if (hasCapacite) {
            jpql.append("AND s.capacite >= :capaciteMin ");
        }
        if (hasBatiment) {
            jpql.append("AND s.batiment = :batiment ");
        }

        TypedQuery<Salle> query = em.createQuery(jpql.toString(), Salle.class);

        if (hasCapacite) {
            query.setParameter("capaciteMin", criteria.get("capaciteMin"));
        }
        if (hasBatiment) {
            query.setParameter("batiment", criteria.get("batiment"));
        }

        return query.getResultList();
    }

    @Override
    public long countRooms() {
        TypedQuery<Long> query = em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class);
        return query.getSingleResult();
    }

    @Override
    public int getTotalPages(int pageSize) {
        long totalRooms = countRooms();
        double calculatedRatio = (double) totalRooms / pageSize;
        return (int) Math.ceil(calculatedRatio);
    }

    @Override
    public List<Salle> getPaginatedRooms(int page, int pageSize) {
        int offset = page - 1;
        int firstResultPosition = offset * pageSize;

        TypedQuery<Salle> query = em.createQuery("SELECT s FROM Salle s ORDER BY s.id", Salle.class);
        query.setFirstResult(firstResultPosition);
        query.setMaxResults(pageSize);

        return query.getResultList();
    }
}