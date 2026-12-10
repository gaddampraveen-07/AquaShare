import { AlertCircle } from 'lucide-react';

export default function ErrorMessage({ message, onRetry }) {
  return (
    <div className="alert-banner alert-critical" role="alert">
      <AlertCircle size={20} style={{ flexShrink: 0, marginTop: 2 }} />
      <div style={{ flex: 1 }}>
        <div style={{ fontWeight: 600 }}>Unable to load data</div>
        <div style={{ fontSize: '0.88rem', marginTop: 2 }}>{message || 'An unexpected error occurred.'}</div>
      </div>
      {onRetry && (
        <button type="button" className="btn btn-sm btn-secondary" onClick={onRetry}>
          Retry
        </button>
      )}
    </div>
  );
}
