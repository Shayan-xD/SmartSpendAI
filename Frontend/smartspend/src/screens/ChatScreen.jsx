import React, { useState, useRef } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  KeyboardAvoidingView,
  Platform,
} from 'react-native';
import { useAuth } from '../context/AuthContext';
import { sendMessageApi } from '../api/ai';
import Divider from '../components/Divider';
import FadeIn from '../components/FadeIn';
import Icon from '../components/icons/Icon';
import IconButton from '../components/IconButton';
import Screen from '../components/Screen';
import ScreenHeader from '../components/ScreenHeader';
import Spinner from '../components/Spinner';
import TextField from '../components/TextField';
import { colors, icons, layout, radii, spacing, type } from '../theme';

// ─── Message Bubbles ─────────────────────────────────────────────────────────

const UserBubble = ({ content }) => (
  <FadeIn style={[styles.bubble, styles.userBubble]}>
    <Text style={styles.userText}>{content}</Text>
  </FadeIn>
);

const AssistantBubble = ({ content }) => (
  <FadeIn style={[styles.bubble, styles.assistantBubble]}>
    <Text style={styles.assistantText}>{content}</Text>
  </FadeIn>
);

const ErrorBubble = ({ content }) => (
  <FadeIn style={[styles.bubble, styles.assistantBubble, styles.errorBubble]}>
    <Icon name="alert" size={icons.md} color={colors.danger} />
    <Text style={[styles.assistantText, styles.errorText]}>{content}</Text>
  </FadeIn>
);

const TypingIndicator = () => (
  <FadeIn style={[styles.bubble, styles.assistantBubble]}>
    <View accessible accessibilityLabel="Assistant is typing">
      <Spinner color={colors.textSecondary} />
    </View>
  </FadeIn>
);

// Failed replies are stored as assistant messages with an "e-" id.
const bubbleFor = msg => {
  if (msg.role === 'user') return UserBubble;
  return msg.id.startsWith('e-') ? ErrorBubble : AssistantBubble;
};

// ─── Main Screen ─────────────────────────────────────────────────────────────

const WELCOME = {
  id: 'welcome',
  role: 'assistant',
  content:
    "Hi! I'm your SmartSpend AI assistant. Tell me about your expenses, income, budgets, or saving goals — or ask anything about your finances.",
};

const ChatScreen = ({ navigation }) => {
  const { token } = useAuth();
  const [messages, setMessages] = useState([WELCOME]);
  const [input, setInput] = useState('');
  const [isTyping, setIsTyping] = useState(false);
  const scrollRef = useRef(null);

  const scrollToBottom = () =>
    scrollRef.current?.scrollToEnd({ animated: true });

  const sendMessage = async () => {
    const text = input.trim();
    if (!text || isTyping) return;

    const userMsg = { id: `u-${Date.now()}`, role: 'user', content: text };
    setMessages(prev => [...prev, userMsg]);
    setInput('');
    setIsTyping(true);

    try {
      const response = await sendMessageApi(text, token);
      const assistantMsg = {
        id: `a-${Date.now()}`,
        role: 'assistant',
        content: response,
      };
      setMessages(prev => [...prev, assistantMsg]);
    } catch {
      const errorMsg = {
        id: `e-${Date.now()}`,
        role: 'assistant',
        content: "I couldn't process that right now. Please try again.",
      };
      setMessages(prev => [...prev, errorMsg]);
    } finally {
      setIsTyping(false);
    }
  };

  const sendDisabled = !input.trim() || isTyping;

  return (
    <Screen>
      <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.flex}
      >
        <ScreenHeader
          compact
          title="Assistant"
          subtitle="Add expenses, income, budgets and goals by typing"
          onBack={() => navigation.goBack()}
        />
        <Divider />

        {/* ── Messages ── */}
        <ScrollView
          ref={scrollRef}
          style={styles.flex}
          contentContainerStyle={styles.messageContent}
          onContentSizeChange={scrollToBottom}
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
        >
          {messages.map(msg => {
            const Bubble = bubbleFor(msg);
            return <Bubble key={msg.id} content={msg.content} />;
          })}

          {isTyping && <TypingIndicator />}
        </ScrollView>

        {/* ── Input ── */}
        <Divider />
        <View style={styles.inputArea}>
          <TextField
            value={input}
            onChangeText={setInput}
            placeholder="Spent 1,200 on lunch, paid cash"
            accessibilityLabel="Message"
            multiline
            maxLength={500}
            right={
              <IconButton
                icon="send"
                label="Send message"
                variant="primary"
                onPress={sendMessage}
                disabled={sendDisabled}
              />
            }
          />
          <Text style={styles.disclaimer}>
            AI can make mistakes. Check important figures.
          </Text>
        </View>
      </KeyboardAvoidingView>
    </Screen>
  );
};

// ─── Styles ──────────────────────────────────────────────────────────────────

const styles = StyleSheet.create({
  flex: { flex: 1 },

  messageContent: {
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.lg,
    gap: spacing.sm,
  },

  bubble: {
    maxWidth: '84%',
    paddingHorizontal: spacing.md,
    paddingVertical: spacing.sm,
    borderRadius: radii.lg,
  },
  userBubble: {
    alignSelf: 'flex-end',
    backgroundColor: colors.accent,
    borderBottomRightRadius: radii.sm,
  },
  assistantBubble: {
    alignSelf: 'flex-start',
    backgroundColor: colors.surface,
    borderBottomLeftRadius: radii.sm,
  },
  errorBubble: {
    flexDirection: 'row',
    gap: spacing.xs,
    backgroundColor: colors.dangerSoft,
  },
  userText: { ...type.body, color: colors.onAccent },
  assistantText: { ...type.body, color: colors.text },
  errorText: { flexShrink: 1 },

  inputArea: {
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.sm,
    gap: spacing.xs,
  },
  disclaimer: { ...type.caption, color: colors.textMuted },
});

export default ChatScreen;
