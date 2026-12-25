import React, { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  LineChart,
  Line,
  PieChart,
  Pie,
  Cell,
  AreaChart,
  Area,
  Legend,
} from 'recharts';
import apiClient, { extractErrorMessage } from '../api/apiClient';

const PIE_COLORS = ['#2563eb', '#0ea5e9', '#16a34a', '#f59e0b', '#dc2626', '#8b5cf6', '#64748b'];

export default function DashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    apiClient
      .get('/analytics/dashboard')
      .then((res) => setData(res.data))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading-box">Loading your analytics dashboard...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;
  if (!data) return null;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Progress Analytics Dashboard</h1>
          <p className="page-subtitle">Real-time overview of your learning, assessments, projects, and job search</p>
        </div>
      </div>

      {/* Top KPI Cards */}
      <div className="grid-4" style={{ marginBottom: 24 }}>
        <div className="card stat-card">
          <span className="stat-label">Learning Progress</span>
          <span className="stat-value">{data.overallLearningProgressPercentage}%</span>
          <span className="stat-hint">
            {data.completedTopics} completed · {data.pendingTopics} pending ({data.enrolledLearningPaths}/{data.totalLearningPaths} paths)
          </span>
        </div>

        <div className="card stat-card">
          <span className="stat-label">Assessment Average</span>
          <span className="stat-value">{data.averageAssessmentScore}%</span>
          <span className="stat-hint">
            {data.totalAssessments} attempts · Best: {data.bestAssessmentScore}%
          </span>
        </div>

        <div className="card stat-card">
          <span className="stat-label">Projects Portfolio</span>
          <span className="stat-value">{data.completedProjects} / {data.totalProjects}</span>
          <span className="stat-hint">
            {data.inProgressProjects} currently in progress
          </span>
        </div>

        <div className="card stat-card">
          <span className="stat-label">Job Applications</span>
          <span className="stat-value">{data.totalJobApplications}</span>
          <span className="stat-hint">
            {data.interviewsCount} interviews · {data.offersCount} offers · {data.rejectionsCount} rejected
          </span>
        </div>
      </div>

      {/* Charts Row 1 */}
      <div className="grid-2" style={{ marginBottom: 20 }}>
        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Learning Path Completion (%)</h3>
          <div style={{ width: '100%', height: 270 }}>
            <ResponsiveContainer>
              <BarChart data={data.learningProgressChart} margin={{ top: 10, right: 16, left: -10, bottom: 10 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="pathTitle" tick={{ fontSize: 11 }} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="completionPercentage" name="Completion %" fill="#2563eb" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Assessment Performance Trend</h3>
          {data.assessmentPerformanceChart.length === 0 ? (
            <div className="empty-state">Take an assessment to see your score trend here.</div>
          ) : (
            <div style={{ width: '100%', height: 270 }}>
              <ResponsiveContainer>
                <LineChart data={data.assessmentPerformanceChart} margin={{ top: 10, right: 16, left: -10, bottom: 10 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="label" tick={{ fontSize: 11 }} />
                  <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="scorePercentage" name="Score %" stroke="#16a34a" strokeWidth={3} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>
      </div>

      {/* Charts Row 2 */}
      <div className="grid-2" style={{ marginBottom: 20 }}>
        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Job Application Status</h3>
          {data.jobStatusChart.length === 0 ? (
            <div className="empty-state">No job applications tracked yet.</div>
          ) : (
            <div style={{ width: '100%', height: 270 }}>
              <ResponsiveContainer>
                <PieChart>
                  <Pie
                    data={data.jobStatusChart}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    outerRadius={90}
                    label
                  >
                    {data.jobStatusChart.map((entry, idx) => (
                      <Cell key={entry.name} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>

        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Project Completion Breakdown</h3>
          {data.totalProjects === 0 ? (
            <div className="empty-state">Add your first project to track completion status.</div>
          ) : (
            <div style={{ width: '100%', height: 270 }}>
              <ResponsiveContainer>
                <BarChart data={data.projectCompletionChart} margin={{ top: 10, right: 16, left: -10, bottom: 10 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="value" name="Projects" fill="#0ea5e9" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>
      </div>

      {/* Weekly Activity & Weak Topics */}
      <div className="grid-2">
        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Weekly Learning Activity (Minutes)</h3>
          <div style={{ width: '100%', height: 240 }}>
            <ResponsiveContainer>
              <AreaChart data={data.weeklyActivityChart} margin={{ top: 10, right: 16, left: -10, bottom: 10 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Area type="monotone" dataKey="minutes" name="Minutes" stroke="#2563eb" fill="#dbeafe" strokeWidth={2} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <h3 style={{ marginTop: 0, marginBottom: 14 }}>Weak Topics & Recommendations</h3>
          {data.weakestTopics.length === 0 ? (
            <div className="empty-state">
              {data.totalAssessments === 0
                ? 'Complete skill assessments to identify weak areas.'
                : 'Great job! No weak topics below 70% detected.'}
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {data.weakestTopics.map((wt) => (
                <div key={`${wt.technology}-${wt.topic}`} className="alert alert-warning" style={{ marginBottom: 0 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 700, marginBottom: 4 }}>
                    <span>{wt.technology} — {wt.topic}</span>
                    <span>Avg: {wt.averageScore}%</span>
                  </div>
                  <div style={{ fontSize: '0.86rem' }}>{wt.recommendation}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
