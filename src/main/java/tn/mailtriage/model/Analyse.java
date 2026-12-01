package tn.mailtriage.model;

/** Résultat de l'analyse IA : proposition pré-remplie, à valider par l'agent. */
public class Analyse {
    public TypeDemande typeDemande;
    public String demandeur;
    public String objet;
    public String resume;
    /** "LLM" si LiteLLM a répondu, "REGLES" si le repli par mots-clés a été utilisé. */
    public String source;
}
