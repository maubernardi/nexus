import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

import '@/i18n';
import '@/index.css';
import { App } from '@/App';
import { canStartAuth, initAuth } from '@/config/auth/authService';
import { OfflineStartPage } from '@/pages/OfflineStartPage/OfflineStartPage';

const root = document.getElementById('root');
if (!root) {
  throw new Error('Elemento #root mancante');
}

// US-1301: senza rete l'accesso porterebbe all'errore del browser; la pagina «Sei offline» riparte quando torna la rete
if (canStartAuth()) {
  await initAuth();
  createRoot(root).render(
    <StrictMode>
      <App />
    </StrictMode>,
  );
} else {
  createRoot(root).render(
    <StrictMode>
      <OfflineStartPage />
    </StrictMode>,
  );
}
