# InstaLoan

InstaLoan is a full-stack loan approval system with a React frontend, Spring Boot backend, FastAPI risk service, MongoDB storage, JWT authentication, document uploads, admin review, and in-app notifications.

## Services

```text
instaloan/
├── frontend/    React + Vite client
├── backend/     Spring Boot REST API
└── ai-service/  FastAPI loan risk service
```

## Features

- Borrower registration and login
- JWT-based authentication
- Loan application with KYC details
- Rule-based AI risk score, risk level, recommendation, and risk factors
- Document upload and download
- Admin loan review with approve/reject flow
- Loan status timeline
- In-app notifications
- Admin search, filters, pagination, and sorting

## Requirements

Install these before running the project:

- Java 21
- Node.js 20 or newer
- npm
- Python 3.12
- MongoDB Atlas account or local MongoDB

## Fresh Clone Setup

Clone the repository:

```bash
git clone <your-repository-url>
cd instaloan
```

Run the services in this order:

1. AI service
2. Backend
3. Frontend

## 1. AI Service Setup

Open a terminal:

```bash
cd ai-service
python3.12 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

The AI service runs at:

```text
http://localhost:8000
```

If your system does not have `python3.12`, install Python 3.12 first or use `pyenv`.

## 2. Backend Setup

Open a second terminal:

```bash
cd backend
```

Set required environment variables:

```bash
export MONGODB_URI="your-mongodb-uri"
export JWT_SECRET="change-this-to-a-long-random-secret"
export AI_SERVICE_URL="http://localhost:8000"
```

Optional admin seed values:

```bash
export ADMIN_NAME="InstaLoan Admin"
export ADMIN_EMAIL="admin@instaloan.local"
export ADMIN_PASSWORD="change-this-password"
```

Start the backend:

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

## 3. Frontend Setup

Open a third terminal:

```bash
cd frontend
npm install
```

If Node was installed with `nvm` and VS Code cannot find `node`, run:

```bash
export PATH=$HOME/.nvm/versions/node/v26.2.0/bin:$PATH
```

Start the frontend:

```bash
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

## Default Login Flow

Create a borrower account from:

```text
http://localhost:5173/register
```

Admin login is created by the backend seed values:

```text
Email: admin@instaloan.local
Password: value of ADMIN_PASSWORD
```

If you do not set `ADMIN_PASSWORD`, the development fallback is `admin123`. Change it before deployment.

## Useful Commands

Backend compile:

```bash
cd backend
./mvnw -DskipTests compile
```

Frontend build:

```bash
cd frontend
npm run build
```

AI syntax check:

```bash
cd ai-service
source .venv/bin/activate
python -m compileall app
```

## Environment Variables

Backend:

```env
MONGODB_URI=your-mongodb-uri
JWT_SECRET=your-long-random-secret
JWT_EXPIRATION_MS=86400000
AI_SERVICE_URL=http://localhost:8000
ADMIN_NAME=InstaLoan Admin
ADMIN_EMAIL=admin@instaloan.local
ADMIN_PASSWORD=change-this-password
FILE_UPLOAD_DIR=uploads
```

Frontend:

```env
VITE_API_URL=http://localhost:8080
```

## GitHub Notes

Do not commit:

- `frontend/node_modules/`
- `frontend/dist/`
- `ai-service/.venv/`
- `backend/target/`
- `backend/uploads/`
- real `.env` files
- real database credentials
- real JWT secrets

Before pushing:

```bash
git status
git add .
git status
git commit -m "Initial InstaLoan project"
git remote add origin <your-repository-url>
git push -u origin main
```

Check `git status` carefully before committing. Generated folders and secrets should not appear in the staged files.

## Free Deployment: Vercel + Render + MongoDB Atlas

Recommended free demo deployment:

```text
Frontend   -> Vercel
Backend    -> Render Web Service
AI Service -> Render Web Service
Database   -> MongoDB Atlas M0
```

Deploy in this order:

1. MongoDB Atlas
2. AI service on Render
3. Backend on Render
4. Frontend on Vercel

### 1. MongoDB Atlas

Create a free M0 cluster in MongoDB Atlas.

In Atlas Network Access, add:

```text
0.0.0.0/0
```

For a demo this is easiest. For production, restrict access more carefully.

Copy your MongoDB connection URI. You will use it as:

```env
MONGODB_URI=mongodb+srv://...
```

### 2. AI Service on Render

Create a new Render Web Service from your GitHub repo.

Use these settings:

```text
Root Directory: ai-service
Build Command: pip install -r requirements.txt
Start Command: uvicorn app.main:app --host 0.0.0.0 --port $PORT
```

Set this environment variable if Render does not pick up `ai-service/.python-version`:

```env
PYTHON_VERSION=3.12.7
```

After deploy, copy the service URL:

```text
https://your-ai-service.onrender.com
```

### 3. Backend on Render

Create another Render Web Service from the same GitHub repo.

Use these settings:

```text
Root Directory: backend
Build Command: ./mvnw -DskipTests package
Start Command: java -jar target/backend-0.0.1-SNAPSHOT.jar
```

Set these Render environment variables:

```env
JAVA_VERSION=21
MONGODB_URI=mongodb+srv://...
JWT_SECRET=use-a-long-random-secret
AI_SERVICE_URL=https://your-ai-service.onrender.com
FRONTEND_URL=https://your-vercel-app.vercel.app
ADMIN_EMAIL=admin@instaloan.local
ADMIN_PASSWORD=use-a-strong-password
```

After deploy, copy the backend URL:

```text
https://your-backend.onrender.com
```

### 4. Frontend on Vercel

Import the same GitHub repo into Vercel.

Use these settings:

```text
Framework Preset: Vite
Root Directory: frontend
Build Command: npm run build
Output Directory: dist
```

Set this Vercel environment variable:

```env
VITE_API_URL=https://your-backend.onrender.com
```

Deploy. After Vercel gives you a URL, copy it and update the Render backend environment variable:

```env
FRONTEND_URL=https://your-vercel-app.vercel.app
```

Redeploy the backend after changing `FRONTEND_URL`.

### Free Tier Limits

- Render free web services can sleep after inactivity, so the first request may be slow.
- Render file storage is ephemeral unless you attach persistent storage.
- Uploaded documents are currently saved by the backend filesystem, so they may disappear after redeploy/restart on free hosting.
- MongoDB Atlas M0 is fine for demos and small projects.

Detailed service-specific setup is also available in:

- `backend/README.md`
- `frontend/README.md`
- `ai-service/README.md`
