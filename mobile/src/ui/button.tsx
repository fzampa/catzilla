import { ActivityIndicator, Pressable, StyleSheet } from 'react-native';

import { Text } from './text';
import { colors, radius } from './theme';

type Props = {
  label: string;
  onPress: () => void;
  /** One `primary` button per page. `secondary` is outlined; use `secondaryOnBrand` on green. */
  variant?: keyof typeof variants;
  busy?: boolean;
};

export function Button({ label, onPress, variant = 'primary', busy = false }: Props) {
  const { idle, pressed: pressedStyle, color } = variants[variant];
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={label}
      accessibilityState={{ busy, disabled: busy }}
      disabled={busy}
      onPress={onPress}
      style={({ pressed }) => [styles.button, idle, pressed && pressedStyle]}
    >
      {busy ? (
        <ActivityIndicator color={color} />
      ) : (
        <Text style={[styles.label, { color }]}>{label}</Text>
      )}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    minHeight: 52,
    borderRadius: radius.control,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 22,
  },
  label: { fontSize: 18, fontWeight: '700' },
  primary: { backgroundColor: colors.accent },
  primaryPressed: { backgroundColor: colors.accentPressed },
  secondary: { borderWidth: 2, borderColor: colors.brand },
  secondaryPressed: { backgroundColor: colors.subtle },
  secondaryOnBrand: { borderWidth: 2, borderColor: colors.textOnBrandMuted },
  secondaryOnBrandPressed: { backgroundColor: colors.brandPressed },
});

const variants = {
  primary: { idle: styles.primary, pressed: styles.primaryPressed, color: colors.text },
  secondary: { idle: styles.secondary, pressed: styles.secondaryPressed, color: colors.brand },
  secondaryOnBrand: {
    idle: styles.secondaryOnBrand,
    pressed: styles.secondaryOnBrandPressed,
    color: colors.textOnBrand,
  },
};
