package tn.mailtriage.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import tn.mailtriage.model.Demande;

import java.util.List;

/** EJB session sans état : accès aux données via JPA (transactions gérées par le conteneur). */
@Stateless
public class DemandeService {

    @PersistenceContext
    private EntityManager em;

    public Demande creer(Demande d) {
        d.id = null;
        em.persist(d);
        return d;
    }

    public List<Demande> lister() {
        return em.createNamedQuery("Demande.toutes", Demande.class).getResultList();
    }
}
