import { screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';

import { fetchCatalog } from '@/config/api/catalogApi';
import { CatalogsPage } from '@/pages/CatalogsPage/CatalogsPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/catalogApi', () => ({
  fetchCatalog: vi.fn(),
  createCatalogItem: vi.fn(),
  renameCatalogItem: vi.fn(),
  setCatalogItemActive: vi.fn(),
}));

describe('<CatalogsPage>', () => {
  it('un titolo per la pagina e una sezione per catalogo', async () => {
    vi.mocked(fetchCatalog).mockImplementation((kind) =>
      Promise.resolve(
        kind === 'projects'
          ? [
              { id: 'P1', code: 'GOL', name: 'GOL', active: true },
              { id: 'P2', code: 'POLIS', name: 'POLIS', active: false },
            ]
          : kind === 'zones'
            ? [{ id: 'Z1', code: 'NORD', name: 'Firenze Nord', active: true }]
            : kind === 'job-categories'
              ? [{ id: 'C1', code: 'MAGAZZINIERE', name: 'Magazziniere', active: true }]
              : kind === 'internship-types'
                ? [{ id: 'T1', code: 'CURRICULARE', name: 'Curriculare', active: true }]
                : kind === 'hiring-formulas'
                  ? [
                      { id: 'F1', code: 'TEMPO_INDETERMINATO', name: 'Tempo indeterminato', active: true },
                      { id: 'F2', code: 'CONTRATTO_A_CHIAMATA', name: 'Contratto a chiamata', active: true },
                    ]
                  : [
                      {
                        id: 'M1',
                        code: 'AZIENDA_SENZA_RISORSE',
                        name: 'L’azienda non ha risorse',
                        active: true,
                      },
                    ],
      ),
    );
    renderWithProviders(
      <main>
        <CatalogsPage />
      </main>,
    );

    expect(screen.getByRole('heading', { level: 1, name: 'Cataloghi' })).toBeInTheDocument();
    // progetti (US-102), per primi
    expect(await screen.findByRole('table', { name: 'Progetti: 2 voci' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Aggiungi progetto' })).toBeInTheDocument();
    expect(screen.getAllByRole('heading', { level: 2 })[0]).toHaveTextContent('Progetti');
    // subito dopo, segnalazioni e tutoraggio per progetto (US-1401)
    expect(screen.getAllByRole('heading', { level: 2 })[1]).toHaveTextContent('Funzionalità dei progetti');
    // poi le tipologie di incontro e quelle di ogni progetto (US-1402)
    expect(screen.getAllByRole('heading', { level: 2 })[2]).toHaveTextContent('Tipologie di incontro');
    expect(screen.getAllByRole('heading', { level: 2 })[3]).toHaveTextContent(
      'Tipologie di incontro per progetto',
    );
    expect(fetchCatalog).toHaveBeenCalledWith('meeting-types');
    expect(screen.getByRole('button', { name: 'Aggiungi tipologia di incontro' })).toBeInTheDocument();
    expect(await screen.findByRole('table', { name: 'Zone: 1 voce' })).toBeInTheDocument();
    expect(await screen.findByRole('table', { name: 'Tipologie di mansione: 1 voce' })).toBeInTheDocument();
    expect(fetchCatalog).toHaveBeenCalledWith('zones');
    expect(await screen.findByRole('table', { name: 'Tipi di tirocinio: 1 voce' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Aggiungi tipo' })).toBeInTheDocument();
    expect(fetchCatalog).toHaveBeenCalledWith('job-categories');
    expect(fetchCatalog).toHaveBeenCalledWith('internship-types');
    // report di restituzione (US-109)
    expect(await screen.findByRole('table', { name: 'Formule di assunzione: 2 voci' })).toBeInTheDocument();
    expect(
      await screen.findByRole('table', { name: 'Motivi della mancata assunzione: 1 voce' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Aggiungi formula' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Aggiungi motivo' })).toBeInTheDocument();
    // motivi di chiusura del tirocinio (US-1103)
    expect(fetchCatalog).toHaveBeenCalledWith('closure-reasons');
    expect(screen.getByRole('button', { name: 'Aggiungi motivo di chiusura' })).toBeInTheDocument();
    // categorie merceologiche delle aziende (US-509)
    expect(fetchCatalog).toHaveBeenCalledWith('business-categories');
    expect(screen.getByRole('button', { name: 'Aggiungi categoria' })).toBeInTheDocument();
    // ruoli dei referenti delle aziende (US-510)
    expect(fetchCatalog).toHaveBeenCalledWith('contact-roles');
    expect(screen.getByRole('button', { name: 'Aggiungi ruolo' })).toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
