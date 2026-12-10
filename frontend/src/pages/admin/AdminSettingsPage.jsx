import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { adminApi, complaintApi } from '../../services/aquashareService';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { getErrorMessage } from '../../utils/formatters';

export default function AdminSettingsPage() {
  const [settings, setSettings] = useState({});
  const [ann, setAnn] = useState({ title: '', content: '' });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    adminApi.getSettings().then((list) => {
      const map = {};
      list.forEach((s) => { map[s.settingKey] = s.settingValue; });
      setSettings(map);
    }).finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await adminApi.updateSettings(settings);
      toast.success('Algorithm & prediction thresholds updated');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleAnnounce = async (e) => {
    e.preventDefault();
    try {
      await complaintApi.createAnnouncement({ title: ann.title, content: ann.content, targetRole: 'ALL' });
      toast.success('Global platform announcement published');
      setAnn({ title: '', content: '' });
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">System Settings & Global Notices</h1>
          <p className="page-subtitle">Configure prediction thresholds, tanker allocation weights, and emergency priority weights</p>
        </div>
      </div>

      <div className="grid grid-2" style={{ alignItems: 'start' }}>
        <form className="card" onSubmit={handleSave}>
          <div className="card-title">Algorithm & Prediction Parameters</div>
          {Object.keys(settings).sort().map((key) => (
            <div className="form-group" key={key}>
              <label className="form-label" style={{ fontFamily: 'monospace', fontSize: '0.82rem' }}>{key}</label>
              <input value={settings[key]} onChange={(e) => setSettings({ ...settings, [key]: e.target.value })} />
            </div>
          ))}
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save Settings'}
          </button>
        </form>

        <form className="card" onSubmit={handleAnnounce}>
          <div className="card-title">Publish Platform Announcement</div>
          <div className="form-group">
            <label className="form-label">Announcement Title</label>
            <input required value={ann.title} onChange={(e) => setAnn({ ...ann, title: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Content</label>
            <textarea rows={4} required value={ann.content} onChange={(e) => setAnn({ ...ann, content: e.target.value })} />
          </div>
          <button type="submit" className="btn btn-primary">Publish Global Notice</button>
        </form>
      </div>
    </div>
  );
}
