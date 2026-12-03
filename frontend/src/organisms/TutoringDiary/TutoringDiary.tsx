import { useEffect, useId, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import { Textarea } from '@/components/ui/textarea';
import { apiError } from '@/config/api/errors';
import type { Meeting, MeetingForm, TutoringDiary as Diary } from '@/config/api/tutoringApi';
import { useSaveMeeting, useTutoringDiary } from '@/config/hooks/useTutoring';
import { formatIsoDateLong, todayIso } from '@/lib/isoDate';

/** Lunghezza massima delle note, come nel database (US-1404). */
const NOTES_MAX = 4000;

type TutoringDiaryProps = {
  tutoringId: string;
  /** Livello del titolo: uno sotto quello della sezione «Tutoraggio». */
  headingLevel?: 3 | 4;
  /** Nome della sezione quando nella pagina ci sono più diari (US-1406): dice di quale tutoraggio è. */
  label?: string;
};

type Saved = 'added' | 'corrected';

/**
 * Diario degli incontri del tutoraggio (US-1404), dal più recente. Il Tutor del tutoraggio aperto registra e corregge
 * gli incontri; le note le vedono lui e il Coordinatore, gli altri Tutor del progetto date e tipologie (Q20).
 */
export const TutoringDiary = ({ tutoringId, headingLevel = 3, label }: TutoringDiaryProps) => {
  const { t } = useTranslation();
  const diary = useTutoringDiary(tutoringId);
  const headingId = useId();
  const Heading = headingLevel === 3 ? 'h3' : 'h4';
  // null: finestra chiusa; { meeting: undefined }: incontro nuovo
  const [editing, setEditing] = useState<{ meeting?: Meeting } | null>(null);
  const [saved, setSaved] = useState<Saved | null>(null);
  const savedRef = useRef<HTMLParagraphElement>(null);

  useEffect(() => {
    if (saved) savedRef.current?.focus();
  }, [saved]);

  const data = diary.data;
  return (
    <section
      aria-labelledby={label ? undefined : headingId}
      aria-label={label}
      className="space-y-3 border-t border-border pt-3"
    >
      <Heading id={headingId} className="font-semibold">
        {t('tutoringDiary.heading')}
      </Heading>
      {saved && (
        <p
          ref={savedRef}
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-muted p-3 font-medium"
        >
          {t(`tutoringDiary.${saved}`)}
        </p>
      )}
      {diary.isError && !data ? (
        <div role="alert" className="space-y-3">
          <p className="font-medium text-destructive">{t('tutoringDiary.loadError')}</p>
          <Button variant="outline" onClick={() => void diary.refetch()}>
            {t('common.retry')}
          </Button>
        </div>
      ) : !data ? (
        <p>{t('common.loading')}</p>
      ) : (
        <>
          {data.editable && (
            <Button
              type="button"
              size="lg"
              onClick={() => {
                setSaved(null);
                setEditing({});
              }}
            >
              {t('tutoringDiary.add')}
            </Button>
          )}
          {!data.notesVisible && data.meetings.length > 0 && (
            <p className="text-sm text-muted-foreground">{t('tutoringDiary.notesHidden')}</p>
          )}
          {data.meetings.length === 0 ? (
            <p>{t('tutoringDiary.empty')}</p>
          ) : (
            <ul aria-label={t('tutoringDiary.listLabel')} className="divide-y divide-border">
              {data.meetings.map((m) => {
                const date = formatIsoDateLong(m.date);
                return (
                  <li key={m.id} className="space-y-1 py-3">
                    <p className="font-medium">{t('tutoringDiary.meeting', { date, type: m.type.name })}</p>
                    {m.notes && <p className="whitespace-pre-line">{m.notes}</p>}
                    {data.editable && (
                      <Button
                        type="button"
                        variant="outline"
                        aria-label={t('tutoringDiary.correctFor', { date })}
                        onClick={() => {
                          setSaved(null);
                          setEditing({ meeting: m });
                        }}
                      >
                        {t('tutoringDiary.correct')}
                      </Button>
                    )}
                  </li>
                );
              })}
            </ul>
          )}
          {data.editable && editing && (
            <MeetingDialog
              key={editing.meeting?.id ?? 'nuovo'}
              tutoringId={tutoringId}
              meeting={editing.meeting}
              types={data.types}
              onClose={() => setEditing(null)}
              onSaved={(kind) => {
                setEditing(null);
                setSaved(kind);
              }}
            />
          )}
        </>
      )}
    </section>
  );
};

type MeetingDialogProps = {
  tutoringId: string;
  /** Incontro da correggere; senza, uno nuovo. */
  meeting?: Meeting;
  types: Diary['types'];
  onClose: () => void;
  onSaved: (kind: Saved) => void;
};

type Field = keyof MeetingForm;
type Errors = Partial<Record<Field, string>>;

/** Registrazione o correzione di un incontro: data non futura, tipologia, note. */
const MeetingDialog = ({ tutoringId, meeting, types, onClose, onSaved }: MeetingDialogProps) => {
  const { t } = useTranslation();
  const save = useSaveMeeting(tutoringId);
  const ids = { date: useId(), meetingTypeId: useId(), notes: useId() };
  const errorIds = { date: useId(), meetingTypeId: useId(), notes: useId() };
  const generalErrorId = useId();
  const dateRef = useRef<HTMLInputElement>(null);
  const typeRef = useRef<HTMLSelectElement>(null);
  const notesRef = useRef<HTMLTextAreaElement>(null);
  const [form, setForm] = useState<MeetingForm>({
    date: meeting?.date ?? todayIso(),
    meetingTypeId: meeting?.type.id ?? '',
    notes: meeting?.notes ?? '',
  });
  const [errors, setErrors] = useState<Errors>({});
  const [general, setGeneral] = useState<string | null>(null);
  // una tipologia disattivata dopo resta all'incontro che la usa (US-1402)
  const options =
    meeting && !types.some((ty) => ty.id === meeting.type.id) ? [...types, meeting.type] : types;
  const today = todayIso();

  const validate = (): Errors => {
    const found: Errors = {};
    if (!form.date) found.date = t('tutoringDiary.dateRequired');
    else if (form.date > today) found.date = t('tutoringDiary.dateFuture');
    if (!form.meetingTypeId) found.meetingTypeId = t('tutoringDiary.typeRequired');
    if (!form.notes.trim()) found.notes = t('tutoringDiary.notesRequired');
    else if (form.notes.length > NOTES_MAX) found.notes = t('tutoringDiary.notesMax');
    return found;
  };

  const focusFirst = (found: Errors): void => {
    const first = (['date', 'meetingTypeId', 'notes'] as const).find((f) => found[f]);
    const target = { date: dateRef, meetingTypeId: typeRef, notes: notesRef } as const;
    if (first) target[first].current?.focus();
  };

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    setGeneral(null);
    const found = validate();
    setErrors(found);
    if (Object.keys(found).length > 0) {
      focusFirst(found);
      return;
    }
    try {
      await save.mutateAsync({ meetingId: meeting?.id, form: { ...form, notes: form.notes.trim() } });
      onSaved(meeting ? 'corrected' : 'added');
    } catch (e) {
      const body = apiError(e);
      const fromServer: Errors = {};
      for (const fe of body?.fieldErrors ?? []) {
        if (fe.field === 'date' || fe.field === 'meetingTypeId' || fe.field === 'notes') {
          fromServer[fe.field] = fe.message;
        }
      }
      if (Object.keys(fromServer).length > 0) {
        setErrors(fromServer);
        focusFirst(fromServer);
      } else {
        setGeneral(
          body && (body.status === 403 || body.status === 404) && body.message
            ? body.message
            : t('tutoringDiary.error'),
        );
      }
    }
  };

  const fieldProps = (field: Field) => ({
    id: ids[field],
    'aria-invalid': errors[field] ? true : undefined,
    'aria-describedby': errors[field] ? errorIds[field] : undefined,
  });
  const fieldError = (field: Field) =>
    errors[field] && (
      <p id={errorIds[field]} className="text-sm font-medium text-destructive">
        {errors[field]}
      </p>
    );

  const title = meeting
    ? t('tutoringDiary.correctTitle', { date: formatIsoDateLong(meeting.date) })
    : t('tutoringDiary.addTitle');

  return (
    <Dialog open onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="sm:max-w-xl">
        <DialogTitle>{title}</DialogTitle>
        <DialogDescription>{t('tutoringDiary.description')}</DialogDescription>
        <form noValidate onSubmit={(e) => void onSubmit(e)} className="space-y-4">
          <div className="space-y-1">
            <label htmlFor={ids.date} className="block text-sm font-medium">
              {t('tutoringDiary.date')}
            </label>
            <Input
              {...fieldProps('date')}
              ref={dateRef}
              type="date"
              max={today}
              value={form.date}
              onChange={(e) => setForm({ ...form, date: e.target.value })}
              className="max-w-3xs"
            />
            {fieldError('date')}
          </div>
          <div className="space-y-1">
            <label htmlFor={ids.meetingTypeId} className="block text-sm font-medium">
              {t('tutoringDiary.type')}
            </label>
            <NativeSelect
              {...fieldProps('meetingTypeId')}
              ref={typeRef}
              value={form.meetingTypeId}
              onChange={(e) => setForm({ ...form, meetingTypeId: e.target.value })}
            >
              <option value="">{t('tutoringDiary.typePlaceholder')}</option>
              {options.map((ty) => (
                <option key={ty.id} value={ty.id}>
                  {ty.name}
                </option>
              ))}
            </NativeSelect>
            {fieldError('meetingTypeId')}
          </div>
          <div className="space-y-1">
            <label htmlFor={ids.notes} className="block text-sm font-medium">
              {t('tutoringDiary.notes')}
            </label>
            <Textarea
              {...fieldProps('notes')}
              ref={notesRef}
              rows={6}
              maxLength={NOTES_MAX}
              value={form.notes}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
            />
            {fieldError('notes')}
          </div>
          {general && (
            <p id={generalErrorId} role="alert" className="font-medium text-destructive">
              {general}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-3">
            <DialogClose asChild>
              <Button type="button" variant="outline">
                {t('common.cancel')}
              </Button>
            </DialogClose>
            <Button type="submit" disabled={save.isPending}>
              {t('tutoringDiary.save')}
            </Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
};
