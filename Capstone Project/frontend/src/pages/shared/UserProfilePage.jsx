import { useEffect, useState } from 'react';
import { userApi, farmerApi } from '../../api/services';
import { extractError, resolveAssetUrl } from '../../api/client';
import { INDIAN_STATES } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { StatusBadge } from '../../components/UI';

export default function UserProfilePage() {
  const { user, setUser, isFarmer } = useAuth();
  const [form, setForm] = useState({ fullName: '', phone: '', businessName: '', gstNumber: '' });
  const [farm, setFarm] = useState(null);
  const [saving, setSaving] = useState(false);
  const toast = useToast();

  useEffect(() => {
    if (user) {
      setForm({
        fullName: user.fullName || '',
        phone: user.phone || '',
        businessName: user.businessName || '',
        gstNumber: '',
      });
    }
    if (isFarmer) {
      farmerApi.getMyProfile().then((r) => setFarm(r.data.data)).catch(() => {});
    }
  }, [user, isFarmer]);

  const saveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const res = await userApi.updateProfile(form);
      setUser(res.data.data);
      toast.success('Profile updated.');
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  };

  const uploadAvatar = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await userApi.uploadAvatar(file);
      setUser(res.data.data);
      toast.success('Avatar updated.');
    } catch (err) { toast.error(extractError(err)); }
  };

  const saveFarm = async (e) => {
    e.preventDefault();
    try {
      const res = await farmerApi.updateMyProfile({
        farmName: farm.farmName,
        description: farm.description,
        state: farm.state,
        district: farm.district,
        village: farm.village,
        addressLine: farm.addressLine,
        pincode: farm.pincode,
        contactPhone: farm.contactPhone,
        contactEmail: farm.contactEmail,
      });
      setFarm(res.data.data);
      toast.success('Farm profile saved.');
    } catch (err) { toast.error(extractError(err)); }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <h1 className="text-2xl font-extrabold text-slate-900">Profile Settings</h1>

      <div className="card p-6">
        <div className="mb-5 flex items-center gap-4">
          <div className="h-16 w-16 overflow-hidden rounded-2xl bg-brand-100">
            {user?.avatarUrl ? (
              <img src={resolveAssetUrl(user.avatarUrl)} alt="" className="h-full w-full object-cover" />
            ) : (
              <div className="flex h-full w-full items-center justify-center text-2xl font-extrabold text-brand-800">
                {user?.fullName?.[0]?.toUpperCase()}
              </div>
            )}
          </div>
          <div>
            <p className="font-bold text-slate-900">{user?.email}</p>
            <label className="mt-1 inline-block cursor-pointer text-xs font-bold text-brand-700 hover:underline">
              Upload new photo
              <input type="file" accept="image/jpeg,image/png,image/webp" className="hidden" onChange={uploadAvatar} />
            </label>
          </div>
        </div>

        <form onSubmit={saveProfile} className="grid gap-4 sm:grid-cols-2">
          <div><label className="label-text">Full Name</label><input required className="input-field" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></div>
          <div><label className="label-text">Phone Number</label><input required className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
          <div className="sm:col-span-2"><button disabled={saving} className="btn-primary">{saving ? 'Saving...' : 'Save Account Details'}</button></div>
        </form>
      </div>

      {isFarmer && farm && (
        <form onSubmit={saveFarm} className="card space-y-4 p-6">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900">Farm Profile</h2>
            <StatusBadge status={farm.verificationStatus} />
          </div>
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2"><label className="label-text">Farm Name</label><input required className="input-field" value={farm.farmName || ''} onChange={(e) => setFarm({ ...farm, farmName: e.target.value })} /></div>
            <div><label className="label-text">State</label><select className="input-field" value={farm.state || ''} onChange={(e) => setFarm({ ...farm, state: e.target.value })}>{INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}</select></div>
            <div><label className="label-text">District</label><input required className="input-field" value={farm.district || ''} onChange={(e) => setFarm({ ...farm, district: e.target.value })} /></div>
            <div><label className="label-text">Village</label><input required className="input-field" value={farm.village || ''} onChange={(e) => setFarm({ ...farm, village: e.target.value })} /></div>
            <div><label className="label-text">Contact Phone</label><input required className="input-field" value={farm.contactPhone || ''} onChange={(e) => setFarm({ ...farm, contactPhone: e.target.value })} /></div>
            <div className="sm:col-span-2"><label className="label-text">Description</label><textarea rows={3} className="input-field" value={farm.description || ''} onChange={(e) => setFarm({ ...farm, description: e.target.value })} /></div>
          </div>
          <button className="btn-primary">Update Farm Details</button>
        </form>
      )}
    </div>
  );
}
