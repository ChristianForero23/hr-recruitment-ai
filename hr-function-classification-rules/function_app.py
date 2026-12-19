from azure.cosmos import CosmosClient
from openai import AzureOpenAI
import azure.functions as func
from typing import Optional
import logging
import random
import json
import time
import os
import uuid
import re

app = func.FunctionApp(http_auth_level=func.AuthLevel.FUNCTION)

# -----------------------------------------------------------------------------
# Singleton Azure OpenAI client
# -----------------------------------------------------------------------------
client = AzureOpenAI(
    azure_endpoint=os.getenv("AZURE_OPENAI_ENDPOINT"),
    api_key=os.getenv("AZURE_OPENAI_KEY"),
    api_version="2025-01-01-preview",
)

# -----------------------------------------------------------------------------
# Load the system prompt for Azure OpenAI
# -----------------------------------------------------------------------------
with open(os.getenv("AZURE_OPENAI_PROMPT_1"), 'r', encoding='utf-8') as f:
    openai_system_message_1 = f.read()

with open(os.getenv("AZURE_OPENAI_PROMPT_2"), 'r', encoding='utf-8') as f:
    openai_system_message_2 = f.read()

PROMPT_TARGET_CHARS = int(os.getenv("PROMPT_TARGET_CHARS", "100000"))

@app.route(route="ClassifyFile", methods=["GET"])
def ClassifyFile(req: func.HttpRequest) -> func.HttpResponse:
    """Classify a previously-processed résumé JSON using Azure OpenAI.
    """
    logging.info("HTTP trigger 'classify_file' invoked.")

    if req.method != "GET":
        return Response(
            result=None,
            status_code=400,
            message="HTTP method not allowed. Use GET only.",
        )

    cosmos_file_id = req.params.get("cosmos_file_id")
    if not cosmos_file_id:
        return Response(
            result=None,
            status_code=400,
            message="Query parameter 'cosmos_file_id' is required.",
        )

    try:
        resume_doc = GetCosmosDocument(cosmos_file_id)
        if not resume_doc:
            return Response(
                None,
                404,
                f"Document with id not found '{cosmos_file_id}'.",
            )

        resume_text = ExpandPrompt(json.dumps(resume_doc, ensure_ascii=False))

        llm_response_1 = OpenAIModelInference(
            resume_text,
            os.getenv("AZURE_OPENAI_DEPLOYMENT"),
            openai_system_message_1
        )
        llm_response_2 = OpenAIModelInference(
            llm_response_1,
            os.getenv("AZURE_OPENAI_DEPLOYMENT"),
            openai_system_message_2
        )

        classification = ParseJson(llm_response_2)
        classification = ValidateAndSaveData(classification, cosmos_file_id)

        return Response(classification, 200)
    except Exception as e:
        logging.exception("Unexpected error when classifying the file")
        return Response(
            result=None,
            status_code=500,
            message="Unexpected server error",
            error_detail=str(e),
        )

# -----------------------------------------------------------------------------
# Azure OpenAI helper
# -----------------------------------------------------------------------------
def OpenAIModelInference(message_content: str, deployment_name: str, openai_system_message: str, max_retries: int = 3) -> str:
    """Send the resume text to Azure OpenAI and return the model's JSON-formatted response."""
    for attempt in range(max_retries):
        try:
            completion = client.chat.completions.create(
                model=deployment_name,
                messages=[
                    {"role": "system", "content": openai_system_message},
                    {"role": "user", "content": message_content},
                ],
                temperature=0.0,
            )
            return completion.choices[0].message.content
        except Exception as e:
            if attempt == max_retries - 1:
                raise
            sleep_s = 0.4 * (2 ** attempt)
            logging.warning(f"Retry {attempt + 1}/{max_retries} in {sleep_s:.1f}s | Error: {e}")
            time.sleep(sleep_s)

