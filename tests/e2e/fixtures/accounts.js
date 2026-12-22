// Tài khoản demo nạp từ database/seed_demo.sql (có thể ghi đè qua biến môi trường)
const ACCOUNTS = {
  student: {
    email: process.env.E2E_STUDENT_EMAIL || 'hs1@mathbridge.local',
    password: process.env.E2E_STUDENT_PASSWORD || 'hs123',
    role: 'R001',
  },
  teacher: {
    email: process.env.E2E_TEACHER_EMAIL || 'gv1@mathbridge.local',
    password: process.env.E2E_TEACHER_PASSWORD || 'gv123',
    role: 'R002',
  },
  tutor: {
    email: process.env.E2E_TUTOR_EMAIL || 'covan1@mathbridge.local',
    password: process.env.E2E_TUTOR_PASSWORD || 'cv123',
    role: 'R003',
  },
  admin: {
    email: process.env.E2E_ADMIN_EMAIL || 'admin@mathbridge.local',
    password: process.env.E2E_ADMIN_PASSWORD || 'admin123',
    role: 'R005',
  },
};

const INVALID_CREDENTIALS = {
  wrongPassword: {
    email: ACCOUNTS.student.email,
    password: 'wrong-password-123',
  },
  nonExistentEmail: {
    email: 'khongtontai@mathbridge.local',
    password: 'any-password-123',
  },
};

module.exports = {
  ACCOUNTS,
  INVALID_CREDENTIALS,
};
