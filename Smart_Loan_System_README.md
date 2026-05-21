
# AI-Powered Smart Loan Approval System

## Overview

AI-Powered Smart Loan Approval System is a full-stack microservice-style application that automates the loan approval process using Artificial Intelligence.

The platform allows users to:
- Register and login
- Apply for loans
- Upload documents
- Receive AI-generated risk analysis
- Track loan application status

Administrators can:
- Review loan applications
- Analyze risk scores
- Approve or reject loans
- Monitor application history

---

# Tech Stack

## Frontend
- ReactJS
- Tailwind CSS
- Redux Toolkit
- React Router
- Axios

## Backend
### Spring Boot
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data MongoDB

### Python AI Service
- FastAPI
- OpenRouter API
- AI Risk Analysis

## Database
- MongoDB Atlas

---

# Simplified Architecture

```text
React Frontend
       ↓
Spring Boot Backend
       ↓
FastAPI AI Service
       ↓
OpenRouter AI
       ↓
MongoDB Atlas
```

---

# Features

## User Features
- Registration & Login
- JWT Authentication
- Apply for Loans
- Upload Documents
- Track Loan Status

## Admin Features
- Review Applications
- Approve / Reject Loans
- View Risk Scores

## AI Features
- Risk Assessment
- Fraud Detection
- Eligibility Prediction
- AI Recommendation Summary

---

# Project Structure

```text
smart-loan-system/
│
├── frontend/
├── backend/
├── ai-service/
└── README.md
```

---

# Frontend Structure

```text
frontend/
│
├── src/
│   ├── components/
│   ├── pages/
│   ├── redux/
│   ├── services/
│   ├── routes/
│   └── App.jsx
```

---

# Backend Structure

```text
backend/
│
├── controller/
├── service/
├── repository/
├── entity/
├── security/
└── config/
```

---

# AI Service Structure

```text
ai-service/
│
├── app/
│   ├── routes/
│   ├── services/
│   ├── ai/
│   └── main.py
```

---

# Development Steps

## 1. Frontend Setup

```bash
npm install
npm run dev
```

---

## 2. Backend Setup

```bash
mvn spring-boot:run
```

---

## 3. AI Service Setup

```bash
pip install -r requirements.txt

uvicorn app.main:app --reload
```

---

# Deployment Guide

## Frontend
Deploy on:
- Vercel

## Backend
Deploy on:
- Render

## AI Service
Deploy on:
- Render

## Database
Use:
- MongoDB Atlas

---

# Deployment Architecture

```text
Frontend  → Vercel
Backend   → Render
AI Service → Render
Database  → MongoDB Atlas
```

---

# Environment Variables

## Backend

```env
JWT_SECRET=secret

MONGO_URI=your_mongodb_uri

AI_SERVICE_URL=https://your-ai-service.onrender.com
```

---

## AI Service

```env
OPENROUTER_API_KEY=your_api_key
```

---

# Development Tips

- Build MVP first
- Keep architecture simple
- Use mock AI responses initially
- Deploy early to catch issues
- Avoid overengineering

---

# Future Enhancements

- OCR Integration
- Email Notifications
- Analytics Dashboard
- Docker Deployment
- AI Chat Assistant

---

# Disclaimer

This project is developed for educational purposes only.
