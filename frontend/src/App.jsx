import { useEffect, useState } from "react";
import "./App.css";

const API = "http://localhost:8080/api";
const trainingCourses = [
  {
    id: 1,
    title: "Introduction to Generative AI",
    provider: "Skill India Digital Hub",
    category: "AI & Technology",
    level: "Beginner",
    duration: "15 hours",
    cost: "Free",
    skills: ["Computer Fundamentals", "Problem Solving"],
    description:
      "Learn foundational generative AI concepts through an official learning platform.",
    url: "https://www.skillindiadigital.gov.in/free-online-courses/",
  },
  {
    id: 2,
    title: "Python Programming: Fundamentals",
    provider: "Microsoft Learn",
    category: "Programming",
    level: "Beginner",
    duration: "3 hr 12 min",
    cost: "Free",
    skills: ["Programming", "Problem Solving"],
    description:
      "Practise Python basics, variables, data and decision-making with guided modules.",
    url: "https://learn.microsoft.com/en-us/training/paths/get-started-with-python-fundamentals/",
  },
  {
    id: 3,
    title: "Get Started with Microsoft Data Analytics",
    provider: "Microsoft Learn",
    category: "Data & Office",
    level: "Intermediate",
    duration: "1 hr 28 min",
    cost: "Free",
    skills: ["MS Excel", "Data Analysis"],
    description:
      "Explore data analytics roles and learn the foundations of reporting with Power BI.",
    url: "https://learn.microsoft.com/en-in/training/paths/data-analytics-microsoft/",
  },
  {
    id: 4,
    title: "Introduction to Cybersecurity",
    provider: "Cisco Networking Academy",
    category: "Networking & Security",
    level: "Beginner",
    duration: "6 hours",
    cost: "Free",
    skills: ["Computer Fundamentals", "Problem Solving"],
    description:
      "Discover cybersecurity fundamentals, common threats and security practices.",
    url: "https://www.netacad.com/",
  },
  {
    id: 5,
    title: "Networking Basics",
    provider: "Cisco Networking Academy",
    category: "Networking & Security",
    level: "Beginner",
    duration: "Check course page",
    cost: "Check course page",
    skills: ["Computer Fundamentals", "Problem Solving"],
    description:
      "Build foundational knowledge of computer networks and networking concepts.",
    url: "https://www.netacad.com/",
  },
  {
    id: 6,
    title: "Cloud Computing Fundamentals",
    provider: "AWS Skill Builder",
    category: "Cloud Computing",
    level: "Beginner",
    duration: "Check course page",
    cost: "Free learning options",
    skills: ["Computer Fundamentals", "Problem Solving"],
    description:
      "Start learning cloud concepts with official AWS digital training.",
    url: "https://aws.amazon.com/training/digital/",
  },
  {
    id: 7,
    title: "Digital Marketing Skills",
    provider: "Skill India Digital Hub",
    category: "Digital Marketing",
    level: "Beginner",
    duration: "Check course page",
    cost: "Check course page",
    skills: ["Digital Marketing", "Communication"],
    description:
      "Explore digital marketing training and select a suitable course from the official catalogue.",
    url: "https://www.skillindiadigital.gov.in/free-online-courses/",
  },
  {
    id: 8,
    title: "Professional Skills & Digital Literacy",
    provider: "Cisco Networking Academy",
    category: "Career Readiness",
    level: "Beginner",
    duration: "Check course page",
    cost: "Free learning options",
    skills: ["Communication", "Teamwork", "Computer Fundamentals"],
    description:
      "Explore foundational digital literacy and professional learning resources.",
    url: "https://www.netacad.com/",
  },{
    id: 9,
    title: "Excel Training and Spreadsheet Skills",
    provider: "Microsoft Support",
    category: "Data & Office",
    level: "Beginner",
    duration: "Self-paced",
    cost: "Free learning resources",
    skills: ["MS Excel"],
    description:
      "Learn spreadsheet basics, formulas, formatting, and organizing data using Excel tutorials.",
    url: "https://support.microsoft.com/en-us/excel",
  },
  {
    id: 10,
    title: "English Reading, Writing and Communication",
    provider: "British Council LearnEnglish",
    category: "Career Readiness",
    level: "Beginner",
    duration: "Self-paced",
    cost: "Free learning resources",
    skills: ["English Proficiency", "Communication"],
    description:
      "Practise English vocabulary, grammar, reading, listening, and written communication.",
    url: "https://learnenglish.britishcouncil.org/",
  },
  {
    id: 11,
    title: "Basic Computer and Digital Skills",
    provider: "Skill India Digital Hub",
    category: "Data & Office",
    level: "Beginner",
    duration: "Check course page",
    cost: "Check course page",
    skills: ["Computer Fundamentals"],
    description:
      "Find foundational digital-skills training through India's official skills-learning platform.",
    url: "https://www.skillindiadigital.gov.in/free-online-courses/",
  },
  {
    id: 12,
    title: "Essentials of Data Entry and Office Automation",
    provider: "NIELIT",
    category: "Data & Office",
    level: "Beginner",
    duration: "Check current listing",
    cost: "Check current listing",
    skills: ["Data Entry", "MS Excel", "Computer Fundamentals"],
    description:
      "Explore formal data-entry and office-automation training listed by NIELIT. Check current availability and eligibility.",
    url: "https://onlineapply.nielit.in/frmHome.aspx",
  },
];

