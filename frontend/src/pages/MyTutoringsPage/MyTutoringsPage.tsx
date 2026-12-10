import { useEffect, useRef, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useSearchParams } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import { COMPANY_PAGE_SIZES, DEFAULT_COMPANY_PAGE_SIZE } from '@/config/api/companyApi';
import { useCurrentUser } from '@/config/hooks/useCurrentUser';
import { useTutorings } from '@/config/hooks/useTutoring';
import { formatIsoDateLong } from '@/lib/isoDate';
import { parsePage, parsePageSize } from '@/lib/pageParams';
import { Pagination } from '@/molecules/Pagination/Pagination';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

// parametri dell'indirizzo, come nelle aziende
const SEARCH_PARAM = 'q';
const PROJECT_PARAM = 'progetto';
const PAGE_PARAM = 'pagina';
const PAGE_SIZE_PARAM = 'perPagina';

const number = new Intl.NumberFormat('it-IT');

type Filters = { q: string; project: string };

/**
 * «I miei beneficiari in carico» (US-1408, US-1413): i beneficiari in carico al Tutor e, per il Coordinatore, quelli dei
 * Tutor dei progetti che coordina, con la colonna del Tutor; ultimo incontro e numero di incontri dal diario (US-1404),
 * solo per le prese in carico con il diario. Ricerca per nome e cognome, filtro per progetto e pagine stanno
 * nell'indirizzo, come nelle aziende (US-513); dal nome si apre la scheda del beneficiario.
 */
