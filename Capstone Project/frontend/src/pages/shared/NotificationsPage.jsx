import { useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { notificationApi } from '../../api/services';
import { formatDateTime } from '../../utils/format';
import { useAppData } from '../../context/AppDataContext';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, EmptyState } from '../../components/UI';

export default function NotificationsPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const { refreshNotifications } = useAppData();
  const toast = useToast();

  const load = () => {
    setLoading(true);
    notificationApi.list({ size: 30 })
      .then((r) => setItems(r.data.data?.content || []))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const markRead = async (id) => {
    await notificationApi.markRead(id);
    setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    refreshNotifications();
  };

  const markAll = async () => {
    await notificationApi.markAllRead();
    setItems((prev) => prev.map((n) => ({ ...n, read: true })));
    refreshNotifications();
    toast.success('All notifications marked as read.');
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">Notifications</h1>
        {items.some((i) => !i.read) && (
          <button onClick={markAll} className="btn-secondary py-1.5 text-xs">
            <CheckCheck className="h-4 w-4" /> Mark All Read
          </button>
        )}
      </div>

      {items.length === 0 ? (
        <EmptyState icon={Bell} title="You're all caught up!" description="Order, payment, and delivery updates will appear here." />
      ) : (
        <div className="space-y-2.5">
          {items.map((n) => (
            <div
              key={n.id}
              className={`card flex flex-wrap items-start justify-between gap-3 p-4 ${n.read ? 'bg-white' : 'border-brand-300 bg-brand-50/40'}`}
            >
              <div>
                <p className="text-sm font-bold text-slate-900">{n.title}</p>
                <p className="mt-0.5 text-sm text-slate-600">{n.message}</p>
                <p className="mt-1 text-xs text-slate-400">{formatDateTime(n.createdAt)}</p>
              </div>
              {!n.read && (
                <button onClick={() => markRead(n.id)} className="btn-secondary py-1 text-xs">Mark read</button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
