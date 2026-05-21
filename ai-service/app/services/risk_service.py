from decimal import Decimal

from app.schemas.risk_schema import RiskAnalysisRequest, RiskAnalysisResponse


def analyze_risk(request: RiskAnalysisRequest) -> RiskAnalysisResponse:
    income_ratio = request.amount / max(request.monthlyIncome, Decimal("1"))
    risk_factors = []

    if income_ratio <= Decimal("6"):
        risk_score = 25
        risk_level = "LOW"
        recommendation = "Applicant looks eligible for automated approval."
        risk_factors.append("Loan amount is within 6 months of declared income.")
    elif income_ratio <= Decimal("12"):
        risk_score = 60
        risk_level = "MEDIUM"
        recommendation = "Manual review recommended before approval."
        risk_factors.append("Loan amount is between 6 and 12 months of declared income.")
    else:
        risk_score = 85
        risk_level = "HIGH"
        recommendation = "High risk application. Rejection or strict review recommended."
        risk_factors.append("Loan amount is more than 12 months of declared income.")

    if request.employmentType.upper() not in {"SALARIED", "SELF_EMPLOYED", "BUSINESS"}:
        risk_score = min(risk_score + 10, 100)
        risk_factors.append("Employment type needs manual verification.")
    else:
        risk_factors.append("Employment type is in an accepted category.")

    if request.creditScore < 600:
        risk_score = min(risk_score + 20, 100)
        risk_factors.append("Credit score is below 600.")
    elif request.creditScore < 700:
        risk_score = min(risk_score + 10, 100)
        risk_factors.append("Credit score is between 600 and 699.")
    elif request.creditScore >= 780:
        risk_score = max(risk_score - 8, 0)
        risk_factors.append("Credit score is strong at 780 or above.")
    else:
        risk_factors.append("Credit score is in a moderate approval range.")

    if risk_score < 40:
        risk_level = "LOW"
    elif risk_score < 75:
        risk_level = "MEDIUM"
    else:
        risk_level = "HIGH"

    return RiskAnalysisResponse(
        riskScore=risk_score,
        riskLevel=risk_level,
        recommendation=recommendation,
        riskFactors=risk_factors,
    )
