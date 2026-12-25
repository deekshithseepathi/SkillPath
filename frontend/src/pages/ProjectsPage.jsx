import React, { useEffect, useState } from 'react';
import { Plus, Copy, ExternalLink, Trash2, Edit2 } from 'lucide-react';
import apiClient, { extractErrorMessage } from '../api/apiClient';
import { useToast } from '../context/ToastContext';
import ConfirmDialog from '../components/ConfirmDialog';

const emptyChecklist = {
  understandsArchitecture: false,
  understandsFrontend: false,
  understandsBackend: false,
  understandsDatabase: false,
  understandsApi: false,
  understandsAuth: false,
  understandsErrorHandling: false,
  understandsDeployment: false,
};

const emptyForm = {
  title: '',
  description: '',
  features: '',
  status: 'PLANNING',
  githubUrl: '',
  liveUrl: '',
  startDate: '',
  completionDate: '',
  canExplainIndependently: 'PARTIALLY',
  technologiesText: '',
  knowledgeChecklist: { ...emptyChecklist },
};

const checklistFields = [
  ['understandsArchitecture', 'Project Architecture'],
  ['understandsFrontend', 'Frontend Implementation'],
  ['understandsBackend', 'Backend Implementation'],
  ['understandsDatabase', 'Database Design'],
  ['understandsApi', 'API Communication'],
  ['understandsAuth', 'Authentication'],
  ['understandsErrorHandling', 'Error Handling'],
  ['understandsDeployment', 'Deployment'],
];

