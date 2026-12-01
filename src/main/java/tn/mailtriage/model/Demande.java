package tn.mailtriage.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demande")
@NamedQuery(name = "Demande.toutes", query = "SELECT d FROM Demande d ORDER BY d.creeLe DESC")
public class Demande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String demandeur;
    public String objet;

    @Enumerated(EnumType.STRING)
    public TypeDemande typeDemande;

    @Column(length = 4000)
    public String contenu;

    public LocalDateTime creeLe = LocalDateTime.now();
}
