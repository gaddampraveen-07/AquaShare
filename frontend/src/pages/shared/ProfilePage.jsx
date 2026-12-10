import { useState } from 'react';
import toast from 'react-hot-toast';
import { useAuth } from '../../hooks/useAuth';
import { authApi } from '../../services/aquashareService';
import { getErrorMessage } from '../../utils/formatters';

export default function ProfilePage() {
  const { user, refreshProfile } = useAuth();
  const [profile, setProfile] = useState({ fullName: user?.fullName || '', mobileNumber: user?.mobileNumber || '' });
  const [pwd, setPwd] = useState({ currentPassword: '', newPassword: '' });
  const [saving, setSaving] = useState(false);

  const handleProfileSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await authApi.updateProfile(profile);
      await refreshProfile();
      toast.success('Profile updated');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handlePasswordChange = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await authApi.changePassword(pwd);
      setPwd({ currentPassword: '', newPassword: '' });
      toast.success('Password changed successfully');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Profile & Security</h1>
          <p className="page-subtitle">Manage your account contact details and password</p>
        </div>
      </div>

      <div className="grid grid-2">
        <form className="card" onSubmit={handleProfileSave}>
          <div className="card-title">Account Information</div>
          <div className="form-group">
            <label className="form-label">Email</label>
            <input disabled value={user?.email || ''} />
          </div>
          <div className="form-group">
            <label className="form-label">Role(s)</label>
            <input disabled value={(user?.roles || []).join(', ')} />
          </div>
          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input required value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Mobile Number</label>
            <input required pattern="^[6-9]\d{9}$" value={profile.mobileNumber} onChange={(e) => setProfile({ ...profile, mobileNumber: e.target.value })} />
          </div>
          <button type="submit" className="btn btn-primary" disabled={saving}>Save Profile</button>
        </form>

        <form className="card" onSubmit={handlePasswordChange}>
          <div className="card-title">Change Password</div>
          <div className="form-group">
            <label className="form-label">Current Password</label>
            <input type="password" required value={pwd.currentPassword} onChange={(e) => setPwd({ ...pwd, currentPassword: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">New Password (min 8 chars)</label>
            <input type="password" required minLength={8} value={pwd.newPassword} onChange={(e) => setPwd({ ...pwd, newPassword: e.target.value })} />
          </div>
          <button type="submit" className="btn btn-primary" disabled={saving}>Update Password</button>
        </form>
      </div>
    </div>
  );
}
