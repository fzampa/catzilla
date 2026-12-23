/**
 * The visual style shared with the public landing page. The palette and its names come from
 * site/public/styles.css; when a colour changes there, change it here too.
 */
const palette = {
  tiergarten: '#0B5D51',
  tiergartenPressed: '#094A41',
  pine: '#0C322C',
  nose: '#FF8FA3',
  nosePressed: '#FFA9B8',
  mint: '#D3EDE4',
  frost: '#F3FAF7',
  white: '#FFFFFF',
  muted: '#46655F',
} as const;

/** Colours by what they are for. Use these in components, not hex values. */
export const colors = {
  /** Page background. */
  background: palette.frost,
  /** Cards and inputs on top of the page. */
  surface: palette.white,
  /** Quiet areas, dividers and finished items. */
  subtle: palette.mint,
  /** Green areas: the header, the welcome page, the loading page. */
  brand: palette.tiergarten,
  brandPressed: palette.tiergartenPressed,
  /** Buildings and other dark shapes on green. */
  brandDark: palette.pine,
  /** The main action on a page, and focus rings. Text on it is `text`. */
  accent: palette.nose,
  accentPressed: palette.nosePressed,
  /** Input outlines, dark enough to see on white. */
  border: palette.muted,
  text: palette.pine,
  textMuted: palette.muted,
  /** Text on green. */
  textOnBrand: palette.white,
  textOnBrandMuted: palette.mint,
  /** The landing page has no error colour. This one is readable on white and on errorSurface. */
  error: '#B4234F',
  errorSurface: '#FFE4E9',
} as const;

/** Corner radii: controls such as buttons and inputs, and cards. */
export const radius = { control: 12, card: 20 } as const;

/** Loaded in src/app/_layout.tsx. One variable font file, so any weight from 200 to 800 works. */
export const fontFamily = 'Bricolage Grotesque';
