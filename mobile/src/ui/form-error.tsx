import { StyleSheet } from 'react-native';

import { Text } from './text';
import { colors, radius } from './theme';

/** A message about the whole form, such as a rejected sign-in. */
export function FormError({ message }: { message: string | null }) {
  if (!message) return null;
  return (
    <Text variant="caption" tone="error" accessibilityRole="alert" style={styles.error}>
      {message}
    </Text>
  );
}

const styles = StyleSheet.create({
  error: {
    padding: 12,
    borderRadius: radius.control,
    overflow: 'hidden',
    backgroundColor: colors.errorSurface,
  },
});
