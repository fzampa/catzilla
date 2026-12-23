import type { ReactNode } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors } from './theme';

type Props = {
  children: ReactNode;
  /** `brand` is a full green page without a navigation header, such as the welcome page. */
  tone?: 'light' | 'brand';
  /** Content below the column that spans the whole width. */
  footer?: ReactNode;
};

/** A scrollable, keyboard-aware page with a width that stays readable on large screens. */
export function Screen({ children, tone = 'light', footer }: Props) {
  const insets = useSafeAreaInsets();
  const brand = tone === 'brand';
  const background = brand ? styles.brand : styles.light;

  return (
    <KeyboardAvoidingView
      style={[styles.flex, background]}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <ScrollView
        style={[styles.flex, background]}
        contentContainerStyle={[styles.content, brand && { paddingTop: insets.top }]}
        keyboardShouldPersistTaps="handled"
      >
        <View style={styles.column}>{children}</View>
        {footer}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1 },
  light: { backgroundColor: colors.background },
  brand: { backgroundColor: colors.brand },
  content: { flexGrow: 1 },
  column: { width: '100%', maxWidth: 480, alignSelf: 'center', padding: 24, gap: 20 },
});
