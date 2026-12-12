import { useEffect, useState } from 'react';
import { act, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter, Link, Outlet, RouterProvider } from 'react-router';
import { describe, expect, it } from 'vitest';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { RouteAnnouncer } from '@/organisms/RouteAnnouncer/RouteAnnouncer';

const Layout = () => (
  <>
    <RouteAnnouncer />
    <nav>
      <Link to="/scheda">Scheda</Link>
    </nav>
    <main>
      <Outlet />
    </main>
  </>
);

/** Pagina che mostra l'h1 solo dopo aver «caricato» i dati, come la scheda del beneficiario. */
const LatePage = () => {
  const [ready, setReady] = useState(false);
  useEffect(() => {
    const timer = window.setTimeout(() => setReady(true), 50);
    return () => window.clearTimeout(timer);
  }, []);
  return (
    <>
      <button type="button">Altro</button>
      {ready ? <PageHeading>Scheda</PageHeading> : <p>Caricamento…</p>}
    </>
  );
};

const HomePage = () => {
  const [gone, setGone] = useState(false);
  return gone ? null : (
    <>
      <PageHeading>Home</PageHeading>
      <Link to="/scheda" onClick={() => setGone(true)}>
        Apri la scheda
      </Link>
    </>
  );
};

const renderApp = () => {
  const router = createMemoryRouter(
    [
      {
        element: <Layout />,
        children: [
          { path: '/', element: <HomePage /> },
          { path: '/scheda', element: <LatePage /> },
        ],
      },
    ],
    { initialEntries: ['/'] },
  );
  render(<RouterProvider router={router} />);
  return router;
};

describe('RouteAnnouncer', () => {
  it("porta il focus sull'h1 che compare dopo il caricamento (elemento premuto sparito)", async () => {
    renderApp();
    await userEvent.click(screen.getByRole('link', { name: 'Apri la scheda' }));

    const heading = await screen.findByRole('heading', { level: 1, name: 'Scheda' });
    await waitFor(() => expect(heading).toHaveFocus());
  });

  it("porta il focus sull'h1 anche se è rimasto sul collegamento del menu", async () => {
    renderApp();
    const menuLink = screen.getByRole('navigation').querySelector('a') as HTMLAnchorElement;
    await userEvent.click(menuLink);
    expect(menuLink).toHaveFocus();

    const heading = await screen.findByRole('heading', { level: 1, name: 'Scheda' });
    await waitFor(() => expect(heading).toHaveFocus());
  });

  it('non sposta il focus se nel frattempo è andato altrove', async () => {
    const router = renderApp();
    await act(() => router.navigate('/scheda'));
    const other = screen.getByRole('button', { name: 'Altro' });
    act(() => other.focus());

    await screen.findByRole('heading', { level: 1, name: 'Scheda' });
    expect(other).toHaveFocus();
  });
});
