import type { ReactNode } from 'react';
import { StyleSheet, View } from 'react-native';

import { colors, radius } from './theme';

/** A white, rounded group of related content on the page background. */
export function Card({ children }: { children: ReactNode }) {
  return <View style={styles.card}>{children}</View>;
}

const styles = StyleSheet.create({
  card: { padding: 24, gap: 16, borderRadius: radius.card, backgroundColor: colors.surface },
});
