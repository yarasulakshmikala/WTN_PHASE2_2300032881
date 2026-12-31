import { useEffect, useState } from 'react';
import { adminApi } from '../../api/services';
import { extractError } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, StatusBadge, Pagination } from '../../components/UI';

export default function AdminUsersPage() {
  const [tab, setTab] = useState('users');
  const [users, setUsers] = useState({ content: [], page: 0, totalPages: 0 });
  const [farmers, setFarmers] = useState({ content: [], page: 0, totalPages: 0 });
  const [page, setPage] = useState(0);
  const [roleFilter, setRoleFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const toast = useToast();

  const load = (p = page) => {
    setLoading(true);
    const req = tab === 'users'
      ? adminApi.users({ role: roleFilter || undefined, page: p, size: 15 }).then((r) => setUsers(r.data.data))
      : adminApi.farmers({ page: p, size: 15 }).then((r) => setFarmers(r.data.data));
    req.catch((e) => toast.error(extractError(e))).finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [tab, roleFilter, page]);

  const toggleActive = async (userId, active) => {
    try {
      await adminApi.toggleUserStatus(userId, active);
      toast.success(`User ${active ? 'activated' : 'deactivated'}.`);
      load(page);
    } catch (e) { toast.error(extractError(e)); }
  };

  const verifyFarmer = async (farmerId, status) => {
    try {
      await adminApi.verifyFarmer(farmerId, status, `Reviewed by admin: ${status}`);
      toast.success(`Farmer marked ${status}.`);
      load(page);
    } catch (e) { toast.error(extractError(e)); }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">User & Farmer Management</h1>
        <div className="flex gap-2">
          <button onClick={() => { setTab('users'); setPage(0); }} className={tab === 'users' ? 'btn-primary py-1.5 text-xs' : 'btn-secondary py-1.5 text-xs'}>All Users</button>
          <button onClick={() => { setTab('farmers'); setPage(0); }} className={tab === 'farmers' ? 'btn-primary py-1.5 text-xs' : 'btn-secondary py-1.5 text-xs'}>Farmer Verification</button>
        </div>
      </div>

      {tab === 'users' && (
        <div className="flex gap-2">
          {['', 'ADMIN', 'FARMER', 'BUYER'].map((r) => (
            <button key={r} onClick={() => { setRoleFilter(r); setPage(0); }} className={`rounded-full px-3 py-1 text-xs font-bold ${roleFilter === r ? 'bg-brand-700 text-white' : 'bg-white text-slate-600 border border-slate-200'}`}>
              {r || 'ALL'}
            </button>
          ))}
        </div>
      )}

      {loading ? <LoadingSpinner /> : tab === 'users' ? (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead><tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500"><th className="px-4 py-3">User</th><th className="px-4 py-3">Phone</th><th className="px-4 py-3">Role</th><th className="px-4 py-3">Status</th><th className="px-4 py-3 text-right">Action</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {users.content.map((u) => (
                <tr key={u.id}>
                  <td className="px-4 py-3"><p className="font-bold text-slate-900">{u.fullName}</p><p className="text-xs text-slate-500">{u.email}</p></td>
                  <td className="px-4 py-3 text-slate-600">{u.phone}</td>
                  <td className="px-4 py-3"><span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-bold">{u.role}</span></td>
                  <td className="px-4 py-3"><StatusBadge status={u.active ? 'ACTIVE' : 'HIDDEN'} /></td>
                  <td className="px-4 py-3 text-right">
                    <button onClick={() => toggleActive(u.id, !u.active)} className="btn-secondary py-1 text-xs">
                      {u.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="p-4"><Pagination page={users.page} totalPages={users.totalPages} onChange={setPage} /></div>
        </div>
      ) : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead><tr className="border-b border-slate-100 bg-slate-50 text-xs uppercase text-slate-500"><th className="px-4 py-3">Farm</th><th className="px-4 py-3">Location</th><th className="px-4 py-3">Verification</th><th className="px-4 py-3 text-right">Action</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {farmers.content.map((f) => (
                <tr key={f.id}>
                  <td className="px-4 py-3"><p className="font-bold text-slate-900">{f.farmName}</p><p className="text-xs text-slate-500">{f.farmerName} • {f.contactPhone}</p></td>
                  <td className="px-4 py-3 text-slate-600">{f.village}, {f.district}, {f.state}</td>
                  <td className="px-4 py-3"><StatusBadge status={f.verificationStatus} /></td>
                  <td className="px-4 py-3 text-right space-x-2">
                    <button onClick={() => verifyFarmer(f.id, 'VERIFIED')} className="btn-primary py-1 text-xs">Verify</button>
                    <button onClick={() => verifyFarmer(f.id, 'REJECTED')} className="btn-danger py-1 text-xs">Reject</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="p-4"><Pagination page={farmers.page} totalPages={farmers.totalPages} onChange={setPage} /></div>
        </div>
      )}
    </div>
  );
}