export default function ProjectsPage() {
  const { showToast } = useToast();
  const [projects, setProjects] = useState([]);
  const [tab, setTab] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [saving, setSaving] = useState(false);

  const loadProjects = async () => {
    setLoading(true);
    try {
      const { data } = await apiClient.get('/projects');
      setProjects(data);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProjects();
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(emptyForm);
    setModalOpen(true);
  };

  const openEdit = (p) => {
    setEditingId(p.id);
    setForm({
      title: p.title,
      description: p.description,
      features: p.features || '',
      status: p.status,
      githubUrl: p.githubUrl || '',
      liveUrl: p.liveUrl || '',
      startDate: p.startDate || '',
      completionDate: p.completionDate || '',
      canExplainIndependently: p.canExplainIndependently || 'PARTIALLY',
      technologiesText: (p.technologies || []).join(', '),
      knowledgeChecklist: p.knowledgeChecklist || { ...emptyChecklist },
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    const payload = {
      title: form.title,
      description: form.description,
      features: form.features,
      status: form.status,
      githubUrl: form.githubUrl || null,
      liveUrl: form.liveUrl || null,
      startDate: form.startDate || null,
      completionDate: form.completionDate || null,
      canExplainIndependently: form.canExplainIndependently,
      technologies: form.technologiesText
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean),
      knowledgeChecklist: form.knowledgeChecklist,
    };

    try {
      if (editingId) {
        await apiClient.put(`/projects/${editingId}`, payload);
        showToast('Project updated');
      } else {
        await apiClient.post('/projects', payload);
        showToast('Project added');
      }
      setModalOpen(false);
      await loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await apiClient.delete(`/projects/${deleteTarget.id}`);
      showToast('Project deleted');
      setDeleteTarget(null);
      await loadProjects();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const copyGithub = (url) => {
    navigator.clipboard.writeText(url);
    showToast('GitHub URL copied to clipboard');
  };

  const displayed = tab === 'PORTFOLIO' ? projects.filter((p) => p.status === 'COMPLETED') : projects;

  if (loading) return <div className="loading-box">Loading projects...</div>;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Project Builder &amp; Portfolio</h1>
          <p className="page-subtitle">Track builds, verify your technical understanding, and showcase completed projects</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          <Plus size={16} /> Add Project
        </button>
      </div>

      <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
        <button
          type="button"
          className={`btn ${tab === 'ALL' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => setTab('ALL')}
        >
          All Projects ({projects.length})
        </button>
        <button
          type="button"
          className={`btn ${tab === 'PORTFOLIO' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => setTab('PORTFOLIO')}
        >
          Completed Portfolio ({projects.filter((p) => p.status === 'COMPLETED').length})
        </button>
      </div>

      {displayed.length === 0 ? (
        <div className="card empty-state">
          {tab === 'PORTFOLIO'
            ? 'No completed projects yet. Mark a project as Completed to showcase it in your portfolio.'
            : 'No projects added yet. Click "Add Project" to start building your portfolio.'}
        </div>
      ) : (
        <div className="grid-2">
          {displayed.map((p) => (
            <div key={p.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 10 }}>
                <div>
                  <h3 style={{ margin: 0 }}>{p.title}</h3>
                  <span className={`badge ${p.status === 'COMPLETED' ? 'badge-success' : p.status === 'IN_PROGRESS' ? 'badge-warning' : 'badge-neutral'}`} style={{ marginTop: 6 }}>
                    {p.status.replace('_', ' ')}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: 6 }}>
                  <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(p)} aria-label="Edit project">
                    <Edit2 size={14} />
                  </button>
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleteTarget(p)} aria-label="Delete project">
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>

              <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.9rem' }}>{p.description}</p>

              {p.technologies?.length > 0 && (
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {p.technologies.map((tech) => (
                    <span key={tech} className="badge badge-primary">{tech}</span>
                  ))}
                </div>
              )}

              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.82rem', marginBottom: 4 }}>
                  <span>Technical Understanding Checklist</span>
                  <strong>{p.checklistCompletedCount}/{p.checklistTotalCount}</strong>
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${(p.checklistCompletedCount / p.checklistTotalCount) * 100}%` }} />
                </div>
              </div>

              <div style={{ fontSize: '0.83rem', color: 'var(--text-secondary)' }}>
                Explain independently: <strong>{p.canExplainIndependently.replace(/_/g, ' ')}</strong>
              </div>

              <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginTop: 'auto' }}>
                {p.githubUrl && (
                  <>
                    <button type="button" className="btn btn-secondary btn-sm" onClick={() => copyGithub(p.githubUrl)}>
                      <Copy size={14} /> Copy GitHub URL
                    </button>
                    <a href={p.githubUrl} target="_blank" rel="noreferrer" className="btn btn-secondary btn-sm">
                      <ExternalLink size={14} /> GitHub
                    </a>
                  </>
                )}
                {p.liveUrl && (
                  <a href={p.liveUrl} target="_blank" rel="noreferrer" className="btn btn-secondary btn-sm">
                    <ExternalLink size={14} /> Live Demo
                  </a>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal-panel">
            <h2 style={{ marginTop: 0 }}>{editingId ? 'Edit Project' : 'Add Project'}</h2>
            <form onSubmit={handleSave}>
              <div className="form-group">
                <label className="form-label">Project Title</label>
                <input
                  type="text"
                  className="form-control"
                  required
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label className="form-label">Description</label>
                <textarea
                  rows={3}
                  className="form-control"
                  required
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label className="form-label">Key Features</label>
                <textarea
                  rows={2}
                  className="form-control"
                  value={form.features}
                  onChange={(e) => setForm({ ...form, features: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label className="form-label">Technologies (comma separated)</label>
                <input
                  type="text"
                  className="form-control"
                  value={form.technologiesText}
                  onChange={(e) => setForm({ ...form, technologiesText: e.target.value })}
                  placeholder="Java, Spring Boot, React, MySQL"
                />
              </div>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Status</label>
                  <select
                    className="form-control"
                    value={form.status}
                    onChange={(e) => setForm({ ...form, status: e.target.value })}
                  >
                    <option value="PLANNING">Planning</option>
                    <option value="IN_PROGRESS">In Progress</option>
                    <option value="COMPLETED">Completed</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Can you explain it independently?</label>
                  <select
                    className="form-control"
                    value={form.canExplainIndependently}
                    onChange={(e) => setForm({ ...form, canExplainIndependently: e.target.value })}
                  >
                    <option value="YES">Yes</option>
                    <option value="PARTIALLY">Partially</option>
                    <option value="NEED_TO_LEARN_MORE">Need to learn more</option>
                  </select>
                </div>
              </div>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">GitHub Repository URL</label>
                  <input
                    type="url"
                    className="form-control"
                    value={form.githubUrl}
                    onChange={(e) => setForm({ ...form, githubUrl: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Live Deployment URL</label>
                  <input
                    type="url"
                    className="form-control"
                    value={form.liveUrl}
                    onChange={(e) => setForm({ ...form, liveUrl: e.target.value })}
                  />
                </div>
              </div>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Start Date</label>
                  <input
                    type="date"
                    className="form-control"
                    value={form.startDate}
                    onChange={(e) => setForm({ ...form, startDate: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Completion Date</label>
                  <input
                    type="date"
                    className="form-control"
                    value={form.completionDate}
                    onChange={(e) => setForm({ ...form, completionDate: e.target.value })}
                  />
                </div>
              </div>

              <div style={{ marginBottom: 16 }}>
                <label className="form-label" style={{ display: 'block', marginBottom: 8 }}>
                  Technical Knowledge Checklist
                </label>
                <div className="grid-2" style={{ gap: 8 }}>
                  {checklistFields.map(([key, label]) => (
                    <label key={key} style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: '0.88rem' }}>
                      <input
                        type="checkbox"
                        checked={Boolean(form.knowledgeChecklist[key])}
                        onChange={(e) =>
                          setForm({
                            ...form,
                            knowledgeChecklist: {
                              ...form.knowledgeChecklist,
                              [key]: e.target.checked,
                            },
                          })
                        }
                      />
                      <span>{label}</span>
                    </label>
                  ))}
                </div>
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Save Project'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Project"
        message={`Are you sure you want to delete "${deleteTarget?.title}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
