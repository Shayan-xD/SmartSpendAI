import React, { useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import Toast from 'react-native-toast-message';
import { version } from '../../package.json';
import { useAuth } from '../context/AuthContext';
import { updateProfileApi } from '../api/users';
import Avatar from '../components/Avatar';
import Button from '../components/Button';
import ConfirmSheet from '../components/ConfirmSheet';
import Icon from '../components/icons/Icon';
import ListRow from '../components/ListRow';
import PickerSheet from '../components/PickerSheet';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Section from '../components/Section';
import { colors, icons, layout, spacing, type } from '../theme';
import { CURRENCIES, DEFAULT_CURRENCY } from '../utils/currency';

const currencyLabel = code => `${CURRENCIES[code].name} (${code})`;
const CURRENCY_OPTIONS = Object.keys(CURRENCIES).map(currencyLabel);

const RowIcon = ({ name }) => (
  <Icon name={name} size={icons.md} color={colors.textSecondary} />
);

const RowValue = ({ children }) => (
  <Text style={styles.value} numberOfLines={1}>
    {children}
  </Text>
);

const Chevron = () => (
  <Icon name="chevronRight" size={icons.sm} color={colors.textMuted} />
);

const ProfileScreen = ({ navigation }) => {
  const { user, token, logout, updateUser } = useAuth();
  const [pickingCurrency, setPickingCurrency] = useState(false);
  const [confirmingLogout, setConfirmingLogout] = useState(false);

  const currency = CURRENCIES[user?.currency]
    ? user.currency
    : DEFAULT_CURRENCY;

  const changeCurrency = async label => {
    const code = Object.keys(CURRENCIES).find(c => currencyLabel(c) === label);
    if (code === currency) return;
    try {
      const profile = await updateProfileApi(
        { name: user.name, currency: code },
        token,
      );
      await updateUser(profile);
      Toast.show({ type: 'success', text1: `Amounts now shown in ${code}` });
    } catch (e) {
      Toast.show({ type: 'error', text1: e.message });
    }
  };

  return (
    <Screen tab>
      <ScrollView
        showsVerticalScrollIndicator={false}
        contentContainerStyle={styles.content}
      >
        <ScreenHeader title="Profile" />

        <View style={styles.person}>
          <Avatar name={user?.name} size="lg" />
          <View style={styles.personText}>
            <Text style={styles.name} numberOfLines={2}>
              {user?.name}
            </Text>
            <Text style={styles.email} numberOfLines={1}>
              {user?.email}
            </Text>
          </View>
        </View>

        <Section title="Account">
          <ListRow
            divider={false}
            leading={<RowIcon name="user" />}
            leadingWidth={icons.md}
            title="Edit name"
            trailing={<Chevron />}
            onPress={() => navigation.navigate('EditName')}
          />
          <ListRow
            leading={<RowIcon name="lock" />}
            leadingWidth={icons.md}
            title="Change password"
            trailing={<Chevron />}
            onPress={() => navigation.navigate('ChangePassword')}
          />
          <ListRow
            leading={<RowIcon name="coins" />}
            leadingWidth={icons.md}
            title="Currency"
            meta="Changes the symbol, not the amounts"
            trailing={
              <>
                <RowValue>{currency}</RowValue>
                <Chevron />
              </>
            }
            onPress={() => setPickingCurrency(true)}
            accessibilityLabel={`Currency: ${currencyLabel(currency)}. Change`}
          />
        </Section>

        <Section title="About">
          <ListRow
            divider={false}
            leading={<RowIcon name="info" />}
            leadingWidth={icons.md}
            title="App version"
            trailing={<RowValue>{version}</RowValue>}
          />
        </Section>

        <View style={styles.logout}>
          <Button
            title="Log out"
            icon="logout"
            variant="secondary"
            onPress={() => setConfirmingLogout(true)}
          />
        </View>
      </ScrollView>

      <PickerSheet
        visible={pickingCurrency}
        title="Currency"
        options={CURRENCY_OPTIONS}
        selected={currencyLabel(currency)}
        onSelect={changeCurrency}
        onClose={() => setPickingCurrency(false)}
      />
      <ConfirmSheet
        visible={confirmingLogout}
        title="Log out?"
        message="Your records stay saved. You'll need your email and password to sign in again."
        confirmLabel="Log out"
        onConfirm={() => {
          setConfirmingLogout(false);
          logout();
        }}
        onClose={() => setConfirmingLogout(false)}
      />
    </Screen>
  );
};

const styles = StyleSheet.create({
  content: { paddingBottom: spacing.xl },
  person: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.md,
    paddingHorizontal: layout.gutter,
    marginBottom: spacing.xl,
  },
  personText: { flex: 1 },
  name: { ...type.heading, color: colors.text },
  email: { ...type.body, color: colors.textSecondary },
  value: { ...type.body, color: colors.textSecondary },
  logout: { paddingHorizontal: layout.gutter },
});

export default ProfileScreen;
