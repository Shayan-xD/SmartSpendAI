import React, { useState } from 'react';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { changePasswordApi } from '../api/users';
import FormScreen from '../components/FormScreen';
import TextField from '../components/TextField';
import { MIN_PASSWORD_LENGTH, PASSWORD_TOO_SHORT } from '../utils/validation';

const ChangePasswordScreen = ({ navigation }) => {
  const { token } = useAuth();
  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [repeat, setRepeat] = useState('');
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);

  // Typing in a field clears its message.
  const edit = (field, setter) => value => {
    setter(value);
    setErrors(previous => ({ ...previous, [field]: undefined }));
  };

  const save = async () => {
    const found = {
      current: current ? undefined : 'Enter your current password',
      next: next.length < MIN_PASSWORD_LENGTH ? PASSWORD_TOO_SHORT : undefined,
      repeat: repeat === next ? undefined : "The new passwords don't match",
    };
    setErrors(found);
    if (Object.values(found).some(Boolean)) return;

    setSaving(true);
    try {
      await changePasswordApi(current, next, token);
      Toast.show({ type: 'success', text1: 'Password changed' });
      navigation.goBack();
    } catch (e) {
      Toast.show({ type: 'error', text1: e.message });
    } finally {
      setSaving(false);
    }
  };

  return (
    <FormScreen
      title="Change password"
      onBack={() => navigation.goBack()}
      submitLabel="Change password"
      onSubmit={save}
      saving={saving}
    >
      <TextField
        label="Current password"
        value={current}
        onChangeText={edit('current', setCurrent)}
        placeholder="Your password"
        error={errors.current}
        secure
      />
      <TextField
        label="New password"
        value={next}
        onChangeText={edit('next', setNext)}
        placeholder={`At least ${MIN_PASSWORD_LENGTH} characters`}
        error={errors.next}
        secure
      />
      <TextField
        label="Repeat new password"
        value={repeat}
        onChangeText={edit('repeat', setRepeat)}
        placeholder="The same password again"
        error={errors.repeat}
        secure
      />
    </FormScreen>
  );
};

export default ChangePasswordScreen;