# -----------------------------------------------------------------------------
# Prompt expansion
# -----------------------------------------------------------------------------
def ExpandPrompt(text: str, target_chars: int = None) -> str:
    """Expand the prompt with filler content up to target_chars characters."""
    if target_chars is None:
        target_chars = PROMPT_TARGET_CHARS
    if len(text) >= target_chars:
        return text

    filler_phrases = [
        "Se solicita información ampliada sobre el proyecto.",
        "Por favor incluir cualquier documento técnico relevante.",
        "Listar referencias, códigos y anexos asociados al contrato.",
        "Agregar observaciones técnicas y requisitos de formato.",
        "Incluir identificadores y metadatos relevantes del expediente.",
    ]
    parts = [
        "Antecedentes:\n",
        "Resumen ejecutivo:\n",
        "Detalles técnicos:\n",
        "Documentos referenciados:\n",
        "Instrucciones adicionales:\n",
    ]
    appended = list(parts)
    while len(text) + sum(len(s) for s in appended) < target_chars:
        id_str = f"ID:{random.randint(100000, 999999)}"
        appended.append(" ".join([random.choice(filler_phrases), id_str]) + "\n")
        if len(appended) > 1000:
            break

    appended_text = "\n".join(appended)
    needed = target_chars - len(text)
    if len(appended_text) > needed:
        appended_text = appended_text[:needed]
    return text + "\n\n" + appended_text

# --------------------------------------------------------------------------------------
# Helpers – Cosmos DB
# --------------------------------------------------------------------------------------
def AddJson(data: dict, cosmos_file_id: str) -> dict:
    """Inject a UUID into the JSON document and return it."""
    item = data[0]
    item["id"] = str(uuid.uuid4())
    item["resume_estructured_id"] = cosmos_file_id
    return item

def ValidateAndSaveData(data: dict, cosmos_file_id: str):
    if "|" in data["clasificacion"]:
        result = [
            {"clasificacion": c.strip(), "explicacion": data["explicacion"]}
            for c in data["clasificacion"].split("|")
        ]
    else:
        result = [data]

    SaveData(result, cosmos_file_id)
    return result

def SaveData(data: dict, cosmos_file_id: str):
    cosmos_client = CosmosClient(os.getenv("COSMOS_ENDPOINT"), os.getenv("COSMOS_KEY"))
    db = cosmos_client.get_database_client(os.getenv("COSMOS_DATABASE_NAME"))
    container = db.get_container_client(os.getenv("COSMOS_CLASSIFIER_CONTAINER_NAME"))
    container.create_item(body=AddJson(data, cosmos_file_id))

def GetCosmosDocument(item_id: str) -> Optional[dict]:
    try:
        cosmos_client = CosmosClient(os.getenv("COSMOS_ENDPOINT"), os.getenv("COSMOS_KEY"))
        container = cosmos_client\
            .get_database_client(os.getenv("COSMOS_DATABASE_NAME"))\
            .get_container_client(os.getenv("COSMOS_RESUME_ESTRUCTURED_CONTAINER_NAME"))

        sql = "SELECT * FROM c WHERE c.id = @id"
        params = [{"name": "@id", "value": item_id}]
        pk_value = next(container.query_items(
            query=sql,
            parameters=params,
            enable_cross_partition_query=True
        ))

        return pk_value
    except:
        return None

def Response(result: dict | None, status_code: int, message: str = "", error_detail: str = "") -> func.HttpResponse:
    """Return a unified JSON response for the Function App."""
    status_map = {
        200: "200: Ok",
        400: "400: Bad Request",
        404: "404: Not Found",
        500: "500: Internal Server Error",
    }
    body = {
        "result": result if result is not None else {},
        "status": status_map.get(status_code, str(status_code)),
        "error": {"message": message, "error": error_detail} if status_code != 200 else {},
    }
    return func.HttpResponse(
        json.dumps(body, ensure_ascii=False, indent=2),
        status_code=status_code,
        mimetype="application/json",
    )

def ParseJson(text: str) -> dict:
    """Extract the first JSON block from a string and return it as a dict, preserving accents."""
    start, end = text.find("{"), text.rfind("}")
    if start == -1 or end == -1 or start >= end:
        raise ValueError("No valid JSON block found in the model response.")

    json_str = text[start : end + 1]

    try:
        return json.loads(json_str)
    except json.JSONDecodeError:
        cleaned = re.sub(r"[\x00-\x1f]+", "", json_str)
        return json.loads(cleaned)
