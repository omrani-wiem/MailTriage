package tn.mailtriage.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import tn.mailtriage.model.Analyse;
import tn.mailtriage.model.TypeDemande;

import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Appelle le proxy LiteLLM (API compatible OpenAI) pour extraire les informations d'un courrier.
 * Si LiteLLM est indisponible, un classement simple par mots-clés prend le relais.
 */
@ApplicationScoped
public class LlmService {

    private static final Logger LOG = Logger.getLogger(LlmService.class.getName());

    private static final String URL = env("LITELLM_URL", "http://localhost:4000");
    private static final String MODELE = env("LITELLM_MODEL", "analyse-llm");
    private static final String CLE = env("LITELLM_KEY", "");

    private static final String PROMPT_SYSTEME = """
            Tu analyses des courriers et courriels reçus par une administration.
            Réponds UNIQUEMENT par un objet JSON avec les clés :
            "typeDemande" (une valeur parmi RECLAMATION, DEMANDE_INFORMATION, SIGNALEMENT, PRISE_RENDEZ_VOUS, AUTRE),
            "demandeur" (nom de l'expéditeur, chaîne vide si inconnu),
            "objet" (titre court de la demande),
            "resume" (résumé en une ou deux phrases).
            """;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    public Analyse analyser(String texte) {
        try {
            return appelerLiteLlm(texte);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "LiteLLM indisponible, repli par règles : {0}", e.toString());
            return repli(texte);
        }
    }

    private Analyse appelerLiteLlm(String texte) throws Exception {
        JsonObject corps = Json.createObjectBuilder()
                .add("model", MODELE)
                .add("temperature", 0)
                .add("response_format", Json.createObjectBuilder().add("type", "json_object"))
                .add("messages", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder().add("role", "system").add("content", PROMPT_SYSTEME))
                        .add(Json.createObjectBuilder().add("role", "user").add("content", texte)))
                .build();

        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(URL + "/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps.toString()));
        if (!CLE.isBlank()) {
            req.header("Authorization", "Bearer " + CLE);
        }

        HttpResponse<String> rep = client.send(req.build(), HttpResponse.BodyHandlers.ofString());
        if (rep.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + rep.statusCode());
        }

        String contenu;
        try (JsonReader r = Json.createReader(new StringReader(rep.body()))) {
            contenu = r.readObject().getJsonArray("choices").getJsonObject(0)
                    .getJsonObject("message").getString("content");
        }
        try (JsonReader r = Json.createReader(new StringReader(contenu))) {
            JsonObject j = r.readObject();
            Analyse a = new Analyse();
            a.typeDemande = lireType(j.getString("typeDemande", "AUTRE"));
            a.demandeur = j.getString("demandeur", "");
            a.objet = j.getString("objet", "");
            a.resume = j.getString("resume", "");
            a.source = "LLM";
            return a;
        }
    }

    private Analyse repli(String texte) {
        String t = texte.toLowerCase();
        Analyse a = new Analyse();
        if (t.contains("rendez-vous") || t.contains("rdv")) a.typeDemande = TypeDemande.PRISE_RENDEZ_VOUS;
        else if (t.contains("réclamation") || t.contains("plainte") || t.contains("mécontent")) a.typeDemande = TypeDemande.RECLAMATION;
        else if (t.contains("signal")) a.typeDemande = TypeDemande.SIGNALEMENT;
        else if (t.contains("renseignement") || t.contains("information")) a.typeDemande = TypeDemande.DEMANDE_INFORMATION;
        else a.typeDemande = TypeDemande.AUTRE;
        a.demandeur = "";
        a.objet = texte.lines().findFirst().orElse("").strip();
        a.resume = "";
        a.source = "REGLES";
        return a;
    }

    private static TypeDemande lireType(String valeur) {
        try {
            return TypeDemande.valueOf(valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return TypeDemande.AUTRE;
        }
    }

    private static String env(String nom, String defaut) {
        String v = System.getenv(nom);
        return (v == null || v.isBlank()) ? defaut : v;
    }
}
