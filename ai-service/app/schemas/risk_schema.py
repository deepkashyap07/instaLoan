from decimal import Decimal
from typing import List

from pydantic import AliasChoices, BaseModel, ConfigDict, Field


class RiskAnalysisRequest(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    amount: Decimal = Field(gt=0)
    monthlyIncome: Decimal = Field(gt=0, validation_alias=AliasChoices("monthlyIncome", "monthly_income"))
    purpose: str
    employmentType: str = Field(validation_alias=AliasChoices("employmentType", "employment_type"))
    creditScore: int = Field(ge=300, le=900, validation_alias=AliasChoices("creditScore", "credit_score"))


class RiskAnalysisResponse(BaseModel):
    riskScore: int
    riskLevel: str
    recommendation: str
    riskFactors: List[str]
