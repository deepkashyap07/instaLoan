# InstaLoan AI Service

FastAPI service that analyzes loan risk for the Spring Boot backend.

The current implementation is rule-based. It calculates risk using:

- Loan amount
- Monthly income
- Employment type
- Credit score

It returns a risk score, risk level, recommendation, and risk factors.

## Requirements

- Python 3.12
- pip

## Setup

1. Open this service folder:

```bash
cd ai-service
```

2. Create a virtual environment:

```bash
python3.12 -m venv .venv
```

If `python3.12` is not available and you use `pyenv`:

```bash
pyenv install 3.12.7
pyenv local 3.12.7
python -m venv .venv
```

3. Activate the virtual environment:

```bash
source .venv/bin/activate
```

4. Install dependencies:

```bash
pip install -r requirements.txt
```

5. Start the service:

```bash
uvicorn app.main:app --reload --port 8000
```

The AI service runs at:

```text
http://localhost:8000
```

## Deployment

For Render, use:

```text
Root Directory: ai-service
Build Command: pip install -r requirements.txt
Start Command: uvicorn app.main:app --host 0.0.0.0 --port $PORT
```

If Render uses Python 3.14 and dependency installation fails, set this Render environment variable:

```env
PYTHON_VERSION=3.12.7
```

This service also includes `.python-version` with `3.12.7`.

## Test The API

```bash
curl -X POST http://localhost:8000/api/risk/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100000,
    "monthlyIncome": 40000,
    "purpose": "Education",
    "employmentType": "SALARIED",
    "creditScore": 760
  }'
```

Expected response shape:

```json
{
  "riskScore": 25,
  "riskLevel": "LOW",
  "recommendation": "Applicant looks eligible for automated approval.",
  "riskFactors": [
    "Loan amount is within 6 months of declared income.",
    "Employment type is in an accepted category.",
    "Credit score is in a moderate approval range."
  ]
}
```

## Notes

- `.venv/` and Python cache files are ignored by Git.
- Restart the Spring Boot backend if you change this service URL.
- The backend expects this service at `http://localhost:8000` unless `AI_SERVICE_URL` is changed.
