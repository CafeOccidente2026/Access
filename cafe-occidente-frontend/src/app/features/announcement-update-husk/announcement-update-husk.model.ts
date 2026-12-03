export interface AnnouncementUpdateHuskContent {
  readonly windowTitle: string;
  readonly sectionTitle: string;
  readonly basePriceLoadLabel: string;
  readonly pointPriceLabel: string;
  readonly updateButton: string;
  readonly successMessage: string;
  /** 3-dic: con los mismos valores del anuncio vigente no se publica. */
  readonly noChangesMessage: string;
  readonly errorMessage: string;
}
