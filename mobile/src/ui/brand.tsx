import { Image } from 'expo-image';
import { StyleSheet, View } from 'react-native';

import { Text } from './text';

/** The logo and name, for green backgrounds. */
export function Brand({ size = 44 }: { size?: number }) {
  return (
    <View style={styles.brand}>
      <Image
        source={require('@/assets/images/logo.svg')}
        style={[styles.logo, { width: size, height: size, borderRadius: size * 0.22 }]}
        accessibilityIgnoresInvertColors
        alt=""
      />
      <Text tone="onBrand" style={[styles.name, { fontSize: size * 0.55, lineHeight: size * 0.7 }]}>
        Catzilla
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  brand: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  logo: { borderWidth: 2, borderColor: 'rgba(255, 255, 255, 0.25)' },
  name: { fontWeight: '800', letterSpacing: -0.5 },
});
