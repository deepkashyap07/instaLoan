# InstaLoan Frontend

React + Vite client for borrower loan applications, document uploads, notifications, and admin review.

## Requirements

- Node.js 20 or newer
- npm
- Backend running on port `8080`

If Node was installed with `nvm`, load it first:

```bash
export PATH=$HOME/.nvm/versions/node/v26.2.0/bin:$PATH
```

## Setup

1. Open this service folder:

```bash
cd frontend
```

2. Install dependencies:

```bash
npm install
```

3. Optional: configure the backend URL:

```bash
export VITE_API_URL="http://localhost:8080"
```

If `VITE_API_URL` is not set, the app uses `http://localhost:8080`.

4. Start the development server:

```bash
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

## Useful Commands

Build production assets:

```bash
npm run build
```

Preview production build:

```bash
npm run preview
```

## Deployment

For Vercel, use:

```text
Framework Preset: Vite
Root Directory: frontend
Build Command: npm run build
Output Directory: dist
```

Set environment variable:

```env
VITE_API_URL=https://your-backend.onrender.com
```

The `vercel.json` file keeps React Router pages working after browser refresh.

## Login Flow

1. Register a borrower from `/register`, or use an existing borrower account.
2. Admin user is seeded by the backend from `ADMIN_EMAIL` and `ADMIN_PASSWORD`.
3. Borrowers can apply for loans, upload documents, and view notifications.
4. Admins can review loans, open documents, and approve or reject applications.

## Notes

- `node_modules/` and `dist/` are ignored by Git.
- Restart the dev server after changing `VITE_API_URL`.
