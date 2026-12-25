import React from 'react';
import { Link } from 'react-router-dom';
import { Map, ClipboardCheck, FolderGit2, Briefcase, BarChart3, ShieldCheck } from 'lucide-react';

const features = [
  {
    icon: Map,
    title: 'Personalized Learning Roadmaps',
    desc: 'Structured stage-by-stage paths for Java Full Stack, Python, Machine Learning, and Generative AI with prerequisite tracking.',
  },
  {
    icon: ClipboardCheck,
    title: 'Skill Assessments',
    desc: 'Test real understanding with topic-wise MCQs, instant explanations, performance grading, and weak-topic recommendations.',
  },
  {
    icon: FolderGit2,
    title: 'Project & Portfolio Tracker',
    desc: 'Document your projects, track your technical understanding checklist, and showcase completed GitHub work.',
  },
  {
    icon: Briefcase,
    title: 'Job Application Tracker',
    desc: 'Manage applications, recruiter contacts, interview rounds, and upcoming follow-up dates in one organized place.',
  },
  {
    icon: BarChart3,
    title: 'Real-Time Analytics',
    desc: 'Visualize your learning completion, assessment trends, project status, and job pipeline with interactive charts.',
  },
  {
    icon: ShieldCheck,
    title: 'Built for Freshers & Students',
    desc: 'Designed specifically for B.Tech students, recent graduates, and self-taught developers preparing for IT roles.',
  },
];

export default function LandingPage() {
  return (
    <div style={{ minHeight: '100vh', background: 'var(--bg-app)' }}>
      <header className="landing-nav">
        <div className="brand-logo">
          <span className="brand-mark">SP</span>
          <span>SkillPath</span>
        </div>
        <div style={{ display: 'flex', gap: 12 }}>
          <Link to="/login" className="btn btn-secondary">
            Login
          </Link>
          <Link to="/register" className="btn btn-primary">
            Get Started
          </Link>
        </div>
      </header>

      <section className="landing-hero">
        <span className="badge badge-primary" style={{ marginBottom: 16 }}>
          Full-Stack Learning & Career Management
        </span>
        <h1 style={{ fontSize: 'clamp(2rem, 4vw, 3.1rem)', fontWeight: 800, letterSpacing: '-0.03em', margin: '0 auto 16px', maxWidth: 780 }}>
          Turn Scattered Tutorials Into a Clear, Job-Ready Career Path
        </h1>
        <p style={{ fontSize: '1.1rem', color: 'var(--text-secondary)', maxWidth: 660, margin: '0 auto 28px' }}>
          SkillPath brings structured learning roadmaps, skill assessments, project readiness checklists, and job application tracking into one focused workspace.
        </p>
        <div style={{ display: 'flex', justifyContent: 'center', gap: 14, flexWrap: 'wrap' }}>
          <Link to="/register" className="btn btn-primary" style={{ padding: '12px 24px', fontSize: '1rem' }}>
            Create Free Account
          </Link>
          <Link to="/login" className="btn btn-secondary" style={{ padding: '12px 24px', fontSize: '1rem' }}>
            Sign In to Dashboard
          </Link>
        </div>
      </section>

      <section style={{ maxWidth: 1200, margin: '0 auto', padding: '16px 32px 64px' }}>
        <div className="grid-3">
          {features.map(({ icon: Icon, title, desc }) => (
            <div key={title} className="card">
              <div
                style={{
                  width: 40,
                  height: 40,
                  borderRadius: 10,
                  background: 'var(--primary-soft)',
                  color: 'var(--primary)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  marginBottom: 14,
                }}
              >
                <Icon size={20} />
              </div>
              <h3 style={{ margin: '0 0 8px', fontSize: '1.05rem' }}>{title}</h3>
              <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.92rem' }}>{desc}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
