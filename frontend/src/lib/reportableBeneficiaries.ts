import type { BeneficiarySummary } from '@/config/api/beneficiaryApi';

/**
 * Non si segnala chi ha già una segnalazione aperta, né chi è in tutoraggio con un altro Tutor (US-1407, Q21): resta
 * nell'elenco, così si capisce perché manca, ma non si sceglie.
 */
export const isReportable = (b: BeneficiarySummary): boolean => !(b.openTicketNumber ?? b.blockingTutoring);

type OptionKey =
  | 'ticket.beneficiaryOption'
  | 'ticket.beneficiaryOptionOpen'
  | 'ticket.beneficiaryOptionTutoring'
  | 'ticket.beneficiaryOptionTutoringElsewhere';

/**
 * Il testo dell'opzione del beneficiario: con la segnalazione aperta o il tutoraggio di un altro Tutor dice perché non
 * si sceglie; il nome del Tutor solo a chi è dello stesso progetto, agli altri il progetto.
 */
export const beneficiaryOption = (
  b: BeneficiarySummary,
): [
  OptionKey,
  {
    lastName: string;
    firstName: string;
    birthYear: number;
    number?: number | null;
    name?: string;
    project?: string;
  },
] => {
  const values = { lastName: b.lastName, firstName: b.firstName, birthYear: b.birthYear };
  if (b.openTicketNumber) return ['ticket.beneficiaryOptionOpen', { ...values, number: b.openTicketNumber }];
  if (b.blockingTutoring?.tutorName) {
    return ['ticket.beneficiaryOptionTutoring', { ...values, name: b.blockingTutoring.tutorName }];
  }
  if (b.blockingTutoring) {
    return [
      'ticket.beneficiaryOptionTutoringElsewhere',
      { ...values, project: b.blockingTutoring.projectName },
    ];
  }
  return ['ticket.beneficiaryOption', values];
};

/** L'avviso al posto del modulo quando nessuno si segnala: tutti con la segnalazione aperta, o anche in tutoraggio. */
export const noneReportableNotice = (
  beneficiaries: BeneficiarySummary[],
): {
  heading: 'ticket.empty.allOpenHeading' | 'ticket.empty.noneReportableHeading';
  text: 'ticket.empty.allOpenText' | 'ticket.empty.noneReportableText';
} | null => {
  if (!beneficiaries.every((b) => !isReportable(b))) return null;
  return beneficiaries.every((b) => b.openTicketNumber)
    ? { heading: 'ticket.empty.allOpenHeading', text: 'ticket.empty.allOpenText' }
    : { heading: 'ticket.empty.noneReportableHeading', text: 'ticket.empty.noneReportableText' };
};
