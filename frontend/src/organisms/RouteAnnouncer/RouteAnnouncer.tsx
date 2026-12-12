import { useEffect, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { useLocation, useMatches } from 'react-router';

import type { RouteHandle } from '@/config/routing/types';

/** Attesa massima dell'h1 di una pagina che carica i dati: poi il focus resta dov'è. */
const HEADING_WAIT_MS = 10_000;

/**
 * A ogni cambio route aggiorna il titolo del documento (WCAG 2.4.2) e sposta il focus sull'h1 della
 * nuova pagina, così che gli screen reader annuncino la navigazione. Al primo caricamento il focus
 * non viene spostato. Se la pagina mostra l'h1 solo dopo aver caricato i dati, il focus ci va appena
 * compare, purché nel frattempo non si sia spostato altrove (WCAG 2.4.3).
 */
export const RouteAnnouncer = () => {
  const { t } = useTranslation();
  const matches = useMatches();
  const location = useLocation();
  const isFirstRender = useRef(true);

  const titleKey = [...matches].reverse().find((match) => (match.handle as RouteHandle | undefined)?.titleKey)
    ?.handle as RouteHandle | undefined;

  useEffect(() => {
    const pageTitle = titleKey ? t(titleKey.titleKey) : null;
    document.title = pageTitle ? `${pageTitle} · ${t('app.name')}` : t('app.name');
  }, [titleKey, t]);

  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
      return;
    }
    const heading = document.querySelector<HTMLElement>('main h1');
    if (heading) {
      heading.focus();
      return;
    }
    // il focus è sul body (l'elemento premuto è sparito) o ancora sull'elemento che ha cambiato pagina
    const trigger = document.activeElement;
    const observer = new MutationObserver(() => {
      const late = document.querySelector<HTMLElement>('main h1');
      if (!late) return;
      observer.disconnect();
      const active = document.activeElement;
      if (!active || active === document.body || active === trigger) late.focus();
    });
    observer.observe(document.body, { childList: true, subtree: true });
    const timer = window.setTimeout(() => observer.disconnect(), HEADING_WAIT_MS);
    return () => {
      observer.disconnect();
      window.clearTimeout(timer);
    };
  }, [location.pathname]);

  return null;
};
