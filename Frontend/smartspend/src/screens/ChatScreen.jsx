import React, { useState, useRef, useEffect } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  KeyboardAvoidingView,
  Platform,
  Animated,
} from 'react-native';
import { useAuth } from '../context/AuthContext';
import { sendMessageApi } from '../api/ai';
import Screen from '../components/Screen';
import Icon from '../components/icons/Icon';
import { colors, fonts, layout, radii, spacing, type } from '../theme';

// ─── Typing Indicator ────────────────────────────────────────────────────────

// Three muted dots that fade in turn. No bouncing.
const TypingIndicator = () => {
  const dotsRef = useRef([
    new Animated.Value(0.3),
    new Animated.Value(0.3),
    new Animated.Value(0.3),
  ]);

  useEffect(() => {
    const animations = dotsRef.current.map((dot, i) =>
      Animated.loop(
        Animated.sequence([
          Animated.delay(i * 200),
          Animated.timing(dot, {
            toValue: 1,
            duration: 400,
            useNativeDriver: true,
          }),
          Animated.timing(dot, {
            toValue: 0.3,
            duration: 400,
            useNativeDriver: true,
          }),
          Animated.delay((2 - i) * 200),
        ]),
      ),
    );
    animations.forEach(a => a.start());
    return () => animations.forEach(a => a.stop());
  }, []);

  return (
    <View
      style={[styles.assistantBubble, styles.typingBubble]}
      accessibilityLabel="Assistant is typing"
    >
      {dotsRef.current.map((dot, i) => (
        <Animated.View key={i} style={[styles.dot, { opacity: dot }]} />
      ))}
    </View>
  );
};

// ─── Message Bubbles ─────────────────────────────────────────────────────────

const UserBubble = ({ content }) => (
  <View style={styles.userBubble}>
    <Text style={styles.userText}>{content}</Text>
  </View>
);

const AssistantBubble = ({ content }) => (
  <View style={styles.assistantBubble}>
    <Text style={styles.assistantText}>{content}</Text>
  </View>
);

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
  const [inputFocused, setInputFocused] = useState(false);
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
        {/* ── Header ── */}
        <View style={styles.header}>
          <TouchableOpacity
            onPress={() => navigation.goBack()}
            style={styles.backBtn}
            hitSlop={spacing.xs}
            accessibilityRole="button"
            accessibilityLabel="Go back"
          >
            <Icon name="back" size={22} color={colors.text} />
          </TouchableOpacity>
          <View>
            <Text style={styles.headerTitle} accessibilityRole="header">
              Assistant
            </Text>
            <Text style={styles.headerMeta}>
              Add expenses, income, budgets and goals by typing
            </Text>
          </View>
        </View>

        {/* ── Messages ── */}
        <ScrollView
          ref={scrollRef}
          style={styles.flex}
          contentContainerStyle={styles.messageContent}
          onContentSizeChange={scrollToBottom}
          keyboardShouldPersistTaps="handled"
          showsVerticalScrollIndicator={false}
        >
          {messages.map(msg =>
            msg.role === 'user' ? (
              <UserBubble key={msg.id} content={msg.content} />
            ) : (
              <AssistantBubble key={msg.id} content={msg.content} />
            ),
          )}

          {isTyping && <TypingIndicator />}
        </ScrollView>

        {/* ── Input ── */}
        <View style={styles.inputArea}>
          <View
            style={[
              styles.inputContainer,
              inputFocused && styles.inputContainerFocused,
            ]}
          >
            <TextInput
              style={styles.textInput}
              value={input}
              onChangeText={setInput}
              placeholder="Spent 1,200 on lunch, paid cash"
              placeholderTextColor={colors.textMuted}
              selectionColor={colors.accent}
              cursorColor={colors.accent}
              onFocus={() => setInputFocused(true)}
              onBlur={() => setInputFocused(false)}
              multiline
              maxLength={500}
            />
            <TouchableOpacity
              style={[styles.sendBtn, sendDisabled && styles.sendBtnDisabled]}
              onPress={sendMessage}
              disabled={sendDisabled}
              activeOpacity={0.8}
              accessibilityRole="button"
              accessibilityLabel="Send message"
              accessibilityState={{ disabled: sendDisabled }}
            >
              <Icon
                name="send"
                size={18}
                strokeWidth={2}
                color={sendDisabled ? colors.textMuted : colors.onAccent}
              />
            </TouchableOpacity>
          </View>
          <Text style={styles.disclaimer}>
            AI can make mistakes. Check important figures.
          </Text>
        </View>
      </KeyboardAvoidingView>
    </Screen>
  );
};

// ─── Styles ──────────────────────────────────────────────────────────────────

const BUBBLE_PADDING = {
  paddingHorizontal: spacing.md,
  paddingVertical: spacing.sm,
};

const styles = StyleSheet.create({
  flex: { flex: 1 },

  // Header
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.sm,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.hairline,
  },
  backBtn: { marginRight: spacing.md },
  headerTitle: { ...type.heading, color: colors.text },
  headerMeta: { ...type.small, color: colors.textMuted },

  // Messages
  messageContent: {
    paddingHorizontal: layout.gutter,
    paddingVertical: spacing.lg,
    gap: spacing.sm,
  },

  userBubble: {
    alignSelf: 'flex-end',
    maxWidth: '80%',
    backgroundColor: colors.accent,
    borderRadius: radii.lg,
    borderBottomRightRadius: radii.sm,
    ...BUBBLE_PADDING,
  },
  userText: { ...type.body, color: colors.onAccent },

  assistantBubble: {
    alignSelf: 'flex-start',
    maxWidth: '86%',
    backgroundColor: colors.surface,
    borderRadius: radii.lg,
    borderBottomLeftRadius: radii.sm,
    ...BUBBLE_PADDING,
  },
  assistantText: { ...type.body, color: colors.text },

  // Typing indicator
  typingBubble: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingVertical: spacing.md,
  },
  dot: {
    width: 6,
    height: 6,
    borderRadius: 3,
    backgroundColor: colors.textSecondary,
  },

  // Input
  inputArea: {
    paddingHorizontal: layout.gutter,
    paddingTop: spacing.sm,
    paddingBottom: spacing.sm,
    backgroundColor: colors.bg,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.hairline,
  },
  inputContainer: {
    flexDirection: 'row',
    alignItems: 'flex-end',
    backgroundColor: colors.surface,
    borderWidth: StyleSheet.hairlineWidth,
    borderColor: colors.hairline,
    borderRadius: radii.lg,
    paddingLeft: spacing.md,
    paddingRight: spacing.xxs,
    paddingVertical: spacing.xxs,
  },
  inputContainerFocused: { borderColor: colors.textMuted },
  textInput: {
    flex: 1,
    fontFamily: fonts.regular,
    fontSize: 15,
    lineHeight: 22,
    color: colors.text,
    maxHeight: 120,
    paddingTop: spacing.xs,
    paddingBottom: spacing.xs,
  },
  sendBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: colors.accent,
    justifyContent: 'center',
    alignItems: 'center',
    marginLeft: spacing.xs,
  },
  sendBtnDisabled: { backgroundColor: colors.surfaceHigh },
  disclaimer: {
    ...type.small,
    fontSize: 11,
    lineHeight: 16,
    color: colors.textMuted,
    marginTop: spacing.xs,
  },
});

export default ChatScreen;
