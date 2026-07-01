interface StatCardProps {
  label: string;
  value: string;
  positive?: boolean;
}

export default function StatCard({ label, value, positive }: StatCardProps) {
  return (
    <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
      <div className="text-xs uppercase tracking-wide text-gray-500">{label}</div>
      <div
        className={
          'mt-1 text-xl font-semibold ' +
          (positive === undefined ? 'text-white' : positive ? 'text-emerald-400' : 'text-rose-400')
        }
      >
        {value}
      </div>
    </div>
  );
}
