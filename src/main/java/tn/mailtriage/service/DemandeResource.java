package tn.mailtriage.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.mailtriage.model.Analyse;
import tn.mailtriage.model.Demande;
import tn.mailtriage.model.TexteAAnalyser;
import tn.mailtriage.service.DemandeService;
import tn.mailtriage.service.LlmService;

import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DemandeResource {

    @Inject
    LlmService llm;

    @Inject
    DemandeService service;

    /** Étape 1 : l'IA propose un type de demande et des champs pré-remplis. */
    @POST
    @Path("analyse")
    public Analyse analyser(TexteAAnalyser entree) {
        if (entree == null || entree.texte == null || entree.texte.isBlank()) {
            throw new BadRequestException("Le texte à analyser est vide.");
        }
        return llm.analyser(entree.texte);
    }

    /** Étape 2 : l'agent valide (ou corrige) puis crée la demande. */
    @POST
    @Path("demandes")
    public Response creer(Demande demande) {
        if (demande == null || demande.typeDemande == null || demande.objet == null || demande.objet.isBlank()) {
            throw new BadRequestException("Le type et l'objet de la demande sont obligatoires.");
        }
        return Response.status(Response.Status.CREATED).entity(service.creer(demande)).build();
    }

    @GET
    @Path("demandes")
    public List<Demande> lister() {
        return service.lister();
    }
}
