"""Tiny sample app used to validate the deploy pipeline in Milestone 1."""
import os
from fastapi import FastAPI

app = FastAPI(title="hello-python")


@app.get("/")
def root():
    return {
        "message": "Hello from Forge 👋",
        "app": "hello-python",
        "version": os.environ.get("APP_VERSION", "dev"),
    }


@app.get("/healthz")
def healthz():
    return {"status": "ok"}
