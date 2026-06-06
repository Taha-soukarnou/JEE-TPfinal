package org.example.model;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "salles")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Salle {

    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL)
    private List<Reservation> reservations = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "salle_equipement",
            joinColumns = @JoinColumn(name = "salle_id"),
            inverseJoinColumns = @JoinColumn(name = "equipement_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<Equipement> equipements = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Column(nullable = false)
    @NotNull(message = "La capacité est obligatoire")
    @Min(value = 1, message = "La capacité minimum est de 1 personne")
    private Integer capacite;

    @Column(length = 500)
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    @Column(name = "batiment")
    private String batiment;

    @Column(name = "numero")
    private String numero;

    @Column(name = "etage")
    private Integer etage;

    @Version
    private Long version;

    public Salle(String nom, Integer capacite) {
        this.nom = nom;
        this.capacite = capacite;
    }

    public Salle() {}

    public void addReservation(Reservation reservation) {
        reservation.setSalle(this);
        this.reservations.add(reservation);
    }

    public void addEquipement(Equipement equipement) {
        equipement.getSalles().add(this);
        this.equipements.add(equipement);
    }

    public Long getId() { return this.id; }
    public void setId(Long id) { this.id = id; }

    public Integer getCapacite() { return this.capacite; }
    public void setCapacite(Integer capacite) { this.capacite = capacite; }

    public String getNom() { return this.nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return this.description; }
    public void setDescription(String description) { this.description = description; }

    public String getBatiment() { return this.batiment; }
    public void setBatiment(String batiment) { this.batiment = batiment; }

    public String getNumero() { return this.numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Integer getEtage() { return this.etage; }
    public void setEtage(Integer etage) { this.etage = etage; }

    public List<Reservation> getReservations() { return this.reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }

    public Set<Equipement> getEquipements() { return this.equipements; }
    public void setEquipements(Set<Equipement> equipements) { this.equipements = equipements; }

    public Long getVersion() { return this.version; }
    public void setVersion(Long version) { this.version = version; }
}