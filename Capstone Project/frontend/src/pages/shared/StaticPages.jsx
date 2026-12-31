import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Sprout, ShieldCheck, Truck, Users, Mail, Phone, MapPin, ChevronDown } from 'lucide-react';
import { contactApi } from '../../api/services';
import { extractError } from '../../api/client';
import { useToast } from '../../context/ToastContext';

export function AboutPage() {
  return (
    <div className="mx-auto max-w-5xl space-y-10 px-4 py-12 sm:px-6">
      <div className="text-center">
        <span className="inline-flex items-center gap-1.5 rounded-full bg-brand-100 px-3 py-1 text-xs font-bold text-brand-800">
          <Sprout className="h-3.5 w-3.5" /> Our Mission
        </span>
        <h1 className="mt-4 text-4xl font-extrabold text-slate-900">Empowering Farmers Through Direct Digital Trade</h1>
        <p className="mx-auto mt-3 max-w-2xl text-base text-slate-600">
          AgriConnect eliminates opaque middleman layers by giving farmers direct storefront access to households, retailers, and wholesalers with transparent pricing and dependable fulfillment tracking.
        </p>
      </div>
      <div className="grid gap-5 sm:grid-cols-3">
        {[
          { icon: Users, title: 'Direct Relationships', desc: 'Every listing highlights the verified grower, farm location, harvest date, and farming method.' },
          { icon: ShieldCheck, title: 'Trusted Governance', desc: 'Role-based security, admin farm verification, and verified-purchase reviews protect both sides.' },
          { icon: Truck, title: 'Multi-Farm Logistics', desc: 'Buyers check out once while separate seller-wise suborders streamline farm dispatch.' },
        ].map(({ icon: Icon, title, desc }) => (
          <div key={title} className="card p-6">
            <Icon className="h-7 w-7 text-brand-700" />
            <h3 className="mt-3 text-base font-bold text-slate-900">{title}</h3>
            <p className="mt-1 text-sm text-slate-500">{desc}</p>
          </div>
        ))}
      </div>
    </div>
  );
}

export function ContactPage() {
  const [form, setForm] = useState({ name: '', email: '', phone: '', subject: '', message: '' });
  const [sent, setSent] = useState(false);
  const [loading, setLoading] = useState(false);
  const toast = useToast();

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await contactApi.submit(form);
      setSent(true);
      setForm({ name: '', email: '', phone: '', subject: '', message: '' });
      toast.success('Message submitted successfully!');
    } catch (err) {
      toast.error(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto grid max-w-5xl gap-8 px-4 py-12 sm:px-6 lg:grid-cols-5">
      <div className="space-y-4 lg:col-span-2">
        <h1 className="text-3xl font-extrabold text-slate-900">Contact Us</h1>
        <p className="text-sm text-slate-600">Questions about onboarding your farm, wholesale orders, or platform support? Send us a message.</p>
        <div className="card space-y-3 p-5 text-sm text-slate-700">
          <p className="flex items-center gap-2"><Mail className="h-4 w-4 text-brand-700" /> support@agriconnect.local</p>
          <p className="flex items-center gap-2"><Phone className="h-4 w-4 text-brand-700" /> +91 98765 00000</p>
          <p className="flex items-center gap-2"><MapPin className="h-4 w-4 text-brand-700" /> AgriTech Park, Pune, Maharashtra</p>
        </div>
      </div>

      <form onSubmit={submit} className="card space-y-4 p-6 lg:col-span-3">
        {sent && <div className="rounded-xl bg-emerald-50 p-3 text-sm font-semibold text-emerald-800">Thank you! Your message has been stored and our team will respond soon.</div>}
        <div className="grid gap-4 sm:grid-cols-2">
          <div><label className="label-text">Name *</label><input required className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
          <div><label className="label-text">Email *</label><input required type="email" className="input-field" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></div>
        </div>
        <div className="grid gap-4 sm:grid-cols-2">
          <div><label className="label-text">Phone</label><input className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
          <div><label className="label-text">Subject *</label><input required className="input-field" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })} /></div>
        </div>
        <div><label className="label-text">Message *</label><textarea required rows={4} className="input-field" value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} /></div>
        <button disabled={loading} className="btn-primary">{loading ? 'Sending...' : 'Send Message'}</button>
      </form>
    </div>
  );
}

