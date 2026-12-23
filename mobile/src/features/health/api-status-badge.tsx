import { StyleSheet } from 'react-native';

import type { ApiStatus } from '@/domain/api-status';
import { Text } from '@/ui/text';
import { colors } from '@/ui/theme';

const labels: Record<ApiStatus, string> = {
  checking: 'Checking API…',
  up: 'API is up',
  down: 'API is unreachable',
};

export function ApiStatusBadge({ status }: { status: ApiStatus }) {
  return (
    <Text variant="caption" accessibilityRole="text" style={[styles.badge, styles[status]]}>
      {labels[status]}
    </Text>
  );
}

const styles = StyleSheet.create({
  badge: { paddingHorizontal: 12, paddingVertical: 6, borderRadius: 999, overflow: 'hidden' },
  checking: { backgroundColor: colors.background, color: colors.textMuted },
  up: { backgroundColor: colors.subtle, color: colors.text },
  down: { backgroundColor: colors.errorSurface, color: colors.error },
});
