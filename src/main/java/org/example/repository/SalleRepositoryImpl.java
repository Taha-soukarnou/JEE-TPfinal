package org.example.repository;
import javax.persistence.EntityManager;


public class SalleRepositoryImpl implements SalleRepository {
    private final EntityManager em;
    public SalleRepositoryImpl(EntityManager em) { this.em = em; }
}