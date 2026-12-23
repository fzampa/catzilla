import { StyleSheet, Text as NativeText, type TextProps } from 'react-native';

import { colors, fontFamily } from './theme';

type Props = TextProps & {
  /** `display` and `title` are headings; use one of them per page. */
  variant?: 'display' | 'title' | 'lead' | 'body' | 'label' | 'caption';
  tone?: 'default' | 'muted' | 'error' | 'onBrand' | 'onBrandMuted';
};

/** Text in the app's typeface. Use it instead of React Native's Text, which has the system font. */
export function Text({ variant = 'body', tone = 'default', style, ...props }: Props) {
  const heading = variant === 'display' || variant === 'title';
  return (
    <NativeText
      accessibilityRole={heading ? 'header' : undefined}
      style={[styles.base, styles[variant], tones[tone], style]}
      {...props}
    />
  );
}

const styles = StyleSheet.create({
  base: { fontFamily, fontWeight: '400' },
  display: { fontSize: 44, lineHeight: 46, fontWeight: '800', letterSpacing: -1.3 },
  title: { fontSize: 34, lineHeight: 37, fontWeight: '800', letterSpacing: -1 },
  lead: { fontSize: 19, lineHeight: 28 },
  body: { fontSize: 17, lineHeight: 26 },
  label: { fontSize: 16, lineHeight: 22, fontWeight: '600' },
  caption: { fontSize: 15, lineHeight: 21 },
});

const tones = StyleSheet.create({
  default: { color: colors.text },
  muted: { color: colors.textMuted },
  error: { color: colors.error },
  onBrand: { color: colors.textOnBrand },
  onBrandMuted: { color: colors.textOnBrandMuted },
});
