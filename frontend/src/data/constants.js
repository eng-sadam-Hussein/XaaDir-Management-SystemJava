export const ROLE_OPTIONS = ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER', 'STUDENT']
export const USER_STATUSES = ['ACTIVE', 'INACTIVE', 'SUSPENDED']
export const TEACHER_STATUSES = ['ACTIVE', 'ON_LEAVE', 'INACTIVE']
export const STUDENT_STATUSES = ['ACTIVE', 'GRADUATED', 'TRANSFERRED', 'SUSPENDED', 'WITHDRAWN']
export const GENDERS = ['MALE', 'FEMALE', 'OTHER']
export const ACADEMIC_YEAR_STATUSES = ['PLANNED', 'ACTIVE', 'CLOSED']
export const TERM_STATUSES = ['PLANNED', 'ACTIVE', 'CLOSED']
export const SIMPLE_STATUSES = ['ACTIVE', 'INACTIVE']
export const ENROLLMENT_STATUSES = ['ACTIVE', 'COMPLETED', 'TRANSFERRED', 'CANCELLED']
export const ASSIGNMENT_STATUSES = ['ACTIVE', 'INACTIVE', 'COMPLETED']
export const SESSION_STATUSES = ['DRAFT', 'SUBMITTED', 'LOCKED', 'CANCELLED']
export const ATTENDANCE_STATUSES = ['PRESENT', 'ABSENT', 'LATE', 'EXCUSED']

export const STATUS_LABELS = {
  ACTIVE: 'Active', INACTIVE: 'Inactive', SUSPENDED: 'Suspended', ON_LEAVE: 'On leave',
  GRADUATED: 'Graduated', TRANSFERRED: 'Transferred', WITHDRAWN: 'Withdrawn',
  PLANNED: 'Planned', CLOSED: 'Closed', COMPLETED: 'Completed', CANCELLED: 'Cancelled',
  DRAFT: 'Draft', SUBMITTED: 'Submitted', LOCKED: 'Locked', PRESENT: 'Present',
  ABSENT: 'Absent', LATE: 'Late', EXCUSED: 'Excused', MALE: 'Male', FEMALE: 'Female', OTHER: 'Other',
  ADMIN: 'Administrator', ACADEMIC_OFFICER: 'Academic Officer', TEACHER: 'Teacher', STUDENT: 'Student',
}
