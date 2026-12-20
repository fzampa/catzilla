import { StyleSheet, Text } from 'react-native';

import { colors } from './theme';

/** A message about the whole form, such as a rejected sign-in. */
export function FormError({ message }: { message: string | null }) {
  if (!message) return null;
  return (
    <Text accessibilityRole="alert" style={styles.error}>
      {message}
    </Text>
  );
}

const styles = StyleSheet.create({
  error: {
    padding: 12,
    borderRadius: 10,
    overflow: 'hidden',
    backgroundColor: colors.errorSurface,
    color: colors.error,
    fontSize: 15,
  },
});
