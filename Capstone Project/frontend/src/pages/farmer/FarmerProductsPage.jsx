import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { PlusCircle, Pencil, Trash2, Package } from 'lucide-react';
import { productApi } from '../../api/services';
import { resolveAssetUrl, extractError } from '../../api/client';
import { formatCurrency, prettyEnum } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, EmptyState, StatusBadge, ConfirmModal } from '../../components/UI';

export default function FarmerProductsPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const toast = useToast();

  const load = () => {
    setLoading(true);
    productApi.getMyProducts({ size: 50 })
      .then((r) => setProducts(r.data.data?.content || []))
      .catch((e) => toast.error(extractError(e)))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleDelete = async () => {
    try {
      await productApi.remove(deleteTarget.id);
      toast.success('Product deleted.');
      setDeleteTarget(null);
      load();
    } catch (e) {
      toast.error(extractError(e));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-extrabold text-slate-900">My Product Listings</h1>
        <Link to="/farmer/products/new" className="btn-primary"><PlusCircle className="h-4 w-4" /> Add Product</Link>
      </div>

      {products.length === 0 ? (
        <EmptyState
          icon={Package}
          title="No products listed yet"
          description="Publish your first harvest to start receiving orders from buyers across the platform."
          action={<Link to="/farmer/products/new" className="btn-primary">Add Your First Product</Link>}
        />
      ) : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50/60 text-xs uppercase text-slate-500">
                <th className="px-4 py-3">Product</th>
                <th className="px-4 py-3">Category</th>
                <th className="px-4 py-3">Price</th>
                <th className="px-4 py-3">Stock</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {products.map((p) => (
                <tr key={p.id}>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-3">
                      <img src={resolveAssetUrl(p.primaryImageUrl)} alt="" className="h-11 w-11 rounded-lg object-cover" />
                      <div>
                        <p className="font-bold text-slate-900">{p.name}</p>
                        <p className="text-xs text-slate-500">{p.cropVariety || prettyEnum(p.farmingMethod)}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-slate-600">{p.categoryName}</td>
                  <td className="px-4 py-3 font-bold text-brand-800">{formatCurrency(p.pricePerUnit)} / {prettyEnum(p.unit)}</td>
                  <td className="px-4 py-3">{p.quantityAvailable} {prettyEnum(p.unit)}</td>
                  <td className="px-4 py-3">
                    <div className="flex flex-wrap gap-1">
                      <StatusBadge status={p.moderationStatus} />
                      {!p.available && <span className="rounded-full bg-red-50 px-2 py-0.5 text-[11px] font-semibold text-red-700">Unavailable</span>}
                    </div>
                  </td>
                  <td className="px-4 py-3 text-right">
                    <div className="inline-flex gap-2">
                      <Link to={`/farmer/products/${p.id}/edit`} className="btn-secondary px-2.5 py-1.5 text-xs"><Pencil className="h-3.5 w-3.5" /> Edit</Link>
                      <button onClick={() => setDeleteTarget(p)} className="rounded-xl border border-red-200 px-2.5 py-1.5 text-xs font-semibold text-red-600 hover:bg-red-50"><Trash2 className="h-3.5 w-3.5" /></button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmModal
        open={!!deleteTarget}
        title="Delete product?"
        message={`Remove "${deleteTarget?.name}" permanently from the marketplace?`}
        confirmLabel="Delete"
        danger
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
