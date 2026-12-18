/**
 * Every user-facing string in the application lives here, so the interface can be
 * translated (or flipped to another language) by editing one file.
 */
export const STRINGS = {
  app: {
    name: 'Student Affairs',
    subtitle: 'Queue Management',
    university: 'Smart University'
  },

  nav: {
    dashboard: 'Dashboard',
    students: 'Students',
    queue: 'Queue',
    signOut: 'Sign out',
    menu: 'Menu'
  },

  login: {
    badge: 'Student Affairs Office',
    title: 'Sign in to the queue desk',
    subtitle: 'Manage student records and the tuition payment queue.',
    username: 'Username',
    usernamePlaceholder: 'e.g. admin',
    password: 'Password',
    passwordPlaceholder: 'Your password',
    submit: 'Sign in',
    submitting: 'Signing in…',
    hint: 'Default credentials are in README.md. Change them before real use.',
    feature1: 'Live queue numbers',
    feature2: 'Student records',
    feature3: 'Daily statistics'
  },

  dashboard: {
    title: 'Dashboard',
    subtitle: 'Today at the tuition payment desk',
    refresh: 'Refresh',
    addToQueue: 'Add to queue',
    nowServing: 'Now serving',
    notServing: 'No student is being served',
    callNext: 'Call next',
    calling: 'Calling…',
    ticketsToday: 'Tickets today',
    completedToday: 'Completed today',
    averageService: 'Average service time',
    minutesShort: 'min',
    activity: "Today's activity",
    byDepartment: 'Students by department',
    noDepartments: 'No students registered yet',
    viewQueue: 'Open the queue',
    stats: {
      totalStudents: 'Total students',
      waiting: 'Waiting',
      inProgress: 'In progress',
      completed: 'Completed',
      cancelled: 'Cancelled'
    }
  },

  students: {
    title: 'Students',
    subtitle: 'Student records used by the payment queue',
    add: 'Add student',
    search: 'Search by name, university ID, email or department',
    empty: 'No students match this search',
    emptyHint: 'Try a different search, or add a new student.',
    edit: 'Edit',
    delete: 'Delete',
    deleteTitle: 'Delete this student?',
    deleteMessage:
      'The student record and their closed queue tickets will be removed. This cannot be undone.',
    columns: {
      student: 'Student',
      universityId: 'University ID',
      department: 'Department',
      year: 'Year',
      phone: 'Phone',
      email: 'Email',
      actions: 'Actions'
    }
  },

  studentForm: {
    addTitle: 'New student',
    editTitle: 'Edit student',
    universityId: 'University ID',
    universityIdPlaceholder: 'e.g. CS-2021-001',
    fullName: 'Full name',
    fullNamePlaceholder: 'Student full name',
    phone: 'Phone number',
    phonePlaceholder: '+20 100 000 0000',
    email: 'Email',
    emailPlaceholder: 'student@university.edu',
    department: 'Department',
    departmentPlaceholder: 'Select a department',
    academicYear: 'Academic year',
    yearOption: 'Year',
    save: 'Save student',
    saving: 'Saving…',
    cancel: 'Cancel'
  },

  queue: {
    title: 'Queue',
    subtitle: 'Register students and move them through the payment desk',
    register: 'Register in queue',
    search: 'Search by student, university ID or queue number',
    filterStatus: 'Status',
    allStatuses: 'All statuses',
    filterDate: 'Date',
    clearDate: 'Clear date',
    empty: 'Nothing in the queue for this filter',
    emptyHint: 'Register a student to add the first ticket.',
    columns: {
      number: '#',
      student: 'Student',
      universityId: 'University ID',
      department: 'Department',
      registered: 'Registered',
      status: 'Status',
      actions: 'Actions'
    },
    start: 'Start',
    complete: 'Complete',
    cancel: 'Cancel ticket',
    cancelTitle: 'Cancel this ticket?',
    cancelMessage: 'The student leaves the queue and their number is released. This cannot be undone.',
    completeTitle: 'Mark payment as completed?',
    completeMessage: 'This closes the ticket and moves the queue forward.',
    servedBy: 'Served by'
  },

  queueForm: {
    title: 'Register a student in the queue',
    subtitle: 'Search the student record, then issue the next queue number.',
    searchLabel: 'Find student',
    searchPlaceholder: 'Name or university ID',
    noResults: 'No matching student',
    noResultsHint: 'Add the student in the Students page first.',
    selected: 'Selected student',
    note: 'Note (optional)',
    notePlaceholder: 'e.g. paying second installment',
    submit: 'Issue queue number',
    submitting: 'Issuing…',
    cancel: 'Cancel'
  },

  status: {
    WAITING: 'Waiting',
    IN_PROGRESS: 'In progress',
    COMPLETED: 'Completed',
    CANCELLED: 'Cancelled'
  },

  validation: {
    required: 'This field is required',
    email: 'Enter a valid email address',
    phone: 'Enter a valid phone number',
    universityId: 'Use 4-20 letters, digits or dashes',
    tooShort: 'This value is too short',
    academicYear: 'Choose a year between 1 and 6'
  },

  common: {
    loading: 'Loading…',
    previous: 'Previous',
    next: 'Next',
    pageOf: 'Page {page} of {total}',
    showing: '{from}–{to} of {total}',
    retry: 'Try again',
    close: 'Close',
    confirm: 'Confirm',
    cancel: 'Cancel',
    errorTitle: 'Something went wrong',
    networkError: 'Cannot reach the server. Is the backend running?'
  },

  toasts: {
    studentCreated: 'Student added.',
    studentUpdated: 'Student updated.',
    studentDeleted: 'Student deleted.',
    ticketCreated: 'Queue number {number} issued.',
    calledNext: 'Now serving number {number}.',
    ticketCompleted: 'Payment marked as completed.',
    ticketCancelled: 'Ticket cancelled.',
    signedOut: 'Signed out.'
  },

  departments: [
    'Computer Science',
    'Information Systems',
    'Civil Engineering',
    'Electrical Engineering',
    'Mechanical Engineering',
    'Business Administration',
    'Accounting',
    'Law',
    'Medicine',
    'Pharmacy',
    'Arts and Design'
  ]
};

/** Replaces {token} placeholders in a string from the dictionary above. */
export function fill(template: string, values: Record<string, string | number>): string {
  return template.replace(/\{(\w+)\}/g, (match, key) =>
    key in values ? String(values[key]) : match
  );
}
