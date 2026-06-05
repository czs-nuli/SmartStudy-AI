import json
from pathlib import Path
from threading import Lock
from typing import Dict, List

import faiss
import numpy as np
from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(title="SmartStudy AI Vector Service")

DATA_DIR = Path("/data")
INDEX_FILE = DATA_DIR / "faiss.index"
METADATA_FILE = DATA_DIR / "metadata.json"

lock = Lock()
index = None
id_mapping: List[int] = []
metadata: Dict[int, dict] = {}
vector_dimension = 0


class VectorItem(BaseModel):
    chunkId: int
    documentId: int
    userId: int
    chunkIndex: int
    embedding: List[float] = Field(min_length=1)


class UpsertRequest(BaseModel):
    vectors: List[VectorItem]


class SearchRequest(BaseModel):
    userId: int
    embedding: List[float] = Field(min_length=1)
    topK: int = 5


class DeleteRequest(BaseModel):
    documentId: int | None = None
    userId: int | None = None
    chunkIds: List[int] = []


def normalize(vectors: np.ndarray) -> np.ndarray:
    faiss.normalize_L2(vectors)
    return vectors


def persist():
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    METADATA_FILE.write_text(json.dumps(list(metadata.values()), ensure_ascii=False), encoding="utf-8")
    if index is not None:
        faiss.write_index(index, str(INDEX_FILE))
    elif INDEX_FILE.exists():
        INDEX_FILE.unlink()


def load_persisted_data():
    global metadata
    if not METADATA_FILE.exists():
        return
    items = json.loads(METADATA_FILE.read_text(encoding="utf-8"))
    metadata = {int(item["chunkId"]): item for item in items}
    rebuild_index(persist_after=False)


def rebuild_index(persist_after: bool = True):
    global index, id_mapping, vector_dimension
    items = list(metadata.values())
    if not items:
        index = None
        id_mapping = []
        vector_dimension = 0
        if persist_after:
            persist()
        return
    vector_dimension = len(items[0]["embedding"])
    vectors = np.array([item["embedding"] for item in items], dtype="float32")
    normalize(vectors)
    new_index = faiss.IndexFlatIP(vector_dimension)
    new_index.add(vectors)
    index = new_index
    id_mapping = [item["chunkId"] for item in items]
    if persist_after:
        persist()


@app.on_event("startup")
def startup():
    with lock:
        load_persisted_data()


@app.get("/health")
def health():
    with lock:
        return {
            "status": "ok",
            "vectorCount": len(metadata),
            "dimension": vector_dimension,
            "indexed": index is not None,
            "persisted": METADATA_FILE.exists(),
        }


@app.post("/upsert")
def upsert(request: UpsertRequest):
    with lock:
        for item in request.vectors:
            metadata[item.chunkId] = {
                "chunkId": item.chunkId,
                "documentId": item.documentId,
                "userId": item.userId,
                "chunkIndex": item.chunkIndex,
                "embedding": item.embedding,
            }
        rebuild_index()
        return {"success": True, "vectorCount": len(metadata)}


@app.post("/search")
def search(request: SearchRequest):
    with lock:
        if index is None or not id_mapping:
            return {"chunks": []}
        query = np.array([request.embedding], dtype="float32")
        if query.shape[1] != vector_dimension:
            return {"chunks": []}
        normalize(query)
        top_k = min(max(request.topK * 5, request.topK), len(id_mapping))
        scores, positions = index.search(query, top_k)
        chunks = []
        for score, position in zip(scores[0], positions[0]):
            if position < 0 or position >= len(id_mapping):
                continue
            chunk_id = id_mapping[position]
            item = metadata.get(chunk_id)
            if not item or item["userId"] != request.userId:
                continue
            chunks.append({
                "chunkId": item["chunkId"],
                "documentId": item["documentId"],
                "userId": item["userId"],
                "chunkIndex": item["chunkIndex"],
                "score": float(score),
            })
            if len(chunks) >= request.topK:
                break
        return {"chunks": chunks}


@app.post("/delete")
def delete(request: DeleteRequest):
    with lock:
        chunk_ids = set(request.chunkIds)
        for chunk_id, item in list(metadata.items()):
            matched_chunk = chunk_id in chunk_ids if chunk_ids else False
            matched_document = request.documentId is not None and item["documentId"] == request.documentId
            matched_user = request.userId is not None and item["userId"] == request.userId
            if matched_chunk or (matched_document and (request.userId is None or matched_user)):
                metadata.pop(chunk_id, None)
        rebuild_index()
        return {"success": True, "vectorCount": len(metadata)}


@app.post("/rebuild")
def rebuild():
    with lock:
        rebuild_index()
        return {"success": True, "vectorCount": len(metadata)}
