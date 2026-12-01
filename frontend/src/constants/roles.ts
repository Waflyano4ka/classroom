export const ROLES = {
  CREATOR: {
    code: 'CREATOR',
    title: 'Создатель',
    titlePlural: 'Создатель',
  },
  TEACHER: {
    code: 'TEACHER',
    title: 'Преподаватель',
    titlePlural: 'Преподаватели',
  },
  STUDENT: {
    code: 'STUDENT',
    title: 'Ученик',
    titlePlural: 'Ученики',
  },
} as const

export function isCreator(role?: string | null): boolean {
  return role === ROLES.CREATOR.code
}


