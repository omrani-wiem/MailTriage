# MailTriage

Mini-application **Jakarta EE 10** déployée sur **WildFly** qui analyse un courrier ou un courriel
avec un LLM via **LiteLLM**, propose un type de demande avec des champs pré-remplis,
puis laisse l'agent valider et créer la demande.

## Architecture
- **JAX-RS** : `POST /api/analyse`, `POST /api/demandes`, `GET /api/demandes`
- **EJB** `@Stateless` + **JPA/Hibernate** (`persistence.xml`, datasource JTA de WildFly)
- **CDI** : `LlmService` appelle le proxy LiteLLM (API compatible OpenAI) ; repli par mots-clés si indisponible
- **Docker Compose** : WildFly + LiteLLM (qui route vers Ollama sur la machine hôte)

## Lancer
```bash
ollama pull qwen2.5:7b          # modèle utilisé par litellm/config.yaml
docker compose up --build
```
Puis ouvrir http://localhost:8080

LiteLLM est disponible sur http://localhost:4000 et utilise une clé de développement
configurée dans `docker-compose.yml`. Son port est limité à la machine locale.

## Passer à PostgreSQL (pour montrer le SQL)
Déclarer une datasource PostgreSQL dans WildFly (module JDBC + `standalone.xml` ou CLI)
et remplacer `java:jboss/datasources/ExampleDS` dans `persistence.xml`.

## Pistes d'extension
Upload de PDF/pièces jointes avec OCR avant l'analyse, authentification Elytron, tests Arquillian.