export const MyTutoringsPage = () => {
  const { t } = useTranslation();
  const { data: user } = useCurrentUser();
  const coordinator = Boolean(user?.coordinator);
  const [searchParams, setSearchParams] = useSearchParams();
  const search = searchParams.get(SEARCH_PARAM) ?? '';
  const project = searchParams.get(PROJECT_PARAM) ?? '';
  const page = parsePage(searchParams.get(PAGE_PARAM));
  const pageSize = parsePageSize(searchParams.get(PAGE_SIZE_PARAM));
  const tutorings = useTutorings({
    search: search || undefined,
    projectId: project || undefined,
    page: page - 1,
    size: pageSize,
  });
  const current: Filters = { q: search, project };
  const result = tutorings.data;
  const total = result?.total ?? 0;
  const pageCount = Math.max(1, Math.ceil(total / pageSize));
  const tableRef = useRef<HTMLDivElement>(null);
  const filtered = Boolean(search || project);

  /** Filtri e pagina nell'indirizzo; i valori predefiniti restano fuori. */
  const update = ({ q, project: projectId }: Filters, nextPage = 1, nextPageSize = pageSize): void => {
    const next = new URLSearchParams();
    if (q.trim()) next.set(SEARCH_PARAM, q.trim());
    if (projectId) next.set(PROJECT_PARAM, projectId);
    if (nextPage > 1) next.set(PAGE_PARAM, String(nextPage));
    if (nextPageSize !== DEFAULT_COMPANY_PAGE_SIZE) next.set(PAGE_SIZE_PARAM, String(nextPageSize));
    setSearchParams(next);
  };

  const goToPage = (nextPage: number): void => {
    update(current, nextPage);
    // la pagina nuova si legge dall'inizio, come nelle aziende
    const region = tableRef.current;
    region?.focus({ preventScroll: true });
    region?.scrollIntoView?.({ block: 'start' });
  };

  // pagina oltre l'ultima (indirizzo vecchio): si passa all'ultima
  useEffect(() => {
    if (!result || tutorings.isPlaceholderData || page <= pageCount) return;
    setSearchParams(
      (previous) => {
        const next = new URLSearchParams(previous);
        if (pageCount > 1) next.set(PAGE_PARAM, String(pageCount));
        else next.delete(PAGE_PARAM);
        return next;
      },
      { replace: true },
    );
  }, [result, tutorings.isPlaceholderData, page, pageCount, setSearchParams]);

  const first = result ? result.page * result.size + 1 : 0;
  const status = !result
    ? ''
    : total === 0
      ? t(filtered ? 'myTutorings.emptyFiltered' : 'myTutorings.empty')
      : total > result.tutorings.length && result.tutorings.length > 0
        ? t('myTutorings.countRange', {
            total: number.format(total),
            from: number.format(first),
            to: number.format(first + result.tutorings.length - 1),
          })
        : t('myTutorings.count', { count: total, total: number.format(total) });

  /** Toglie ricerca e filtro, dalla prima pagina; il focus va al campo di ricerca. */
  const resetFilters = (): void => {
    update({ q: '', project: '' });
    window.requestAnimationFrame(() => document.getElementById('tutoring-search')?.focus());
  };

  const onSearch = (event: FormEvent<HTMLFormElement>): void => {
    event.preventDefault();
    const value = new FormData(event.currentTarget).get('q');
    update({ ...current, q: typeof value === 'string' ? value : '' });
  };

  const projects = result?.projects ?? [];
  const th = 'px-3 py-2 text-left text-sm font-semibold whitespace-nowrap';
  const td = 'px-3 py-2 align-top';

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('pages.myTutorings.heading')}</PageHeading>
      </div>
      <p className="text-muted-foreground">
        {t(coordinator ? 'pages.myTutorings.introCoordinator' : 'pages.myTutorings.intro')}
      </p>

      <form
        role="search"
        onSubmit={onSearch}
        className="space-y-3 rounded-xl border border-border bg-card p-4"
      >
        <label htmlFor="tutoring-search" className="block text-sm font-medium">
          {t('myTutorings.search')}
        </label>
        <div className="flex flex-wrap gap-3">
          {/* key: il campo si riallinea all'indirizzo (es. tasto Indietro) */}
          <Input
            key={search}
            id="tutoring-search"
            name="q"
            type="search"
            defaultValue={search}
            className="max-w-md flex-1"
          />
          <Button type="submit" size="lg" variant="outline">
            {t('myTutorings.searchSubmit')}
          </Button>
        </div>
        {/* il filtro serve solo con più progetti, o con un progetto nell'indirizzo */}
        {(projects.length > 1 || project) && (
          <div className="w-full max-w-md space-y-1">
            <label htmlFor="tutoring-project" className="block text-sm font-medium">
              {t('myTutorings.projectFilter')}
            </label>
            <NativeSelect
              id="tutoring-project"
              value={project}
              onChange={(e) => update({ ...current, project: e.target.value })}
            >
              <option value="">{t('myTutorings.allProjects')}</option>
              {projects.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name}
                </option>
              ))}
            </NativeSelect>
          </div>
        )}
        {filtered && (
          <Button type="button" variant="outline" onClick={resetFilters}>
            {t('myTutorings.resetFilters')}
          </Button>
        )}
      </form>

      <p role="status" className="font-medium">
        {status}
      </p>

      {tutorings.isError && !result ? (
        <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
          <p className="font-medium text-destructive">{t('myTutorings.loadError')}</p>
          <Button variant="outline" onClick={() => void tutorings.refetch()}>
            {t('common.retry')}
          </Button>
        </div>
      ) : !result ? (
        <p>{t('common.loading')}</p>
      ) : (
        total > 0 && (
          <>
            <div
              ref={tableRef}
              role="region"
              aria-labelledby="tutorings-caption"
              // eslint-disable-next-line jsx-a11y/no-noninteractive-tabindex -- regione scorrevole: deve essere raggiungibile da tastiera
              tabIndex={0}
              className="relative scroll-mt-28 overflow-x-auto rounded-xl border border-border bg-card focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring"
            >
              <table className="w-full border-collapse text-sm max-md:w-max max-md:whitespace-nowrap">
                <caption id="tutorings-caption" className="sr-only">
                  {t('myTutorings.caption')}
                </caption>
                <thead className="border-b border-border bg-muted">
                  <tr>
                    <th scope="col" className={th}>
                      {t('myTutorings.beneficiary')}
                    </th>
                    <th scope="col" className={th}>
                      {t('myTutorings.project')}
                    </th>
                    {coordinator && (
                      <th scope="col" className={th}>
                        {t('myTutorings.tutor')}
                      </th>
                    )}
                    <th scope="col" className={th}>
                      {t('myTutorings.startedAt')}
                    </th>
                    <th scope="col" className={th}>
                      {t('myTutorings.lastMeeting')}
                    </th>
                    <th scope="col" className={th}>
                      {t('myTutorings.meetingCount')}
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {result.tutorings.map((tu) => (
                    <tr key={tu.id} className="border-b border-border last:border-b-0">
                      <th scope="row" className={`${td} text-left font-semibold`}>
                        <Link
                          to={`/beneficiari/${tu.beneficiaryId}`}
                          className="text-primary underline underline-offset-4"
                        >
                          {tu.lastName} {tu.firstName}
                        </Link>
                      </th>
                      <td className={td}>{tu.projectName}</td>
                      {coordinator && <td className={td}>{tu.tutorName}</td>}
                      <td className={td}>{formatIsoDateLong(tu.startedAt)}</td>
                      <td className={td}>
                        {!tu.diary
                          ? t('myTutorings.noDiary')
                          : tu.lastMeetingDate
                            ? formatIsoDateLong(tu.lastMeetingDate)
                            : t('myTutorings.noMeeting')}
                      </td>
                      <td className={td}>{tu.diary ? tu.meetingCount : '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {total > COMPANY_PAGE_SIZES[0] && (
              <Pagination
                id="tutoring-page-size"
                page={Math.min(page, pageCount)}
                pageCount={pageCount}
                pageSize={pageSize}
                pageSizes={COMPANY_PAGE_SIZES}
                label={t('myTutorings.pages')}
                pageSizeLabel={t('myTutorings.pageSize')}
                onPageChange={goToPage}
                onPageSizeChange={(size) => update(current, 1, size)}
              />
            )}
          </>
        )
      )}
    </div>
  );
};