function App() {
  const [page, setPage] = useState("Dashboard");
  const [stats, setStats] = useState(null);
  const [youthId, setYouthId] = useState("1");
  const [jobId, setJobId] = useState("2");
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [jobs, setJobs] = useState([]);
  const [jobSearch, setJobSearch] = useState("");
  const [jobsLoading, setJobsLoading] = useState(false);

  useEffect(() => {
    fetch(`${API}/dashboard/stats`)
      .then((response) => {
        if (!response.ok) throw new Error("Dashboard data unavailable");
        return response.json();
      })
      .then(setStats)
      .catch(() => setStats(null));
  }, []);

  // Fetch jobs from the backend
  useEffect(() => {
    async function loadJobs() {
      setJobsLoading(true);

      try {
        const response = await fetch(`${API}/jobs`);
        if (!response.ok) throw new Error("Could not load jobs.");

        const data = await response.json();
        setJobs(Array.isArray(data) ? data : data.value || []);
      } catch (err) {
        console.error("Job loading failed:", err);
      } finally {
        setJobsLoading(false);
      }
    }

    loadJobs();
  }, []);

  async function analyzeSkills(event) {
    event.preventDefault();
    setLoading(true);
    setError("");
    setAnalysis(null);

    try {
      const response = await fetch(
        `${API}/analysis/youth/${youthId}/jobs/${jobId}`
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || "Could not analyze this profile and job."
        );
      }

      setAnalysis(data);
    } catch (err) {
      setError(
        err.message ||
          "Could not connect to the backend. Check that Spring Boot is running."
      );
    } finally {
      setLoading(false);
    }
  }

  const menuItems = [
    "Dashboard",
    "Youth Profiles",
    "Job Opportunities",
    "Skill Gap Analysis",
    "Training Courses",
  ];

  const filteredJobs = jobs.filter((job) =>
    `${job.title || ""} ${job.id} ${job.company || ""} ${
      job.location || ""
    }`
      .toLowerCase()
      .includes(jobSearch.trim().toLowerCase())
  );

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <h2 className="brand">SkillBridge</h2>
        <p className="brand-subtitle">Employment & Skills</p>

        <nav>
          {menuItems.map((item) => (
            <button
              key={item}
              className={`nav-item ${page === item ? "active" : ""}`}
              onClick={() => setPage(item)}
            >
              {item}
            </button>
          ))}
        </nav>

        <div className="sidebar-footer">
          Connecting skills to opportunities.
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <p className="eyebrow">YOUTH EMPLOYMENT PLATFORM</p>
            <h1>{page}</h1>
          </div>
          <span className="status-pill">SkillBridge Prototype</span>
        </header>

        {page === "Dashboard" && (
          <>
            <section className="welcome-panel">
              <div>
                <p className="eyebrow">WELCOME TO SKILLBRIDGE</p>
                <h2>Turn skills into opportunities.</h2>
                <p>
                  Map your skills, discover employment gaps, and prepare for
                  the right opportunities.
                </p>
                <button
                  className="primary-button"
                  onClick={() => setPage("Skill Gap Analysis")}
                >
                  Analyze Skill Gap
                </button>
              </div>
            </section>

            <section className="stats-grid">
              <StatCard
                title="Registered Youth"
                value={stats?.registeredYouth ?? "—"}
                description="Youth profiles in the database"
              />
              <StatCard
                title="Available Jobs"
                value={stats?.availableJobs ?? "—"}
                description="Opportunities listed"
              />
              <StatCard
                title="Training Courses"
                value={stats?.trainingCourses ?? "—"}
                description="Courses currently available"
              />
              <StatCard
                title="Successful Matches"
                value={stats?.successfulMatches ?? "—"}
                description="Successful employment matches"
              />
            </section>

            <section className="content-panel">
              <h2>Quick Access</h2>
              <p>
                Start by analyzing a candidate's skills against a job's
                requirements.
              </p>
              <button
                className="secondary-button"
                onClick={() => setPage("Skill Gap Analysis")}
              >
                Open Skill Gap Analysis →
              </button>
            </section>
          </>
        )}

        {page === "Skill Gap Analysis" && (
          <section className="content-panel analysis-panel">
            <p className="eyebrow">CAREER READINESS</p>
            <h2>Analyze a candidate's skill gap</h2>
            <p>
              Compare the skills a young job seeker has with the skills
              required for a specific job.
            </p>

            <form onSubmit={analyzeSkills} className="analysis-form">
              <label htmlFor="youthId">Youth ID</label>
              <input
                id="youthId"
                type="number"
                min="1"
                required
                value={youthId}
                onChange={(event) => setYouthId(event.target.value)}
              />

              <label htmlFor="jobSearch">Search for a job</label>
              <input
                id="jobSearch"
                type="text"
                placeholder="Search by job title, company, or ID..."
                value={jobSearch}
                onChange={(event) => {
                  setJobSearch(event.target.value);
                  setJobId("");
                }}
                autoComplete="off"
              />

              <label htmlFor="jobId">Select a job</label>
              <select
                id="jobId"
                required
                value={jobId}
                onChange={(event) => setJobId(event.target.value)}
                disabled={jobsLoading || jobs.length === 0}
              >
                <option value="">
                  {jobsLoading ? "Loading jobs..." : "Choose a job"}
                </option>

                {filteredJobs.map((job) => (
                  <option key={job.id} value={job.id}>
                    {job.title} (ID: {job.id})
                  </option>
                ))}
              </select>

              <button
                className="primary-button"
                type="submit"
                disabled={loading || jobsLoading || !jobId}
              >
                {loading ? "Analyzing..." : "Analyze Skills"}
              </button>
            </form>

            {error && <p className="error-message">{error}</p>}

            {analysis && (
              <div className="analysis-result">
                <div className="result-header">
                  <div>
                    <p className="eyebrow">ANALYSIS RESULT</p>
                    <h3>{analysis.jobTitle}</h3>
                    <p>Candidate: {analysis.youthName}</p>
                  </div>
                  <div className="match-score">
  <strong>
    {Math.round(Number(analysis.matchPercentage) || 0)}%
  </strong>
  <span>Skill match</span>

  <span
    className={`match-status ${
      Number(analysis.matchPercentage) >= 80
        ? "match-strong"
        : Number(analysis.matchPercentage) >= 50
        ? "match-progress"
        : Number(analysis.matchPercentage) > 0
        ? "match-low"
        : "match-zero"
    }`}
  >
    {Number(analysis.matchPercentage) >= 80
      ? "Strong match"
      : Number(analysis.matchPercentage) >= 50
      ? "Good progress"
      : Number(analysis.matchPercentage) > 0
      ? "Needs improvement"
      : "Start building skills"}
  </span>
</div>
                </div>

                <div className="progress-track">
                  <div
                    className="progress-fill"
                    style={{
                      width: `${Math.min(
                        100,
                        Math.max(0, Number(analysis.matchPercentage) || 0)
                      )}%`,
                    }}
                  />
                </div>

                <div className="result-summary">
                  <div>
                    <strong>{analysis.matchedSkillCount}</strong>
                    <span>Matched skills</span>
                  </div>
                  <div>
                    <strong>{analysis.missingSkillCount}</strong>
                    <span>Missing skills</span>
                  </div>
                  <div>
                    <strong>{analysis.requiredSkillCount}</strong>
                    <span>Required skills</span>
                  </div>
                </div>

                <div className="skill-columns">
                  <div className="skill-list matched-list">
                    <h4>✓ Skills you have</h4>
                    {analysis.matchedSkills?.length ? (
                      analysis.matchedSkills.map((skill) => (
                        <p key={skill}>✓ {skill}</p>
                      ))
                    ) : (
                      <p>No required skills matched yet.</p>
                    )}
                  </div>

                  <div className="skill-list missing-list">
                    <h4>Skills to develop</h4>
                    {analysis.missingSkills?.length ? (
                      analysis.missingSkills.map((skill) => (
                        <p key={skill}>＋ {skill}</p>
                      ))
                    ) : (
                      <p>All required skills are matched!</p>
                    )}
                  </div>
                </div>

                {analysis.missingSkills?.length > 0 && (
                  <p className="training-note">
                    Suggested next step: find training opportunities for{" "}
                    {analysis.missingSkills.join(", ")}.
                  </p>
                )}
              </div>
            )}
          </section>
        )}

        {page === "Youth Profiles" && (
          <section className="content-panel youth-panel">
            <div className="youth-heading">
              <div>
                <p className="eyebrow">CANDIDATE MANAGEMENT</p>
                <h2>Youth Profiles</h2>
                <p>Register candidates and view their employment information.</p>
              </div>
              <button
                className="primary-button"
                onClick={() => {
                  document.getElementById("youth-registration")?.scrollIntoView({
                    behavior: "smooth",
                    block: "start",
                  });
                }}
              >
                + Register Youth
              </button>
            </div>

            <YouthProfiles
              onAnalyzeCandidate={(candidateId) => {
                setYouthId(String(candidateId));
                setPage("Skill Gap Analysis");
                setJobSearch("");
                setJobId("");
                setAnalysis(null);
                setError("");
              }}
            />
          </section>
        )}

        {page === "Job Opportunities" && (
  <section className="content-panel job-opportunities-panel">
    <div className="youth-heading">
      <div>
        <p className="eyebrow">CAREER OPPORTUNITIES</p>
        <h2>Find your next opportunity</h2>
        <p>
          Explore available jobs, review required skills, and check
          how well your skills match each opportunity.
        </p>
      </div>
      <span className="status-pill">
        {jobs.length} Jobs Available
      </span>
    </div>

    <div className="job-search-section">
      <label htmlFor="jobOpportunitySearch">Search opportunities</label>
      <input
        id="jobOpportunitySearch"
        type="text"
        placeholder="Search title, company, location, or skill..."
        value={jobSearch}
        onChange={(event) => setJobSearch(event.target.value)}
      />
      <p className="form-description">
        Showing {filteredJobs.length} of {jobs.length} jobs
      </p>
    </div>

    {jobsLoading ? (
      <p>Loading job opportunities...</p>
    ) : filteredJobs.length === 0 ? (
      <div className="job-empty-state">
        <h3>No matching jobs found</h3>
        <p>Try a different job title, location, or skill.</p>
        <button
          type="button"
          className="secondary-button"
          onClick={() => setJobSearch("")}
        >
          Clear search
        </button>
      </div>
    ) : (
      <div className="job-card-grid">
        {filteredJobs.map((job) => (
          <article className="job-card" key={job.id}>
            <div className="job-card-header">
              <div className="job-company-icon">
                {job.title?.charAt(0)?.toUpperCase() || "J"}
              </div>
              <span className="job-id-badge">JOB #{job.id}</span>
            </div>

            <h3>{job.title}</h3>

            <p className="job-company">
              {job.company || "Company not specified"}
            </p>

            <p className="job-location">
              <span aria-hidden="true">📍</span>{" "}
              {job.location || "Location not specified"}
            </p>

            <p className="job-description">
              {job.description || "No job description available."}
            </p>

            <div className="job-required-skills">
              <h4>Required skills</h4>
              {job.requiredSkills?.length ? (
                <div className="job-skill-tags">
                  {job.requiredSkills.map((skill) => (
                    <span className="job-skill-tag" key={skill.id}>
                      {skill.name}
                    </span>
                  ))}
                </div>
              ) : (
                <p>No required skills listed.</p>
              )}
            </div>

            <button
              className="primary-button job-analyze-button"
              type="button"
              onClick={() => {
                setJobId(String(job.id));
                setJobSearch("");
                setAnalysis(null);
                setError("");
                setPage("Skill Gap Analysis");
              }}
            >
              Analyze my skill match →
            </button>
          </article>
        ))}
      </div>
    )}
  </section>
)}

