import React, { useState } from 'react';
import Toast from 'react-native-toast-message';
import { useAuth } from '../context/AuthContext';
import { updateProfileApi } from '../api/users';
import FormScreen from '../components/FormScreen';
import TextField from '../components/TextField';
import { DEFAULT_CURRENCY } from '../utils/currency';

const EditNameScreen = ({ navigation }) => {
  const { user, token, updateUser } = useAuth();
  const [name, setName] = useState(user?.name ?? '');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const save = async () => {
    if (!name.trim()) {
      setError('Enter your name');
      return;
    }
    setSaving(true);
    try {
      const profile = await updateProfileApi(
        { name: name.trim(), currency: user?.currency ?? DEFAULT_CURRENCY },
        token,
      );
      await updateUser(profile);
      Toast.show({ type: 'success', text1: 'Name saved' });
      navigation.goBack();
    } catch (e) {
      Toast.show({ type: 'error', text1: e.message });
    } finally {
      setSaving(false);
    }
  };

  return (
    <FormScreen
      title="Edit name"
      onBack={() => navigation.goBack()}
      submitLabel="Save name"
      onSubmit={save}
      saving={saving}
    >
      <TextField
        label="Full name"
        value={name}
        onChangeText={value => {
          setName(value);
          setError('');
        }}
        placeholder="Your name"
        autoCapitalize="words"
        maxLength={100}
        error={error}
        autoFocus
      />
    </FormScreen>
  );
};

export default EditNameScreen;
