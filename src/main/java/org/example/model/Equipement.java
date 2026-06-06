package org.example.model;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "equipements")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Equipement {

    @ManyToMany(mappedBy = "equipements")
    private Set<Salle> salles = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference")
    private String reference;

    @Column(nullable = false)
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Column(length = 500)
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    @Version
    private Long version;

    public Equipement(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }

    public Equipement() {}

    public String getDescription() { return this.description; }
    public void setDescription(String description) { this.description = description; }

    public Long getId() { return this.id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return this.nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getReference() { return this.reference; }
    public void setReference(String reference) { this.reference = reference; }

    public Set<Salle> getSalles() { return this.salles; }
    public void setSalles(Set<Salle> salles) { this.salles = salles; }

    public Long getVersion() { return this.version; }
    public void setVersion(Long version) { this.version = version; }
}