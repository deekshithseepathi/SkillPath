import React, { useEffect, useState } from 'react';
import { ChevronDown, ChevronRight, Lock, CheckCircle2, Clock } from 'lucide-react';
import apiClient, { extractErrorMessage } from '../api/apiClient';
import { useToast } from '../context/ToastContext';

export default function RoadmapPage() {
  const { showToast } = useToast();
  const [paths, setPaths] = useState([]);
  const [selectedPath, setSelectedPath] = useState(null);
  const [expandedStages, setExpandedStages] = useState({});
  const [loading, setLoading] = useState(true);
  const [updatingTopicId, setUpdatingTopicId] = useState(null);
  const [error, setError] = useState('');

  const loadPaths = async (preferPathId = null) => {
    setLoading(true);
    setError('');
    try {
      const { data: list } = await apiClient.get('/learning-paths');
      setPaths(list);
      const target =
        (preferPathId && list.find((p) => p.id === preferPathId)) ||
        list.find((p) => p.active) ||
        list[0];
      if (target) {
        await loadPathDetail(target.id);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const loadPathDetail = async (pathId) => {
    const { data: detail } = await apiClient.get(`/learning-paths/${pathId}`);
    setSelectedPath(detail);
    const nextExpanded = {};
    detail.stages.forEach((s, idx) => {
      nextExpanded[s.id] = idx === 0;
    });
    setExpandedStages(nextExpanded);
  };

  useEffect(() => {
    loadPaths();
  }, []);

  const handleEnrollOrSwitch = async (pathId) => {
    try {
      const { data: detail } = await apiClient.post(`/learning-paths/${pathId}/enroll`);
      setSelectedPath(detail);
      const { data: list } = await apiClient.get('/learning-paths');
      setPaths(list);
      showToast(`Active learning path set to ${detail.title}`);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleTopicStatusChange = async (topicId, status) => {
    setUpdatingTopicId(topicId);
    try {
      await apiClient.put(`/topics/${topicId}/progress`, { status });
      await loadPathDetail(selectedPath.id);
      const { data: list } = await apiClient.get('/learning-paths');
      setPaths(list);
      showToast(`Topic marked as ${status.replace('_', ' ').toLowerCase()}`);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setUpdatingTopicId(null);
    }
  };

  const toggleStage = (stageId) => {
    setExpandedStages((prev) => ({ ...prev, [stageId]: !prev[stageId] }));
  };

  if (loading) return <div className="loading-box">Loading learning roadmaps...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Personalized Learning Roadmap</h1>
          <p className="page-subtitle">Choose your career track, satisfy prerequisites in order, and save your progress</p>
        </div>
      </div>

      {/* Career Path Selector Cards */}
      <div className="grid-4" style={{ marginBottom: 24 }}>
        {paths.map((p) => {
          const isSelected = selectedPath?.id === p.id;
          return (
            <div
              key={p.id}
              className="card"
              style={{
                cursor: 'pointer',
                borderColor: isSelected ? 'var(--primary)' : 'var(--border-color)',
                boxShadow: isSelected ? '0 0 0 2px rgba(37,99,235,0.18)' : undefined,
              }}
              onClick={() => loadPathDetail(p.id)}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                <span className="badge badge-primary">{p.estimatedWeeks} weeks</span>
                {p.active && <span className="badge badge-success">Active</span>}
              </div>
              <h3 style={{ margin: '0 0 6px', fontSize: '1.02rem' }}>{p.title}</h3>
              <p style={{ margin: '0 0 12px', fontSize: '0.84rem', color: 'var(--text-secondary)' }}>
                {p.completedTopics}/{p.totalTopics} topics completed
              </p>
              <div className="progress-track">
                <div className="progress-fill" style={{ width: `${p.completionPercentage}%` }} />
              </div>
            </div>
          );
        })}
      </div>

      {/* Selected Path Details */}
      {selectedPath && (
        <div className="card">
          <div className="page-header" style={{ marginBottom: 18 }}>
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
                <h2 style={{ margin: 0 }}>{selectedPath.title}</h2>
                <span className="badge badge-info">{selectedPath.completionPercentage}% Complete</span>
              </div>
              <p style={{ margin: '6px 0 0', color: 'var(--text-secondary)' }}>{selectedPath.description}</p>
            </div>

            {!selectedPath.active && (
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => handleEnrollOrSwitch(selectedPath.id)}
              >
                {selectedPath.enrolled ? 'Switch to This Path' : 'Enroll in Path'}
              </button>
            )}
          </div>

          <div className="progress-track" style={{ height: 10, marginBottom: 24 }}>
            <div className="progress-fill" style={{ width: `${selectedPath.completionPercentage}%` }} />
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            {selectedPath.stages.map((stage) => {
              const isOpen = !!expandedStages[stage.id];
              return (
                <div key={stage.id} style={{ border: '1px solid var(--border-color)', borderRadius: 'var(--radius-md)' }}>
                  <button
                    type="button"
                    onClick={() => toggleStage(stage.id)}
                    style={{
                      width: '100%',
                      background: 'var(--bg-subtle)',
                      border: 'none',
                      padding: '14px 18px',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      cursor: 'pointer',
                      borderRadius: 'var(--radius-md)',
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: 10, textAlign: 'left' }}>
                      {isOpen ? <ChevronDown size={18} /> : <ChevronRight size={18} />}
                      <div>
                        <div style={{ fontWeight: 700, fontSize: '0.98rem', color: 'var(--text-primary)' }}>
                          Stage {stage.stageOrder}: {stage.title}
                        </div>
                        <div style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>
                          {stage.description} · Est. {stage.estimatedHours} hrs
                        </div>
                      </div>
                    </div>
                    <span className="badge badge-neutral">
                      {stage.completedTopics}/{stage.totalTopics} done
                    </span>
                  </button>

                  {isOpen && (
                    <div style={{ padding: '12px 18px', display: 'flex', flexDirection: 'column', gap: 12 }}>
                      {stage.topics.map((topic) => (
                        <div
                          key={topic.id}
                          style={{
                            padding: 14,
                            border: '1px solid var(--border-color)',
                            borderRadius: 'var(--radius-sm)',
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'flex-start',
                            gap: 16,
                            flexWrap: 'wrap',
                            background: topic.unlocked ? '#ffffff' : '#f8fafc',
                          }}
                        >
                          <div style={{ flex: 1, minWidth: 240 }}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                              {!topic.unlocked && <Lock size={15} color="#64748b" />}
                              {topic.status === 'COMPLETED' && <CheckCircle2 size={16} color="#16a34a" />}
                              {topic.status === 'IN_PROGRESS' && <Clock size={16} color="#d97706" />}
                              <strong style={{ fontSize: '0.95rem' }}>{topic.title}</strong>
                              <span className="badge badge-neutral">{topic.estimatedHours}h</span>
                            </div>
                            <p style={{ margin: '6px 0', fontSize: '0.87rem', color: 'var(--text-secondary)' }}>
                              {topic.description}
                            </p>
                            {topic.resourceSummary && (
                              <div style={{ fontSize: '0.82rem', color: 'var(--primary)' }}>
                                Practice focus: {topic.resourceSummary}
                              </div>
                            )}
                            {topic.prerequisites.length > 0 && (
                              <div style={{ marginTop: 8, display: 'flex', gap: 6, flexWrap: 'wrap', alignItems: 'center' }}>
                                <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)', fontWeight: 600 }}>
                                  Prerequisites:
                                </span>
                                {topic.prerequisites.map((pr) => (
                                  <span key={pr.id} className={`badge ${pr.completed ? 'badge-success' : 'badge-warning'}`}>
                                    {pr.title} {pr.completed ? '✓' : '(Required)'}
                                  </span>
                                ))}
                              </div>
                            )}
                          </div>

                          <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                            <select
                              className="form-control"
                              style={{ width: 155 }}
                              disabled={!topic.unlocked || updatingTopicId === topic.id}
                              value={topic.status}
                              onChange={(e) => handleTopicStatusChange(topic.id, e.target.value)}
                            >
                              <option value="NOT_STARTED">Not Started</option>
                              <option value="IN_PROGRESS">In Progress</option>
                              <option value="COMPLETED">Completed</option>
                            </select>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}
