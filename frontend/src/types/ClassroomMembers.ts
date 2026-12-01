import type {ROLES} from "@/constants/roles.ts";

export type RoleCode = typeof ROLES[keyof typeof ROLES]['code']

export interface ClassroomMember {
  membershipId: string
  userId: string
  username: string
  lastName: string | null
  firstName: string | null
  middleName: string | null
}

export interface DetailedClassroomMembers {
  members: Record<RoleCode, ClassroomMember[]>
}
