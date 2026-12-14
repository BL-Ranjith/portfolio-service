import React, { useEffect, useState } from 'react';

const API_BASE =
  import.meta.env.VITE_API_BASE_URL1 || import.meta.env.VITE_API_BASE_URL || 'http://localhost:8083';

const getAuthHeaders = (userEmail) => {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (userEmail) headers['X-User-Id'] = userEmail;
  return headers;
};

const formatCurrency = (val) => {
  const num = Number(val ?? 0);
  return `₹${num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
};

export default function PortfolioHealth({ userEmail }) {
  const [health, setHealth] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [scope, setScope] = useState('ALL');
  const [pctChange, setPctChange] = useState('-5');
  const [scenario, setScenario] = useState(null);
  const [simLoading, setSimLoading] = useState(false);

  const fetchHealth = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await fetch(`${API_BASE}/api/portfolio/health`, {
        headers: getAuthHeaders(userEmail),
      });
      if (!res.ok) throw new Error('Failed to load portfolio health');
      const data = await res.json();
      setHealth(data);
    } catch (err) {
      setError(err.message || 'Unable to load portfolio health');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchHealth();
  }, [userEmail]);

  useEffect(() => {
    const parsed = parseFloat(pctChange);
    if (!health || health.holdingsCount === 0 || isNaN(parsed)) {
      setScenario(null);
      return;
    }

    const controller = new AbortController();
    const timer = setTimeout(async () => {
      setSimLoading(true);
      try {
        const res = await fetch(`${API_BASE}/api/portfolio/health/what-if`, {
          method: 'POST',
          headers: getAuthHeaders(userEmail),
          body: JSON.stringify({ scope, percentageChange: parsed }),
          signal: controller.signal,
        });
        if (res.ok) {
          const data = await res.json();
          setScenario(data);
        }
      } catch (e) {
        if (e.name !== 'AbortError') {
          // ignore transient abort
        }
      } finally {
        setSimLoading(false);
      }
    }, 250);

    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [scope, pctChange, health, userEmail]);

  if (loading) {
    return <div className="p-6 text-sm text-slate-500">Loading portfolio health analysis...</div>;
  }

  if (error) {
    return <div className="p-6 text-sm text-red-600">{error}</div>;
  }

  if (!health) return null;

  const returnNum = Number(health.totalGainLossPercent ?? 0);
  const isPositiveReturn = returnNum >= 0;

  return (
    <div className="p-6 space-y-6 bg-slate-50 min-h-screen">
      <div>
        <div className="text-xs text-slate-400 mb-1">Portfolio workspace / Portfolio Health</div>
        <h1 className="text-2xl font-bold text-slate-900">Portfolio Health</h1>
      </div>

      {/* Informational Banner */}
      <div className="rounded-lg border border-blue-100 bg-blue-50 px-4 py-3 text-sm text-blue-700">
        {health.disclaimer ||
          'Informational analysis based on your current holdings. This is not investment advice or a prediction.'}
      </div>

      {/* 4 Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <div className="text-xs text-slate-500 mb-2">Portfolio health score</div>
          <div className="text-2xl font-bold text-slate-900">{health.healthScore}/100</div>
          <div className="text-xs text-slate-400 mt-1">{health.profileLabel}</div>
        </div>

        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <div className="text-xs text-slate-500 mb-2">Largest holding weight</div>
          <div className="text-2xl font-bold text-slate-900">
            {Number(health.largestHoldingWeightPercent ?? 0).toFixed(1)}%
          </div>
          <div className="text-xs text-slate-400 mt-1">
            {health.largestHoldingSymbol
              ? `${health.largestHoldingSymbol} is the largest position`
              : 'No holdings'}
          </div>
        </div>

        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <div className="text-xs text-slate-500 mb-2">Number of holdings</div>
          <div className="text-2xl font-bold text-slate-900">{health.holdingsCount}</div>
          <div className="text-xs text-slate-400 mt-1">Stocks in your portfolio</div>
        </div>

        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <div className="text-xs text-slate-500 mb-2">Portfolio return</div>
          <div
            className={`text-2xl font-bold ${
              isPositiveReturn ? 'text-emerald-600' : 'text-rose-600'
            }`}
          >
            {isPositiveReturn ? '+' : ''}
            {returnNum.toFixed(2)}%
          </div>
          <div className="text-xs text-slate-400 mt-1">Unrealized return</div>
        </div>
      </div>

      {/* Allocation & Observations */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">Allocation and concentration</h2>
          <p className="text-xs text-slate-400 mb-4">Share of current portfolio value</p>

          {health.allocations?.length > 0 ? (
            <div className="space-y-4">
              {health.allocations.map((item) => (
                <div key={item.tickerSymbol}>
                  <div className="flex justify-between text-xs font-medium text-slate-700 mb-1">
                    <span>{item.tickerSymbol}</span>
                    <span>
                      {Number(item.weightPercent).toFixed(1)}% · {formatCurrency(item.marketValue)}
                    </span>
                  </div>
                  <div className="w-full h-2 bg-slate-100 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-blue-600 rounded-full"
                      style={{ width: `${Math.min(100, Number(item.weightPercent))}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="text-sm text-slate-400">No holdings to display.</div>
          )}
        </div>

        <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">Health observations</h2>
          <p className="text-xs text-slate-400 mb-4">Factors contributing to the indicative score</p>

          <div className="divide-y divide-slate-100">
            {health.observations?.map((obs, idx) => (
              <div key={idx} className="py-3 flex items-start gap-3 text-sm text-slate-600">
                <span className="inline-flex items-center justify-center w-5 h-5 rounded-full bg-amber-50 text-amber-600 text-xs font-bold shrink-0 mt-0.5">
                  !
                </span>
                <span>{obs}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* What-if Scenario Simulator */}
      <div className="rounded-xl bg-white p-5 border border-slate-200 shadow-sm">
        <h2 className="text-base font-semibold text-slate-900">What-if scenario simulator</h2>
        <p className="text-xs text-slate-400 mb-4">
          Hypothetical movement only; actual holdings will not change.
        </p>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Scenario scope</label>
            <select
              value={scope}
              onChange={(e) => setScope(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Entire portfolio</option>
              {health.allocations?.map((item) => (
                <option key={item.tickerSymbol} value={item.tickerSymbol}>
                  {item.tickerSymbol} ({item.companyName})
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">
              Hypothetical price movement (%)
            </label>
            <input
              type="number"
              step="0.5"
              min="-100"
              max="1000"
              value={pctChange}
              onChange={(e) => setPctChange(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
        </div>

        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 pt-2 border-t border-slate-100">
          <div>
            <div className="text-xs text-slate-400">Current value</div>
            <div className="text-lg font-bold text-slate-900 mt-1">
              {formatCurrency(scenario?.currentValue ?? health.totalCurrentValue)}
            </div>
          </div>

          <div>
            <div className="text-xs text-slate-400">Estimated value</div>
            <div className="text-lg font-bold text-slate-900 mt-1">
              {simLoading ? '...' : formatCurrency(scenario?.estimatedValue ?? health.totalCurrentValue)}
            </div>
          </div>

          <div>
            <div className="text-xs text-slate-400">Estimated impact</div>
            <div
              className={`text-lg font-bold mt-1 ${
                Number(scenario?.estimatedImpact ?? 0) >= 0 ? 'text-emerald-600' : 'text-rose-600'
              }`}
            >
              {formatCurrency(scenario?.estimatedImpact ?? 0)}
            </div>
          </div>

          <div>
            <div className="text-xs text-slate-400">Estimated return</div>
            <div
              className={`text-lg font-bold mt-1 ${
                Number(scenario?.estimatedReturnPercent ?? returnNum) >= 0
                  ? 'text-emerald-600'
                  : 'text-rose-600'
              }`}
            >
              {Number(scenario?.estimatedReturnPercent ?? returnNum).toFixed(2)}%
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
