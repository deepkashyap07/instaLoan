from decimal import Decimal, InvalidOperation

from fastapi import APIRouter, HTTPException, Request

from app.services.risk_service import analyze_risk
from app.schemas.risk_schema import RiskAnalysisRequest, RiskAnalysisResponse

router = APIRouter()


@router.post("/analyze", response_model=RiskAnalysisResponse)
async def analyze_loan_risk(request: Request):
    payload = await request.json()

    try:
        risk_request = RiskAnalysisRequest(
            amount=Decimal(str(payload.get("amount"))),
            monthlyIncome=Decimal(str(payload.get("monthlyIncome", payload.get("monthly_income")))),
            purpose=str(payload.get("purpose", "")),
            employmentType=str(payload.get("employmentType", payload.get("employment_type", ""))),
            creditScore=int(payload.get("creditScore", payload.get("credit_score"))),
        )
    except (InvalidOperation, TypeError, ValueError) as exc:
        raise HTTPException(status_code=422, detail="Invalid risk analysis payload") from exc

    return analyze_risk(risk_request)
