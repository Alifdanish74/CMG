# McDonald's Cooking Bot Frontend

This project implements the frontend React dashboard for the McDonald's automated cooking bot simulator. It uses Vite, React, TypeScript, and Tailwind CSS (v4) to create a clean and responsive UI.

## Requirements
- Node.js (v18+)
- Backend running on `http://localhost:8080`

## Installation and Setup

1. **Install dependencies:**
   ```bash
   npm install
   ```

2. **Start the development server:**
   ```bash
   npm run dev
   ```
   The application will be available at `http://localhost:5173`.

## Architecture Details
- **API service layer:** Isolated endpoints connecting via Fetch API.
- **Frontend Architecture:** Clean, tiny components managing their own styling with Tailwind.
- **State Synchronization:** Simple 1000ms polling to the Spring backend.
