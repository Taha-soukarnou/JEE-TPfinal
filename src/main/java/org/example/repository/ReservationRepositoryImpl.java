package org.example.repository;
import javax.persistence.EntityManager;


public class ReservationRepositoryImpl implements ReservationRepository {
    private final EntityManager em;
    public ReservationRepositoryImpl(EntityManager em) { this.em = em; }
}