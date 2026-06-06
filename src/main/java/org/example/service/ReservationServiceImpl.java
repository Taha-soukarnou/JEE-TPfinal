package org.example.service;


import org.example.repository.ReservationRepository;
import javax.persistence.EntityManager;
public class ReservationServiceImpl implements ReservationService {
    private final EntityManager em;
    private final ReservationRepository repo;
    public ReservationServiceImpl(EntityManager em, ReservationRepository repo) { this.em = em; this.repo = repo; }
}