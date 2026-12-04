export interface AnnouncementUpdateContent {
  readonly windowTitle: string;
  readonly sectionTitle: string;
  readonly fundLabel: string;
  readonly basePriceLoadLabel: string;
  readonly saveButton: string;
  readonly updateButton: string;
  readonly listTitle: string;
  readonly columns: Record<'specialType' | 'basePriceLoad' | 'specialSurcharge' | 'defectiveUnitPrice', string>;
  readonly rowSaveButton: string;
  /** 3-dic: la fila que llena una columna en todos los tipos, y el boton que guarda solo lo que cambio. */
  readonly applyAllLabel: string;
  readonly saveAllButton: string;
  /** Une el campo y el tipo en la etiqueta oculta de cada casilla: "SobrePr Carga Esp de RN". */
  readonly of: string;
  readonly successMessage: string;
  /** 3-dic: con los mismos valores del anuncio vigente no se publica. */
  readonly noChangesMessage: string;
  /** Un tipo que cambio pero quedo sin SobrePr o sin Precio Pasilla. */
  readonly incompleteRowMessage: string;
  readonly errorMessage: string;
}

/** Una fila editable del listado "Actualizar": los montos como se ven en el input (con puntos de miles). */
export interface TypeRow {
  readonly specialType: string;
  basePriceLoad: string;
  specialSurcharge: string;
  defectiveUnitPrice: string;
  /** El precio vigente, para saber si el usuario lo cambio (RN-08.6). */
  readonly originalBasePriceLoad: string;
  /** Los otros dos valores vigentes, para que Guardar todos mande solo los tipos que cambiaron. */
  readonly originalSpecialSurcharge: string;
  readonly originalDefectiveUnitPrice: string;
}
