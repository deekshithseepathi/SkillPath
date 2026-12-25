import React, { useEffect, useState } from 'react';
import { CheckCircle2, XCircle, AlertTriangle } from 'lucide-react';
import apiClient, { extractErrorMessage } from '../api/apiClient';
import { useToast } from '../context/ToastContext';

export default function AssessmentPage() {
  const { showToast } = useToast();
  const [catalog, setCatalog] = useState([]);
  const [selectedTech, setSelectedTech] = useState('');
  const [selectedTopic, setSelectedTopic] = useState('');
  const [questions, setQuestions] = useState([]);
  const [answers, setAnswers] = useState({});
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [weakTopics, setWeakTopics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const loadInitial = async () => {
    setLoading(true);
    try {
      const [catRes, histRes, weakRes] = await Promise.all([
        apiClient.get('/assessments'),
        apiClient.get('/assessments/history'),
        apiClient.get('/assessments/weak-topics'),
      ]);
      setCatalog(catRes.data);
      setHistory(histRes.data);
      setWeakTopics(weakRes.data);
      if (catRes.data.length > 0) {
        setSelectedTech(catRes.data[0].technology);
        setSelectedTopic(catRes.data[0].topics[0] || '');
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadInitial();
  }, []);

  const currentTopics = catalog.find((c) => c.technology === selectedTech)?.topics || [];

  const handleTechChange = (tech) => {
    setSelectedTech(tech);
    const nextTopics = catalog.find((c) => c.technology === tech)?.topics || [];
    setSelectedTopic(nextTopics[0] || '');
    setQuestions([]);
    setResult(null);
  };

  const startAssessment = async () => {
    if (!selectedTech || !selectedTopic) return;
    setError('');
    setResult(null);
    setAnswers({});
    try {
      const { data } = await apiClient.get('/assessments/questions', {
        params: { technology: selectedTech, topic: selectedTopic },
      });
      setQuestions(data);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      const payload = {
        technology: selectedTech,
        topic: selectedTopic,
        answers: questions.map((q) => ({
          questionId: q.id,
          selectedOptionId: answers[q.id] || null,
        })),
      };
      const { data } = await apiClient.post('/assessments/submit', payload);
      setResult(data);
      setQuestions([]);
      const [histRes, weakRes] = await Promise.all([
        apiClient.get('/assessments/history'),
        apiClient.get('/assessments/weak-topics'),
      ]);
      setHistory(histRes.data);
      setWeakTopics(weakRes.data);
      showToast(`Assessment submitted: ${data.scorePercentage}% (${data.performanceLevel})`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <div className="loading-box">Loading skill assessments...</div>;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Skill Assessment System</h1>
          <p className="page-subtitle">Measure true technical understanding and uncover weak topics</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {/* Selector Card */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', gap: 14, flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="form-group" style={{ minWidth: 200, marginBottom: 0 }}>
            <label className="form-label">Technology</label>
            <select
              className="form-control"
              value={selectedTech}
              onChange={(e) => handleTechChange(e.target.value)}
            >
              {catalog.map((c) => (
                <option key={c.technology} value={c.technology}>
                  {c.technology}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group" style={{ minWidth: 220, marginBottom: 0 }}>
            <label className="form-label">Topic</label>
            <select
              className="form-control"
              value={selectedTopic}
              onChange={(e) => setSelectedTopic(e.target.value)}
            >
              {currentTopics.map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </select>
          </div>

          <button type="button" className="btn btn-primary" onClick={startAssessment}>
            Start Assessment
          </button>
        </div>
      </div>

      {/* Active Quiz */}
      {questions.length > 0 && (
        <form onSubmit={handleSubmit} className="card" style={{ marginBottom: 20 }}>
          <h3 style={{ marginTop: 0 }}>
            {selectedTech} — {selectedTopic} ({questions.length} Questions)
          </h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            {questions.map((q, idx) => (
              <div key={q.id} style={{ padding: 14, border: '1px solid var(--border-color)', borderRadius: 'var(--radius-md)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                  <strong>Q{idx + 1}. {q.questionText}</strong>
                  <span className="badge badge-neutral">{q.difficultyLevel}</span>
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                  {q.options.map((opt) => (
                    <label
                      key={opt.id}
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        gap: 10,
                        padding: '8px 10px',
                        borderRadius: 'var(--radius-sm)',
                        background: answers[q.id] === opt.id ? 'var(--primary-soft)' : 'var(--bg-subtle)',
                        cursor: 'pointer',
                      }}
                    >
                      <input
                        type="radio"
                        name={`q-${q.id}`}
                        checked={answers[q.id] === opt.id}
                        onChange={() => setAnswers({ ...answers, [q.id]: opt.id })}
                      />
                      <span>
                        <strong>{opt.optionLabel}.</strong> {opt.optionText}
                      </span>
                    </label>
                  ))}
                </div>
              </div>
            ))}
          </div>

          <button type="submit" className="btn btn-primary" style={{ marginTop: 18 }} disabled={submitting}>
            {submitting ? 'Grading...' : 'Submit Assessment'}
          </button>
        </form>
      )}

      {/* Assessment Result */}
      {result && (
        <div className="card" style={{ marginBottom: 20 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
            <div>
              <h2 style={{ margin: 0 }}>
                Result: {result.correctAnswers}/{result.totalQuestions} ({result.scorePercentage}%)
              </h2>
              <p style={{ margin: '6px 0 0', color: 'var(--text-secondary)' }}>{result.recommendation}</p>
            </div>
            <span className={`badge ${result.scorePercentage >= 75 ? 'badge-success' : result.scorePercentage >= 50 ? 'badge-warning' : 'badge-danger'}`}>
              {result.performanceLevel}
            </span>
          </div>

          <div style={{ marginTop: 18, display: 'flex', flexDirection: 'column', gap: 12 }}>
            {result.details.map((d, idx) => (
              <div
                key={d.questionId}
                style={{
                  padding: 12,
                  borderRadius: 'var(--radius-sm)',
                  border: `1px solid ${d.correct ? '#bbf7d0' : '#fecaca'}`,
                  background: d.correct ? '#f0fdf4' : '#fef2f2',
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 600 }}>
                  {d.correct ? <CheckCircle2 size={16} color="#16a34a" /> : <XCircle size={16} color="#dc2626" />}
                  <span>Q{idx + 1}. {d.questionText}</span>
                </div>
                <div style={{ fontSize: '0.86rem', marginTop: 6 }}>
                  Your answer: <strong>{d.selectedOptionText}</strong> · Correct answer: <strong>{d.correctOptionText}</strong>
                </div>
                <div style={{ fontSize: '0.84rem', color: 'var(--text-secondary)', marginTop: 4 }}>
                  Explanation: {d.explanation}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Weak Topics + History */}
      <div className="grid-2">
        <div className="card">
          <h3 style={{ marginTop: 0, display: 'flex', alignItems: 'center', gap: 8 }}>
            <AlertTriangle size={18} color="#d97706" /> Weak Topics Identified
          </h3>
          {weakTopics.length === 0 ? (
            <div className="empty-state">No weak topics detected yet.</div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {weakTopics.map((wt) => (
                <div key={`${wt.technology}-${wt.topic}`} className="alert alert-warning" style={{ marginBottom: 0 }}>
                  <strong>{wt.technology} — {wt.topic}</strong> (Avg: {wt.averageScore}%, Attempts: {wt.attemptsCount})
                  <div style={{ fontSize: '0.85rem', marginTop: 4 }}>{wt.recommendation}</div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <h3 style={{ marginTop: 0 }}>Assessment History</h3>
          {history.length === 0 ? (
            <div className="empty-state">You have not taken any assessments yet.</div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {history.map((h) => (
                <div
                  key={h.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    padding: '10px 12px',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-sm)',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 600 }}>{h.technology} — {h.topic}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                      {h.correctAnswers}/{h.totalQuestions} correct · {new Date(h.createdAt).toLocaleDateString()}
                    </div>
                  </div>
                  <span className={`badge ${h.scorePercentage >= 75 ? 'badge-success' : h.scorePercentage >= 50 ? 'badge-warning' : 'badge-danger'}`}>
                    {h.scorePercentage}% ({h.performanceLevel})
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