{page === "Training Courses" && (
  <TrainingCourses missingSkills={analysis?.missingSkills || []} />
)}   
</main>
</div>
  );
}

function StatCard({ title, value, description }) {
  return (
    <article className="stat-card">
      <p>{title}</p>
      <strong>{value}</strong>
      <span>{description}</span>
    </article>
  );
}

function YouthProfiles({ onAnalyzeCandidate }) {
  const [youth, setYouth] = useState([]);
  const [skills, setSkills] = useState([]);
  const [selectedCandidate, setSelectedCandidate] = useState(null);
  const [selectedSkills, setSelectedSkills] = useState([]);
  const [skillSearch, setSkillSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const [form, setForm] = useState({
  fullName: "",
  age: "",
  education: "",
  location: "",
  email: "",
  fieldOfStudy: "",
  institution: "",
  graduationYear: "",
  experienceLevel: "Fresher",
  preferredJobRole: "",
  employmentStatus: "Seeking employment",
});

  async function loadYouth() {
    setLoading(true);
    try {
      const response = await fetch(`${API}/youth`);
      if (!response.ok) throw new Error("Could not load youth profiles.");
      setYouth(await response.json());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function loadSkills() {
    try {
      const response = await fetch(`${API}/skills`);
      if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
      }

      const data = await response.json();
      setSkills(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error("Skills loading failed:", err);
      setError(`Could not load skills: ${err.message}`);
    }
  }

  useEffect(() => {
    loadYouth();
    loadSkills();
  }, []);
  

  function updateField(event) {
    const { name, value } = event.target;
    setForm((previousForm) => ({
      ...previousForm,
      [name]: value,
    }));
  }
  
  
      
   async function registerYouth(event) {
    event.preventDefault();
    setSaving(true);
    setMessage("");
    setError("");

    try {
      const payload = {
        ...form,
        age: Number(form.age),
        graduationYear: form.graduationYear
          ? Number(form.graduationYear)
          : null,
      };

      const isEditing = editingId !== null;
      let candidateId = editingId;
      let candidateName = form.fullName;

      // Create a new candidate or update the existing one.
      const response = await fetch(
        isEditing ? `${API}/youth/${editingId}` : `${API}/youth`,
        {
          method: isEditing ? "PUT" : "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        }
      );

      if (!response.ok) {
        const body = await response.text();

        if (response.status === 409) {
          throw new Error(
            "This email address is already registered. Use a different email address or edit the existing candidate."
          );
        }

        let detail = body;
        try {
          const parsed = JSON.parse(body);
          detail = parsed.message || parsed.error || body;
        } catch {
          // Keep the original response text when it isn't JSON.
        }

        throw new Error(
          detail || (isEditing
            ? "Could not update candidate."
            : "Registration failed. Check the details.")
        );
      }

      const savedCandidate = await response.json();
      candidateId = savedCandidate.id;
      candidateName = savedCandidate.fullName;

      // Read the candidate's current skills when editing.
      let existingSkillIds = [];

      if (isEditing) {
        const skillsResponse = await fetch(
          `${API}/youth/${candidateId}/skills`
        );

        if (!skillsResponse.ok) {
          throw new Error("Profile saved, but current skills could not be loaded.");
        }

        const existingSkills = await skillsResponse.json();
        existingSkillIds = existingSkills.map((skill) => Number(skill.id));
      }

      const selectedIds = selectedSkills.map(Number);

      // Add only newly selected skills.
      for (const skillId of selectedIds) {
        if (!existingSkillIds.includes(skillId)) {
          const skillResponse = await fetch(
            `${API}/youth/${candidateId}/skills/${skillId}`,
            { method: "PUT" }
          );

          if (!skillResponse.ok) {
            throw new Error(
              `Profile saved, but adding skill ID ${skillId} failed.`
            );
          }
        }
      }

      // Remove skills that were deselected.
      for (const skillId of existingSkillIds) {
        if (!selectedIds.includes(skillId)) {
          const skillResponse = await fetch(
            `${API}/youth/${candidateId}/skills/${skillId}`,
            { method: "DELETE" }
          );

          if (!skillResponse.ok) {
            throw new Error(
              `Profile saved, but removing skill ID ${skillId} failed.`
            );
          }
        }
      }

      setMessage(
        isEditing
          ? `Successfully updated ${candidateName}.`
          : `Successfully registered ${candidateName} with ${selectedIds.length} selected skills.`
      );

      setEditingId(null);
      setSelectedSkills([]);
      setSkillSearch("");

      setForm({
        fullName: "",
        age: "",
        education: "",
        location: "",
        email: "",
        fieldOfStudy: "",
        institution: "",
        graduationYear: "",
        experienceLevel: "Fresher",
        preferredJobRole: "",
        employmentStatus: "Seeking employment",
      });

      await loadYouth();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }
     
  const filteredSkills = skills.filter((skill) =>
    `${skill.name} ${skill.category || ""}`
      .toLowerCase()
      .includes(skillSearch.trim().toLowerCase())
  );
  const deleteYouth = async (person) => {
  const confirmed = window.confirm(
    `Are you sure you want to delete ${person.fullName}'s profile? This action cannot be undone.`
  );

  if (!confirmed) return;

  try {
    const response = await fetch(`${API}/youth/${person.id}`, {
      method: "DELETE",
    });

    if (!response.ok) {
      throw new Error("Failed to delete candidate profile.");
    }

    if (selectedCandidate?.id === person.id) {
      setSelectedCandidate(null);
    }

    setMessage("Candidate profile deleted successfully.");
    setError("");

    await loadYouth();
  } catch (err) {
    setError(err.message || "Something went wrong while deleting the profile.");
    setMessage("");
  }
};
    return (
    <div className="youth-content">
      
      <form
  id="youth-registration"
  className="youth-form"
  onSubmit={registerYouth}
>
 <h3>{editingId !== null ? "Edit candidate profile" : "Register a candidate"}</h3>
  <p className="form-description">
    Enter the candidate's details. Fields marked * are required.
  </p>

  <div className="youth-form-grid">
    <label>
      Full name *
      <input
        name="fullName"
        value={form.fullName}
        onChange={updateField}
        placeholder="Enter full name"
        required
      />
    </label>

    <label>
      Age *
      <input
        name="age"
        type="number"
        min="16"
        max="60"
        value={form.age}
        onChange={updateField}
        placeholder="16–60"
        required
      />
    </label>

    <label>
      Education *
      <input
        name="education"
        value={form.education}
        onChange={updateField}
        placeholder="e.g. Intermediate, ITI, B.Tech"
        required
      />
    </label>

    <label>
      Field of study
      <input
        name="fieldOfStudy"
        value={form.fieldOfStudy}
        onChange={updateField}
        placeholder="e.g. ECE, Computer Science"
      />
    </label>

    <label>
      Institution
      <input
        name="institution"
        value={form.institution}
        onChange={updateField}
        placeholder="College or training institute"
      />
    </label>

    <label>
      Graduation year
      <input
        name="graduationYear"
        type="number"
        min="1950"
        max="2100"
        value={form.graduationYear}
        onChange={updateField}
        placeholder="e.g. 2027"
      />
    </label>

    <label>
      Location *
      <input
        name="location"
        value={form.location}
        onChange={updateField}
        placeholder="City or district"
        required
      />
    </label>

    <label>
      Experience level
      <select
        name="experienceLevel"
        value={form.experienceLevel}
        onChange={updateField}
      >
        <option value="Fresher">Fresher</option>
        <option value="Less than 1 year">Less than 1 year</option>
        <option value="1–3 years">1–3 years</option>
        <option value="3+ years">3+ years</option>
      </select>
    </label>

    <label>
      Employment status
      <select
        name="employmentStatus"
        value={form.employmentStatus}
        onChange={updateField}
      >
        <option value="Seeking employment">Seeking employment</option>
        <option value="Currently employed">Currently employed</option>
        <option value="Student">Student</option>
        <option value="Self-employed">Self-employed</option>
      </select>
    </label>

    <label className="full-width">
      Preferred job role
      <input
        name="preferredJobRole"
        value={form.preferredJobRole}
        onChange={updateField}
        placeholder="e.g. Java Developer, Data Entry Operator"
      />
    </label>

    <label className="full-width">
      Email address *
      <input
        name="email"
        type="email"
        value={form.email}
        onChange={updateField}
        placeholder="candidate@example.com"
        required
      />
    </label>
  </div>

  <div className="skill-selector">
    <h4>Select candidate skills</h4>
    <p>Choose all skills the candidate currently possesses.</p>

    <label htmlFor="skillSearch">Search skills</label>
    <input
      id="skillSearch"
      type="text"
      placeholder="Search Java, Excel, communication..."
      value={skillSearch}
      onChange={(event) => setSkillSearch(event.target.value)}
      autoComplete="off"
    />

    {skills.length === 0 ? (
      <p>No skills available. Check the skills API.</p>
    ) : filteredSkills.length === 0 ? (
      <p>No skills match your search.</p>
    ) : (
      <div className="skill-checkbox-grid">
        {filteredSkills.map((skill) => (
          <label className="skill-option" key={skill.id}>
            <input
              type="checkbox"
              checked={selectedSkills.includes(skill.id)}
              onChange={(event) => {
                setSelectedSkills((previous) =>
                  event.target.checked
                    ? [...previous, skill.id]
                    : previous.filter((id) => id !== skill.id)
                );
              }}
            />
            <span>
              <strong>{skill.name}</strong>
              <small>{skill.category}</small>
            </span>
          </label>
        ))}
      </div>
    )}
  </div>

  <button className="primary-button" type="submit" disabled={saving}>
   {saving
  ? (editingId !== null ? "Updating..." : "Registering...")
  : (editingId !== null ? "Update Candidate" : "Register Candidate")} 
  </button>

  {message && <p className="success-message">{message}</p>}
  {error && <p className="error-message">{error}</p>}
</form>

      <div className="youth-list-heading">
        <div>
          <h3>Registered candidates</h3>
          <p>Profiles currently saved in the database.</p>
        </div>
        <button
          type="button"
          className="secondary-button"
          onClick={loadYouth}
          disabled={loading}
        >
          {loading ? "Refreshing..." : "Refresh"}
        </button>
      </div>

      {loading ? (
        <p>Loading profiles...</p>
      ) : youth.length === 0 ? (
        <p>No candidates registered yet.</p>
      ) : (
        <div className="youth-table-wrap">
          <table className="youth-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Candidate</th>
                <th>Age</th>
                <th>Education</th>
                <th>Field of Study</th>
                <th>Institution</th>
                <th>Graduation Year</th>
                <th>Experience</th>
                <th>Employment Status</th>
                <th>Preferred Job Role</th>
                <th>Location</th>
                <th>Skills</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {youth.map((person) => (
                <tr key={person.id}>
                  <td>#{person.id}</td>
                  <td>
                    <strong>{person.fullName}</strong>
                    <span className="candidate-email">{person.email}</span>
                    <button
  type="button"
  className="secondary-button"
  onClick={() => setSelectedCandidate(person)}
>
  View Profile
</button>
<button
  type="button"
  className="danger-button"
  style={{
    display: "inline-block",
    visibility: "visible",
    opacity: 1,
    backgroundColor: "#dc2626",
    color: "#ffffff",
    border: "none",
    borderRadius: "6px",
    padding: "8px 12px",
    cursor: "pointer",
    marginTop: "6px",
    marginLeft: "6px",
  }}
  onClick={(event) => {
    event.stopPropagation();
    deleteYouth(person);
  }}
>
  Delete
</button>
                  </td>
                  <td>{person.age ?? "—"}</td>
                  <td>{person.education || "—"}</td>
                  <td>{person.fieldOfStudy || "—"}</td>
                  <td>{person.institution || "—"}</td>
                  <td>{person.graduationYear || "—"}</td>
                  <td>{person.experienceLevel || "—"}</td>
                  <td>{person.employmentStatus || "—"}</td>
                  <td>{person.preferredJobRole || "—"}</td>
                  <td>{person.location || "—"}</td>
                  <td>
                    <div className="skill-badges">
                      {(person.skills || []).length > 0 ? (
                        person.skills.map((skill) => (
                          <span className="skill-badge" key={skill.id}>
                            {skill.name}
                          </span>
                        ))
                      ) : (
                        "No skills added"
                      )}
                    </div>
                  </td>
                  <td>
                    <button
                      type="button"
                      className="secondary-button"
                      onClick={() => setSelectedCandidate(person)}
                    >
                      View Profile
                    </button>
                    <button
                      type="button"
                      className="danger-button"
                      style={{
                        display: "inline-block",
                        visibility: "visible",
                        opacity: 1,
                        position: "relative",
                        zIndex: 1,
                        backgroundColor: "#dc2626",
                        color: "#ffffff",
                        border: "none",
                        borderRadius: "6px",
                        padding: "8px 12px",
                        cursor: "pointer",
                        marginLeft: "8px",
                      }}
                      onClick={(event) => {
                        event.stopPropagation();
                        deleteYouth(person);
                      }}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedCandidate && (
        <div
          className="candidate-modal-backdrop"
          onClick={() => setSelectedCandidate(null)}
        >
          <section
            className="candidate-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="candidate-modal-title"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="candidate-detail-header">
              <div>
                <p className="eyebrow">CANDIDATE PROFILE</p>
                <h2 id="candidate-modal-title">
                  {selectedCandidate.fullName}
                </h2>
                <p>
                  Candidate ID: #{selectedCandidate.id} ·{" "}
                  {selectedCandidate.location || "Location not provided"}
                </p>
              </div>
              <button
                type="button"
                className="secondary-button"
                onClick={() => setSelectedCandidate(null)}
                aria-label="Close candidate profile"
              >
                ✕ Close
              </button>
            </div>

            <div className="candidate-detail-grid">
              <div><span>Age</span><strong>{selectedCandidate.age ?? "—"}</strong></div>
              <div><span>Email</span><strong>{selectedCandidate.email || "—"}</strong></div>
              <div><span>Education</span><strong>{selectedCandidate.education || "—"}</strong></div>
              <div><span>Field of study</span><strong>{selectedCandidate.fieldOfStudy || "—"}</strong></div>
              <div><span>Institution</span><strong>{selectedCandidate.institution || "—"}</strong></div>
              <div><span>Graduation year</span><strong>{selectedCandidate.graduationYear || "—"}</strong></div>
              <div><span>Experience level</span><strong>{selectedCandidate.experienceLevel || "—"}</strong></div>
              <div><span>Employment status</span><strong>{selectedCandidate.employmentStatus || "—"}</strong></div>
              <div><span>Preferred job role</span><strong>{selectedCandidate.preferredJobRole || "—"}</strong></div>
              <div><span>Location</span><strong>{selectedCandidate.location || "—"}</strong></div>
            </div>

            <h3>Skills</h3>
            <div className="candidate-detail-skills">
              {(selectedCandidate.skills || []).length > 0 ? (
                selectedCandidate.skills.map((skill) => (
                  <span key={skill.id}>{skill.name}</span>
                ))
              ) : (
                <p>No skills added yet.</p>
              )}
            </div>
            
            <button
              type="button"
              className="primary-button"
              onClick={() => {
                onAnalyzeCandidate(selectedCandidate.id);
                setSelectedCandidate(null);
              }}
            >
              Analyze skill gap
            </button>
            <button
  type="button"
  className="secondary-button"
  onClick={() => {
    setEditingId(selectedCandidate.id);
    setSelectedCandidate(null);
    setMessage("");
    setError("");
    setForm({
      fullName: selectedCandidate.fullName || "",
      age: selectedCandidate.age ?? "",
      education: selectedCandidate.education || "",
      location: selectedCandidate.location || "",
      email: selectedCandidate.email || "",
      fieldOfStudy: selectedCandidate.fieldOfStudy || "",
      institution: selectedCandidate.institution || "",
      graduationYear: selectedCandidate.graduationYear ?? "",
      experienceLevel:
        selectedCandidate.experienceLevel || "Fresher",
      preferredJobRole: selectedCandidate.preferredJobRole || "",
      employmentStatus:
        selectedCandidate.employmentStatus || "Seeking employment",
    });
    setSelectedSkills(
      (selectedCandidate.skills || []).map((skill) => Number(skill.id))
    );
    document.getElementById("youth-registration")?.scrollIntoView({
      behavior: "smooth",
      block: "start",
    });
  }}
>
  Edit Profile
</button>
          </section>
        </div>
      )}
    </div>
  );
}

function TrainingCourses({ missingSkills = [] }) {
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("All");

  const normalizedMissingSkills = missingSkills.map((skill) =>
    String(skill).trim().toLowerCase()
  );

  const getCourseMatches = (course) => {
    const courseSkills = course.skills || [];

    return courseSkills.filter((skill) => {
      const normalizedSkill = skill.trim().toLowerCase();

      return normalizedMissingSkills.some(
        (missing) =>
          missing === normalizedSkill ||
          missing.includes(normalizedSkill) ||
          normalizedSkill.includes(missing)
      );
    });
  };

  const categories = [
    "All",
    ...new Set(trainingCourses.map((course) => course.category)),
  ];

  const filteredCourses = trainingCourses.filter((course) => {
    const text = [
      course.title,
      course.provider,
      course.category,
      ...(course.skills || []),
    ]
      .join(" ")
      .toLowerCase();

    return (
      text.includes(search.trim().toLowerCase()) &&
      (category === "All" || category === course.category)
    );
  });

  const recommendedCourses = filteredCourses
    .map((course) => ({
      ...course,
      matchedMissingSkills: getCourseMatches(course),
    }))
    .filter((course) => course.matchedMissingSkills.length > 0)
    .sort(
      (a, b) =>
        b.matchedMissingSkills.length - a.matchedMissingSkills.length
    );

  return (
    <section className="content-panel training-panel">
      <div className="training-heading">
        <div>
          <h2>Training Courses</h2>
          <p>
            Build the skills you need for your next career opportunity.
          </p>
        </div>

        <span className="training-count">
          {filteredCourses.length} courses
        </span>
      </div>

      {missingSkills.length > 0 && (
        <div className="training-recommendations">
          <h3>Recommended for your skill gaps</h3>
          <p>
            These courses list skills that match the missing skills from
            your latest Skill Gap Analysis.
          </p>

          {recommendedCourses.length > 0 ? (
            <div className="training-recommendation-list">
              {recommendedCourses.map((course) => (
                <article
                  className="training-recommendation-card"
                  key={course.id}
                >
                  <div>
                    <h4>{course.title}</h4>
                    <p>{course.provider}</p>
                    <p>
                      Relevant skills:{" "}
                      {course.matchedMissingSkills.join(", ")}
                    </p>
                  </div>

                  <a
                    href={course.url}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="training-course-button"
                  >
                    Explore course ↗
                  </a>
                </article>
              ))}
            </div>
          ) : (
            <p>
              No direct course matches were found in the current catalogue.
              Try searching for a missing skill below.
            </p>
          )}
        </div>
      )}

      <div className="training-search">
        <label htmlFor="courseSearch">Search courses or skills</label>
        <input
          id="courseSearch"
          type="text"
          placeholder="Try Python, communication, Excel..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>

      <div className="training-filters">
        {categories.map((item) => (
          <button
            key={item}
            type="button"
            className={
              category === item
                ? "training-filter active"
                : "training-filter"
            }
            onClick={() => setCategory(item)}
          >
            {item}
          </button>
        ))}
      </div>

      {filteredCourses.length > 0 ? (
        <div className="training-course-grid">
          {filteredCourses.map((course) => {
            const matchedSkills = getCourseMatches(course);

            return (
              <article className="training-course-card" key={course.id}>
                <div className="training-card-top">
                  <span className="training-category">
                    {course.category}
                  </span>
                  <span className="training-cost">{course.cost}</span>
                </div>

                <h3>{course.title}</h3>
                <p className="training-provider">{course.provider}</p>
                <p className="training-description">
                  {course.description}
                </p>

                <div className="training-meta">
                  <span>{course.level}</span>
                  <span>{course.duration}</span>
                </div>

                <h4>Related skills</h4>
                <div className="training-skill-tags">
                  {course.skills.map((skill) => (
                    <span key={skill}>{skill}</span>
                  ))}
                </div>

                {matchedSkills.length > 0 && (
                  <p className="training-match-note">
                    Helps address: {matchedSkills.join(", ")}
                  </p>
                )}

                <a
                  className="training-course-button"
                  href={course.url}
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  Explore course ↗
                </a>
              </article>
            );
          })}
        </div>
      ) : (
        <div className="job-empty-state">
          <h3>No courses found</h3>
          <p>
            Try another search term or select a different category.
          </p>
        </div>
      )}

      <p className="training-disclaimer">
        Recommendations are based on skill-name matching against the
        current catalogue, not a guarantee of course suitability or
        employment. Course availability, duration, eligibility and fees
        may change. Confirm details on the official provider website.
      </p>
    </section>
  );
}
export default App;
