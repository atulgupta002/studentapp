from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pymongo import MongoClient
from datetime import datetime

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["GET"],
    allow_headers=["*"],
)

client = MongoClient("mongodb://localhost:27017")
db = client["studentapp"]


def serialize(doc: dict) -> dict:
    doc["_id"] = str(doc["_id"])
    for field in ("publishedAt", "createdAt"):
        if isinstance(doc.get(field), datetime):
            doc[field] = doc[field].strftime("%Y-%m-%dT%H:%M:%S")
    return doc


@app.get("/news")
def get_news():
    news = list(db.news.find().sort("publishedAt", -1))
    return [serialize(item) for item in news]


@app.get("/timelines")
def get_timelines():
    timelines = list(db.timelines.find().sort("createdAt", -1))
    return [serialize(item) for item in timelines]


@app.get("/usa")
def get_usa_tip():
    tip = db.usa.find_one(sort=[("publishedAt", -1)])
    return serialize(tip) if tip else {}


@app.get("/resources")
def get_resources():
    categories = list(db.resources.find().sort("order", 1))
    return [serialize(item) for item in categories]
