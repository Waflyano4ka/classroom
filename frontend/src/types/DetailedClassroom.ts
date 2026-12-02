export interface DetailedClassroom {
  classId: string
  name: string
  description: string
  colorId: number
  colorHexCode: string
  textHexCode: string
  inviteCode: string
  permissions: string
  lastName: string | null
  firstName: string | null
  middleName: string | null
  username: string
  favorite: boolean
  hidden: boolean
  archived: boolean
}

