export interface UserInfo {
  id: number
  username: string
  realName: string
  roles: string[]
  primaryRole: string
  majorId: number | null
  classId: number | null
  studentNo: string | null
}

export interface Major {
  id: number
  code: string
  name: string
}

export interface ClassGroup {
  id: number
  name: string
  grade: number
  majorId: number
  majorName: string
}

export interface Semester {
  id: number
  name: string
  startDate: string
  endDate: string
  active: boolean
}

export interface Course {
  id: number
  code: string
  name: string
  credits: number
  description: string | null
}

export interface TeachingClass {
  id: number
  name: string
  courseId: number
  courseName: string
  semesterId: number
  semesterName: string
  teacherId: number
  teacherName: string
  studentCount: number
}

export interface TeacherOption {
  id: number
  username: string
  realName: string
}

export interface DashboardSummary {
  majors: number
  classes: number
  courses: number
  teachingClasses: number
  users: number
  assessments: number
  toGrade: number
  todoAssessments: number
  mySubmissions: number
  unread: number
}

export interface QuestionOption {
  key: string
  text: string
}

export interface Question {
  id: number
  type: string
  typeLabel: string
  title: string
  difficulty: string
  difficultyLabel: string
  knowledgePoint: string | null
  defaultScore: number
  options: QuestionOption[]
  standardAnswer: string | null
  programmingLanguage: string | null
  createdBy: number
  creatorName: string
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export interface Assessment {
  id: number
  title: string
  type: string
  typeLabel: string
  teachingClassId: number
  teachingClassName: string
  courseName: string
  createdBy: number
  teacherName: string
  status: string
  statusLabel: string
  startTime: string
  endTime: string
  durationMinutes: number
  totalScore: number
  description: string | null
  publishedAt: string | null
  questionCount: number
  submittedCount: number
  mySubmissionId: number | null
  mySubmissionStatus: string | null
  myScore: number | null
  gradedVisible: boolean
}

export interface AssessmentQuestion {
  questionId: number
  sortOrder: number
  score: number
  type: string
  typeLabel: string
  title: string
  difficulty: string
  knowledgePoint: string | null
  options: QuestionOption[]
  standardAnswer: string | null
  programmingLanguage: string | null
}

export interface AssessmentDetail {
  assessment: Assessment
  questions: AssessmentQuestion[]
}

export interface PaperQuestion {
  questionId: number
  sortOrder: number
  score: number
  type: string
  typeLabel: string
  title: string
  options: QuestionOption[]
  programmingLanguage: string | null
  savedAnswer: string | null
}

export interface Paper {
  assessmentId: number
  title: string
  type: string
  typeLabel: string
  description: string | null
  totalScore: number
  durationMinutes: number
  startTime: string
  endTime: string
  serverTime: string
  submissionId: number
  submissionStatus: string
  version: number
  readOnly: boolean
  questions: PaperQuestion[]
}

export interface SubmitResult {
  submissionId: number
  status: string
  statusLabel: string
  objectiveScore: number
  judgeScore: number
  subjectiveScore: number
  totalScore: number
  pendingCount: number
  alreadySubmitted: boolean
}

export interface SubmissionRow {
  id: number
  studentId: number
  studentName: string
  studentNo: string | null
  className: string | null
  status: string
  statusLabel: string
  submittedAt: string | null
  totalScore: number
  hasPendingAppeal: boolean
}

export interface AnswerDetail {
  questionId: number
  sortOrder: number
  type: string
  typeLabel: string
  title: string
  options: QuestionOption[]
  standardAnswer: string | null
  maxScore: number
  answer: string | null
  score: number | null
  correct: boolean | null
  graded: boolean
  feedback: string | null
}

export interface SubmissionDetail {
  id: number
  assessmentId: number
  assessmentTitle: string
  assessmentStatus: string
  assessmentType: string
  studentId: number
  studentName: string
  studentNo: string | null
  className: string | null
  status: string
  statusLabel: string
  startedAt: string | null
  submittedAt: string | null
  objectiveScore: number
  judgeScore: number
  subjectiveScore: number
  totalScore: number
  totalScoreMax: number
  answers: AnswerDetail[]
}

export interface Appeal {
  id: number
  submissionId: number
  assessmentId: number
  assessmentTitle: string
  assessmentStatus: string
  studentId: number
  studentName: string
  reason: string
  status: string
  handleComment: string | null
  createdAt: string
  handledAt: string | null
  totalScore: number
  assessmentTotalScore: number
}

export interface NotificationItem {
  id: number
  title: string
  content: string | null
  type: string
  read: boolean
  createdAt: string
}

export interface FileAssetItem {
  id: number
  originalName: string
  contentType: string | null
  size: number
  uploadedBy: number
  uploaderName: string
  createdAt: string
}

export interface QuestionImportResult {
  successCount: number
  failedCount: number
  errors: string[]
}
