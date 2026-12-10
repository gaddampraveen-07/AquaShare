import { useCallback, useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { CreditCard, Plus } from 'lucide-react';
import { expenseApi } from '../../services/aquashareService';
import { useManagerApartment } from './useManagerApartment';
import DataTable from '../../components/common/DataTable';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { formatCurrency, formatDateTime, getErrorMessage } from '../../utils/formatters';

export default function ExpensesPage() {
  const { selectedApartment, loading: aptLoading } = useManagerApartment();
  const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAdd, setShowAdd] = useState(false);
  const [form, setForm] = useState({ category: 'MAINTENANCE', description: '', amount: 1500, paymentMethod: 'MANUAL', paymentStatus: 'PENDING' });

  const load = useCallback(async () => {
    if (!selectedApartment) { setLoading(false); return; }
    setLoading(true);
    try {
      const page = await expenseApi.getExpenses(selectedApartment.id);
      setExpenses(page.content || []);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [selectedApartment]);

  useEffect(() => { load(); }, [load]);

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await expenseApi.createExpense({ ...form, apartmentId: selectedApartment.id, amount: Number(form.amount) });
      toast.success('Expense recorded');
      setShowAdd(false);
      setForm({ category: 'MAINTENANCE', description: '', amount: 1500, paymentMethod: 'MANUAL', paymentStatus: 'PENDING' });
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleSimulatePay = async (exp) => {
    try {
      await expenseApi.simulatePayment(exp.id);
      toast.success('Simulated payment recorded (demo workflow — no real bank charge)');
      load();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (aptLoading || loading) return <LoadingSpinner />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Water Expenses & Payments</h1>
          <p className="page-subtitle">Track tanker orders, municipal charges, and maintenance (Simulated payment workflow)</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowAdd(true)}>
          <Plus size={16} /> Record Expense
        </button>
      </div>

      <div className="card">
        <DataTable
          data={expenses}
          columns={[
            { header: 'Code', accessor: 'expenseCode' },
            { header: 'Category', render: (e) => <span className="badge badge-info">{e.category}</span>, accessor: 'category' },
            { header: 'Description', accessor: 'description' },
            { header: 'Amount', render: (e) => <strong>{formatCurrency(e.amount)}</strong>, accessor: 'amount' },
            { header: 'Status', render: (e) => <span className={`badge ${e.paymentStatus === 'PAID' ? 'badge-success' : 'badge-warning'}`}>{e.paymentStatus}</span>, accessor: 'paymentStatus' },
            { header: 'Reference', accessor: 'transactionReference' },
            { header: 'Date', accessor: (e) => formatDateTime(e.expenseDate) },
            {
              header: 'Action',
              render: (e) => e.paymentStatus !== 'PAID' ? (
                <button type="button" className="btn btn-sm btn-primary" onClick={() => handleSimulatePay(e)}>
                  <CreditCard size={13} /> Simulate Pay
                </button>
              ) : 'Settled',
              accessor: 'id',
            },
          ]}
        />
      </div>

      {showAdd && (
        <div className="modal-backdrop">
          <form className="modal-panel" onSubmit={handleAdd}>
            <h3 style={{ marginBottom: '1rem' }}>Record Water Expense</h3>
            <div className="form-group">
              <label className="form-label">Category</label>
              <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                <option value="MAINTENANCE">MAINTENANCE</option>
                <option value="MUNICIPAL_CHARGE">MUNICIPAL_CHARGE</option>
                <option value="REGULAR_TANKER">REGULAR_TANKER</option>
                <option value="EMERGENCY_TANKER">EMERGENCY_TANKER</option>
                <option value="SHARED_TANKER">SHARED_TANKER</option>
                <option value="OTHER">OTHER</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Description</label>
              <input required value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            </div>
            <div className="grid grid-2" style={{ gap: '0.75rem' }}>
              <div className="form-group">
                <label className="form-label">Amount (₹)</label>
                <input type="number" min={1} required value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Payment Status</label>
                <select value={form.paymentStatus} onChange={(e) => setForm({ ...form, paymentStatus: e.target.value })}>
                  <option value="PENDING">PENDING</option>
                  <option value="PAID">PAID</option>
                </select>
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.6rem' }}>
              <button type="button" className="btn btn-secondary" onClick={() => setShowAdd(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Save Expense</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
