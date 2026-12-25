import React, { useEffect, useState } from 'react';
import { Plus, Search, Trash2, Edit2, Calendar } from 'lucide-react';
import apiClient, { extractErrorMessage } from '../api/apiClient';
import { useToast } from '../context/ToastContext';
import ConfirmDialog from '../components/ConfirmDialog';

const STATUSES = [
  'INTERESTED',
  'APPLIED',
  'ASSESSMENT',
  'INTERVIEW_SCHEDULED',
  'SELECTED',
  'REJECTED',
  'ON_HOLD',
];

const emptyJob = {
  companyName: '',
  jobRole: '',
  jobDescription: '',
  jobLocation: '',
  jobType: 'Full-Time',
  requiredSkills: '',
  applicationDate: new Date().toISOString().slice(0, 10),
  applicationLink: '',
  recruiterContact: '',
  notes: '',
  interviewDate: '',
  followUpDate: '',
  status: 'APPLIED',
};

export default function JobsPage() {
  const { showToast } = useToast();
  const [jobs, setJobs] = useState([]);
  const [stats, setStats] = useState(null);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [sortDir, setSortDir] = useState('desc');
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyJob);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [interviewJob, setInterviewJob] = useState(null);
  const [interviewForm, setInterviewForm] = useState({
    roundName: '',
    interviewDate: new Date().toISOString().slice(0, 10),
    questionsAsked: '',
    experienceNotes: '',
    outcome: 'Pending',
  });

  const loadJobs = async () => {
    setLoading(true);
    try {
      const [jobsRes, statsRes] = await Promise.all([
        apiClient.get('/jobs', {
          params: {
            search: search || undefined,
            status: statusFilter || undefined,
            sortDir,
          },
        }),
        apiClient.get('/jobs/stats'),
      ]);
      setJobs(jobsRes.data);
      setStats(statsRes.data);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadJobs();
  }, [statusFilter, sortDir]);

  const handleSave = async (e) => {
    e.preventDefault();
    const payload = {
      ...form,
      interviewDate: form.interviewDate || null,
      followUpDate: form.followUpDate || null,
    };
    try {
      if (editingId) {
        await apiClient.put(`/jobs/${editingId}`, payload);
        showToast('Job application updated');
      } else {
        await apiClient.post('/jobs', payload);
        showToast('Job application added');
      }
      setModalOpen(false);
      await loadJobs();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await apiClient.delete(`/jobs/${deleteTarget.id}`);
      showToast('Job application deleted');
      setDeleteTarget(null);
      await loadJobs();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleAddInterview = async (e) => {
    e.preventDefault();
    try {
      await apiClient.post(`/jobs/${interviewJob.id}/interviews`, interviewForm);
      showToast('Interview experience recorded');
      setInterviewJob(null);
      await loadJobs();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const upcomingInterviews = jobs.filter((j) => j.interviewDate);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Job Application Tracker</h1>
          <p className="page-subtitle">Organize applications, interview rounds, and follow-up reminders</p>
        </div>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => {
            setEditingId(null);
            setForm(emptyJob);
            setModalOpen(true);
          }}
        >
          <Plus size={16} /> Add Application
        </button>
      </div>

      {stats && (
        <div className="grid-4" style={{ marginBottom: 20 }}>
          <div className="card stat-card">
            <span className="stat-label">Total Applications</span>
            <span className="stat-value">{stats.totalApplications}</span>
          </div>
          <div className="card stat-card">
            <span className="stat-label">Submitted</span>
            <span className="stat-value">{stats.submittedApplications}</span>
          </div>
          <div className="card stat-card">
            <span className="stat-label">Interviews Scheduled</span>
            <span className="stat-value">{stats.interviewsScheduled}</span>
          </div>
          <div className="card stat-card">
            <span className="stat-label">Offers / Rejected</span>
            <span className="stat-value">{stats.offersReceived} / {stats.rejectedApplications}</span>
          </div>
        </div>
      )}

      {/* Search & Filters */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'center' }}>
          <div style={{ display: 'flex', gap: 8, flex: 1, minWidth: 220 }}>
            <input
              type="text"
              className="form-control"
              placeholder="Search company, role, or skill..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button type="button" className="btn btn-secondary" onClick={loadJobs}>
              <Search size={16} />
            </button>
          </div>

          <select className="form-control" style={{ width: 200 }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">All Statuses</option>
            {STATUSES.map((s) => (
              <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>
            ))}
          </select>

          <select className="form-control" style={{ width: 170 }} value={sortDir} onChange={(e) => setSortDir(e.target.value)}>
            <option value="desc">Newest First</option>
            <option value="asc">Oldest First</option>
          </select>
        </div>
      </div>

      {/* Upcoming Interviews */}
      {upcomingInterviews.length > 0 && (
        <div className="card" style={{ marginBottom: 20 }}>
          <h3 style={{ marginTop: 0, display: 'flex', alignItems: 'center', gap: 8 }}>
            <Calendar size={18} color="#2563eb" /> Upcoming &amp; Scheduled Interviews
          </h3>
          <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
            {upcomingInterviews.map((j) => (
              <div key={j.id} style={{ padding: '10px 14px', border: '1px solid var(--border-color)', borderRadius: 'var(--radius-sm)' }}>
                <strong>{j.companyName}</strong> — {j.jobRole}
                <div style={{ fontSize: '0.82rem', color: 'var(--primary)' }}>Interview: {j.interviewDate}</div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Applications List */}
      {loading ? (
        <div className="loading-box">Loading applications...</div>
      ) : jobs.length === 0 ? (
        <div className="card empty-state">No job applications match your filter. Click &quot;Add Application&quot; to start tracking.</div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {jobs.map((j) => (
            <div key={j.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12, flexWrap: 'wrap' }}>
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
                    <h3 style={{ margin: 0 }}>{j.companyName} — {j.jobRole}</h3>
                    <span className={`badge ${j.status === 'SELECTED' ? 'badge-success' : j.status === 'REJECTED' ? 'badge-danger' : 'badge-primary'}`}>
                      {j.status.replace(/_/g, ' ')}
                    </span>
                  </div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginTop: 4 }}>
                    Applied: {j.applicationDate} {j.jobLocation ? `· ${j.jobLocation}` : ''} {j.jobType ? `· ${j.jobType}` : ''}
                  </div>
                  {j.requiredSkills && (
                    <div style={{ fontSize: '0.85rem', marginTop: 6 }}>Skills: {j.requiredSkills}</div>
                  )}
                  {j.notes && (
                    <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginTop: 4 }}>Notes: {j.notes}</div>
                  )}
                </div>

                <div style={{ display: 'flex', gap: 8 }}>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() => {
                      setInterviewJob(j);
                      setInterviewForm({
                        roundName: '',
                        interviewDate: new Date().toISOString().slice(0, 10),
                        questionsAsked: '',
                        experienceNotes: '',
                        outcome: 'Pending',
                      });
                    }}
                  >
                    Log Interview
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() => {
                      setEditingId(j.id);
                      setForm({
                        companyName: j.companyName,
                        jobRole: j.jobRole,
                        jobDescription: j.jobDescription || '',
                        jobLocation: j.jobLocation || '',
                        jobType: j.jobType || 'Full-Time',
                        requiredSkills: j.requiredSkills || '',
                        applicationDate: j.applicationDate,
                        applicationLink: j.applicationLink || '',
                        recruiterContact: j.recruiterContact || '',
                        notes: j.notes || '',
                        interviewDate: j.interviewDate || '',
                        followUpDate: j.followUpDate || '',
                        status: j.status,
                      });
                      setModalOpen(true);
                    }}
                  >
                    <Edit2 size={14} />
                  </button>
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleteTarget(j)}>
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>

              {j.interviewRecords?.length > 0 && (
                <div style={{ marginTop: 12, paddingTop: 12, borderTop: '1px solid var(--border-color)' }}>
                  <strong style={{ fontSize: '0.85rem' }}>Interview Rounds:</strong>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 6, marginTop: 6 }}>
                    {j.interviewRecords.map((r) => (
                      <div key={r.id} style={{ fontSize: '0.84rem', color: 'var(--text-secondary)' }}>
                        <strong>{r.roundName}</strong> ({r.interviewDate}) — {r.outcome || 'Recorded'}
                        {r.questionsAsked ? ` | Questions: ${r.questionsAsked}` : ''}
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Add/Edit Modal */}
      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal-panel">
            <h2 style={{ marginTop: 0 }}>{editingId ? 'Edit Application' : 'Add Job Application'}</h2>
            <form onSubmit={handleSave}>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Company Name</label>
                  <input className="form-control" required value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Job Role</label>
                  <input className="form-control" required value={form.jobRole} onChange={(e) => setForm({ ...form, jobRole: e.target.value })} />
                </div>
              </div>

              <div className="grid-3">
                <div className="form-group">
                  <label className="form-label">Status</label>
                  <select className="form-control" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                    {STATUSES.map((s) => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Application Date</label>
                  <input type="date" className="form-control" required value={form.applicationDate} onChange={(e) => setForm({ ...form, applicationDate: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Job Type</label>
                  <input className="form-control" value={form.jobType} onChange={(e) => setForm({ ...form, jobType: e.target.value })} />
                </div>
              </div>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input className="form-control" value={form.jobLocation} onChange={(e) => setForm({ ...form, jobLocation: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Required Skills</label>
                  <input className="form-control" value={form.requiredSkills} onChange={(e) => setForm({ ...form, requiredSkills: e.target.value })} />
                </div>
              </div>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Interview Date</label>
                  <input type="date" className="form-control" value={form.interviewDate} onChange={(e) => setForm({ ...form, interviewDate: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Follow-up Date</label>
                  <input type="date" className="form-control" value={form.followUpDate} onChange={(e) => setForm({ ...form, followUpDate: e.target.value })} />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Application Link</label>
                <input type="url" className="form-control" value={form.applicationLink} onChange={(e) => setForm({ ...form, applicationLink: e.target.value })} />
              </div>

              <div className="form-group">
                <label className="form-label">Notes</label>
                <textarea rows={2} className="form-control" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Save</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Interview Record Modal */}
      {interviewJob && (
        <div className="modal-backdrop">
          <div className="modal-panel" style={{ maxWidth: 480 }}>
            <h3 style={{ marginTop: 0 }}>Log Interview — {interviewJob.companyName}</h3>
            <form onSubmit={handleAddInterview}>
              <div className="form-group">
                <label className="form-label">Round Name</label>
                <input className="form-control" required value={interviewForm.roundName} onChange={(e) => setInterviewForm({ ...interviewForm, roundName: e.target.value })} placeholder="e.g. Technical Round 1" />
              </div>
              <div className="form-group">
                <label className="form-label">Interview Date</label>
                <input type="date" className="form-control" required value={interviewForm.interviewDate} onChange={(e) => setInterviewForm({ ...interviewForm, interviewDate: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Questions Asked</label>
                <textarea rows={2} className="form-control" value={interviewForm.questionsAsked} onChange={(e) => setInterviewForm({ ...interviewForm, questionsAsked: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Experience Notes</label>
                <textarea rows={2} className="form-control" value={interviewForm.experienceNotes} onChange={(e) => setInterviewForm({ ...interviewForm, experienceNotes: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Outcome</label>
                <input className="form-control" value={interviewForm.outcome} onChange={(e) => setInterviewForm({ ...interviewForm, outcome: e.target.value })} />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
                <button type="button" className="btn btn-secondary" onClick={() => setInterviewJob(null)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Save Record</button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete Job Application"
        message={`Remove application for ${deleteTarget?.companyName} (${deleteTarget?.jobRole})?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