const FAQS = [
  { q: 'How do farmers join AgriConnect?', a: 'Register with the Farmer role, enter your farm location details, and wait for quick admin verification. You can publish listings right after signing up.' },
  { q: 'Can I buy crops from multiple farmers in one order?', a: 'Yes! Our backend splits your checkout into separate seller-wise suborders so each farmer fulfills and dispatches their items independently.' },
  { q: 'Are online payments real transactions?', a: 'No. This build uses a clearly labeled ONLINE_SIMULATED workflow for demonstration alongside Cash on Delivery (COD). No card numbers or CVVs are ever stored.' },
  { q: 'Are the mandi market prices live official data?', a: 'No. Seeded market price records are tagged SAMPLE_DEMO for comparison and chart demonstrations.' },
  { q: 'When can I review a product?', a: 'Reviews are restricted to verified buyers who have a delivered order containing that product.' },
];

export function FaqPage() {
  const [open, setOpen] = useState(0);
  return (
    <div className="mx-auto max-w-3xl space-y-6 px-4 py-12">
      <h1 className="text-3xl font-extrabold text-slate-900">Frequently Asked Questions</h1>
      <div className="space-y-3">
        {FAQS.map((item, idx) => (
          <div key={item.q} className="card overflow-hidden">
            <button onClick={() => setOpen(open === idx ? -1 : idx)} className="flex w-full items-center justify-between p-5 text-left text-sm font-bold text-slate-900">
              {item.q}
              <ChevronDown className={`h-4 w-4 transition ${open === idx ? 'rotate-180' : ''}`} />
            </button>
            {open === idx && <p className="border-t border-slate-100 px-5 py-4 text-sm text-slate-600">{item.a}</p>}
          </div>
        ))}
      </div>
    </div>
  );
}

export function PrivacyPage() {
  return (
    <div className="mx-auto max-w-3xl space-y-4 px-4 py-12 text-sm leading-relaxed text-slate-600">
      <h1 className="text-3xl font-extrabold text-slate-900">Privacy Policy</h1>
      <p>AgriConnect stores only the account, farm, address, order, and notification information necessary to operate the direct farmer-to-buyer marketplace.</p>
      <p>Passwords are always hashed using BCrypt. We never store raw credit/debit card numbers, CVVs, or banking PINs anywhere in our database.</p>
      <p>Buyers can only view their own private orders, addresses, and payment records. Farmers can only access suborders containing their own produce.</p>
    </div>
  );
}

export function TermsPage() {
  return (
    <div className="mx-auto max-w-3xl space-y-4 px-4 py-12 text-sm leading-relaxed text-slate-600">
      <h1 className="text-3xl font-extrabold text-slate-900">Terms & Conditions</h1>
      <p>Farmers are responsible for the accuracy of crop listings, grades, stock quantities, and harvest dates. Misleading listings may be moderated or removed by platform administrators.</p>
      <p>Order totals, delivery fees, and stock adjustments are computed strictly server-side at checkout. Eligible orders may be cancelled prior to packing/dispatch, which automatically restores stock.</p>
      <p>Demonstration notice: Simulated online payments, mock logistics tracking, and sample mandi prices are provided for demonstration and educational use.</p>
    </div>
  );
}

export function NotFoundPage() {
  return (
    <div className="mx-auto flex max-w-lg flex-col items-center px-4 py-20 text-center">
      <p className="text-6xl font-extrabold text-brand-700">404</p>
      <h1 className="mt-3 text-2xl font-extrabold text-slate-900">Page Not Found</h1>
      <p className="mt-2 text-sm text-slate-500">The page you're looking for doesn't exist or has been moved.</p>
      <Link to="/" className="btn-primary mt-6">Back to Home</Link>
    </div>
  );
}
