# HR Recruitment AI: Résumé Classification and Candidate Surveys

Two components of an **AI-assisted recruitment workflow** for a manufacturing company (the fictional *Contoso*):

1. **`hr-function-classification-rules`.** An Azure Function that reads a structured résumé and uses **Azure OpenAI in two stages** to decide which open role the candidate fits: production operator, sales executive, logistics assistant, or not classified. It returns an explanation and saves the result to Cosmos DB.
2. **`recruitment-surveys-webapp`.** A **Spring Boot** web app where pre-selected candidates complete a screening survey: personal situation, education, work availability and relationship with the company. The answers are stored next to the classification results.

> **Note:** this is an anonymized portfolio version of a real project. Company names, resource names, identifiers and credentials were replaced with fictitious values.

---

## Highlights

- **Two-stage LLM classification for explainable decisions:**
  - **Stage 1 (verification).** The model checks each role's requirements (age, nationality, education level, related training, experience) and returns **booleans only**.
  - **Stage 2 (decision).** A second prompt turns those booleans into a final label and a short explanation, with strict JSON output and a fixed set of labels that the code validates.
- **Business rules in the prompts, not in code.** The rules for each role (degree keywords, accepted job titles, machinery experience, minimum months) live in versioned prompt files that HR can review.
- **Robust inference:**
  - Retries with backoff.
  - JSON validation of the model output.
  - Configurable prompt padding (`ExpandPrompt`) up to a target size (`PROMPT_TARGET_CHARS`).
- **Serverless and stateless.** An HTTP-triggered Azure Function (`GET /api/ClassifyFile?cosmos_file_id=…`) reads the résumé from Cosmos DB and writes the classification back.
- **Candidate-facing survey app:**
  - Server-rendered Thymeleaf pages with conditional fragments (children, studies, work, endowment, terms).
  - i18n message bundles.
  - Spring Data repositories on Azure Cosmos DB.
  - A recruiter view that lists candidates.

---

## Architecture

```mermaid
flowchart LR
    R[Résumé already parsed<br/>to structured JSON] --> C[(Cosmos DB<br/>résumés)]

    subgraph Func["hr-function-classification-rules (Azure Functions · Python)"]
        H[HTTP trigger<br/>ClassifyFile]
        S1[Stage 1 prompt<br/>requirement checks → booleans]
        S2[Stage 2 prompt<br/>final label + explanation]
        V[Validate labels & JSON]
    end

    AOAI[(Azure OpenAI)]
    OUT[(Cosmos DB<br/>classifications)]

    subgraph Web["recruitment-surveys-webapp (Spring Boot · Thymeleaf)"]
        SV[Survey form<br/>/?id=candidate]
        LST[Recruiter list<br/>/getUsers]
    end

    C --> H --> S1 --> S2 --> V --> OUT
    S1 & S2 <--> AOAI
    Cand((Candidate)) --> SV --> OUT
    OUT --> LST
```

---

## Components

| Folder | What it does | Main tech |
|---|---|---|
| [`hr-function-classification-rules`](./hr-function-classification-rules) | Two-stage résumé classification against the role requirements. Prompts in `data/` | Python, Azure Functions, Azure OpenAI, Cosmos DB |
| [`recruitment-surveys-webapp`](./recruitment-surveys-webapp) | Candidate screening survey and recruiter list | Java 21, Spring Boot 3.5, Thymeleaf, Spring Data Cosmos DB |

---

## Tech stack

Azure Functions (Python), Azure OpenAI, Azure Cosmos DB, Java 21, Spring Boot 3.5, Thymeleaf, Maven and Lombok.

---

## Getting started

### Classification function

```bash
cd hr-function-classification-rules
python -m venv .venv && source .venv/bin/activate   # Windows: .venv\Scripts\activate
pip install -r requirements.txt
func start
```

Configure these application settings in `local.settings.json`, which is not committed:

| Setting | Purpose |
|---|---|
| `AZURE_OPENAI_ENDPOINT`, `AZURE_OPENAI_KEY`, `AZURE_OPENAI_DEPLOYMENT` | Model access |
| `AZURE_OPENAI_PROMPT_1`, `AZURE_OPENAI_PROMPT_2` | Paths to the stage 1 and stage 2 prompts (`data/system_prompt_1.txt`, `data/system_prompt_2.txt`) |
| `COSMOS_ENDPOINT`, `COSMOS_KEY`, `COSMOS_DATABASE_NAME` | Résumé input and classification output |
| `PROMPT_TARGET_CHARS` | Optional target size for prompt padding (default 100000) |

Then call it:

```bash
curl "http://localhost:7071/api/ClassifyFile?cosmos_file_id=<resume-id>"
```

### Survey web app

Requires **JDK 21**.

```bash
cd recruitment-surveys-webapp
./mvnw spring-boot:run
```

Set the Cosmos DB connection in `src/main/resources/application.properties`, preferably through environment variables. Open `http://localhost:8080/?id=<candidate-id>`. If your IDE doesn't compile the Lombok annotations, see the [app's readme](./recruitment-surveys-webapp/readme.md).

---

## Notes

- Role labels (for example `OPERADOR DE PRODUCCIÓN`), JSON keys and the keywords matched in the résumés stay in Spanish on purpose. The résumés are in Spanish, and the code compares these values exactly.
- Survey form values (`value="Si"`, etc.) are Spanish literals stored in the database. Only the visible text was translated.
