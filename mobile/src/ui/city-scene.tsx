import { Image } from 'expo-image';
import { StyleSheet, useWindowDimensions, View } from 'react-native';

import { colors } from './theme';

const SKYLINE = { width: 800, height: 75 };

/** The cat from the logo behind Berlin's skyline. Fills the bottom of a green page, edge to edge. */
export function CityScene() {
  const { width } = useWindowDimensions();
  // The skyline repeats at a fixed size, so wide screens get more buildings, not stretched ones.
  const repeats = Math.ceil(width / SKYLINE.width);

  return (
    <View style={styles.scene} aria-hidden>
      <Image
        source={require('@/assets/images/cat-over-city.svg')}
        style={styles.cat}
        contentFit="contain"
        contentPosition="bottom"
        alt=""
      />
      <View style={styles.skyline}>
        {Array.from({ length: repeats }, (_, index) => (
          <Image
            key={index}
            source={require('@/assets/images/skyline.svg')}
            style={SKYLINE}
            alt=""
          />
        ))}
      </View>
      <View style={styles.ground} />
    </View>
  );
}

const styles = StyleSheet.create({
  scene: { flexGrow: 1, flexBasis: 260, overflow: 'hidden' },
  // Low enough for the lowest roofs to cover the cat's feet.
  cat: { position: 'absolute', bottom: 14, left: 24, right: 24, height: '96%', maxHeight: 440 },
  skyline: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    flexDirection: 'row',
    justifyContent: 'center',
  },
  // Covers the hairline some screens draw between the skyline and the bottom edge.
  ground: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    height: 4,
    backgroundColor: colors.brandDark,
  },
});
