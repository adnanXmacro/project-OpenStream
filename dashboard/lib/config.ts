// Single source of truth for the backend address.
// Change it with NEXT_PUBLIC_API_BASE_URL (see .env.example) - no code edits needed.
export const API_BASE_URL = (
  process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8000'
).replace(/\/+$/, '');
