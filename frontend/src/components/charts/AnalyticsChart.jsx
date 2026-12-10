import {
  ResponsiveContainer, LineChart, Line, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend
} from 'recharts';

const COLORS = ['#0369A1', '#06B6D4', '#0D9488', '#F59E0B', '#DC2626'];

export default function AnalyticsChart({ title, type = 'line', data = [], xKey = 'date', yKey = 'litres', nameKey = 'source' }) {
  return (
    <div className="card">
      <div className="card-title">{title}</div>
      {data.length === 0 ? (
        <div style={{ height: 240, display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)', fontSize: '0.88rem' }}>
          No chart data available for selected range.
        </div>
      ) : (
        <div style={{ width: '100%', height: 260 }}>
          <ResponsiveContainer>
            {type === 'line' ? (
              <LineChart data={data}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                <XAxis dataKey={xKey} fontSize={12} />
                <YAxis fontSize={12} />
                <Tooltip />
                <Line type="monotone" dataKey={yKey} stroke="#0369A1" strokeWidth={2.5} dot={{ r: 3 }} />
              </LineChart>
            ) : type === 'bar' ? (
              <BarChart data={data}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                <XAxis dataKey={xKey} fontSize={12} />
                <YAxis fontSize={12} />
                <Tooltip />
                <Bar dataKey={yKey} fill="#06B6D4" radius={[6, 6, 0, 0]} />
              </BarChart>
            ) : (
              <PieChart>
                <Pie data={data} dataKey={yKey} nameKey={nameKey} cx="50%" cy="50%" outerRadius={85} label>
                  {data.map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            )}
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
