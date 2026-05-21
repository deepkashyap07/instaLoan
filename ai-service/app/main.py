from fastapi import FastAPI

from app.routes.risk_routes import router as risk_router

app = FastAPI(title="InstaLoan AI Service")

app.include_router(risk_router, prefix="/api/risk", tags=["Risk Analysis"])


@app.get("/health")
def health_check():
    return {"status": "ok"}
