import React from 'react';
import EmptyState from './EmptyState';

// A list or screen that could not be loaded.
const ErrorState = ({ title, onRetry, retrying }) => (
  <EmptyState
    icon="alert"
    tone="danger"
    title={title}
    message="Check your connection, then try again."
    actionLabel="Try again"
    onAction={onRetry}
    busy={retrying}
  />
);

export default ErrorState;
