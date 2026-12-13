import type { BeneficiarySummary, ReferralItem } from '@/config/api/beneficiaryApi';

/** Il progetto in cui la segnalazione può nascere: uno con le segnalazioni accese (e, per un annuncio riservato, il suo). */
export type ProjectAllowed = (projectId: string) => boolean;

const anyProject: ProjectAllowed = () => true;

/**
 * Si segnala solo un beneficiario che il Tutor ha in carico, nel progetto della presa in carico (US-1414, PO 09/12);
 * non chi ha già una segnalazione aperta, né chi è in carico a un altro Tutor (US-1407, Q21). Gli altri restano
 * nell'elenco, così si capisce perché mancano, ma non si scelgono.
 */
export const isReportable = (b: BeneficiarySummary, projectAllowed: ProjectAllowed = anyProject): boolean =>
  !b.openTicketNumber && !b.blockingTutoring && !!b.inChargeProject && projectAllowed(b.inChargeProject.id);

const REFERRAL_ITEMS: readonly string[] = ['residenceZone', 'transportMode'] satisfies ReferralItem[];

/**
 * I dati della scheda che mancano per inserire la segnalazione (US-209): il beneficiario si sceglie, il modulo li
 * elenca e non invia. Solo quelli che il modulo sa nominare; gli altri li dice il server.
 */
export const referralMissing = (b?: BeneficiarySummary): ReferralItem[] =>
  (b?.referralMissing ?? []).filter((m) => REFERRAL_ITEMS.includes(m));

type OptionKey =
  | 'ticket.beneficiaryOption'
  | 'ticket.beneficiaryOptionMissing'
  | 'ticket.beneficiaryOptionOpen'
  | 'ticket.beneficiaryOptionTutoring'
  | 'ticket.beneficiaryOptionTutoringElsewhere'
  | 'ticket.beneficiaryOptionNotInCharge'
  | 'ticket.beneficiaryOptionOtherProject';

/**
 * Il testo dell'opzione del beneficiario: dice perché non si sceglie (segnalazione aperta, in carico a un altro Tutor,
 * da prendere in carico, in carico in un progetto dove qui non si segnala); il nome del Tutor solo a chi è dello
 * stesso progetto, agli altri il progetto. Chi si sceglie ma ha dati da completare lo dice (US-209).
 */
export const beneficiaryOption = (
  b: BeneficiarySummary,
  projectAllowed: ProjectAllowed = anyProject,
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
  if (!b.inChargeProject) return ['ticket.beneficiaryOptionNotInCharge', values];
  if (!projectAllowed(b.inChargeProject.id)) {
    return ['ticket.beneficiaryOptionOtherProject', { ...values, project: b.inChargeProject.name }];
  }
  if (referralMissing(b).length > 0) return ['ticket.beneficiaryOptionMissing', values];
  return ['ticket.beneficiaryOption', values];
};

/**
 * L'avviso al posto del modulo quando nessuno si segnala: tutti con la segnalazione aperta, oppure anche da prendere in
 * carico o in carico ad altri.
 */
export const noneReportableNotice = (
  beneficiaries: BeneficiarySummary[],
  projectAllowed: ProjectAllowed = anyProject,
): {
  heading: 'ticket.empty.allOpenHeading' | 'ticket.empty.noneReportableHeading';
  text: 'ticket.empty.allOpenText' | 'ticket.empty.noneReportableText';
} | null => {
  if (!beneficiaries.every((b) => !isReportable(b, projectAllowed))) return null;
  return beneficiaries.every((b) => b.openTicketNumber)
    ? { heading: 'ticket.empty.allOpenHeading', text: 'ticket.empty.allOpenText' }
    : { heading: 'ticket.empty.noneReportableHeading', text: 'ticket.empty.noneReportableText' };
};
