import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Upload } from 'lucide-react';
import { categoryApi, productApi, farmerApi } from '../../api/services';
import { extractError, resolveAssetUrl } from '../../api/client';
import { UNITS, GRADES, FARMING_METHODS, INDIAN_STATES, prettyEnum } from '../../utils/format';
import { useToast } from '../../context/ToastContext';
import { LoadingSpinner, ErrorBanner } from '../../components/UI';

export default function ProductFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const toast = useToast();

  const [categories, setCategories] = useState([]);
  const [images, setImages] = useState([]);
  const [uploadFile, setUploadFile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const [form, setForm] = useState({
    name: '',
    categoryId: '',
    description: '',
    cropVariety: '',
    quantityAvailable: '',
    unit: 'KG',
    pricePerUnit: '',
    minOrderQuantity: '1',
    harvestDate: '',
    qualityGrade: 'A',
    farmingMethod: 'ORGANIC',
    state: 'Maharashtra',
    district: '',
    village: '',
    available: true,
    initialImageUrl: '',
  });

  useEffect(() => {
    const tasks = [categoryApi.listActive()];
    if (isEdit) tasks.push(productApi.getById(id));
    else tasks.push(farmerApi.getMyProfile().catch(() => null));

    Promise.all(tasks)
      .then(([catRes, second]) => {
        const cats = catRes.data.data || [];
        setCategories(cats);
        if (isEdit && second?.data?.data) {
          const p = second.data.data;
          setForm({
            name: p.name || '',
            categoryId: p.categoryId || '',
            description: p.description || '',
            cropVariety: p.cropVariety || '',
            quantityAvailable: p.quantityAvailable ?? '',
            unit: p.unit || 'KG',
            pricePerUnit: p.pricePerUnit ?? '',
            minOrderQuantity: p.minOrderQuantity ?? '1',
            harvestDate: p.harvestDate || '',
            qualityGrade: p.qualityGrade || 'A',
            farmingMethod: p.farmingMethod || 'ORGANIC',
            state: p.state || 'Maharashtra',
            district: p.district || '',
            village: p.village || '',
            available: !!p.available,
            initialImageUrl: '',
          });
          setImages(p.images || []);
        } else {
          const fp = second?.data?.data;
          setForm((prev) => ({
            ...prev,
            categoryId: cats[0]?.id || '',
            state: fp?.state || prev.state,
            district: fp?.district || prev.district,
            village: fp?.village || prev.village,
          }));
        }
      })
      .catch((e) => setError(extractError(e)))
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      const payload = {
        ...form,
        categoryId: Number(form.categoryId),
        quantityAvailable: Number(form.quantityAvailable),
        pricePerUnit: Number(form.pricePerUnit),
        minOrderQuantity: Number(form.minOrderQuantity),
        harvestDate: form.harvestDate || null,
      };
      let productId = id;
      if (isEdit) {
        await productApi.update(id, payload);
        toast.success('Product updated successfully.');
      } else {
        const res = await productApi.create(payload);
        productId = res.data.data.id;
        toast.success('Product published to the marketplace!');
      }
      if (uploadFile && productId) {
        await productApi.uploadImage(productId, uploadFile, images.length === 0);
      }
      navigate('/farmer/products');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setSaving(false);
    }
  };

  const deleteExistingImage = async (imageId) => {
    try {
      await productApi.deleteImage(id, imageId);
      setImages((prev) => prev.filter((img) => img.id !== imageId));
      toast.success('Image removed.');
    } catch (e) {
      toast.error(extractError(e));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-slate-900">{isEdit ? 'Edit Product Listing' : 'Add Agricultural Product'}</h1>
        <p className="text-sm text-slate-500">Provide clear harvest, grade, stock, and pricing details for buyers.</p>
      </div>
      <ErrorBanner message={error} />

      <form onSubmit={handleSubmit} className="card space-y-5 p-6 sm:p-8">
        <div className="grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="label-text">Product Name *</label>
            <input required className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="e.g., Organic Vine Tomatoes" />
          </div>
          <div>
            <label className="label-text">Category *</label>
            <select required className="input-field" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Crop Variety</label>
            <input className="input-field" value={form.cropVariety} onChange={(e) => setForm({ ...form, cropVariety: e.target.value })} placeholder="e.g., Hybrid Roma, Pusa 1121" />
          </div>
          <div className="sm:col-span-2">
            <label className="label-text">Description *</label>
            <textarea required rows={3} className="input-field" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Available Quantity *</label>
            <input required type="number" min="0" step="0.1" className="input-field" value={form.quantityAvailable} onChange={(e) => setForm({ ...form, quantityAvailable: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Unit *</label>
            <select className="input-field" value={form.unit} onChange={(e) => setForm({ ...form, unit: e.target.value })}>
              {UNITS.map((u) => <option key={u} value={u}>{prettyEnum(u)}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Price per Unit (₹) *</label>
            <input required type="number" min="0.01" step="0.01" className="input-field" value={form.pricePerUnit} onChange={(e) => setForm({ ...form, pricePerUnit: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Min Order Qty *</label>
            <input required type="number" min="0.1" step="0.1" className="input-field" value={form.minOrderQuantity} onChange={(e) => setForm({ ...form, minOrderQuantity: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Quality Grade *</label>
            <select className="input-field" value={form.qualityGrade} onChange={(e) => setForm({ ...form, qualityGrade: e.target.value })}>
              {GRADES.map((g) => <option key={g} value={g}>{prettyEnum(g)}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Farming Method *</label>
            <select className="input-field" value={form.farmingMethod} onChange={(e) => setForm({ ...form, farmingMethod: e.target.value })}>
              {FARMING_METHODS.map((m) => <option key={m} value={m}>{prettyEnum(m)}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">Harvest Date</label>
            <input type="date" className="input-field" value={form.harvestDate} onChange={(e) => setForm({ ...form, harvestDate: e.target.value })} />
          </div>
          <div>
            <label className="label-text">State *</label>
            <select className="input-field" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })}>
              {INDIAN_STATES.map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div>
            <label className="label-text">District *</label>
            <input required className="input-field" value={form.district} onChange={(e) => setForm({ ...form, district: e.target.value })} />
          </div>
          <div>
            <label className="label-text">Village</label>
            <input className="input-field" value={form.village} onChange={(e) => setForm({ ...form, village: e.target.value })} />
          </div>
        </div>

        <label className="flex items-center gap-2 text-sm font-semibold text-slate-700">
          <input type="checkbox" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
          Available for immediate orders
        </label>

        <div className="space-y-3 border-t border-slate-100 pt-4">
          <label className="label-text flex items-center gap-1.5"><Upload className="h-3.5 w-3.5" /> Product Image (JPG/PNG/WEBP, max 5 MB)</label>
          <input type="file" accept="image/jpeg,image/png,image/webp" onChange={(e) => setUploadFile(e.target.files?.[0] || null)} className="text-sm" />
          {!isEdit && (
            <input className="input-field text-xs" value={form.initialImageUrl} onChange={(e) => setForm({ ...form, initialImageUrl: e.target.value })} placeholder="Or paste an optional public image URL..." />
          )}
          {images.length > 0 && (
            <div className="flex flex-wrap gap-3 pt-2">
              {images.map((img) => (
                <div key={img.id} className="relative">
                  <img src={resolveAssetUrl(img.imageUrl)} alt="" className="h-20 w-20 rounded-xl object-cover" />
                  <button type="button" onClick={() => deleteExistingImage(img.id)} className="absolute -right-1.5 -top-1.5 rounded-full bg-red-600 px-1.5 text-xs font-bold text-white">×</button>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="flex gap-3 pt-2">
          <button type="submit" disabled={saving} className="btn-primary">{saving ? 'Saving...' : isEdit ? 'Save Changes' : 'Publish Product'}</button>
          <button type="button" onClick={() => navigate('/farmer/products')} className="btn-secondary">Cancel</button>
        </div>
      </form>
    </div>
  );
}
